import { useState } from 'react';

// Filter Icon
const FilterIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 4a1 1 0 011-1h16a1 1 0 011 1v2.586a1 1 0 01-.293.707l-6.414 6.414a1 1 0 00-.293.707V17l-4 4v-6.586a1 1 0 00-.293-.707L3.293 7.293A1 1 0 013 6.586V4z" />
  </svg>
);

// Sort Icon
const SortIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 4h13M3 8h9m-9 4h6m4 0l4-4m0 0l4 4m-4-4v12" />
  </svg>
);

// Close Icon
const CloseIcon = ({ className = "w-4 h-4" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
  </svg>
);

// Chevron Down Icon
const ChevronDownIcon = ({ className = "w-3 h-3" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
  </svg>
);

// Grid View Icon
const GridIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z" />
  </svg>
);

// List View Icon
const ListIcon = ({ className = "w-5 h-5" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 10h16M4 14h16M4 18h16" />
  </svg>
);

// File type options
const FILE_TYPE_OPTIONS = [
  { value: 'all', label: 'All Types', icon: '📁' },
  { value: 'image', label: 'Images', icon: '🖼️' },
  { value: 'video', label: 'Videos', icon: '🎬' },
  { value: 'audio', label: 'Audio', icon: '🎵' },
  { value: 'document', label: 'Documents', icon: '📄' },
  { value: 'archive', label: 'Archives', icon: '📦' },
];

// Sort options
const SORT_OPTIONS = [
  { value: 'newest', label: 'Newest First' },
  { value: 'oldest', label: 'Oldest First' },
  { value: 'name_asc', label: 'Name (A-Z)' },
  { value: 'name_desc', label: 'Name (Z-A)' },
  { value: 'size_asc', label: 'Size (Small to Large)' },
  { value: 'size_desc', label: 'Size (Large to Small)' },
  { value: 'most_liked', label: 'Most Liked' },
  { value: 'most_viewed', label: 'Most Viewed' },
];

// Dropdown Component
function Dropdown({ options, value, onChange, label, icon: Icon }) {
  const [isOpen, setIsOpen] = useState(false);
  const selectedOption = options.find(opt => opt.value === value) || options[0];

  return (
    <div className="relative">
      <button
        onClick={() => setIsOpen(!isOpen)}
        className="flex items-center gap-1.5 px-2.5 py-1 bg-zinc-800 border border-zinc-700 rounded-md text-zinc-300 hover:bg-zinc-700 hover:border-zinc-600 transition-colors whitespace-nowrap"
      >
        {Icon && <Icon className="w-3.5 h-3.5 text-zinc-400 flex-shrink-0" />}
        <span className="text-sm whitespace-nowrap">{selectedOption.icon} {selectedOption.label}</span>
        <ChevronDownIcon className={`text-zinc-400 h-4 transition-transform flex-shrink-0 ${isOpen ? 'rotate-180' : ''}`} />
      </button>

      {isOpen && (
        <>
          <div
            className="fixed inset-0 z-10"
            onClick={() => setIsOpen(false)}
          />
          <div className="absolute z-20 mt-1 w-48 bg-zinc-800 border border-zinc-700 rounded-lg shadow-xl overflow-hidden">
            {options.map((option) => (
              <button
                key={option.value}
                onClick={() => {
                  onChange(option.value);
                  setIsOpen(false);
                }}
                className={`w-full px-4 py-2 text-left text-sm hover:bg-zinc-700 transition-colors flex items-center gap-2 ${
                  option.value === value ? 'bg-zinc-700 text-white' : 'text-zinc-300'
                }`}
              >
                {option.icon && <span>{option.icon}</span>}
                {option.label}
              </button>
            ))}
          </div>
        </>
      )}
    </div>
  );
}

// Filter Chip Component
function FilterChip({ label, onRemove }) {
  return (
    <div className="flex items-center gap-1 px-2 py-1 bg-zinc-700 rounded-full text-sm text-zinc-300">
      <span>{label}</span>
      <button
        onClick={onRemove}
        className="hover:text-white transition-colors"
      >
        <CloseIcon className="w-3 h-3" />
      </button>
    </div>
  );
}

// View Toggle Component
function ViewToggle({ viewMode, onViewModeChange }) {
  return (
    <div className="flex items-center bg-zinc-800 border border-zinc-700 rounded-lg p-1">
      <button
        onClick={() => onViewModeChange('grid')}
        className={`p-1.5 rounded transition-colors ${
          viewMode === 'grid'
            ? 'bg-zinc-600 text-white'
            : 'text-zinc-400 hover:text-white hover:bg-zinc-700'
        }`}
        title="Grid view"
        aria-label="Grid view"
      >
        <GridIcon className="w-4 h-4" />
      </button>
      <button
        onClick={() => onViewModeChange('list')}
        className={`p-1.5 rounded transition-colors ${
          viewMode === 'list'
            ? 'bg-zinc-600 text-white'
            : 'text-zinc-400 hover:text-white hover:bg-zinc-700'
        }`}
        title="List view"
        aria-label="List view"
      >
        <ListIcon className="w-4 h-4" />
      </button>
    </div>
  );
}

export default function SearchFilters({
  fileType = 'all',
  sortBy = 'newest',
  viewMode = 'grid',
  onFileTypeChange,
  onSortChange,
  onViewModeChange,
  onClearFilters,
  showClearButton = false,
  showViewToggle = true,
  className = '',
}) {
  const hasActiveFilters = fileType !== 'all' || sortBy !== 'newest';

  return (
    <div className={`flex flex-wrap items-center justify-between gap-3 ${className}`}>
      {/* Left side - Filters */}
      <div className="flex flex-wrap items-center gap-3">
        {/* File Type Filter */}
        <Dropdown
          options={FILE_TYPE_OPTIONS}
          value={fileType}
          onChange={onFileTypeChange}
          label="Type"
          icon={FilterIcon}
        />

        {/* Sort Filter */}
        <Dropdown
          options={SORT_OPTIONS}
          value={sortBy}
          onChange={onSortChange}
          label="Sort"
          icon={SortIcon}
        />

        {/* Active Filters Display */}
        {hasActiveFilters && (
          <div className="flex items-center gap-2">
            {fileType !== 'all' && (
              <FilterChip
                label={FILE_TYPE_OPTIONS.find(t => t.value === fileType)?.label || fileType}
                onRemove={() => onFileTypeChange('all')}
              />
            )}
            {sortBy !== 'newest' && (
              <FilterChip
                label={SORT_OPTIONS.find(s => s.value === sortBy)?.label || sortBy}
                onRemove={() => onSortChange('newest')}
              />
            )}
          </div>
        )}

        {/* Clear All Button */}
        {showClearButton && hasActiveFilters && (
          <button
            onClick={onClearFilters}
            className="text-sm text-zinc-400 hover:text-white transition-colors"
          >
            Clear all
          </button>
        )}
      </div>

      {/* Right side - View Toggle */}
      {showViewToggle && onViewModeChange && (
        <ViewToggle viewMode={viewMode} onViewModeChange={onViewModeChange} />
      )}
    </div>
  );
}

// Export utilities
export { FILE_TYPE_OPTIONS, SORT_OPTIONS };
