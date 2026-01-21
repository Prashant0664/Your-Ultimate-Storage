// File Service - API Integration
// Base URL from environment
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:9090/api/v1';
const GATEWAY_BASE_URL = import.meta.env.VITE_GATEWAY_BASE_URL || 'http://localhost:9090';
const FILES_API = `${API_BASE_URL}/files`;

// Default page size
const DEFAULT_PAGE_SIZE = 20;

// ==================== SIMPLE CACHE ====================

/**
 * Simple in-memory cache with TTL
 */
class SimpleCache {
  constructor() {
    this.cache = new Map();
  }

  /**
   * Get cached value if not expired
   * @param {string} key - Cache key
   * @returns {any|null} Cached value or null
   */
  get(key) {
    const entry = this.cache.get(key);
    if (!entry) return null;

    if (Date.now() > entry.expiresAt) {
      this.cache.delete(key);
      return null;
    }

    return entry.value;
  }

  /**
   * Set cache value with TTL
   * @param {string} key - Cache key
   * @param {any} value - Value to cache
   * @param {number} ttlMs - Time to live in milliseconds
   */
  set(key, value, ttlMs) {
    this.cache.set(key, {
      value,
      expiresAt: Date.now() + ttlMs,
    });
  }

  /**
   * Invalidate cache entries matching a pattern
   * @param {string} pattern - Pattern to match (prefix)
   */
  invalidate(pattern) {
    for (const key of this.cache.keys()) {
      if (key.startsWith(pattern)) {
        this.cache.delete(key);
      }
    }
  }

  /**
   * Clear all cache entries
   */
  clear() {
    this.cache.clear();
  }
}

// Cache instance
const cache = new SimpleCache();

// Cache TTL settings (in milliseconds)
const CACHE_TTL = {
  PUBLIC_FILES: 2 * 60 * 1000, // 2 minutes for public files
  SEARCH_RESULTS: 1 * 60 * 1000, // 1 minute for search results
};

/**
 * Generate cache key
 * @param {string} prefix - Cache prefix
 * @param {Object} params - Parameters to include in key
 * @returns {string} Cache key
 */
function getCacheKey(prefix, params = {}) {
  return `${prefix}:${JSON.stringify(params)}`;
}

/**
 * Invalidate file-related caches (call after mutations)
 */
export function invalidateFileCache() {
  cache.invalidate('public');
  cache.invalidate('user');
  cache.invalidate('search');
}

// ==================== END CACHE ====================

/**
 * Helper to get auth headers with JWT token
 * @returns {Object} Headers object with Authorization
 */
function getAuthHeaders() {
  const headers = {};
  const token = localStorage.getItem('authToken');
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
}

/**
 * Helper to get headers (for backwards compatibility)
 * @param {string} userEmail - User's email address (ignored, uses token instead)
 * @returns {Object} Headers object
 */
function getHeaders(userEmail) {
  // Now uses JWT token instead of email header
  return getAuthHeaders();
}

/**
 * Handle API response
 * @param {Response} response - Fetch response
 * @returns {Promise<any>} Parsed response
 */
async function handleResponse(response) {
  if (!response.ok) {
    const errorText = await response.text();
    switch (response.status) {
      case 403:
        throw new Error('You do not have permission to perform this action');
      case 404:
        throw new Error('The requested resource was not found');
      default:
        throw new Error(errorText || 'An unexpected error occurred');
    }
  }

  const contentType = response.headers.get('content-type');
  if (contentType?.includes('application/json')) {
    return response.json();
  }
  return response.text();
}

/**
 * Format file size from bytes to human-readable format
 * @param {number} bytes - File size in bytes
 * @returns {string} Formatted file size
 */
export function formatFileSize(bytes) {
  if (bytes === 0) return '0 Bytes';
  const k = 1024;
  const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i];
}

/**
 * Get file type from content type
 * @param {string} contentType - MIME type
 * @returns {string} File type category
 */
