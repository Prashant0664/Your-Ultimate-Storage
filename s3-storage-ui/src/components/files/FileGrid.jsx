import { useRef, useEffect } from 'react';
import FileCard, { FileCardSkeleton } from './FileCard';
import FileListView, { FileListSkeleton } from './FileListView';

// Empty State Component
function EmptyState({ title, message, action }) {
  return (
    <div className="text-center py-16">
      <div className="inline-flex items-center justify-center w-20 h-20 rounded-full bg-zinc-900 mb-6">
        <svg className="w-10 h-10 text-zinc-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z" />
        </svg>
      </div>
      <h3 className="text-xl font-semibold text-white mb-2">{title}</h3>
      <p className="text-zinc-500 max-w-md mx-auto">{message}</p>
      {action && <div className="mt-6">{action}</div>}
    </div>
  );
}

// Error State Component
function ErrorState({ message, onRetry }) {
  return (
    <div className="text-center py-16">
      <div className="inline-flex items-center justify-center w-20 h-20 rounded-full bg-red-500/10 mb-6">
        <svg className="w-10 h-10 text-red-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
        </svg>
      </div>
      <h3 className="text-xl font-semibold text-white mb-2">Something went wrong</h3>
      <p className="text-zinc-500 mb-6">{message}</p>
      {onRetry && (
        <button
          onClick={onRetry}
          className="px-4 py-2 bg-zinc-800 text-white rounded-lg hover:bg-zinc-700 transition-colors"
        >
          Try Again
        </button>
      )}
    </div>
  );
}

// Loading Grid
function LoadingGrid({ count = 8 }) {
  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
      {[...Array(count)].map((_, index) => (
        <FileCardSkeleton key={index} />
      ))}
    </div>
  );
}

export default function FileGrid({
  files = [],
  isLoading = false,
  error = null,
  hasMore = false,
  onLoadMore,
  onLike,
  onDownload,
  onDelete,
  onShare,
  onFileClick,
  onTagClick,
  onLoginRequired,
  isAuthenticated = false,
  currentUserEmail = null,
  emptyTitle = 'No files found',
  emptyMessage = 'There are no files to display.',
  emptyAction = null,
  onRetry,
  skeletonCount = 8,
  showOwner = true,
  useInfiniteScroll = true, // Enable infinite scroll by default
  viewMode = 'grid', // 'grid' or 'list'
}) {
  const sentinelRef = useRef(null);
  const onLoadMoreRef = useRef(onLoadMore);

  // Keep callback reference updated
  useEffect(() => {
    onLoadMoreRef.current = onLoadMore;
  }, [onLoadMore]);

  // Infinite scroll with Intersection Observer
  useEffect(() => {
    if (!useInfiniteScroll) return;

    const sentinel = sentinelRef.current;
    if (!sentinel || !hasMore || isLoading) return;

    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting && onLoadMoreRef.current) {
          onLoadMoreRef.current();
        }
      },
      { rootMargin: '300px' }
    );

    observer.observe(sentinel);

    return () => observer.disconnect();
  }, [hasMore, isLoading, useInfiniteScroll]);

  const isListView = viewMode === 'list';

  // Show loading state
  if (isLoading && files.length === 0) {
    if (isListView) {
      return (
        <div className="bg-zinc-900/20 border border-zinc-800 rounded-xl overflow-hidden">
          {[...Array(skeletonCount)].map((_, index) => (
            <FileListSkeleton key={index} />
          ))}
        </div>
      );
    }
    return <LoadingGrid count={skeletonCount} />;
  }

  // Show error state
  if (error && files.length === 0) {
    return <ErrorState message={error} onRetry={onRetry} />;
  }

  // Show empty state
  if (!isLoading && files.length === 0) {
    return <EmptyState title={emptyTitle} message={emptyMessage} action={emptyAction} />;
  }

  return (
    <div>
      {/* Render Grid or List View */}
      {isListView ? (
        <FileListView
          files={files}
          isLoading={isLoading}
          onLike={onLike}
          onDownload={onDownload}
          onDelete={onDelete}
          onFileClick={onFileClick}
          onLoginRequired={onLoginRequired}
          isAuthenticated={isAuthenticated}
          currentUserEmail={currentUserEmail}
          showOwner={showOwner}
          skeletonCount={4}
        />
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
          {files.map((file) => (
            <FileCard
              key={file.id}
              file={file}
              onLike={onLike}
              onDownload={onDownload}
              onDelete={onDelete}
              onShare={onShare}
              onClick={onFileClick}
              onTagClick={onTagClick}
              onLoginRequired={onLoginRequired}
              isAuthenticated={isAuthenticated}
              showOwner={showOwner}
              isOwner={currentUserEmail && file.owner?.email === currentUserEmail}
            />
          ))}

          {/* Show loading skeletons while loading more (grid view only) */}
          {isLoading && files.length > 0 && (
            <>
              {[...Array(4)].map((_, index) => (
                <FileCardSkeleton key={`loading-${index}`} />
              ))}
            </>
          )}
        </div>
      )}

      {/* Infinite scroll sentinel */}
      {useInfiniteScroll && hasMore && (
        <div
          ref={sentinelRef}
          className="h-4 mt-4"
          aria-hidden="true"
        />
      )}

      {/* Load More Button (fallback when infinite scroll disabled) */}
      {!useInfiniteScroll && hasMore && !isLoading && onLoadMore && (
        <div className="mt-8 text-center">
          <button
            onClick={onLoadMore}
            className="px-6 py-3 bg-zinc-800 text-white font-medium rounded-lg hover:bg-zinc-700 transition-colors"
          >
            Load More
          </button>
        </div>
      )}

      {/* Loading indicator for infinite scroll */}
      {useInfiniteScroll && isLoading && files.length > 0 && !isListView && (
        <div className="mt-6 flex justify-center">
          <div className="flex items-center gap-2 text-zinc-400">
            <div className="w-5 h-5 border-2 border-zinc-600 border-t-zinc-400 rounded-full animate-spin" />
            <span className="text-sm">Loading more...</span>
          </div>
        </div>
      )}

      {/* Error during load more */}
      {error && files.length > 0 && (
        <div className="mt-6 p-4 bg-red-500/10 border border-red-500/20 rounded-lg text-center">
          <p className="text-red-400 text-sm mb-2">{error}</p>
          {onRetry && (
            <button
              onClick={onRetry}
              className="text-red-400 hover:text-red-300 text-sm underline"
            >
              Try again
            </button>
          )}
        </div>
      )}
    </div>
  );
}

// Export additional components
export { EmptyState, ErrorState, LoadingGrid };
