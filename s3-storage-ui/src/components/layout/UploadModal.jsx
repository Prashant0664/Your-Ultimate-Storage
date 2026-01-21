import { useState, useEffect, useRef, useCallback } from 'react';
import { useAuth } from '../../context/AuthContext';
import { useFiles } from '../../context/FileContext';
import { TagInput } from '../common';

// Close Icon
const CloseIcon = ({ className = "w-6 h-6" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
  </svg>
);

// Upload Icon
const UploadCloudIcon = () => (
  <svg className="w-16 h-16 text-zinc-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
  </svg>
);

// Check Icon
const CheckIcon = () => (
  <svg className="w-16 h-16 text-green-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
  </svg>
);

// Plus Icon
const PlusIcon = ({ className = "w-4 h-4" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
  </svg>
);

// File type icons
const ImageIcon = ({ className = "w-8 h-8" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
  </svg>
);

const VideoIcon = ({ className = "w-8 h-8" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z" />
  </svg>
);

const AudioIcon = ({ className = "w-8 h-8" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 19V6l12-3v13M9 19c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zm12-3c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zM9 10l12-3" />
  </svg>
);

const DocumentIcon = ({ className = "w-8 h-8" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
  </svg>
);

const ArchiveIcon = ({ className = "w-8 h-8" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M5 8h14M5 8a2 2 0 110-4h14a2 2 0 110 4M5 8v10a2 2 0 002 2h10a2 2 0 002-2V8m-9 4h4" />
  </svg>
);

const PDFIcon = ({ className = "w-8 h-8" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M7 21h10a2 2 0 002-2V9.414a1 1 0 00-.293-.707l-5.414-5.414A1 1 0 0012.586 3H7a2 2 0 00-2 2v14a2 2 0 002 2z" />
  </svg>
);

// Get file icon based on type
function getFileIcon(file) {
  const type = file?.type || '';
  const className = "w-10 h-10";

  if (type.startsWith('image/')) return <ImageIcon className={`${className} text-purple-400`} />;
  if (type.startsWith('video/')) return <VideoIcon className={`${className} text-red-400`} />;
  if (type.startsWith('audio/')) return <AudioIcon className={`${className} text-green-400`} />;
  if (type.includes('pdf')) return <PDFIcon className={`${className} text-orange-400`} />;
  if (type.includes('zip') || type.includes('archive') || type.includes('compressed')) {
    return <ArchiveIcon className={`${className} text-yellow-400`} />;
  }
  return <DocumentIcon className={`${className} text-blue-400`} />;
}

// Get file type gradient
function getFileTypeGradient(file) {
  const type = file?.type || '';

  if (type.startsWith('image/')) return 'from-purple-500/20 to-pink-500/20';
  if (type.startsWith('video/')) return 'from-red-500/20 to-orange-500/20';
  if (type.startsWith('audio/')) return 'from-green-500/20 to-emerald-500/20';
  if (type.includes('pdf')) return 'from-orange-500/20 to-red-500/20';
  if (type.includes('zip') || type.includes('archive')) return 'from-yellow-500/20 to-amber-500/20';
  return 'from-blue-500/20 to-cyan-500/20';
}

function formatFileSize(bytes) {
  if (bytes === 0) return '0 Bytes';
  const k = 1024;
  const sizes = ['Bytes', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}


export default function UploadModal({ isOpen, onClose }) {
  const { isAuthenticated } = useAuth();
  const { uploadFile, isUploading, uploadProgress, uploadError } = useFiles();

  const [selectedFile, setSelectedFile] = useState(null);
  const [fileName, setFileName] = useState('');
  const [tags, setTags] = useState([]);
  const [isPublic, setIsPublic] = useState(false);
  const [isDragging, setIsDragging] = useState(false);
  const [uploadSuccess, setUploadSuccess] = useState(false);
  const [localError, setLocalError] = useState(null);
  const [imagePreview, setImagePreview] = useState(null);
  const fileInputRef = useRef(null);

  // Reset state when modal opens/closes
  useEffect(() => {
    if (!isOpen) {
      setSelectedFile(null);
      setFileName('');
      setTags([]);
      setIsPublic(false);
      setUploadSuccess(false);
      setLocalError(null);
      setImagePreview(null);
    }
  }, [isOpen]);

  // Generate image preview
  useEffect(() => {
    if (selectedFile && selectedFile.type.startsWith('image/')) {
      const reader = new FileReader();
      reader.onload = (e) => setImagePreview(e.target.result);
      reader.readAsDataURL(selectedFile);
    } else {
      setImagePreview(null);
    }
  }, [selectedFile]);

  // Close on Escape key
  useEffect(() => {
    const handleEscape = (e) => {
      if (e.key === 'Escape' && !isUploading) {
        onClose();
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
  }, [isOpen, onClose, isUploading]);

  const handleDragEnter = useCallback((e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(true);
  }, []);

  const handleDragLeave = useCallback((e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
  }, []);

  const handleDragOver = useCallback((e) => {
    e.preventDefault();
    e.stopPropagation();
  }, []);

  const handleDrop = useCallback((e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
    setLocalError(null);

    const files = e.dataTransfer.files;
    if (files && files.length > 0) {
      const file = files[0];
      setSelectedFile(file);
      setFileName(file.name.replace(/\.[^/.]+$/, '')); // Remove extension
    }
  }, []);

  const handleFileSelect = (e) => {
    setLocalError(null);
    const files = e.target.files;
    if (files && files.length > 0) {
      const file = files[0];
      setSelectedFile(file);
      setFileName(file.name.replace(/\.[^/.]+$/, '')); // Remove extension
    }
  };

  const handleUpload = async () => {
    if (!selectedFile) return;

    setLocalError(null);

    try {
      // Get file extension
      const ext = selectedFile.name.split('.').pop();
      const finalFileName = fileName.trim() ? `${fileName.trim()}.${ext}` : selectedFile.name;

      await uploadFile(selectedFile, {
        isPublic,
        fileName: finalFileName,
        tags,
      });
      setUploadSuccess(true);

      // Auto close after success
      setTimeout(() => {
        onClose();
      }, 1500);
    } catch (error) {
      setLocalError(error.message || 'Upload failed');
    }
  };

  const handleRemoveFile = () => {
    setSelectedFile(null);
    setFileName('');
    setTags([]);
    setLocalError(null);
    setImagePreview(null);
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  const handleTagsChange = (newTags) => {
    setTags(newTags);
  };

  if (!isOpen) return null;

  if (!isAuthenticated) {
    return (
      <div className="fixed inset-0 z-50 flex items-center justify-center">
        {/* Backdrop */}
        <div className="absolute inset-0 bg-black/70 backdrop-blur-sm" onClick={onClose}></div>

        {/* Modal */}
        <div className="relative bg-zinc-900 border border-zinc-800 rounded-2xl shadow-2xl w-full max-w-md mx-4 p-6">
          <p className="text-white text-center">Please sign in to upload files.</p>
          <button
            onClick={onClose}
            className="mt-4 w-full py-2 bg-white text-black font-medium rounded-lg hover:bg-zinc-200 transition-colors"
          >
            Close
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Backdrop */}
      <div
        className="absolute inset-0 bg-black/70 backdrop-blur-sm"
        onClick={!isUploading ? onClose : undefined}
      ></div>

      {/* Modal */}
      <div className="relative bg-zinc-900 border border-zinc-800 rounded-2xl shadow-2xl w-full max-w-lg overflow-hidden max-h-[90vh] flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-zinc-800 flex-shrink-0">
          <h2 className="text-xl font-semibold text-white">Upload File</h2>
          {!isUploading && (
            <button
              onClick={onClose}
              className="text-zinc-500 hover:text-white transition-colors"
            >
              <CloseIcon />
            </button>
          )}
        </div>

        {/* Body */}
        <div className="p-6 overflow-y-auto flex-1">
          {uploadSuccess ? (
            /* Success State */
            <div className="text-center py-8">
              <div className="flex justify-center mb-4">
                <CheckIcon />
              </div>
              <h3 className="text-xl font-semibold text-white mb-2">Upload Complete!</h3>
              <p className="text-zinc-400">Your file has been uploaded successfully.</p>
            </div>
          ) : isUploading ? (
            /* Uploading State */
            <div className="text-center py-8">
              <div className="mb-4">
                <div className="w-24 h-24 mx-auto relative">
                  <svg className="w-24 h-24 transform -rotate-90">
                    <circle
                      className="text-zinc-800"
                      strokeWidth="6"
                      stroke="currentColor"
                      fill="transparent"
                      r="44"
                      cx="48"
                      cy="48"
                    />
                    <circle
                      className="text-blue-500 transition-all duration-300"
                      strokeWidth="6"
                      strokeDasharray={276}
                      strokeDashoffset={276 - (276 * uploadProgress) / 100}
                      strokeLinecap="round"
                      stroke="currentColor"
                      fill="transparent"
                      r="44"
                      cx="48"
                      cy="48"
                    />
                  </svg>
                  <span className="absolute inset-0 flex items-center justify-center text-white font-bold text-xl">
                    {uploadProgress}%
                  </span>
                </div>
              </div>
              <h3 className="text-lg font-medium text-white mb-1">Uploading...</h3>
              <p className="text-zinc-500 text-sm truncate px-4">{selectedFile?.name}</p>
            </div>
          ) : (
            <div className="space-y-5">
              {/* Drag & Drop Area */}
              {!selectedFile ? (
                <div
                  className={`border-2 border-dashed rounded-xl p-8 text-center transition-all cursor-pointer ${
                    isDragging
                      ? 'border-blue-500 bg-blue-500/10 scale-[1.02]'
                      : 'border-zinc-700 hover:border-zinc-500 hover:bg-zinc-800/30'
                  }`}
                  onDragEnter={handleDragEnter}
                  onDragLeave={handleDragLeave}
                  onDragOver={handleDragOver}
                  onDrop={handleDrop}
                  onClick={() => fileInputRef.current?.click()}
                >
                  <div className="flex flex-col items-center gap-4">
                    <UploadCloudIcon />
                    <div>
                      <p className="text-white font-medium">Drag & drop files here</p>
                      <p className="text-zinc-500 text-sm mt-1">or click to browse</p>
                    </div>
                  </div>
                  <input
                    ref={fileInputRef}
                    type="file"
                    className="hidden"
                    onChange={handleFileSelect}
                  />
                </div>
              ) : (
                <>
                  {/* Selected File Preview */}
                  <div className={`rounded-xl overflow-hidden bg-gradient-to-br ${getFileTypeGradient(selectedFile)}`}>
                    {/* Image Preview */}
                    {imagePreview ? (
                      <div className="relative aspect-video bg-black/20">
                        <img
                          src={imagePreview}
                          alt="Preview"
                          className="w-full h-full object-contain"
                        />
                        <button
                          onClick={handleRemoveFile}
                          className="absolute top-2 right-2 p-1.5 bg-black/50 text-white rounded-full hover:bg-black/70 transition-colors"
                        >
                          <CloseIcon className="w-4 h-4" />
                        </button>
                      </div>
                    ) : (
                      <div className="p-4">
                        <div className="flex items-center gap-4">
                          <div className="flex-shrink-0 p-3 bg-zinc-800/50 rounded-lg">
                            {getFileIcon(selectedFile)}
                          </div>
                          <div className="flex-1 min-w-0">
                            <p className="text-white font-medium truncate">{selectedFile.name}</p>
                            <p className="text-zinc-400 text-sm">{formatFileSize(selectedFile.size)}</p>
                          </div>
                          <button
                            onClick={handleRemoveFile}
                            className="flex-shrink-0 p-2 text-zinc-400 hover:text-white transition-colors"
                          >
                            <CloseIcon className="w-5 h-5" />
                          </button>
                        </div>
                      </div>
                    )}
                  </div>

                  {/* File Name Input */}
                  <div className="space-y-2">
                    <label className="block text-sm font-medium text-zinc-300">
                      File Name
                    </label>
                    <div className="flex items-center gap-2">
                      <input
                        type="text"
                        value={fileName}
                        onChange={(e) => setFileName(e.target.value)}
                        placeholder="Enter file name"
                        className="flex-1 px-3 py-2 bg-zinc-800/50 border border-zinc-700 rounded-lg text-white placeholder-zinc-500 focus:outline-none focus:border-zinc-500"
                      />
                      <span className="text-zinc-500 text-sm">
                        .{selectedFile.name.split('.').pop()}
                      </span>
                    </div>
                  </div>

                  {/* Tags Input */}
                  <div className="space-y-2">
                    <label className="block text-sm font-medium text-zinc-300">
                      Tags (optional)
                    </label>
                    <TagInput
                      tags={tags}
                      onChange={handleTagsChange}
                      maxTags={10}
                      placeholder="Add tags..."
                    />
                  </div>

                  {/* Visibility Toggle */}
                  <div className="flex items-center justify-between p-4 bg-zinc-800/30 rounded-xl">
                    <div>
                      <p className="text-white font-medium">Make Public</p>
                      <p className="text-zinc-500 text-sm">Anyone can view and download</p>
                    </div>
                    <button
                      onClick={() => setIsPublic(!isPublic)}
                      className={`relative w-12 h-6 rounded-full transition-colors ${
                        isPublic ? 'bg-green-500' : 'bg-zinc-700'
                      }`}
                    >
                      <span
                        className={`absolute top-1 w-4 h-4 bg-white rounded-full transition-transform ${
                          isPublic ? 'translate-x-1' : '-translate-x-5'
                        }`}
                      />
                    </button>
                  </div>
                </>
              )}

              {/* Error Message */}
              {(localError || uploadError) && (
                <div className="p-3 bg-red-500/10 border border-red-500/20 rounded-lg">
                  <p className="text-red-400 text-sm">{localError || uploadError}</p>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Footer */}
        {!uploadSuccess && !isUploading && (
          <div className="flex items-center justify-end gap-3 px-6 py-4 border-t border-zinc-800 flex-shrink-0">
            <button
              onClick={onClose}
              className="px-4 py-2 text-zinc-400 hover:text-white transition-colors"
            >
              Cancel
            </button>
            <button
              onClick={handleUpload}
              disabled={!selectedFile}
              className={`flex items-center gap-2 px-5 py-2 bg-white text-black font-medium rounded-lg transition-all ${
                selectedFile
                  ? 'hover:bg-zinc-200 cursor-pointer'
                  : 'opacity-50 cursor-not-allowed'
              }`}
            >
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12" />
              </svg>
              Upload
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