export function getFileType(contentType) {
  if (!contentType) return 'document';
  if (contentType.startsWith('image/')) return 'image';
  if (contentType.startsWith('video/')) return 'video';
  if (contentType.startsWith('audio/')) return 'audio';
  if (contentType.includes('zip') || contentType.includes('archive') || contentType.includes('compressed')) return 'archive';
  if (contentType.includes('pdf') || contentType.includes('document') || contentType.includes('text')) return 'document';
  return 'document';
}

/**
 * Transform API file response to frontend format
 * @param {Object} apiFile - File object from API
 * @returns {Object} Transformed file object
 */
export function transformFileData(apiFile) {
  return {
    id: apiFile.fileId,
    name: apiFile.fileName,
    type: getFileType(apiFile.contentType),
    contentType: apiFile.contentType,
    size: formatFileSize(apiFile.totalSize),
    sizeBytes: apiFile.totalSize,
    owner: {
      email: apiFile.ownerEmail,
      name: apiFile.ownerEmail?.split('@')[0] || 'Unknown',
    },
    isPublic: apiFile.public ?? apiFile.isPublic ?? false,
    status: apiFile.status,
    viewCount: apiFile.viewCount || 0,
    likeCount: apiFile.likeCount || 0,
    likedByCurrentUser: apiFile.likedByCurrentUser || false,
    // thumbnailUrl from backend is "/api/v1/files/thumbnail/{fileId}", prepend gateway base
    thumbnailUrl: apiFile.thumbnailUrl ? `${GATEWAY_BASE_URL}${apiFile.thumbnailUrl}` : null,
    createdAt: apiFile.createdAt,
    updatedAt: apiFile.updatedAt,
    tags: apiFile.tags || [],
  };
}

/**
 * Transform paginated response
 * @param {Object} pageResponse - Paginated response from API
 * @returns {Object} Transformed response
 */
function transformPageResponse(pageResponse) {
  return {
    files: pageResponse.content.map(transformFileData),
    page: pageResponse.page,
    size: pageResponse.size,
    totalElements: pageResponse.totalElements,
    totalPages: pageResponse.totalPages,
    hasNext: pageResponse.hasNext,
    hasPrevious: pageResponse.hasPrevious,
    isFirst: pageResponse.first,
    isLast: pageResponse.last,
  };
}

// ==================== PUBLIC FILES ====================

/**
 * Fetch public files (paginated) with caching
 * @param {Object} options - Fetch options
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @param {string} options.userEmail - User email for like status
 * @param {boolean} options.skipCache - Skip cache and fetch fresh data
 * @returns {Promise<Object>} Paginated file response
 */
export async function fetchPublicFiles({ page = 0, size = DEFAULT_PAGE_SIZE, userEmail = null, skipCache = false } = {}) {
  const cacheKey = getCacheKey('public', { page, size });

  // Check cache first (only for first page without user-specific data)
  if (!skipCache && page === 0 && !userEmail) {
    const cached = cache.get(cacheKey);
    if (cached) {
      return cached;
    }
  }

  const response = await fetch(
    `${FILES_API}/public/paginated?page=${page}&size=${size}`,
    { headers: getHeaders(userEmail) }
  );
  const data = await handleResponse(response);
  const result = transformPageResponse(data);

  // Cache first page results
  if (page === 0 && !userEmail) {
    cache.set(cacheKey, result, CACHE_TTL.PUBLIC_FILES);
  }

  return result;
}

/**
 * Search public files with caching
 * @param {Object} options - Search options
 * @param {string} options.query - Search query
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @param {string} options.userEmail - User email for like status
 * @param {boolean} options.skipCache - Skip cache and fetch fresh data
 * @returns {Promise<Object>} Paginated search results
 */
