import { useState, useRef, useEffect } from 'react';

/**
 * LazyImage - Lazy loading image with placeholder and fade-in effect
 *
 * Features:
 * - Intersection Observer for lazy loading
 * - Skeleton placeholder while loading
 * - Smooth fade-in transition
 * - Error state with fallback
 * - Optional blur-up effect
 */
export default function LazyImage({
  src,
  alt,
  className = '',
  placeholderClassName = '',
  wrapperClassName = '',
  fallback = null,
  rootMargin = '100px',
  onLoad,
  onError,
  ...props
}) {
  const [isInView, setIsInView] = useState(false);
  const [isLoaded, setIsLoaded] = useState(false);
  const [hasError, setHasError] = useState(false);
  const imgRef = useRef(null);
  const observerRef = useRef(null);

  // Setup Intersection Observer
  useEffect(() => {
    const element = imgRef.current;
    if (!element || isInView) return;

    observerRef.current = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          setIsInView(true);
          observerRef.current?.disconnect();
        }
      },
      { rootMargin }
    );

    observerRef.current.observe(element);

    return () => {
      observerRef.current?.disconnect();
    };
  }, [rootMargin, isInView]);

  const handleLoad = (e) => {
    setIsLoaded(true);
    onLoad?.(e);
  };

  const handleError = (e) => {
    setHasError(true);
    onError?.(e);
  };

  // Error state - show fallback
  if (hasError) {
    return fallback || (
      <div
        ref={imgRef}
        className={`flex items-center justify-center bg-zinc-800 ${wrapperClassName}`}
      >
        <svg className="w-12 h-12 text-zinc-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
        </svg>
      </div>
    );
  }

  return (
    <div ref={imgRef} className={`relative overflow-hidden ${wrapperClassName}`}>
      {/* Skeleton placeholder */}
      {!isLoaded && (
        <div
          className={`absolute inset-0 bg-zinc-800 animate-pulse ${placeholderClassName}`}
        />
      )}

      {/* Actual image - only load when in view */}
      {isInView && (
        <img
          src={src}
          alt={alt}
          className={`transition-opacity duration-300 ${
            isLoaded ? 'opacity-100' : 'opacity-0'
          } ${className}`}
          onLoad={handleLoad}
          onError={handleError}
          {...props}
        />
      )}
    </div>
  );
}

/**
 * LazyThumbnail - Optimized for file card thumbnails
 */
export function LazyThumbnail({
  src,
  alt,
  fallbackIcon,
  className = '',
  ...props
}) {
  const [isInView, setIsInView] = useState(false);
  const [isLoaded, setIsLoaded] = useState(false);
  const [hasError, setHasError] = useState(false);
  const containerRef = useRef(null);

  useEffect(() => {
    const element = containerRef.current;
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

  // No source or error - show fallback icon
  if (!src || hasError) {
    return (
      <div ref={containerRef} className={`flex items-center justify-center ${className}`}>
        {fallbackIcon}
      </div>
    );
  }

  return (
    <div ref={containerRef} className={`relative ${className}`}>
      {/* Skeleton while loading */}
      {!isLoaded && (
        <div className="absolute inset-0 bg-zinc-800 animate-pulse" />
      )}

      {/* Image */}
      {isInView && (
        <img
          src={src}
          alt={alt}
          className={`w-full h-full object-cover transition-opacity duration-300 ${
            isLoaded ? 'opacity-100' : 'opacity-0'
          }`}
          loading="lazy"
          onLoad={() => setIsLoaded(true)}
          onError={() => setHasError(true)}
          {...props}
        />
      )}
    </div>
  );
}
