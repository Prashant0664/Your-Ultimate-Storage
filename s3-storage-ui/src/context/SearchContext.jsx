import { createContext, useContext, useState, useCallback, useMemo } from 'react';

const SearchContext = createContext(null);

// Default filter values
const DEFAULT_FILTERS = {
  fileType: 'all',
  sortBy: 'newest',
  searchType: 'filename', // 'filename' or 'tag'
};

// Search types
const SEARCH_TYPES = {
  FILENAME: 'filename',
  TAG: 'tag',
};

// View modes
const VIEW_MODES = {
  GRID: 'grid',
  LIST: 'list',
};

// Get persisted view mode from localStorage
const getStoredViewMode = () => {
  try {
    const stored = localStorage.getItem('viewMode');
    return stored === VIEW_MODES.LIST ? VIEW_MODES.LIST : VIEW_MODES.GRID;
  } catch {
    return VIEW_MODES.GRID;
  }
};

export function SearchProvider({ children }) {
  const [searchQuery, setSearchQueryState] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [isSearching, setIsSearching] = useState(false);
  const [searchError, setSearchError] = useState(null);

  // Filter state
  const [fileType, setFileType] = useState(DEFAULT_FILTERS.fileType);
  const [sortBy, setSortBy] = useState(DEFAULT_FILTERS.sortBy);
  const [searchType, setSearchType] = useState(DEFAULT_FILTERS.searchType);

  // View mode state (persisted in localStorage)
  const [viewMode, setViewModeState] = useState(getStoredViewMode);

  // Set search query with optional callback
  const setSearchQuery = useCallback((query) => {
    setSearchQueryState(query);
    setSearchError(null);
  }, []);

  // Clear search
  const clearSearch = useCallback(() => {
    setSearchQueryState('');
    setSearchResults([]);
    setSearchError(null);
    setIsSearching(false);
  }, []);

  // Update search results (called by FileContext or components)
  const updateSearchResults = useCallback((results) => {
    setSearchResults(results);
    setIsSearching(false);
  }, []);

  // Set searching state
  const startSearching = useCallback(() => {
    setIsSearching(true);
    setSearchError(null);
  }, []);

  // Set search error
  const setError = useCallback((error) => {
    setSearchError(error);
    setIsSearching(false);
  }, []);

  // Filter actions
  const setFileTypeFilter = useCallback((type) => {
    setFileType(type);
  }, []);

  const setSortByFilter = useCallback((sort) => {
    setSortBy(sort);
  }, []);

  const setSearchTypeFilter = useCallback((type) => {
    const validType = type === SEARCH_TYPES.TAG ? SEARCH_TYPES.TAG : SEARCH_TYPES.FILENAME;
    setSearchType(validType);
  }, []);

  const clearFilters = useCallback(() => {
    setFileType(DEFAULT_FILTERS.fileType);
    setSortBy(DEFAULT_FILTERS.sortBy);
    setSearchType(DEFAULT_FILTERS.searchType);
  }, []);

  // View mode actions
  const setViewMode = useCallback((mode) => {
    const validMode = mode === VIEW_MODES.LIST ? VIEW_MODES.LIST : VIEW_MODES.GRID;
    setViewModeState(validMode);
    try {
      localStorage.setItem('viewMode', validMode);
    } catch {
      // Ignore localStorage errors
    }
  }, []);

  const toggleViewMode = useCallback(() => {
    setViewMode(viewMode === VIEW_MODES.GRID ? VIEW_MODES.LIST : VIEW_MODES.GRID);
  }, [viewMode, setViewMode]);

  const resetAll = useCallback(() => {
    setSearchQueryState('');
    setSearchResults([]);
    setSearchError(null);
    setIsSearching(false);
    setFileType(DEFAULT_FILTERS.fileType);
    setSortBy(DEFAULT_FILTERS.sortBy);
    setSearchType(DEFAULT_FILTERS.searchType);
  }, []);

  // Check if currently searching (has query)
  const hasQuery = searchQuery.trim().length > 0;

  // Check if filters are active (searchType is not considered a filter for display purposes)
  const hasActiveFilters = fileType !== DEFAULT_FILTERS.fileType || sortBy !== DEFAULT_FILTERS.sortBy;

  // Current filters object
  const filters = useMemo(() => ({
    fileType,
    sortBy,
    searchType,
  }), [fileType, sortBy, searchType]);

  const value = {
    // State
    searchQuery,
    searchResults,
    isSearching,
    searchError,
    hasQuery,

    // Filter state
    fileType,
    sortBy,
    searchType,
    filters,
    hasActiveFilters,

    // Actions
    setSearchQuery,
    clearSearch,
    updateSearchResults,
    startSearching,
    setError,

    // Filter actions
    setFileTypeFilter,
    setSortByFilter,
    setSearchTypeFilter,
    clearFilters,
    resetAll,

    // View mode
    viewMode,
    setViewMode,
    toggleViewMode,
    isGridView: viewMode === VIEW_MODES.GRID,
    isListView: viewMode === VIEW_MODES.LIST,
  };

  return (
    <SearchContext.Provider value={value}>
      {children}
    </SearchContext.Provider>
  );
}

export function useSearch() {
  const context = useContext(SearchContext);
  if (!context) {
    throw new Error('useSearch must be used within a SearchProvider');
  }
  return context;
}