export async function searchPublicFiles({ query, page = 0, size = DEFAULT_PAGE_SIZE, userEmail = null, skipCache = false }) {
  const cacheKey = getCacheKey('search', { query, page, size });

  // Check cache first
  if (!skipCache && !userEmail) {
    const cached = cache.get(cacheKey);
    if (cached) {
      return cached;
    }
  }

  const response = await fetch(
    `${FILES_API}/public/search?search=${encodeURIComponent(query)}&page=${page}&size=${size}`,
    { headers: getHeaders(userEmail) }
  );
  const data = await handleResponse(response);
  const result = transformPageResponse(data);

  // Cache search results
  if (!userEmail) {
    cache.set(cacheKey, result, CACHE_TTL.SEARCH_RESULTS);
  }

  return result;
}

// ==================== USER FILES ====================

/**
 * Fetch user's files (paginated)
 * @param {Object} options - Fetch options
 * @param {string} options.userEmail - User email (required)
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @returns {Promise<Object>} Paginated file response
 */
export async function fetchUserFiles({ userEmail, page = 0, size = DEFAULT_PAGE_SIZE }) {
  if (!userEmail) {
    throw new Error('User email is required to fetch user files');
  }
  const response = await fetch(
    `${FILES_API}/my-files/paginated?page=${page}&size=${size}`,
    { headers: getHeaders(userEmail) }
  );
  const data = await handleResponse(response);
  return transformPageResponse(data);
}

/**
 * Search user's files
 * @param {Object} options - Search options
 * @param {string} options.userEmail - User email (required)
 * @param {string} options.query - Search query
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @returns {Promise<Object>} Paginated search results
 */
export async function searchUserFiles({ userEmail, query, page = 0, size = DEFAULT_PAGE_SIZE }) {
  if (!userEmail) {
    throw new Error('User email is required to search user files');
  }
  const response = await fetch(
    `${FILES_API}/my-files/search?search=${encodeURIComponent(query)}&page=${page}&size=${size}`,
    { headers: getHeaders(userEmail) }
  );
  const data = await handleResponse(response);
  return transformPageResponse(data);
}

// ==================== LIKED FILES ====================

/**
 * Fetch liked files (paginated)
 * @param {Object} options - Fetch options
 * @param {string} options.userEmail - User email (required)
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @returns {Promise<Object>} Paginated file response
 */
export async function fetchLikedFiles({ userEmail, page = 0, size = DEFAULT_PAGE_SIZE }) {
  if (!userEmail) {
    throw new Error('User email is required to fetch liked files');
  }
  const response = await fetch(
    `${FILES_API}/liked/paginated?page=${page}&size=${size}`,
    { headers: getHeaders(userEmail) }
  );
  const data = await handleResponse(response);
  return transformPageResponse(data);
}

// ==================== FILE ACCESS ====================

/**
 * Check if user can access a file
 * @param {Object} file - File object
 * @param {string} userEmail - User email
 * @returns {Object} Access status { canView, canEdit, canDelete, reason }
 */
export function checkFileAccess(file, userEmail) {
  // Public files can be viewed by anyone
  if (file.isPublic) {
    const isOwner = userEmail && file.owner?.email === userEmail;
    return {
      canView: true,
      canEdit: isOwner,
      canDelete: isOwner,
      canDownload: true,
      isOwner,
      reason: null,
    };
  }

  // Private files require authentication and ownership
  if (!userEmail) {
    return {
      canView: false,
      canEdit: false,
      canDelete: false,
      canDownload: false,
      isOwner: false,
      reason: 'authentication_required',
    };
  }

  const isOwner = file.owner?.email === userEmail;
  if (!isOwner) {
    return {
      canView: false,
      canEdit: false,
      canDelete: false,
      canDownload: false,
      isOwner: false,
      reason: 'access_denied',
    };
  }

  return {
    canView: true,
    canEdit: true,
    canDelete: true,
    canDownload: true,
    isOwner: true,
    reason: null,
  };
}

/**
 * Check download permission
 * @param {Object} file - File object
 * @param {string} userEmail - User email
 * @returns {Object} Download status { allowed, reason }
 */
export function checkDownloadAccess(file, userEmail) {
  // Public files can be downloaded by anyone
  if (file.isPublic) {
    return { allowed: true, reason: null };
  }

  // Private files require owner access
  if (!userEmail) {
    return { allowed: false, reason: 'authentication_required' };
  }

  if (file.owner?.email !== userEmail) {
    return { allowed: false, reason: 'access_denied' };
  }

  return { allowed: true, reason: null };
}

