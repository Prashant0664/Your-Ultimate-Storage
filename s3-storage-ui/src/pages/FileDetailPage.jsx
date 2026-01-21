import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useFiles } from '../context/FileContext';
import { checkFileAccess } from '../services/fileService';

// Icons
const BackIcon = () => (
  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 19l-7-7m0 0l7-7m-7 7h18" />
  </svg>
);

const LockIcon = () => (
  <svg className="w-16 h-16 text-red-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
  </svg>
);

const HeartIcon = ({ filled, className = "w-5 h-5" }) => (
  <svg className={className} fill={filled ? 'currentColor' : 'none'} stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
  </svg>
);

const DownloadIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
  </svg>
);

const ShareIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.368 2.684 3 3 0 00-5.368-2.684z" />
  </svg>
);

const EyeIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
  </svg>
);

// Access Denied Component
function AccessDenied({ reason, onLogin }) {
  const isAuthRequired = reason === 'authentication_required';

  return (
    <div className="min-h-screen flex items-center justify-center px-4">
      <div className="text-center max-w-md">
        <div className="flex justify-center mb-6">
          <div className="p-4 bg-red-500/10 rounded-full">
            <LockIcon />
          </div>
        </div>
        <h1 className="text-2xl font-bold text-white mb-3">
          {isAuthRequired ? 'Sign In Required' : 'Access Denied'}
        </h1>
        <p className="text-zinc-400 mb-6">
          {isAuthRequired
            ? 'You need to sign in to view this private file.'
            : 'You do not have permission to view this file. Only the owner can access private files.'}
        </p>
        <div className="flex flex-col sm:flex-row gap-3 justify-center">
          {isAuthRequired && (
            <button
              onClick={onLogin}
              className="px-6 py-2 bg-white text-black font-medium rounded-lg hover:bg-zinc-200 transition-colors"
            >
              Sign In
            </button>
          )}
          <Link
            to="/"
            className="px-6 py-2 bg-zinc-800 text-white font-medium rounded-lg hover:bg-zinc-700 transition-colors"
          >
            Go Home
          </Link>
        </div>
      </div>
    </div>
  );
}

// File Not Found Component
function FileNotFound() {
  return (
    <div className="min-h-screen flex items-center justify-center px-4">
      <div className="text-center max-w-md">
        <div className="flex justify-center mb-6">
          <div className="text-8xl">📁</div>
        </div>
        <h1 className="text-2xl font-bold text-white mb-3">File Not Found</h1>
        <p className="text-zinc-400 mb-6">
          The file you're looking for doesn't exist or has been removed.
        </p>
        <Link
          to="/"
          className="inline-block px-6 py-2 bg-white text-black font-medium rounded-lg hover:bg-zinc-200 transition-colors"
        >
          Browse Files
        </Link>
      </div>
    </div>
  );
}

// Loading Component
function LoadingState() {
  return (
    <div className="min-h-screen flex items-center justify-center">
      <div className="text-center">
        <div className="w-12 h-12 border-2 border-zinc-600 border-t-white rounded-full animate-spin mx-auto mb-4" />
        <p className="text-zinc-400">Loading file...</p>
      </div>
    </div>
  );
}

