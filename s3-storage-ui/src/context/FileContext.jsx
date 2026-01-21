import { createContext, useContext, useState, useCallback, useEffect } from 'react';
import { useAuth } from './AuthContext';
import { useSearch } from './SearchContext';
import * as fileService from '../services/fileService';

const FileContext = createContext(null);

// Page size for pagination
const PAGE_SIZE = 20;

export function FileProvider({ children }) {
  const { isAuthenticated, user } = useAuth();
  const { updateSearchResults, startSearching } = useSearch();

  // Public files state
  const [publicFiles, setPublicFiles] = useState([]);
  const [isLoadingPublic, setIsLoadingPublic] = useState(false);
  const [publicError, setPublicError] = useState(null);
  const [publicPage, setPublicPage] = useState(0);
  const [hasMorePublic, setHasMorePublic] = useState(true);
  const [publicTotalCount, setPublicTotalCount] = useState(0);

  // User files state
  const [userFiles, setUserFiles] = useState([]);
  const [isLoadingUser, setIsLoadingUser] = useState(false);
  const [userError, setUserError] = useState(null);
  const [userPage, setUserPage] = useState(0);
  const [hasMoreUser, setHasMoreUser] = useState(true);
  const [userTotalCount, setUserTotalCount] = useState(0);

  // Favourite/Liked files state
  const [favouriteFiles, setFavouriteFiles] = useState([]);
  const [isLoadingFavourites, setIsLoadingFavourites] = useState(false);
  const [favouritesError, setFavouritesError] = useState(null);
  const [favouritesPage, setFavouritesPage] = useState(0);
  const [hasMoreFavourites, setHasMoreFavourites] = useState(true);
  const [favouritesTotalCount, setFavouritesTotalCount] = useState(0);

  // Upload state
  const [isUploading, setIsUploading] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(0);
  const [uploadError, setUploadError] = useState(null);

  // Fetch public files (paginated)
  const fetchPublicFiles = useCallback(async (page = 0, append = false) => {
    setIsLoadingPublic(true);
    setPublicError(null);

    try {
      const result = await fileService.fetchPublicFiles({
        page,
        size: PAGE_SIZE,
        userEmail: user?.email,
      });

      if (append) {
        setPublicFiles(prev => [...prev, ...result.files]);
      } else {
        setPublicFiles(result.files);
      }

      setPublicPage(result.page);
      setHasMorePublic(result.hasNext);
      setPublicTotalCount(result.totalElements);
    } catch (error) {
      console.error('Failed to fetch public files:', error);
      setPublicError(error.message || 'Failed to fetch public files');
    } finally {
      setIsLoadingPublic(false);
    }
  }, [user?.email]);

  // Fetch user's files (paginated)
  const fetchUserFiles = useCallback(async (page = 0, append = false) => {
    if (!isAuthenticated || !user?.email) {
      setUserFiles([]);
      return;
    }

    setIsLoadingUser(true);
    setUserError(null);

    try {
      const result = await fileService.fetchUserFiles({
        userEmail: user.email,
        page,
        size: PAGE_SIZE,
      });

      if (append) {
        setUserFiles(prev => [...prev, ...result.files]);
      } else {
        setUserFiles(result.files);
      }

      setUserPage(result.page);
      setHasMoreUser(result.hasNext);
      setUserTotalCount(result.totalElements);
    } catch (error) {
      console.error('Failed to fetch user files:', error);
      setUserError(error.message || 'Failed to fetch your files');
    } finally {
      setIsLoadingUser(false);
    }
  }, [isAuthenticated, user?.email]);

  // Fetch favourite/liked files (paginated)
  const fetchFavouriteFiles = useCallback(async (page = 0, append = false) => {
    if (!isAuthenticated || !user?.email) {
      setFavouriteFiles([]);
      return;
    }

    setIsLoadingFavourites(true);
    setFavouritesError(null);

    try {
      const result = await fileService.fetchLikedFiles({
        userEmail: user.email,
        page,
        size: PAGE_SIZE,
      });

      if (append) {
        setFavouriteFiles(prev => [...prev, ...result.files]);
      } else {
        setFavouriteFiles(result.files);
      }

      setFavouritesPage(result.page);
      setHasMoreFavourites(result.hasNext);
      setFavouritesTotalCount(result.totalElements);
    } catch (error) {
      console.error('Failed to fetch favourite files:', error);
      setFavouritesError(error.message || 'Failed to fetch favourite files');
    } finally {
      setIsLoadingFavourites(false);
    }
  }, [isAuthenticated, user?.email]);

  // Fetch public files with server-side filtering
  const fetchPublicFilesFiltered = useCallback(async ({
    page = 0,
    fileType = 'all',
    sortBy = 'newest',
    search = '',
    searchType = 'filename',
    append = false
  } = {}) => {
    setIsLoadingPublic(true);
    setPublicError(null);

    try {
      const result = await fileService.fetchPublicFilesFiltered({
        page,
        size: PAGE_SIZE,
        fileType,
        sortBy,
        search,
        searchType,
        userEmail: user?.email,
      });

      if (append) {
        setPublicFiles(prev => [...prev, ...result.files]);
      } else {
        setPublicFiles(result.files);
      }

      setPublicPage(result.page);
      setHasMorePublic(result.hasNext);
      setPublicTotalCount(result.totalElements);
      return result;
    } catch (error) {
      console.error('Failed to fetch filtered public files:', error);
      setPublicError(error.message || 'Failed to fetch public files');
      throw error;
    } finally {
      setIsLoadingPublic(false);
    }
  }, [user?.email]);

  // Fetch user files with server-side filtering
  const fetchUserFilesFiltered = useCallback(async ({
    page = 0,
    fileType = 'all',
    sortBy = 'newest',
    search = '',
    searchType = 'filename',
    append = false
  } = {}) => {
    if (!isAuthenticated || !user?.email) {
      setUserFiles([]);
      return;
    }

    setIsLoadingUser(true);
    setUserError(null);

    try {
      const result = await fileService.fetchUserFilesFiltered({
        userEmail: user.email,
        page,
        size: PAGE_SIZE,
        fileType,
        sortBy,
        search,
        searchType,
      });

      if (append) {
        setUserFiles(prev => [...prev, ...result.files]);
      } else {
        setUserFiles(result.files);
      }

      setUserPage(result.page);
      setHasMoreUser(result.hasNext);
      setUserTotalCount(result.totalElements);
      return result;
    } catch (error) {
      console.error('Failed to fetch filtered user files:', error);
      setUserError(error.message || 'Failed to fetch your files');
      throw error;
    } finally {
      setIsLoadingUser(false);
    }
  }, [isAuthenticated, user?.email]);

  // Search files
  const searchFiles = useCallback(async (query) => {
    if (!query.trim()) {
      updateSearchResults([]);
      return;
    }

    startSearching();

    try {
      const result = await fileService.searchPublicFiles({
        query,
        page: 0,
        size: PAGE_SIZE,
        userEmail: user?.email,
      });

      updateSearchResults(result.files);
    } catch (error) {
      console.error('Search failed:', error);
      updateSearchResults([]);
    }
  }, [user?.email, updateSearchResults, startSearching]);

  // Upload file
  const uploadFile = useCallback(async (file, metadata = {}) => {
    if (!isAuthenticated || !user?.email) {
      throw new Error('You must be logged in to upload files');
    }

    setIsUploading(true);
    setUploadProgress(0);
    setUploadError(null);

    try {
      const result = await fileService.uploadFile({
        file,
        isPublic: metadata.isPublic || false,
        fileName: metadata.fileName || null,
        tags: metadata.tags || [],
        userEmail: user.email,
        onProgress: setUploadProgress,
      });

      // Refresh file lists after upload
      await Promise.all([
        fetchPublicFiles(0, false),
        fetchUserFiles(0, false),
      ]);

      return result;
    } catch (error) {
      console.error('Upload failed:', error);
      setUploadError(error.message || 'Failed to upload file');
      throw error;
    } finally {
      setIsUploading(false);
      setUploadProgress(0);
    }
  }, [isAuthenticated, user?.email, fetchPublicFiles, fetchUserFiles]);

  // Delete file
  const deleteFile = useCallback(async (fileId) => {
    if (!isAuthenticated || !user?.email) {
      throw new Error('You must be logged in to delete files');
    }

    try {
      await fileService.deleteFile(fileId, user.email);

      // Remove from local state
      setUserFiles(prev => prev.filter(f => f.id !== fileId));
      setPublicFiles(prev => prev.filter(f => f.id !== fileId));
    } catch (error) {
      console.error('Delete failed:', error);
      throw new Error(error.message || 'Failed to delete file');
    }
  }, [isAuthenticated, user?.email]);

  // Update file visibility
  const updateVisibility = useCallback(async (fileId, isPublic) => {
    if (!isAuthenticated || !user?.email) {
      throw new Error('You must be logged in to update file visibility');
    }

    try {
      await fileService.updateFileVisibility(fileId, isPublic, user.email);

      // Update local state
      const updateFile = (file) =>
        file.id === fileId ? { ...file, isPublic } : file;

      setUserFiles(prev => prev.map(updateFile));

      if (isPublic) {
        // Refresh public files to include the newly public file
        await fetchPublicFiles(0, false);
      } else {
        // Remove from public files
        setPublicFiles(prev => prev.filter(f => f.id !== fileId));
      }
    } catch (error) {
      console.error('Update visibility failed:', error);
      throw new Error(error.message || 'Failed to update file visibility');
    }
  }, [isAuthenticated, user?.email, fetchPublicFiles]);

  // Like a file
  const likeFile = useCallback(async (fileId) => {
    if (!isAuthenticated || !user?.email) {
      throw new Error('You must be logged in to like files');
    }

    try {
      await fileService.likeFile(fileId, user.email);

      // Update local state
      const updateFile = (file) =>
        file.id === fileId
          ? { ...file, likedByCurrentUser: true, likeCount: file.likeCount + 1 }
          : file;

      setPublicFiles(prev => prev.map(updateFile));
      setUserFiles(prev => prev.map(updateFile));
      setFavouriteFiles(prev => prev.map(updateFile));
    } catch (error) {
      console.error('Like failed:', error);
      throw new Error(error.message || 'Failed to like file');
    }
  }, [isAuthenticated, user?.email]);

  // Unlike a file
  const unlikeFile = useCallback(async (fileId) => {
    if (!isAuthenticated || !user?.email) {
      throw new Error('You must be logged in to unlike files');
    }

    try {
      await fileService.unlikeFile(fileId, user.email);

      // Update local state
      const updateFile = (file) =>
        file.id === fileId
          ? { ...file, likedByCurrentUser: false, likeCount: Math.max(0, file.likeCount - 1) }
          : file;

      setPublicFiles(prev => prev.map(updateFile));
      setUserFiles(prev => prev.map(updateFile));
      // Remove from favourites list when unliked
      setFavouriteFiles(prev => prev.filter(f => f.id !== fileId));
      setFavouritesTotalCount(prev => Math.max(0, prev - 1));
    } catch (error) {
      console.error('Unlike failed:', error);
      throw new Error(error.message || 'Failed to unlike file');
    }
  }, [isAuthenticated, user?.email]);

  // Toggle like
  const toggleLike = useCallback(async (fileId, currentlyLiked) => {
    if (currentlyLiked) {
      return unlikeFile(fileId);
    } else {
      return likeFile(fileId);
    }
  }, [likeFile, unlikeFile]);

  // Download file with access control
  const downloadFile = useCallback(async (fileId, fileName) => {
    // Find the file in local state
    const file = publicFiles.find(f => f.id === fileId) ||
                 userFiles.find(f => f.id === fileId);

    if (file) {
      // Check download access
      const access = fileService.checkFileAccess(file, user?.email);

      if (!access.canDownload) {
        if (access.reason === 'authentication_required') {
          throw new Error('Please sign in to download this file');
        } else if (access.reason === 'access_denied') {
          throw new Error('You do not have permission to download this file');
        }
        throw new Error('Download not allowed');
      }
    }

    try {
      await fileService.downloadFile(fileId, fileName, user?.email);
    } catch (error) {
      console.error('Download failed:', error);
      throw new Error(error.message || 'Failed to download file');
    }
  }, [user?.email, publicFiles, userFiles]);

  // Update file tags
  const updateFileTags = useCallback(async (fileId, tags) => {
    if (!isAuthenticated || !user?.email) {
      throw new Error('You must be logged in to update file tags');
    }

    try {
      await fileService.updateFileTags(fileId, tags, user.email);

      // Update local state
      const updateFile = (file) =>
        file.id === fileId ? { ...file, tags } : file;

      setPublicFiles(prev => prev.map(updateFile));
      setUserFiles(prev => prev.map(updateFile));
      setFavouriteFiles(prev => prev.map(updateFile));
    } catch (error) {
      console.error('Update tags failed:', error);
      throw new Error(error.message || 'Failed to update file tags');
    }
  }, [isAuthenticated, user?.email]);

  // Get file by ID
  const getFileById = useCallback((fileId) => {
    return publicFiles.find(f => f.id === fileId) ||
           userFiles.find(f => f.id === fileId) ||
           favouriteFiles.find(f => f.id === fileId) ||
           null;
  }, [publicFiles, userFiles, favouriteFiles]);

  // Load more public files
  const loadMorePublic = useCallback(() => {
    if (!isLoadingPublic && hasMorePublic) {
      fetchPublicFiles(publicPage + 1, true);
    }
  }, [fetchPublicFiles, publicPage, isLoadingPublic, hasMorePublic]);

  // Load more user files
  const loadMoreUser = useCallback(() => {
    if (!isLoadingUser && hasMoreUser) {
      fetchUserFiles(userPage + 1, true);
    }
  }, [fetchUserFiles, userPage, isLoadingUser, hasMoreUser]);

  // Load more favourite files
  const loadMoreFavourites = useCallback(() => {
    if (!isLoadingFavourites && hasMoreFavourites) {
      fetchFavouriteFiles(favouritesPage + 1, true);
    }
  }, [fetchFavouriteFiles, favouritesPage, isLoadingFavourites, hasMoreFavourites]);

  // Refresh all files
  const refreshFiles = useCallback(async () => {
    await Promise.all([
      fetchPublicFiles(0, false),
      isAuthenticated ? fetchUserFiles(0, false) : Promise.resolve(),
    ]);
  }, [fetchPublicFiles, fetchUserFiles, isAuthenticated]);

  // Effect: Fetch public files on mount
  useEffect(() => {
    fetchPublicFiles(0);
  }, [fetchPublicFiles]);

  // Effect: Fetch user files when authenticated
  useEffect(() => {
    if (isAuthenticated) {
      fetchUserFiles(0);
    } else {
      setUserFiles([]);
      setUserTotalCount(0);
    }
  }, [isAuthenticated, fetchUserFiles]);

  // Note: Search is now handled by each page component using server-side filtering
  // HomePage uses fetchPublicFilesFiltered, MyFilesPage uses fetchUserFilesFiltered

  const value = {
    // Public files
    publicFiles,
    isLoadingPublic,
    publicError,
    hasMorePublic,
    publicTotalCount,
    publicPage,
    fetchPublicFiles,
    fetchPublicFilesFiltered,
    loadMorePublic,

    // User files
    userFiles,
    isLoadingUser,
    userError,
    hasMoreUser,
    userTotalCount,
    userPage,
    fetchUserFiles,
    fetchUserFilesFiltered,
    loadMoreUser,

    // Favourite files
    favouriteFiles,
    isLoadingFavourites,
    favouritesError,
    hasMoreFavourites,
    favouritesTotalCount,
    fetchFavouriteFiles,
    loadMoreFavourites,

    // Upload
    isUploading,
    uploadProgress,
    uploadError,
    uploadFile,

    // Actions
    deleteFile,
    updateVisibility,
    updateFileTags,
    likeFile,
    unlikeFile,
    toggleLike,
    downloadFile,
    getFileById,
    searchFiles,
    refreshFiles,
  };

  return (
    <FileContext.Provider value={value}>
      {children}
    </FileContext.Provider>
  );
}

export function useFiles() {
  const context = useContext(FileContext);
  if (!context) {
    throw new Error('useFiles must be used within a FileProvider');
  }
  return context;
}