// ==================== FILE OPERATIONS ====================

/**
 * Upload a file with optional tags and custom filename
 * @param {Object} options - Upload options
 * @param {File} options.file - File to upload
 * @param {boolean} options.isPublic - Whether file should be public
 * @param {string} options.fileName - Custom filename (optional)
 * @param {string[]} options.tags - Array of tags (max 10, each max 20 chars)
 * @param {string} options.userEmail - User email (required)
 * @param {function} options.onProgress - Progress callback (0-100)
 * @returns {Promise<string>} Upload result message with file ID
 */
export async function uploadFile({ file, isPublic = false, fileName, tags = [], userEmail, onProgress }) {
  if (!userEmail) {
    throw new Error('User email is required to upload files');
  }

  const formData = new FormData();
  formData.append('file', file);
  formData.append('isPublic', isPublic.toString());

  // Append custom filename if provided
  if (fileName && fileName.trim()) {
    formData.append('fileName', fileName.trim());
  }

  // Append each tag separately for multipart form
  if (tags && tags.length > 0) {
    tags.forEach(tag => formData.append('tags', tag));
  }

  // Use XMLHttpRequest for progress tracking
  return new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest();

    xhr.upload.addEventListener('progress', (event) => {
      if (event.lengthComputable && onProgress) {
        const progress = Math.round((event.loaded / event.total) * 100);
        onProgress(progress);
      }
    });

    xhr.addEventListener('load', () => {
      if (xhr.status >= 200 && xhr.status < 300) {
        resolve(xhr.responseText);
      } else {
        reject(new Error(xhr.responseText || 'Upload failed'));
      }
    });

    xhr.addEventListener('error', () => {
      reject(new Error('Network error during upload'));
    });

    xhr.open('POST', `${FILES_API}/upload`);
    // Use JWT token for authentication (gateway will add X-User-Email)
    const token = localStorage.getItem('authToken');
    if (token) {
      xhr.setRequestHeader('Authorization', `Bearer ${token}`);
    }
    xhr.send(formData);
  });
}

/**
 * Delete a file
 * @param {string} fileId - File ID to delete
 * @param {string} userEmail - User email (required)
 * @returns {Promise<string>} Delete result message
 */
export async function deleteFile(fileId, userEmail) {
  if (!userEmail) {
    throw new Error('User email is required to delete files');
  }
  const response = await fetch(`${FILES_API}/${fileId}`, {
    method: 'DELETE',
    headers: getHeaders(userEmail),
  });
  return handleResponse(response);
}

/**
 * Update file visibility
 * @param {string} fileId - File ID
 * @param {boolean} isPublic - New visibility
 * @param {string} userEmail - User email (required)
 * @returns {Promise<string>} Update result message
 */
export async function updateFileVisibility(fileId, isPublic, userEmail) {
  if (!userEmail) {
    throw new Error('User email is required to update file visibility');
  }
  const response = await fetch(`${FILES_API}/${fileId}/visibility?isPublic=${isPublic}`, {
    method: 'PATCH',
    headers: getHeaders(userEmail),
  });
  return handleResponse(response);
}

/**
 * Get download URL for a file
 * @param {string} fileId - File ID
 * @returns {string} Download URL
 */
export function getDownloadUrl(fileId) {
  return `${FILES_API}/download/${fileId}`;
}

/**
 * Download a file (triggers browser download)
 * @param {string} fileId - File ID
 * @param {string} fileName - File name for download
 * @param {string} userEmail - User email
 */
export async function downloadFile(fileId, fileName, userEmail) {
  const response = await fetch(`${FILES_API}/download/${fileId}`, {
    headers: getHeaders(userEmail),
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || 'Download failed');
  }

  const blob = await response.blob();
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = fileName;
  document.body.appendChild(a);
  a.click();
  window.URL.revokeObjectURL(url);
  document.body.removeChild(a);
}

