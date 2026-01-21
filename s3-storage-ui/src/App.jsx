import { useState, useEffect, useCallback, useMemo } from 'react';
import { Routes, Route, Navigate, useNavigate, Link } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import { useFiles } from './context/FileContext';
import { useSearch } from './context/SearchContext';
import MainLayout from './components/layout/MainLayout';
import HomePage from './pages/HomePage';
import LoginPage from './pages/LoginPage';
import FileDetailPage from './pages/FileDetailPage';
import NotFoundPage from './pages/NotFoundPage';
import { FileGrid, FileDetailModal } from './components/files';
import { SearchFilters } from './components/search';
import { ErrorBoundary } from './components/common';
import { applyFiltersAndSort } from './services/fileService';

// Protected Route wrapper
function ProtectedRoute({ children }) {
  const { isAuthenticated, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center"
           style={{ background: 'linear-gradient(180deg, #000000 0%, #0a0a0f 50%, #0d1117 100%)' }}>
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-white"></div>
      </div>
    );
  }

  return isAuthenticated ? children : <Navigate to="/login" replace />;
}

// Search Icon
const SearchIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
  </svg>
);

// My Files Page (Protected)
function MyFilesPage() {
  const navigate = useNavigate();
  const { user } = useAuth();
  const {
    userFiles,
    isLoadingUser,
    userError,
    hasMoreUser,
    userPage,
    fetchUserFilesFiltered,
    deleteFile,
    updateVisibility,
    updateFileTags,
    toggleLike,
    downloadFile,
  } = useFiles();
  // Use header's search from SearchContext
  const {
    searchQuery,
    setSearchQuery,
    hasQuery,
    fileType,
    sortBy,
    searchType,
    setFileTypeFilter,
    setSortByFilter,
    setSearchTypeFilter,
    clearFilters,
    hasActiveFilters,
    viewMode,
    setViewMode,
  } = useSearch();

  const [selectedFile, setSelectedFile] = useState(null);

  // Fetch files with current filters (server-side filtering)
  const fetchWithFilters = useCallback((page = 0, append = false) => {
    fetchUserFilesFiltered({
      page,
      fileType,
      sortBy,
      search: searchQuery,
      searchType,
      append,
    });
  }, [fetchUserFilesFiltered, fileType, sortBy, searchQuery, searchType]);

  // Fetch files when filters change
  useEffect(() => {
    fetchWithFilters(0, false);
  }, [fileType, sortBy, searchQuery, searchType]);

  // Load more with current filters
  const handleLoadMore = useCallback(() => {
    if (!isLoadingUser && hasMoreUser) {
      fetchWithFilters(userPage + 1, true);
    }
  }, [fetchWithFilters, userPage, isLoadingUser, hasMoreUser]);

  const handleFileClick = (file) => {
    setSelectedFile(file);
  };

  const handleCloseDetail = () => {
    setSelectedFile(null);
  };

  const handleDelete = async (fileId) => {
    await deleteFile(fileId);
    setSelectedFile(null);
    // Refresh the list after deletion
    fetchWithFilters(0, false);
  };

  const handleVisibilityChange = async (fileId, isPublic) => {
    await updateVisibility(fileId, isPublic);
    // Update selectedFile state to reflect the change in the modal
    setSelectedFile(prev => prev ? { ...prev, isPublic } : null);
  };

  const handleRetry = () => {
    fetchWithFilters(0, false);
  };

  const handleLoginRequired = () => {
    navigate('/login');
  };

  const handleTagClick = useCallback((tag) => {
    // Set search type to tag and query to the clicked tag
    setSearchTypeFilter('tag');
    setSearchQuery(tag);
  }, [setSearchQuery, setSearchTypeFilter]);

  const showFilters = hasQuery || hasActiveFilters || userFiles.length > 0;

  return (
    <div className="min-h-screen px-4 sm:px-6 lg:px-8 py-8 max-w-7xl mx-auto">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-white mb-2">My Files</h1>
        <p className="text-zinc-400">
          {hasQuery
            ? `Search results for "${searchQuery}" - ${userFiles.length} ${userFiles.length === 1 ? 'file' : 'files'} found`
            : `Manage your uploaded files (${userFiles.length} ${userFiles.length === 1 ? 'file' : 'files'})`}
        </p>
      </div>

      {/* Filters Section */}
      {showFilters && (
        <div className="mb-6">
          <SearchFilters
            fileType={fileType}
            sortBy={sortBy}
            viewMode={viewMode}
            onFileTypeChange={setFileTypeFilter}
            onSortChange={setSortByFilter}
            onViewModeChange={setViewMode}
            onClearFilters={clearFilters}
            showClearButton={hasActiveFilters}
          />
        </div>
      )}

      <FileGrid
        files={userFiles}
        isLoading={isLoadingUser}
        error={userError}
        hasMore={hasMoreUser}
        onLoadMore={handleLoadMore}
        onLike={toggleLike}
        onDownload={downloadFile}
        onDelete={handleDelete}
        onFileClick={handleFileClick}
        onTagClick={handleTagClick}
        onLoginRequired={handleLoginRequired}
        isAuthenticated={true}
        currentUserEmail={user?.email}
        viewMode={viewMode}
        emptyTitle={hasQuery || hasActiveFilters ? "No matching files" : "No files yet"}
        emptyMessage={
          hasQuery
            ? `No files match "${searchQuery}". Try a different search term.`
            : hasActiveFilters
            ? "Try adjusting your filters."
            : "Upload your first file to get started. Click the Upload button in the header."
        }
        emptyAction={
          hasActiveFilters ? (
            <button
              onClick={clearFilters}
              className="px-4 py-2 bg-zinc-800 text-white rounded-lg hover:bg-zinc-700 transition-colors"
            >
              Clear Filters
            </button>
          ) : null
        }
        onRetry={handleRetry}
        showOwner={false}
        skeletonCount={4}
      />

      <FileDetailModal
        file={selectedFile}
        isOpen={!!selectedFile}
        onClose={handleCloseDetail}
        onLike={toggleLike}
        onDownload={downloadFile}
        onDelete={handleDelete}
        onVisibilityChange={handleVisibilityChange}
        onTagsUpdate={updateFileTags}
        onTagClick={handleTagClick}
        isAuthenticated={true}
        isOwner={true}
      />
    </div>
  );
}

