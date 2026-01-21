import { useState, useRef, useEffect } from 'react';
import { TagDisplay } from '../common';

// ==================== ICONS ====================

// Heart Icon (for likes)
export const HeartIcon = ({ filled, className = "w-5 h-5" }) => (
  <svg className={className} fill={filled ? 'currentColor' : 'none'} stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
  </svg>
);

// Eye Icon (for views)
export const EyeIcon = ({ className = "w-4 h-4" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
  </svg>
);

// Download Icon
export const DownloadIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
  </svg>
);

// Share Icon
export const ShareIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.368 2.684 3 3 0 00-5.368-2.684z" />
  </svg>
);

// Delete Icon
export const DeleteIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
  </svg>
);

// File Type Icons
export const FileIcon = ({ className = "w-12 h-12 text-zinc-500" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
  </svg>
);

export const ImageIcon = ({ className = "w-12 h-12 text-zinc-500" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
  </svg>
);

export const VideoIcon = ({ className = "w-12 h-12 text-zinc-500" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z" />
  </svg>
);

export const AudioIcon = ({ className = "w-12 h-12 text-zinc-500" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 19V6l12-3v13M9 19c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zm12-3c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zM9 10l12-3" />
  </svg>
);

export const ArchiveIcon = ({ className = "w-12 h-12 text-zinc-500" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M5 8h14M5 8a2 2 0 110-4h14a2 2 0 110 4M5 8v10a2 2 0 002 2h10a2 2 0 002-2V8m-9 4h4" />
  </svg>
);

export const PDFIcon = ({ className = "w-12 h-12 text-zinc-500" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M7 21h10a2 2 0 002-2V9.414a1 1 0 00-.293-.707l-5.414-5.414A1 1 0 0012.586 3H7a2 2 0 00-2 2v14a2 2 0 002 2z" />
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 13h6m-6 3h4" />
  </svg>
);

// ==================== HELPER FUNCTIONS ====================

export function getFileIcon(type, className = "w-12 h-12 text-zinc-500") {
  switch (type) {
    case 'image':
      return <ImageIcon className={className} />;
    case 'video':
      return <VideoIcon className={className} />;
    case 'audio':
      return <AudioIcon className={className} />;
    case 'archive':
      return <ArchiveIcon className={className} />;
    case 'pdf':
      return <PDFIcon className={className} />;
    default:
      return <FileIcon className={className} />;
  }
}

export function getTypeGradient(type) {
  switch (type) {
    case 'image':
      return 'from-pink-500/20 to-purple-500/20';
    case 'video':
      return 'from-red-500/20 to-orange-500/20';
    case 'audio':
      return 'from-green-500/20 to-emerald-500/20';
    case 'archive':
      return 'from-yellow-500/20 to-amber-500/20';
    case 'pdf':
      return 'from-rose-500/20 to-red-500/20';
    default:
      return 'from-blue-500/20 to-cyan-500/20';
  }
}

export function formatCount(count) {
  if (count >= 1000000) return (count / 1000000).toFixed(1) + 'M';
  if (count >= 1000) return (count / 1000).toFixed(1) + 'K';
  return count?.toString() || '0';
}

export function formatDate(dateString) {
  if (!dateString) return '';
  const date = new Date(dateString);
  const now = new Date();
  const diffTime = Math.abs(now - date);
  const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));

  if (diffDays === 0) return 'Today';
  if (diffDays === 1) return 'Yesterday';
  if (diffDays < 7) return `${diffDays} days ago`;
  if (diffDays < 30) return `${Math.floor(diffDays / 7)} weeks ago`;
  if (diffDays < 365) return `${Math.floor(diffDays / 30)} months ago`;
  return `${Math.floor(diffDays / 365)} years ago`;
}

// ==================== FILE CARD COMPONENT ====================

export default function FileCard({
  file,
  onLike,
  onDownload,
  onDelete,
  onShare,
  onClick,
  onTagClick,
  onLoginRequired,
  isAuthenticated = false,
  showOwner = true,
  showActions = true,
  isOwner = false,
}) {
  const [isLiking, setIsLiking] = useState(false);
  const [imageError, setImageError] = useState(false);
  const [isInView, setIsInView] = useState(false);
  const [isImageLoaded, setIsImageLoaded] = useState(false);
  const cardRef = useRef(null);

  // Lazy loading with Intersection Observer
  useEffect(() => {
    const element = cardRef.current;
    if (!element || isInView) return;

    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          setIsInView(true);
          observer.disconnect();
        }
      },
      { rootMargin: '200px' }
    );

    observer.observe(element);

    return () => observer.disconnect();
  }, [isInView]);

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
    } catch (error) {
      console.error('Like failed:', error);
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
    if (onDownload) {
      onDownload(file.id, file.name);
    }
  };

  const handleDeleteClick = (e) => {
    e.stopPropagation();
    if (!isAuthenticated) {
      onLoginRequired?.();
      return;
    }
    if (onDelete) {
      onDelete(file.id);
    }
  };

  const handleShareClick = (e) => {
    e.stopPropagation();
    if (onShare) {
      onShare(file);
    }
  };

  const handleCardClick = () => {
    if (onClick) {
      onClick(file);
    }
  };

  return (
    <div
      ref={cardRef}
      className="group bg-zinc-900/50 border border-zinc-800 rounded-xl overflow-hidden hover:border-zinc-700 hover:bg-zinc-900 transition-all duration-200 cursor-pointer"
      onClick={handleCardClick}
    >
      {/* Thumbnail */}
      <div className={`aspect-video bg-gradient-to-br ${getTypeGradient(file.type)} flex items-center justify-center relative overflow-hidden`}>
        {/* Skeleton while not in view or loading */}
        {file.thumbnailUrl && !imageError && !isImageLoaded && (
          <div className="absolute inset-0 bg-zinc-800 animate-pulse" />
        )}

        {/* Image - only load when in view */}
        {file.thumbnailUrl && !imageError && isInView ? (
          <img
            src={file.thumbnailUrl}
            alt={file.name}
            className={`w-full h-full object-cover transition-opacity duration-300 ${
              isImageLoaded ? 'opacity-100' : 'opacity-0'
            }`}
            loading="lazy"
            onLoad={() => setIsImageLoaded(true)}
            onError={() => setImageError(true)}
          />
        ) : !file.thumbnailUrl || imageError ? (
          getFileIcon(file.type)
        ) : null}

        {/* File type badge */}
        <div className="absolute top-2 left-2 px-2 py-0.5 bg-black/60 text-zinc-300 text-xs rounded-md uppercase font-medium">
          {file.type}
        </div>

        {/* Public/Private badge */}
        <div className={`absolute top-2 right-2 px-2 py-0.5 rounded-md text-xs font-medium ${
          file.isPublic ? 'bg-green-500/20 text-green-400' : 'bg-zinc-800/80 text-zinc-400'
        }`}>
          {file.isPublic ? 'Public' : 'Private'}
        </div>

        {/* Overlay actions on hover */}
        {showActions && (
          <div className="absolute inset-0 bg-black/60 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2">
            {isAuthenticated && onLike && (
              <button
                onClick={handleLikeClick}
                disabled={isLiking}
                className={`p-2.5 rounded-full transition-colors ${
                  file.likedByCurrentUser
                    ? 'bg-red-500 text-white'
                    : 'bg-zinc-800/80 text-zinc-300 hover:bg-zinc-700'
                }`}
                title={file.likedByCurrentUser ? 'Unlike' : 'Like'}
              >
                <HeartIcon filled={file.likedByCurrentUser} />
              </button>
            )}
            {onDownload && (
              <button
                onClick={handleDownloadClick}
                className="p-2.5 rounded-full bg-zinc-800/80 text-zinc-300 hover:bg-zinc-700 transition-colors"
                title="Download"
              >
                <DownloadIcon />
              </button>
            )}
            {onShare && (
              <button
                onClick={handleShareClick}
                className="p-2.5 rounded-full bg-zinc-800/80 text-zinc-300 hover:bg-zinc-700 transition-colors"
                title="Share"
              >
                <ShareIcon />
              </button>
            )}
            {isOwner && onDelete && (
              <button
                onClick={handleDeleteClick}
                className="p-2.5 rounded-full bg-red-500/20 text-red-400 hover:bg-red-500/30 transition-colors"
                title="Delete"
              >
                <DeleteIcon />
              </button>
            )}
          </div>
        )}
      </div>

      {/* Info */}
      <div className="p-4">
        <h3 className="text-white font-medium truncate group-hover:text-blue-400 transition-colors" title={file.name}>
          {file.name}
        </h3>
        <p className="text-zinc-500 text-sm mt-1 truncate">
          {file.size}
          {showOwner && (
            <> • {file.owner?.name || file.owner?.email || 'Unknown'}</>
          )}
        </p>

        {/* Tags */}
        {file.tags && file.tags.length > 0 && (
          <div className="mt-2">
            <TagDisplay
              tags={file.tags}
              maxVisible={3}
              onTagClick={onTagClick}
              size="sm"
            />
          </div>
        )}

        {/* Stats */}
        <div className="flex items-center justify-between mt-3">
          <div className="flex items-center gap-4 text-zinc-500 text-sm">
            <span className="flex items-center gap-1" title="Likes">
              <HeartIcon filled={false} className="w-4 h-4" />
              <span className="text-xs">{formatCount(file.likeCount)}</span>
            </span>
            <span className="flex items-center gap-1" title="Views">
              <EyeIcon className="w-4 h-4" />
              <span className="text-xs">{formatCount(file.viewCount)}</span>
            </span>
          </div>
          <span className="text-zinc-600 text-xs">
            {formatDate(file.createdAt)}
          </span>
        </div>
      </div>
    </div>
  );
}

// ==================== SKELETON CARD ====================

export function FileCardSkeleton() {
  return (
    <div className="bg-zinc-900/50 border border-zinc-800 rounded-xl overflow-hidden animate-pulse">
      <div className="aspect-video bg-zinc-800"></div>
      <div className="p-4 space-y-3">
        <div className="h-4 bg-zinc-800 rounded w-3/4"></div>
        <div className="h-3 bg-zinc-800 rounded w-1/2"></div>
        <div className="flex gap-4">
          <div className="h-4 bg-zinc-800 rounded w-12"></div>
          <div className="h-4 bg-zinc-800 rounded w-12"></div>
        </div>
      </div>
    </div>
  );
}