export default function FileDetailPage() {
  const { fileId } = useParams();
  const navigate = useNavigate();
  const { user, isAuthenticated } = useAuth();
  const { publicFiles, userFiles, toggleLike, downloadFile } = useFiles();

  const [file, setFile] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);
  const [access, setAccess] = useState(null);
  const [isLiking, setIsLiking] = useState(false);
  const [copied, setCopied] = useState(false);
  const [imageError, setImageError] = useState(false);

  // Find file from context
  useEffect(() => {
    setIsLoading(true);
    setError(null);

    // Search in public files first
    let foundFile = publicFiles.find(f => f.id === fileId);

    // If not found and user is authenticated, search in user files
    if (!foundFile && isAuthenticated) {
      foundFile = userFiles.find(f => f.id === fileId);
    }

    if (foundFile) {
      setFile(foundFile);
      const accessStatus = checkFileAccess(foundFile, user?.email);
      setAccess(accessStatus);
    } else {
      // File not found in local state - could be a direct URL access
      // In a real app, you'd fetch from API here
      setError('not_found');
    }

    setIsLoading(false);
  }, [fileId, publicFiles, userFiles, isAuthenticated, user?.email]);

  const handleLogin = () => {
    navigate('/login', { state: { from: `/file/${fileId}` } });
  };

  const handleLike = async () => {
    if (!isAuthenticated || isLiking) return;
    setIsLiking(true);
    try {
      await toggleLike(file.id, file.likedByCurrentUser);
    } catch (err) {
      console.error('Like failed:', err);
    } finally {
      setIsLiking(false);
    }
  };

  const handleDownload = () => {
    if (access?.canDownload) {
      downloadFile(file.id, file.name);
    } else if (!isAuthenticated) {
      handleLogin();
    }
  };

  const handleShare = async () => {
    const url = window.location.href;
    try {
      await navigator.clipboard.writeText(url);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch (err) {
      console.error('Copy failed:', err);
    }
  };

  // Loading state
  if (isLoading) {
    return <LoadingState />;
  }

  // Not found
  if (error === 'not_found' || !file) {
    return <FileNotFound />;
  }

  // Access denied
  if (access && !access.canView) {
    return <AccessDenied reason={access.reason} onLogin={handleLogin} />;
  }

  return (
    <div className="min-h-screen px-4 sm:px-6 lg:px-8 py-8 max-w-5xl mx-auto">
      {/* Back Button */}
      <div className="mb-6">
        <button
          onClick={() => navigate(-1)}
          className="flex items-center gap-2 text-zinc-400 hover:text-white transition-colors"
        >
          <BackIcon />
          <span>Back</span>
        </button>
      </div>

      {/* File Content */}
      <div className="bg-zinc-900/50 border border-zinc-800 rounded-2xl overflow-hidden">
        {/* Preview */}
        <div className="aspect-video bg-gradient-to-br from-zinc-800 to-zinc-900 flex items-center justify-center relative">
          {file.thumbnailUrl && !imageError ? (
            <img
              src={file.thumbnailUrl}
              alt={file.name}
              className="max-w-full max-h-full object-contain"
              onError={() => setImageError(true)}
            />
          ) : (
            <div className="text-center">
              <div className="text-6xl mb-4">
                {file.type === 'image' ? '🖼️' :
                 file.type === 'video' ? '🎬' :
                 file.type === 'audio' ? '🎵' :
                 file.type === 'archive' ? '📦' : '📄'}
              </div>
              <p className="text-zinc-500 uppercase font-medium">{file.type}</p>
            </div>
          )}

          {/* Visibility Badge */}
          <div className={`absolute top-4 right-4 px-3 py-1 rounded-lg text-sm font-medium ${
            file.isPublic ? 'bg-green-500/20 text-green-400' : 'bg-zinc-800 text-zinc-400'
          }`}>
            {file.isPublic ? 'Public' : 'Private'}
          </div>
        </div>

        {/* Info */}
        <div className="p-6">
          <h1 className="text-2xl font-bold text-white mb-2">{file.name}</h1>

          <div className="flex flex-wrap items-center gap-4 text-zinc-400 text-sm mb-6">
            <span>{file.size}</span>
            <span>•</span>
            <span>Uploaded by {file.owner?.name || file.owner?.email}</span>
            <span>•</span>
            <span className="flex items-center gap-1">
              <HeartIcon filled={false} className="w-4 h-4" />
              {file.likeCount} likes
            </span>
            <span>•</span>
            <span className="flex items-center gap-1">
              <EyeIcon className="w-4 h-4" />
              {file.viewCount} views
            </span>
          </div>

          {/* Actions */}
          <div className="flex flex-wrap gap-3">
            {isAuthenticated && (
              <button
                onClick={handleLike}
                disabled={isLiking}
                className={`flex items-center gap-2 px-4 py-2 rounded-lg transition-colors ${
                  file.likedByCurrentUser
                    ? 'bg-red-500/20 text-red-400'
                    : 'bg-zinc-800 text-zinc-300 hover:bg-zinc-700'
                }`}
              >
                <HeartIcon filled={file.likedByCurrentUser} />
                <span>{file.likedByCurrentUser ? 'Liked' : 'Like'}</span>
              </button>
            )}

            <button
              onClick={handleDownload}
              className="flex items-center gap-2 px-4 py-2 bg-white text-black font-medium rounded-lg hover:bg-zinc-200 transition-colors"
            >
              <DownloadIcon />
              <span>Download</span>
            </button>

            <button
              onClick={handleShare}
              className="flex items-center gap-2 px-4 py-2 bg-zinc-800 text-zinc-300 rounded-lg hover:bg-zinc-700 transition-colors"
            >
              <ShareIcon />
              <span>{copied ? 'Copied!' : 'Share'}</span>
            </button>
          </div>

          {/* Owner Controls */}
          {access?.isOwner && (
            <div className="mt-6 pt-6 border-t border-zinc-800">
              <h3 className="text-white font-medium mb-3">Owner Actions</h3>
              <div className="flex flex-wrap gap-3">
                <Link
                  to="/my-files"
                  className="px-4 py-2 bg-zinc-800 text-zinc-300 rounded-lg hover:bg-zinc-700 transition-colors"
                >
                  Manage in My Files
                </Link>
              </div>
            </div>
          )}

          {/* Sign in prompt for guests */}
          {!isAuthenticated && (
            <div className="mt-6 p-4 bg-zinc-800/50 rounded-lg">
              <p className="text-zinc-400 text-sm">
                <button
                  onClick={handleLogin}
                  className="text-white hover:underline"
                >
                  Sign in
                </button>
                {' '}to like this file and access more features.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