// Profile Page (Protected)
function ProfilePage() {
  const { user, logout } = useAuth();
  const { userFiles, userTotalCount } = useFiles();

  // Calculate total storage used
  const totalStorageBytes = userFiles.reduce((acc, file) => acc + (file.sizeBytes || 0), 0);
  const formatStorage = (bytes) => {
    if (bytes === 0) return '0 MB';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i];
  };

  // Calculate total views across all files
  const totalViews = userFiles.reduce((acc, file) => acc + (file.viewCount || 0), 0);

  return (
    <div className="min-h-screen px-4 sm:px-6 lg:px-8 py-8 max-w-7xl mx-auto">
      <div className="max-w-2xl mx-auto">
        <h1 className="text-3xl font-bold text-white mb-8">Profile</h1>

        {/* Profile Card */}
        <div className="bg-zinc-900/50 border border-zinc-800 rounded-xl overflow-hidden">
          {/* Header */}
          <div className="bg-gradient-to-r from-blue-500/20 to-cyan-500/20 h-32"></div>

          {/* Profile Info */}
          <div className="px-6 pb-6">
            {/* Avatar */}
            <div className="-mt-16 mb-4">
              <div className="w-32 h-32 rounded-full border-4 border-zinc-900 overflow-hidden bg-zinc-800">
                {user?.pictureUrl ? (
                  <img
                    src={user.pictureUrl}
                    alt={user.name}
                    className="w-full h-full object-cover"
                    referrerPolicy="no-referrer"
                  />
                ) : (
                  <div className="w-full h-full flex items-center justify-center text-zinc-500">
                    <svg className="w-16 h-16" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                    </svg>
                  </div>
                )}
              </div>
            </div>

            {/* User Info */}
            <div className="space-y-4">
              <div>
                <h2 className="text-2xl font-bold text-white">{user?.name || 'User'}</h2>
                <p className="text-zinc-400">{user?.email}</p>
              </div>

              {/* Stats */}
              <div className="grid grid-cols-3 gap-4 py-4 border-y border-zinc-800">
                <div className="text-center">
                  <p className="text-2xl font-bold text-white">{userTotalCount}</p>
                  <p className="text-zinc-500 text-sm">Files</p>
                </div>
                <div className="text-center">
                  <p className="text-2xl font-bold text-white">{formatStorage(totalStorageBytes)}</p>
                  <p className="text-zinc-500 text-sm">Storage Used</p>
                </div>
                <div className="text-center">
                  <p className="text-2xl font-bold text-white">{totalViews}</p>
                  <p className="text-zinc-500 text-sm">Total Views</p>
                </div>
              </div>

              {/* Actions */}
              <div className="flex flex-wrap gap-3">
                <Link
                  to="/my-files"
                  className="flex items-center gap-2 px-4 py-2 bg-zinc-800 text-white border border-zinc-700 rounded-lg hover:bg-zinc-700 transition-colors"
                >
                  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z" />
                  </svg>
                  My Files
                </Link>
                <Link
                  to="/favourites"
                  className="flex items-center gap-2 px-4 py-2 bg-zinc-800 text-white border border-zinc-700 rounded-lg hover:bg-zinc-700 transition-colors"
                >
                  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
                  </svg>
                  Favourites
                </Link>
                <button
                  onClick={logout}
                  className="px-4 py-2 bg-red-500/10 text-red-400 border border-red-500/20 rounded-lg hover:bg-red-500/20 transition-colors"
                >
                  Sign Out
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

// Favourites Page (Protected)
function FavouritesPage() {
  const navigate = useNavigate();
  const { user } = useAuth();
  const {
    favouriteFiles,
    isLoadingFavourites,
    favouritesError,
    hasMoreFavourites,
    loadMoreFavourites,
    fetchFavouriteFiles,
    updateFileTags,
    toggleLike,
    downloadFile,
  } = useFiles();
  // Use header's search from SearchContext
  const {
    searchQuery,
    setSearchQuery,
    hasQuery,
    fileType,
    sortBy,
    setFileTypeFilter,
    setSortByFilter,
    setSearchTypeFilter,
    clearFilters,
    hasActiveFilters,
    viewMode,
    setViewMode,
  } = useSearch();

  const [selectedFile, setSelectedFile] = useState(null);

  // Fetch favourite files on mount
  useEffect(() => {
    fetchFavouriteFiles(0);
  }, [fetchFavouriteFiles]);

  // Apply filters and sorting to favourite files (client-side since no server API)
  const filteredFiles = useMemo(() => {
    return applyFiltersAndSort(favouriteFiles, { fileType, sortBy, searchQuery });
  }, [favouriteFiles, fileType, sortBy, searchQuery]);

  const handleFileClick = (file) => {
    setSelectedFile(file);
  };

  const handleCloseDetail = () => {
    setSelectedFile(null);
  };

  const handleRetry = () => {
    fetchFavouriteFiles(0);
  };

  const handleLoginRequired = () => {
    navigate('/login');
  };

  const handleTagClick = useCallback((tag) => {
    // Set search type to tag and query to the clicked tag
    setSearchTypeFilter('tag');
    setSearchQuery(tag);
  }, [setSearchQuery, setSearchTypeFilter]);

  const showFilters = hasQuery || hasActiveFilters || favouriteFiles.length > 0;

  return (
    <div className="min-h-screen px-4 sm:px-6 lg:px-8 py-8 max-w-7xl mx-auto">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-white mb-2">Favourites</h1>
        <p className="text-zinc-400">
          {hasQuery
            ? `Search results for "${searchQuery}" - ${filteredFiles.length} ${filteredFiles.length === 1 ? 'file' : 'files'} found`
            : `Files you have liked (${favouriteFiles.length} ${favouriteFiles.length === 1 ? 'file' : 'files'})`}
        </p>
      </div>

      {/* Filters Section */}
      {showFilters && (
        <div className="mb-6">
          <SearchFilters
            fileType={fileType}
            sortBy={sortBy}
            viewMode={viewMode}
            onFileTypeChange={setFileTypeFilter}
            onSortChange={setSortByFilter}
            onViewModeChange={setViewMode}
            onClearFilters={clearFilters}
            showClearButton={hasActiveFilters}
          />
        </div>
      )}

      <FileGrid
        files={filteredFiles}
        isLoading={isLoadingFavourites}
        error={favouritesError}
        hasMore={hasMoreFavourites}
        onLoadMore={loadMoreFavourites}
        onLike={toggleLike}
        onDownload={downloadFile}
        onFileClick={handleFileClick}
        onTagClick={handleTagClick}
        onLoginRequired={handleLoginRequired}
        isAuthenticated={true}
        currentUserEmail={user?.email}
        viewMode={viewMode}
        emptyTitle={hasQuery || hasActiveFilters ? "No matching files" : "No favourites yet"}
        emptyMessage={
          hasQuery
            ? `No favourites match "${searchQuery}". Try a different search term.`
            : hasActiveFilters
            ? "Try adjusting your filters."
            : "Like some files to add them to your favourites."
        }
        emptyAction={
          hasActiveFilters ? (
            <button
              onClick={clearFilters}
              className="px-4 py-2 bg-zinc-800 text-white rounded-lg hover:bg-zinc-700 transition-colors"
            >
              Clear Filters
            </button>
          ) : !hasQuery ? (
            <Link
              to="/"
              className="inline-flex items-center gap-2 px-4 py-2 bg-white text-black font-medium rounded-lg hover:bg-zinc-200 transition-colors"
            >
              Discover Files
            </Link>
          ) : null
        }
        onRetry={handleRetry}
        showOwner={true}
        skeletonCount={4}
      />

      <FileDetailModal
        file={selectedFile}
        isOpen={!!selectedFile}
        onClose={handleCloseDetail}
        onLike={toggleLike}
        onDownload={downloadFile}
        onTagsUpdate={updateFileTags}
        onTagClick={handleTagClick}
        isAuthenticated={true}
        isOwner={selectedFile?.owner?.email === user?.email}
      />
    </div>
  );
}

function App() {
  const { isAuthenticated, loading } = useAuth();

  // Show loading spinner while checking auth
  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center"
           style={{ background: 'linear-gradient(180deg, #000000 0%, #0a0a0f 50%, #0d1117 100%)' }}>
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-white"></div>
      </div>
    );
  }

  return (
    <ErrorBoundary>
      <Routes>
        {/* Login Page - No MainLayout */}
        <Route
          path="/login"
          element={isAuthenticated ? <Navigate to="/" replace /> : <LoginPage />}
        />

        {/* Main Layout Routes */}
        <Route element={<MainLayout />}>
          {/* Home - Public Discovery Feed */}
          <Route path="/" element={<HomePage />} />

          {/* File Detail - Public access with conditional controls */}
          <Route path="/file/:fileId" element={<FileDetailPage />} />

          {/* My Files - Protected */}
          <Route
            path="/my-files"
            element={
              <ProtectedRoute>
                <MyFilesPage />
              </ProtectedRoute>
            }
          />

          {/* Profile - Protected */}
          <Route
            path="/profile"
            element={
              <ProtectedRoute>
                <ProfilePage />
              </ProtectedRoute>
            }
          />

          {/* Favourites - Protected */}
          <Route
            path="/favourites"
            element={
              <ProtectedRoute>
                <FavouritesPage />
              </ProtectedRoute>
            }
          />
        </Route>

        {/* 404 - Not Found */}
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </ErrorBoundary>
  );
}

export default App;
