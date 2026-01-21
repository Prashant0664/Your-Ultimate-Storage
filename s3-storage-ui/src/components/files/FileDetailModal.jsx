import { useState, useEffect } from 'react';
import { getFileIcon, getTypeGradient, formatCount, formatDate, HeartIcon, DownloadIcon, ShareIcon, DeleteIcon } from './FileCard';
import { TagInput, TagDisplay } from '../common';

// Close Icon
const CloseIcon = () => (
  <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
  </svg>
);

// Copy Icon
const CopyIcon = () => (
  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
  </svg>
);

// Check Icon
const CheckIcon = () => (
  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
  </svg>
);

// External Link Icon
const ExternalLinkIcon = () => (
  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14" />
  </svg>
);

export default function FileDetailModal({
  file,
  isOpen,
  onClose,
  onLike,
  onDownload,
  onDelete,
  onVisibilityChange,
  onTagsUpdate,
  onTagClick,
  isAuthenticated = false,
  isOwner = false,
}) {
  const [isLiking, setIsLiking] = useState(false);
  const [isDeleting, setIsDeleting] = useState(false);
  const [isChangingVisibility, setIsChangingVisibility] = useState(false);
  const [copied, setCopied] = useState(false);
  const [imageError, setImageError] = useState(false);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);

  // Tag editing state
  const [isEditingTags, setIsEditingTags] = useState(false);
  const [editedTags, setEditedTags] = useState([]);
  const [isSavingTags, setIsSavingTags] = useState(false);
  const [tagError, setTagError] = useState(null);

  // Reset state when modal opens/closes
  useEffect(() => {
    if (!isOpen) {
      setShowDeleteConfirm(false);
      setCopied(false);
      setImageError(false);
      setIsEditingTags(false);
      setEditedTags([]);
      setTagError(null);
    }
  }, [isOpen]);

  // Initialize edited tags when file changes
  useEffect(() => {
    if (file?.tags) {
      setEditedTags([...file.tags]);
    }
  }, [file?.tags]);

  // Close on Escape key
  useEffect(() => {
    const handleEscape = (e) => {
      if (e.key === 'Escape') {
        if (showDeleteConfirm) {
          setShowDeleteConfirm(false);
        } else {
          onClose();
        }
      }
    };

    if (isOpen) {
      document.addEventListener('keydown', handleEscape);
      document.body.style.overflow = 'hidden';
    }

    return () => {
      document.removeEventListener('keydown', handleEscape);
      document.body.style.overflow = 'unset';
    };
  }, [isOpen, onClose, showDeleteConfirm]);

  if (!isOpen || !file) return null;

  const handleLike = async () => {
    if (!isAuthenticated || isLiking || !onLike) return;
    setIsLiking(true);
    try {
      await onLike(file.id, file.likedByCurrentUser);
    } catch (error) {
      console.error('Like failed:', error);
    } finally {
      setIsLiking(false);
    }
  };

  const handleDownload = () => {
    if (onDownload) {
      onDownload(file.id, file.name);
    }
  };

  const handleDelete = async () => {
    if (!onDelete || isDeleting) return;
    setIsDeleting(true);
    try {
      await onDelete(file.id);
      onClose();
    } catch (error) {
      console.error('Delete failed:', error);
    } finally {
      setIsDeleting(false);
      setShowDeleteConfirm(false);
    }
  };

  const handleVisibilityChange = async () => {
    if (!onVisibilityChange || isChangingVisibility) return;
    setIsChangingVisibility(true);
    try {
      await onVisibilityChange(file.id, !file.isPublic);
    } catch (error) {
      console.error('Visibility change failed:', error);
    } finally {
      setIsChangingVisibility(false);
    }
  };

  const handleCopyLink = async () => {
    const url = `${window.location.origin}/file/${file.id}`;
    try {
      await navigator.clipboard.writeText(url);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch (error) {
      console.error('Copy failed:', error);
    }
  };

  const handleStartEditingTags = () => {
    setEditedTags([...(file.tags || [])]);
    setIsEditingTags(true);
    setTagError(null);
  };

  const handleCancelEditingTags = () => {
    setEditedTags([...(file.tags || [])]);
    setIsEditingTags(false);
    setTagError(null);
  };

  const handleSaveTags = async () => {
    if (!onTagsUpdate || isSavingTags) return;

    setIsSavingTags(true);
    setTagError(null);

    try {
      await onTagsUpdate(file.id, editedTags);
      setIsEditingTags(false);
    } catch (error) {
      console.error('Save tags failed:', error);
      setTagError(error.message || 'Failed to save tags');
    } finally {
      setIsSavingTags(false);
    }
  };

  const handleTagClickInternal = (tag) => {
    if (onTagClick) {
      onTagClick(tag);
      onClose();
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Backdrop */}
      <div className="absolute inset-0 bg-black/80 backdrop-blur-sm" onClick={onClose}></div>

      {/* Modal */}
      <div className="relative bg-zinc-900 border border-zinc-800 rounded-2xl shadow-2xl w-full max-w-3xl max-h-[90vh] overflow-hidden flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-zinc-800">
          <h2 className="text-xl font-semibold text-white truncate pr-4">{file.name}</h2>
          <button
            onClick={onClose}
            className="text-zinc-500 hover:text-white transition-colors flex-shrink-0"
          >
            <CloseIcon />
          </button>
        </div>

        {/* Content */}
        <div className="flex-1 overflow-y-auto">
          {/* Preview */}
          <div className={`aspect-video bg-gradient-to-br ${getTypeGradient(file.type)} flex items-center justify-center relative`}>
            {file.thumbnailUrl && !imageError ? (
              <img
                src={file.thumbnailUrl}
                alt={file.name}
                className="max-w-full max-h-full object-contain"
                onError={() => setImageError(true)}
              />
            ) : (
              getFileIcon(file.type, "w-24 h-24 text-zinc-500")
            )}

            {/* Type badge */}
            <div className="absolute top-4 left-4 px-3 py-1 bg-black/60 text-zinc-300 text-sm rounded-lg uppercase font-medium">
              {file.type}
            </div>
          </div>

          {/* Details */}
          <div className="p-6 space-y-6">
            {/* Stats Row */}
            <div className="flex items-center justify-between flex-wrap gap-4">
              <div className="flex items-center gap-6 text-zinc-400">
                <span className="flex items-center gap-2">
                  <HeartIcon filled={file.likedByCurrentUser} className="w-5 h-5" />
                  <span>{formatCount(file.likeCount)} likes</span>
                </span>
                <span className="flex items-center gap-2">
                  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                  </svg>
                  <span>{formatCount(file.viewCount)} views</span>
                </span>
              </div>

              <div className={`px-3 py-1 rounded-lg text-sm font-medium ${
                file.isPublic ? 'bg-green-500/20 text-green-400' : 'bg-zinc-800 text-zinc-400'
              }`}>
                {file.isPublic ? 'Public' : 'Private'}
              </div>
            </div>

            {/* Info Grid */}
            <div className="grid grid-cols-2 gap-4">
              <div className="p-4 bg-zinc-800/50 rounded-xl">
                <p className="text-zinc-500 text-sm mb-1">Size</p>
                <p className="text-white font-medium">{file.size}</p>
              </div>
              <div className="p-4 bg-zinc-800/50 rounded-xl">
                <p className="text-zinc-500 text-sm mb-1">Uploaded</p>
                <p className="text-white font-medium">{formatDate(file.createdAt)}</p>
              </div>
              <div className="p-4 bg-zinc-800/50 rounded-xl">
                <p className="text-zinc-500 text-sm mb-1">Owner</p>
                <p className="text-white font-medium truncate">{file.owner?.name || file.owner?.email || 'Unknown'}</p>
              </div>
              <div className="p-4 bg-zinc-800/50 rounded-xl">
                <p className="text-zinc-500 text-sm mb-1">Type</p>
                <p className="text-white font-medium">{file.contentType || file.type}</p>
              </div>
            </div>

            {/* Tags Section */}
            <div className="p-4 bg-zinc-800/30 rounded-xl">
              <div className="flex items-center justify-between mb-3">
                <h4 className="text-white font-medium">Tags</h4>
                {isOwner && onTagsUpdate && !isEditingTags && (
                  <button
                    onClick={handleStartEditingTags}
                    className="text-sm text-zinc-400 hover:text-white transition-colors"
                  >
                    Edit
                  </button>
                )}
              </div>

              {isEditingTags ? (
                <div className="space-y-3">
                  <TagInput
                    tags={editedTags}
                    onChange={setEditedTags}
                    maxTags={10}
                    placeholder="Add tags..."
                    error={tagError}
                  />
                  <div className="flex gap-2">
                    <button
                      onClick={handleCancelEditingTags}
                      disabled={isSavingTags}
                      className="flex-1 py-2 px-4 bg-zinc-800 text-white rounded-lg hover:bg-zinc-700 transition-colors disabled:opacity-50"
                    >
                      Cancel
                    </button>
                    <button
                      onClick={handleSaveTags}
                      disabled={isSavingTags}
                      className="flex-1 py-2 px-4 bg-white text-black font-medium rounded-lg hover:bg-zinc-200 transition-colors disabled:opacity-50"
                    >
                      {isSavingTags ? 'Saving...' : 'Save Tags'}
                    </button>
                  </div>
                </div>
              ) : (
                <>
                  {file.tags && file.tags.length > 0 ? (
                    <TagDisplay
                      tags={file.tags}
                      maxVisible={10}
                      onTagClick={handleTagClickInternal}
                      size="md"
                    />
                  ) : (
                    <p className="text-zinc-500 text-sm">
                      {isOwner ? 'No tags. Click Edit to add tags.' : 'No tags'}
                    </p>
                  )}
                </>
              )}
            </div>

            {/* Owner Controls */}
            {isOwner && (
              <div className="p-4 bg-zinc-800/30 rounded-xl space-y-4">
                <h4 className="text-white font-medium">File Settings</h4>

                {/* Visibility Toggle */}
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-white">Visibility</p>
                    <p className="text-zinc-500 text-sm">
                      {file.isPublic ? 'Anyone can view this file' : 'Only you can view this file'}
                    </p>
                  </div>
                  <button
                    onClick={handleVisibilityChange}
                    disabled={isChangingVisibility}
                    className={`relative w-12 h-6 rounded-full transition-colors ${
                      file.isPublic ? 'bg-green-500' : 'bg-zinc-700'
                    } ${isChangingVisibility ? 'opacity-50' : ''}`}
                  >
                    <span
                      className={`absolute top-1 left-1 w-4 h-4 bg-white rounded-full transition-transform ${
                        file.isPublic ? 'translate-x-6' : 'translate-x-0'
                      }`}
                    />
                  </button>
                </div>

                {/* Delete Button */}
                {!showDeleteConfirm ? (
                  <button
                    onClick={() => setShowDeleteConfirm(true)}
                    className="w-full py-2 px-4 bg-red-500/10 text-red-400 border border-red-500/20 rounded-lg hover:bg-red-500/20 transition-colors"
                  >
                    Delete File
                  </button>
                ) : (
                  <div className="p-4 bg-red-500/10 border border-red-500/20 rounded-lg">
                    <p className="text-red-400 mb-3">Are you sure you want to delete this file? This action cannot be undone.</p>
                    <div className="flex gap-2">
                      <button
                        onClick={() => setShowDeleteConfirm(false)}
                        className="flex-1 py-2 px-4 bg-zinc-800 text-white rounded-lg hover:bg-zinc-700 transition-colors"
                      >
                        Cancel
                      </button>
                      <button
                        onClick={handleDelete}
                        disabled={isDeleting}
                        className="flex-1 py-2 px-4 bg-red-500 text-white rounded-lg hover:bg-red-600 transition-colors disabled:opacity-50"
                      >
                        {isDeleting ? 'Deleting...' : 'Delete'}
                      </button>
                    </div>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Footer Actions */}
        <div className="flex items-center justify-between gap-3 px-6 py-4 border-t border-zinc-800">
          {/* Left Actions */}
          <div className="flex items-center gap-2">
            {isAuthenticated && onLike && (
              <button
                onClick={handleLike}
                disabled={isLiking}
                className={`flex items-center gap-2 px-4 py-2 rounded-lg transition-colors ${
                  file.likedByCurrentUser
                    ? 'bg-red-500/20 text-red-400'
                    : 'bg-zinc-800 text-zinc-300 hover:bg-zinc-700'
                }`}
              >
                <HeartIcon filled={file.likedByCurrentUser} className="w-5 h-5" />
                <span>{file.likedByCurrentUser ? 'Liked' : 'Like'}</span>
              </button>
            )}

            <button
              onClick={handleCopyLink}
              className="flex items-center gap-2 px-4 py-2 bg-zinc-800 text-zinc-300 rounded-lg hover:bg-zinc-700 transition-colors"
            >
              {copied ? <CheckIcon /> : <CopyIcon />}
              <span>{copied ? 'Copied!' : 'Copy Link'}</span>
            </button>
          </div>

          {/* Right Actions */}
          <button
            onClick={handleDownload}
            className="flex items-center gap-2 px-4 py-2 bg-white text-black font-medium rounded-lg hover:bg-zinc-200 transition-colors"
          >
            <DownloadIcon className="w-5 h-5" />
            <span>Download</span>
          </button>
        </div>
      </div>
    </div>
  );
}