// ==================== LIKE OPERATIONS ====================

/**
 * Like a file
 * @param {string} fileId - File ID
 * @param {string} userEmail - User email (required)
 * @returns {Promise<string>} Like result message
 */
export async function likeFile(fileId, userEmail) {
  if (!userEmail) {
    throw new Error('User email is required to like files');
  }
  const response = await fetch(`${FILES_API}/${fileId}/like`, {
    method: 'POST',
    headers: getHeaders(userEmail),
  });
  return handleResponse(response);
}

/**
 * Unlike a file
 * @param {string} fileId - File ID
 * @param {string} userEmail - User email (required)
 * @returns {Promise<string>} Unlike result message
 */
export async function unlikeFile(fileId, userEmail) {
  if (!userEmail) {
    throw new Error('User email is required to unlike files');
  }
  const response = await fetch(`${FILES_API}/${fileId}/like`, {
    method: 'DELETE',
    headers: getHeaders(userEmail),
  });
  return handleResponse(response);
}

/**
 * Check if user has liked a file
 * @param {string} fileId - File ID
 * @param {string} userEmail - User email (required)
 * @returns {Promise<boolean>} Like status
 */
export async function checkLikeStatus(fileId, userEmail) {
  if (!userEmail) {
    throw new Error('User email is required to check like status');
  }
  const response = await fetch(`${FILES_API}/${fileId}/like`, {
    headers: getHeaders(userEmail),
  });
  return handleResponse(response);
}

/**
 * Get like count for a file
 * @param {string} fileId - File ID
 * @returns {Promise<number>} Like count
 */
export async function getLikeCount(fileId) {
  const response = await fetch(`${FILES_API}/${fileId}/likes/count`);
  return handleResponse(response);
}

// ==================== SERVER-SIDE FILTERING & SORTING ====================

/**
 * Fetch public files with server-side filtering and sorting
 * @param {Object} options - Fetch options
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @param {string} options.fileType - File type filter (all, image, video, audio, document, archive)
 * @param {string} options.sortBy - Sort option (newest, oldest, name_asc, name_desc, size_asc, size_desc, most_liked, most_viewed)
 * @param {string} options.search - Search query for filename or tag
 * @param {string} options.searchType - Search type (filename or tag)
 * @param {string} options.userEmail - User email for like status
 * @param {boolean} options.skipCache - Skip cache and fetch fresh data
 * @returns {Promise<Object>} Paginated file response
 */
export async function fetchPublicFilesFiltered({
  page = 0,
  size = DEFAULT_PAGE_SIZE,
  fileType = 'all',
  sortBy = 'newest',
  search = '',
  searchType = 'filename',
  userEmail = null,
  skipCache = false
} = {}) {
  const cacheKey = getCacheKey('public-filtered', { page, size, fileType, sortBy, search, searchType });

  // Check cache first (only for first page without user-specific data)
  if (!skipCache && page === 0 && !userEmail) {
    const cached = cache.get(cacheKey);
    if (cached) {
      return cached;
    }
  }

  const params = new URLSearchParams({
    page: page.toString(),
    size: size.toString(),
    fileType,
    sortBy,
  });

  if (search && search.trim()) {
    params.append('search', search.trim());
    params.append('searchType', searchType);
  }

  const response = await fetch(
    `${FILES_API}/public/filtered?${params.toString()}`,
    { headers: getHeaders(userEmail) }
  );
  const data = await handleResponse(response);
  const result = transformPageResponse(data);

  // Cache first page results
  if (page === 0 && !userEmail) {
    cache.set(cacheKey, result, CACHE_TTL.PUBLIC_FILES);
  }

  return result;
}

/**
 * Fetch user's files with server-side filtering and sorting
 * @param {Object} options - Fetch options
 * @param {string} options.userEmail - User email (required)
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @param {string} options.fileType - File type filter (all, image, video, audio, document, archive)
 * @param {string} options.sortBy - Sort option (newest, oldest, name_asc, name_desc, size_asc, size_desc, most_liked, most_viewed)
 * @param {string} options.search - Search query for filename or tag
 * @param {string} options.searchType - Search type (filename or tag)
 * @returns {Promise<Object>} Paginated file response
 */
