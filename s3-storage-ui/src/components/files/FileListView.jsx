import { useState } from 'react';
import {
  HeartIcon,
  EyeIcon,
  DownloadIcon,
  DeleteIcon,
  getFileIcon,
  formatCount,
  formatDate,
} from './FileCard';

// Column width classes - shared between header and rows for alignment
const COL_ICON = 'w-10 flex-shrink-0';
const COL_NAME = 'flex-1 min-w-0';
const COL_SIZE = 'w-20 flex-shrink-0 text-right';
const COL_DATE = 'w-28 flex-shrink-0 text-right';
const COL_STATS = 'w-28 flex-shrink-0';
const COL_STATUS = 'w-16 flex-shrink-0';
const COL_ACTIONS = 'w-28 flex-shrink-0 flex justify-end';

// Single file row component
function FileListItem({
  file,
  onLike,
  onDownload,
  onDelete,
  onClick,
  onLoginRequired,
  isAuthenticated,
  isOwner,
  showOwner,
}) {
  const [isLiking, setIsLiking] = useState(false);

  const handleLikeClick = async (e) => {
    e.stopPropagation();
    if (!isAuthenticated) {
      onLoginRequired?.();
      return;
    }
    if (isLiking || !onLike) return;

    setIsLiking(true);
    try {
      await onLike(file.id, file.likedByCurrentUser);
    } finally {
      setIsLiking(false);
    }
  };

  const handleDownloadClick = (e) => {
    e.stopPropagation();
    if (!isAuthenticated) {
      onLoginRequired?.();
      return;
    }
    onDownload?.(file.id, file.name);
  };

  const handleDeleteClick = (e) => {
    e.stopPropagation();
    if (!isAuthenticated) {
      onLoginRequired?.();
      return;
    }
    if (window.confirm(`Delete "${file.name}"?`)) {
      onDelete?.(file.id);
    }
  };

  const handleRowClick = () => {
    onClick?.(file);
  };

  return (
    <div
      className="group flex items-center gap-3 px-4 py-3 bg-zinc-900/30 hover:bg-zinc-800/50 border-b border-zinc-800/50 cursor-pointer transition-colors"
      onClick={handleRowClick}
    >
      {/* File Icon */}
      <div className={COL_ICON}>
        <div className="w-10 h-10 flex items-center justify-center">
          {file.thumbnailUrl ? (
            <img
              src={file.thumbnailUrl}
              alt={file.name}
              className="w-10 h-10 rounded object-cover"
              onError={(e) => {
                e.target.style.display = 'none';
                e.target.nextSibling.style.display = 'flex';
              }}
            />
          ) : null}
          <div className={`w-10 h-10 flex items-center justify-center ${file.thumbnailUrl ? 'hidden' : ''}`}>
            {getFileIcon(file.type, "w-6 h-6 text-zinc-400")}
          </div>
        </div>
      </div>

      {/* File Name */}
      <div className={COL_NAME}>
        <p className="text-white font-medium truncate">{file.name}</p>
        {showOwner && file.owner && (
          <p className="text-zinc-500 text-xs truncate">
            {file.owner.name || file.owner.email}
          </p>
        )}
      </div>

      {/* File Size */}
      <div className={`hidden sm:block ${COL_SIZE}`}>
        <span className="text-zinc-400 text-sm">{file.size || '—'}</span>
      </div>

      {/* Date */}
      <div className={`hidden md:block ${COL_DATE}`}>
        <span className="text-zinc-500 text-sm">{formatDate(file.createdAt)}</span>
      </div>

      {/* Stats */}
      <div className={`hidden lg:flex items-center gap-3 ${COL_STATS}`}>
        <span className="flex items-center gap-1 text-zinc-500 text-sm">
          <HeartIcon filled={false} className="w-3.5 h-3.5" />
          {formatCount(file.likeCount)}
        </span>
        <span className="flex items-center gap-1 text-zinc-500 text-sm">
          <EyeIcon className="w-3.5 h-3.5" />
          {formatCount(file.viewCount)}
        </span>
      </div>

      {/* Visibility Badge */}
      <div className={`hidden sm:block ${COL_STATUS}`}>
        <span className={`inline-flex px-2 py-0.5 rounded text-xs font-medium ${
          file.isPublic
            ? 'bg-green-500/10 text-green-400'
            : 'bg-zinc-700 text-zinc-400'
        }`}>
          {file.isPublic ? 'Public' : 'Private'}
        </span>
      </div>

      {/* Actions - Always visible */}
      <div className={COL_ACTIONS}>
        {isAuthenticated && (
          <button
            onClick={handleLikeClick}
            disabled={isLiking}
            className={`p-1.5 rounded-lg transition-colors ${
              file.likedByCurrentUser
                ? 'text-red-400 hover:bg-red-500/10'
                : 'text-zinc-400 hover:bg-zinc-700 hover:text-white'
            }`}
            title={file.likedByCurrentUser ? 'Unlike' : 'Like'}
          >
            <HeartIcon filled={file.likedByCurrentUser} className="w-4 h-4" />
          </button>
        )}

        <button
          onClick={handleDownloadClick}
          className="p-1.5 rounded-lg text-zinc-400 hover:bg-zinc-700 hover:text-white transition-colors"
          title="Download"
        >
          <DownloadIcon className="w-4 h-4" />
        </button>

        {isOwner && onDelete && (
          <button
            onClick={handleDeleteClick}
            className="p-1.5 rounded-lg text-zinc-400 hover:bg-red-500/10 hover:text-red-400 transition-colors"
            title="Delete"
          >
            <DeleteIcon className="w-4 h-4" />
          </button>
        )}
      </div>
    </div>
  );
}

