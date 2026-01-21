import { useState, useEffect, useCallback } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useSearch } from '../context/SearchContext';
import { useFiles } from '../context/FileContext';
import { FileGrid, FileDetailModal } from '../components/files';
import { SearchFilters } from '../components/search';

export default function HomePage() {
  const navigate = useNavigate();
  const { isAuthenticated, user } = useAuth();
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
  const {
    publicFiles,
    isLoadingPublic,
    publicError,
    hasMorePublic,
    publicPage,
    toggleLike,
    downloadFile,
    updateFileTags,
    fetchPublicFilesFiltered,
  } = useFiles();

  const [selectedFile, setSelectedFile] = useState(null);

  // Fetch files with current filters
  const fetchWithFilters = useCallback((page = 0, append = false) => {
    fetchPublicFilesFiltered({
      page,
      fileType,
      sortBy,
      search: searchQuery,
      searchType,
      append,
    });
  }, [fetchPublicFilesFiltered, fileType, sortBy, searchQuery, searchType]);

  // Fetch files when filters change
  useEffect(() => {
    fetchWithFilters(0, false);
  }, [fileType, sortBy, searchQuery, searchType]);

  // Load more with current filters
  const handleLoadMore = useCallback(() => {
    if (!isLoadingPublic && hasMorePublic) {
      fetchWithFilters(publicPage + 1, true);
    }
  }, [fetchWithFilters, publicPage, isLoadingPublic, hasMorePublic]);

  const handleLike = async (fileId, currentlyLiked) => {
    await toggleLike(fileId, currentlyLiked);
  };

  const handleDownload = async (fileId, fileName) => {
    await downloadFile(fileId, fileName);
  };

  const handleFileClick = (file) => {
    setSelectedFile(file);
  };

  const handleCloseDetail = () => {
    setSelectedFile(null);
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

  const showFilters = hasQuery || hasActiveFilters || publicFiles.length > 0;

  return (
    <div className="min-h-screen">
      {/* Hero Section (only when not searching) */}
      {!hasQuery && (
        <div className="px-4 sm:px-6 lg:px-8 py-12 max-w-7xl mx-auto">
          <div className="text-center">
            <h1 className="text-4xl sm:text-5xl font-bold text-white mb-4">
              Discover Public Files
            </h1>
            <p className="text-zinc-400 text-lg max-w-2xl mx-auto">
              Browse and download files shared by the community. Sign in to upload and manage your own files.
            </p>
          </div>
        </div>
      )}

      {/* Search Results Header */}
      {hasQuery && (
        <div className="px-4 sm:px-6 lg:px-8 py-8 max-w-7xl mx-auto">
          <h2 className="text-2xl font-semibold text-white">
            Search results for "{searchQuery}"
          </h2>
          <p className="text-zinc-500 mt-1">
            {isLoadingPublic ? 'Searching...' : `${publicFiles.length} ${publicFiles.length === 1 ? 'file' : 'files'} found`}
          </p>
        </div>
      )}

      {/* Filters Section */}
      {showFilters && (
        <div className="px-4 sm:px-6 lg:px-8 pb-6 max-w-7xl mx-auto">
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

      {/* File Grid */}
      <div className="px-4 sm:px-6 lg:px-8 pb-12 max-w-7xl mx-auto">
        <FileGrid
          files={publicFiles}
          isLoading={isLoadingPublic}
          error={publicError}
          hasMore={hasMorePublic}
          onLoadMore={handleLoadMore}
          onLike={handleLike}
          onDownload={handleDownload}
          onFileClick={handleFileClick}
          onTagClick={handleTagClick}
          onLoginRequired={handleLoginRequired}
          isAuthenticated={isAuthenticated}
          currentUserEmail={user?.email}
          viewMode={viewMode}
          emptyTitle={hasQuery || hasActiveFilters ? 'No files found' : 'No public files yet'}
          emptyMessage={
            hasQuery
              ? `No files match "${searchQuery}". Try a different search term.`
              : hasActiveFilters
              ? 'Try adjusting your filters.'
              : 'Be the first to share a file with the community!'
          }
          emptyAction={
            hasActiveFilters ? (
              <button
                onClick={clearFilters}
                className="px-4 py-2 bg-zinc-800 text-white rounded-lg hover:bg-zinc-700 transition-colors"
              >
                Clear Filters
              </button>
            ) : !hasQuery && isAuthenticated ? (
              <Link
                to="/my-files"
                className="inline-flex items-center gap-2 px-4 py-2 bg-white text-black font-medium rounded-lg hover:bg-zinc-200 transition-colors"
              >
                Upload Your First File
              </Link>
            ) : null
          }
          onRetry={handleRetry}
          showOwner={true}
        />
      </div>

      {/* Call to Action (for non-authenticated users) */}
      {!isAuthenticated && !hasQuery && publicFiles.length > 0 && (
        <div className="px-4 sm:px-6 lg:px-8 pb-12 max-w-7xl mx-auto">
          <div className="bg-gradient-to-r from-zinc-900 to-zinc-800 border border-zinc-700 rounded-2xl p-8 text-center">
            <h3 className="text-2xl font-bold text-white mb-3">
              Ready to share your files?
            </h3>
            <p className="text-zinc-400 mb-6 max-w-lg mx-auto">
              Sign in to upload, organize, and share your files with the community or keep them private.
            </p>
            <Link
              to="/login"
              className="inline-flex items-center gap-2 px-6 py-3 bg-white text-black font-medium rounded-lg hover:bg-zinc-200 transition-colors"
            >
              Get Started
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
              </svg>
            </Link>
          </div>
        </div>
      )}

      {/* File Detail Modal */}
      <FileDetailModal
        file={selectedFile}
        isOpen={!!selectedFile}
        onClose={handleCloseDetail}
        onLike={handleLike}
        onDownload={handleDownload}
        onTagsUpdate={updateFileTags}
        onTagClick={handleTagClick}
        isAuthenticated={isAuthenticated}
        isOwner={selectedFile?.owner?.email === user?.email}
      />
    </div>
  );
}
