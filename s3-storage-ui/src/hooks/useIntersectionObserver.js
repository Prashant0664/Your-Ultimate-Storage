import { useEffect, useRef, useState, useCallback } from 'react';

/**
 * Custom hook for Intersection Observer
 * @param {Object} options - Intersection Observer options
 * @param {number} options.threshold - Visibility threshold (0-1)
 * @param {string} options.rootMargin - Margin around root
 * @param {boolean} options.triggerOnce - Only trigger once
 * @returns {Object} { ref, isIntersecting, entry }
 */
export function useIntersectionObserver({
  threshold = 0,
  rootMargin = '0px',
  triggerOnce = false,
} = {}) {
  const [isIntersecting, setIsIntersecting] = useState(false);
  const [entry, setEntry] = useState(null);
  const elementRef = useRef(null);
  const hasTriggered = useRef(false);

  useEffect(() => {
    const element = elementRef.current;
    if (!element) return;

    // Skip if already triggered and triggerOnce is true
    if (triggerOnce && hasTriggered.current) return;

    const observer = new IntersectionObserver(
      ([observerEntry]) => {
        const isElementIntersecting = observerEntry.isIntersecting;

        setIsIntersecting(isElementIntersecting);
        setEntry(observerEntry);

        if (isElementIntersecting && triggerOnce) {
          hasTriggered.current = true;
          observer.unobserve(element);
        }
      },
      { threshold, rootMargin }
    );

    observer.observe(element);

    return () => {
      observer.disconnect();
    };
  }, [threshold, rootMargin, triggerOnce]);

  return { ref: elementRef, isIntersecting, entry };
}

/**
 * Custom hook for infinite scroll
 * @param {Object} options - Options
 * @param {Function} options.onLoadMore - Callback when reaching end
 * @param {boolean} options.hasMore - Whether there's more to load
 * @param {boolean} options.isLoading - Whether currently loading
 * @param {string} options.rootMargin - Margin for trigger point
 * @returns {Object} { sentinelRef }
 */
export function useInfiniteScroll({
  onLoadMore,
  hasMore = true,
  isLoading = false,
  rootMargin = '200px',
} = {}) {
  const sentinelRef = useRef(null);
  const loadMoreRef = useRef(onLoadMore);

  // Keep loadMore callback reference updated
  useEffect(() => {
    loadMoreRef.current = onLoadMore;
  }, [onLoadMore]);

  useEffect(() => {
    const sentinel = sentinelRef.current;
    if (!sentinel || !hasMore || isLoading) return;

    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting && loadMoreRef.current) {
          loadMoreRef.current();
        }
      },
      { rootMargin }
    );

    observer.observe(sentinel);

    return () => {
      observer.disconnect();
    };
  }, [hasMore, isLoading, rootMargin]);

  return { sentinelRef };
}

/**
 * Custom hook for lazy loading images
 * @param {string} src - Image source URL
 * @param {Object} options - Options
 * @param {string} options.rootMargin - Margin for when to start loading
 * @returns {Object} { ref, isLoaded, isInView, currentSrc }
 */
export function useLazyImage(src, { rootMargin = '100px' } = {}) {
  const [isLoaded, setIsLoaded] = useState(false);
  const [error, setError] = useState(false);
  const { ref, isIntersecting } = useIntersectionObserver({
    rootMargin,
    triggerOnce: true,
  });

  const shouldLoad = isIntersecting;
  const currentSrc = shouldLoad ? src : null;

  const handleLoad = useCallback(() => {
    setIsLoaded(true);
  }, []);

  const handleError = useCallback(() => {
    setError(true);
  }, []);

  return {
    ref,
    isLoaded,
    error,
    shouldLoad,
    currentSrc,
    handleLoad,
    handleError,
  };
}

export default useIntersectionObserver;