// List view skeleton
export function FileListSkeleton() {
  return (
    <div className="flex items-center gap-3 px-4 py-3 bg-zinc-900/30 border-b border-zinc-800/50 animate-pulse">
      <div className={COL_ICON}>
        <div className="w-10 h-10 bg-zinc-800 rounded" />
      </div>
      <div className={COL_NAME}>
        <div className="h-4 bg-zinc-800 rounded w-48 mb-1" />
        <div className="h-3 bg-zinc-800 rounded w-24" />
      </div>
      <div className={`hidden sm:block ${COL_SIZE}`}>
        <div className="h-4 bg-zinc-800 rounded w-14 ml-auto" />
      </div>
      <div className={`hidden md:block ${COL_DATE}`}>
        <div className="h-4 bg-zinc-800 rounded w-20 ml-auto" />
      </div>
      <div className={`hidden lg:block ${COL_STATS}`}>
        <div className="h-4 bg-zinc-800 rounded w-20" />
      </div>
      <div className={`hidden sm:block ${COL_STATUS}`}>
        <div className="h-5 bg-zinc-800 rounded w-14" />
      </div>
      <div className={COL_ACTIONS} />
    </div>
  );
}

// Header row component
function ListHeader() {
  return (
    <div className="flex items-center gap-3 px-4 py-2.5 bg-zinc-900/70 border-b border-zinc-700 sticky top-0 z-10">
      {/* Icon spacer */}
      <div className={COL_ICON} />

      {/* Name */}
      <div className={COL_NAME}>
        <span className="text-zinc-400 text-xs font-medium uppercase tracking-wider">Name</span>
      </div>

      {/* Size */}
      <div className={`hidden sm:block ${COL_SIZE}`}>
        <span className="text-zinc-400 text-xs font-medium uppercase tracking-wider">Size</span>
      </div>

      {/* Date */}
      <div className={`hidden md:block ${COL_DATE}`}>
        <span className="text-zinc-400 text-xs font-medium uppercase tracking-wider">Modified</span>
      </div>

      {/* Stats */}
      <div className={`hidden lg:block ${COL_STATS}`}>
        <span className="text-zinc-400 text-xs font-medium uppercase tracking-wider">Stats</span>
      </div>

      {/* Status */}
      <div className={`hidden sm:block ${COL_STATUS}`}>
        <span className="text-zinc-400 text-xs font-medium uppercase tracking-wider">Status</span>
      </div>

      {/* Actions */}
      <div className={COL_ACTIONS}>
        <span className="text-zinc-400 text-xs font-medium uppercase tracking-wider">Actions</span>
      </div>
    </div>
  );
}

// Main FileListView component
export default function FileListView({
  files = [],
  isLoading = false,
  onLike,
  onDownload,
  onDelete,
  onFileClick,
  onLoginRequired,
  isAuthenticated = false,
  currentUserEmail = null,
  showOwner = true,
  skeletonCount = 8,
}) {
  // Loading state
  if (isLoading && files.length === 0) {
    return (
      <div className="bg-zinc-900/20 border border-zinc-800 rounded-xl overflow-hidden">
        <ListHeader />
        {[...Array(skeletonCount)].map((_, index) => (
          <FileListSkeleton key={index} />
        ))}
      </div>
    );
  }

  return (
    <div className="bg-zinc-900/20 border border-zinc-800 rounded-xl overflow-hidden">
      <ListHeader />

      {files.map((file) => (
        <FileListItem
          key={file.id}
          file={file}
          onLike={onLike}
          onDownload={onDownload}
          onDelete={onDelete}
          onClick={onFileClick}
          onLoginRequired={onLoginRequired}
          isAuthenticated={isAuthenticated}
          isOwner={currentUserEmail && file.owner?.email === currentUserEmail}
          showOwner={showOwner}
        />
      ))}

      {/* Loading more indicator */}
      {isLoading && files.length > 0 && (
        <>
          {[...Array(4)].map((_, index) => (
            <FileListSkeleton key={`loading-${index}`} />
          ))}
        </>
      )}
    </div>
  );
}