export async function fetchUserFilesFiltered({
  userEmail,
  page = 0,
  size = DEFAULT_PAGE_SIZE,
  fileType = 'all',
  sortBy = 'newest',
  search = '',
  searchType = 'filename'
}) {
  if (!userEmail) {
    throw new Error('User email is required to fetch user files');
  }

  const params = new URLSearchParams({
    page: page.toString(),
    size: size.toString(),
    fileType,
    sortBy,
  });

  if (search && search.trim()) {
    params.append('search', search.trim());
    params.append('searchType', searchType);
  }

  const response = await fetch(
    `${FILES_API}/my-files/filtered?${params.toString()}`,
    { headers: getHeaders(userEmail) }
  );
  const data = await handleResponse(response);
  return transformPageResponse(data);
}

// ==================== CLIENT-SIDE FILTERING & SORTING ====================

/**
 * Filter files by type (client-side)
 * @param {Array} files - Array of file objects
 * @param {string} fileType - File type to filter by ('all', 'image', 'video', 'audio', 'document', 'archive')
 * @returns {Array} Filtered files
 */
export function filterFilesByType(files, fileType) {
  if (!fileType || fileType === 'all') {
    return files;
  }
  return files.filter(file => file.type === fileType);
}

/**
 * Sort files (client-side)
 * @param {Array} files - Array of file objects
 * @param {string} sortBy - Sort option
 * @returns {Array} Sorted files
 */
export function sortFiles(files, sortBy) {
  if (!sortBy || !files.length) return files;

  const sorted = [...files];

  switch (sortBy) {
    case 'newest':
      return sorted.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
    case 'oldest':
      return sorted.sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt));
    case 'name_asc':
      return sorted.sort((a, b) => a.name.localeCompare(b.name));
    case 'name_desc':
      return sorted.sort((a, b) => b.name.localeCompare(a.name));
    case 'size_asc':
      return sorted.sort((a, b) => (a.sizeBytes || 0) - (b.sizeBytes || 0));
    case 'size_desc':
      return sorted.sort((a, b) => (b.sizeBytes || 0) - (a.sizeBytes || 0));
    case 'most_liked':
      return sorted.sort((a, b) => (b.likeCount || 0) - (a.likeCount || 0));
    case 'most_viewed':
      return sorted.sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0));
    default:
      return sorted;
  }
}

/**
 * Apply filters and sorting to files (client-side)
 * @param {Array} files - Array of file objects
 * @param {Object} options - Filter and sort options
 * @param {string} options.fileType - File type filter
 * @param {string} options.sortBy - Sort option
 * @param {string} options.searchQuery - Search query (filters by name)
 * @returns {Array} Filtered and sorted files
 */
export function applyFiltersAndSort(files, { fileType = 'all', sortBy = 'newest', searchQuery = '' } = {}) {
  let result = files;

  // Apply search query filter (by file name)
  if (searchQuery.trim()) {
    const query = searchQuery.toLowerCase().trim();
    result = result.filter(file =>
      file.name.toLowerCase().includes(query) ||
      file.owner?.name?.toLowerCase().includes(query) ||
      file.owner?.email?.toLowerCase().includes(query)
    );
  }

  // Apply file type filter
  result = filterFilesByType(result, fileType);

  // Apply sorting
  result = sortFiles(result, sortBy);

  return result;
}

// ==================== TAG OPERATIONS ====================

/**
 * Update tags for a file (replaces all existing tags)
 * Only the file owner can update tags.
 * @param {string} fileId - File ID
 * @param {string[]} tags - New array of tags
 * @param {string} userEmail - User email (required)
 * @returns {Promise<Object>} Response with updated tags
 */
export async function updateFileTags(fileId, tags, userEmail) {
  if (!userEmail) {
    throw new Error('User email is required to update tags');
  }

  const response = await fetch(`${FILES_API}/${fileId}/tags`, {
    method: 'PATCH',
    headers: {
      ...getHeaders(userEmail),
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(tags),
  });

  return handleResponse(response);
}

/**
 * Get tags for a specific file
 * @param {string} fileId - File ID
 * @param {string} userEmail - User email (optional)
 * @returns {Promise<Object>} Response with tags array
 */
export async function getFileTags(fileId, userEmail = null) {
  const response = await fetch(`${FILES_API}/${fileId}/tags`, {
    headers: getHeaders(userEmail),
  });

  return handleResponse(response);
}

/**
 * Search public files by exact tag
 * @param {Object} options - Search options
 * @param {string} options.tag - Tag to search for
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @param {string} options.userEmail - User email for like status
 * @returns {Promise<Object>} Paginated search results
 */
export async function searchByTag({ tag, page = 0, size = DEFAULT_PAGE_SIZE, userEmail = null }) {
  const response = await fetch(
    `${API_BASE_URL}/search/public/tag?tag=${encodeURIComponent(tag)}&page=${page}&size=${size}`,
    { headers: getHeaders(userEmail) }
  );

  const data = await handleResponse(response);

  // Handle both array and paginated response formats
  if (Array.isArray(data)) {
    return {
      files: data.map(transformFileData),
      page: 0,
      size: data.length,
      totalElements: data.length,
      totalPages: 1,
      hasNext: false,
      hasPrevious: false,
      isFirst: true,
      isLast: true,
    };
  }

  return transformPageResponse(data);
}

/**
 * Search user's files by exact tag
 * @param {Object} options - Search options
 * @param {string} options.tag - Tag to search for
 * @param {string} options.userEmail - User email (required)
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @returns {Promise<Object>} Paginated search results
 */
export async function searchMyFilesByTag({ tag, userEmail, page = 0, size = DEFAULT_PAGE_SIZE }) {
  if (!userEmail) {
    throw new Error('User email is required to search your files by tag');
  }

  const response = await fetch(
    `${API_BASE_URL}/search/my-files/tag?tag=${encodeURIComponent(tag)}&page=${page}&size=${size}`,
    { headers: getHeaders(userEmail) }
  );

  const data = await handleResponse(response);

  // Handle both array and paginated response formats
  if (Array.isArray(data)) {
    return {
      files: data.map(transformFileData),
      page: 0,
      size: data.length,
      totalElements: data.length,
      totalPages: 1,
      hasNext: false,
      hasPrevious: false,
      isFirst: true,
      isLast: true,
    };
  }

  return transformPageResponse(data);
}

/**
 * Advanced search: search files by filename and tags with fuzzy matching
 * Filename matches are weighted higher than tag matches.
 * @param {Object} options - Search options
 * @param {string} options.query - Search query
 * @param {boolean} options.isPublic - Whether to search public files (true) or user's files (false)
 * @param {number} options.page - Page number (0-indexed)
 * @param {number} options.size - Page size
 * @param {string} options.userEmail - User email
 * @returns {Promise<Object>} Paginated search results
 */
export async function advancedSearch({ query, isPublic = true, page = 0, size = DEFAULT_PAGE_SIZE, userEmail = null }) {
  const endpoint = isPublic
    ? `${API_BASE_URL}/search/public/advanced`
    : `${API_BASE_URL}/search/my-files/advanced`;

  const response = await fetch(
    `${endpoint}?query=${encodeURIComponent(query)}&page=${page}&size=${size}`,
    { headers: getHeaders(userEmail) }
  );

  const data = await handleResponse(response);

  // Handle both array and paginated response formats
  if (Array.isArray(data)) {
    return {
      files: data.map(transformFileData),
      page: 0,
      size: data.length,
      totalElements: data.length,
      totalPages: 1,
      hasNext: false,
      hasPrevious: false,
      isFirst: true,
      isLast: true,
    };
  }

  return transformPageResponse(data);
}

// Export API base URL for other uses
export { API_BASE_URL, FILES_API };
