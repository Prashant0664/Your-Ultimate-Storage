import { useState, useRef } from 'react';

// Close Icon for tag removal
const CloseIcon = ({ className = "w-3 h-3" }) => (
  <svg className={className} fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
  </svg>
);

// Tag validation constants
const TAG_PATTERN = /^[a-z0-9_-]+$/;
const MAX_TAGS = 10;
const MAX_TAG_LENGTH = 20;

/**
 * Validate a single tag
 * @param {string} tag - Tag to validate
 * @returns {boolean} Whether the tag is valid
 */
export function isValidTag(tag) {
  const normalized = tag.trim().toLowerCase();
  return normalized.length >= 1 &&
         normalized.length <= MAX_TAG_LENGTH &&
         TAG_PATTERN.test(normalized);
}

/**
 * Normalize a tag (trim, lowercase, remove invalid chars, truncate)
 * @param {string} tag - Tag to normalize
 * @returns {string} Normalized tag
 */
export function normalizeTag(tag) {
  return tag
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9_-]/g, '')
    .substring(0, MAX_TAG_LENGTH);
}

/**
 * TagInput Component - Chip-style input for adding/removing tags
 *
 * @param {Object} props - Component props
 * @param {string[]} props.tags - Current tags array
 * @param {function} props.onChange - Callback when tags change (receives new tags array)
 * @param {number} props.maxTags - Maximum number of tags allowed (default: 10)
 * @param {number} props.maxLength - Maximum length per tag (default: 20)
 * @param {string} props.placeholder - Input placeholder text
 * @param {boolean} props.disabled - Whether the input is disabled
 * @param {string} props.error - Error message to display
 */
export default function TagInput({
  tags = [],
  onChange,
  maxTags = MAX_TAGS,
  maxLength = MAX_TAG_LENGTH,
  placeholder = "Add tags...",
  disabled = false,
  error = null,
}) {
  const [inputValue, setInputValue] = useState('');
  const [validationError, setValidationError] = useState(null);
  const inputRef = useRef(null);

  const addTag = (rawTag) => {
    if (disabled) return;

    const tag = normalizeTag(rawTag);

    // Validation
    if (!tag) {
      setValidationError(null);
      return;
    }

    if (tag.length > maxLength) {
      setValidationError(`Tag exceeds ${maxLength} character limit`);
      return;
    }

    if (!TAG_PATTERN.test(tag)) {
      setValidationError('Tags can only contain letters, numbers, hyphens, and underscores');
      return;
    }

    if (tags.includes(tag)) {
      setValidationError('Tag already exists');
      setInputValue('');
      return;
    }

    if (tags.length >= maxTags) {
      setValidationError(`Maximum ${maxTags} tags allowed`);
      return;
    }

    // Add the tag
    setValidationError(null);
    onChange([...tags, tag]);
    setInputValue('');
  };

  const removeTag = (tagToRemove) => {
    if (disabled) return;
    setValidationError(null);
    onChange(tags.filter(t => t !== tagToRemove));
  };

  const handleKeyDown = (e) => {
    if (e.key === 'Enter' || e.key === ',') {
      e.preventDefault();
      addTag(inputValue);
    } else if (e.key === 'Backspace' && inputValue === '' && tags.length > 0) {
      // Remove last tag on backspace when input is empty
      removeTag(tags[tags.length - 1]);
    }
  };

  const handleBlur = () => {
    if (inputValue.trim()) {
      addTag(inputValue);
    }
  };

  const handleContainerClick = () => {
    if (!disabled && inputRef.current) {
      inputRef.current.focus();
    }
  };

  const displayError = error || validationError;

  return (
    <div className="space-y-2">
      <div
        className={`flex flex-wrap gap-2 p-2 bg-zinc-800/50 border rounded-lg min-h-[42px] cursor-text transition-colors ${
          displayError
            ? 'border-red-500/50'
            : disabled
              ? 'border-zinc-700 opacity-50 cursor-not-allowed'
              : 'border-zinc-700 hover:border-zinc-600 focus-within:border-zinc-500'
        }`}
        onClick={handleContainerClick}
      >
        {/* Tag chips */}
        {tags.map((tag) => (
          <span
            key={tag}
            className="flex items-center gap-1 px-2 py-1 bg-zinc-700 text-zinc-300 text-sm rounded-md group"
          >
            <span className="text-zinc-400">#</span>
            {tag}
            {!disabled && (
              <button
                type="button"
                onClick={(e) => {
                  e.stopPropagation();
                  removeTag(tag);
                }}
                className="text-zinc-500 hover:text-white transition-colors ml-0.5"
                aria-label={`Remove tag ${tag}`}
              >
                <CloseIcon />
              </button>
            )}
          </span>
        ))}

        {/* Input field */}
        {!disabled && tags.length < maxTags && (
          <input
            ref={inputRef}
            type="text"
            value={inputValue}
            onChange={(e) => {
              setInputValue(e.target.value);
              setValidationError(null);
            }}
            onKeyDown={handleKeyDown}
            onBlur={handleBlur}
            placeholder={tags.length === 0 ? placeholder : ""}
            className="flex-1 min-w-[100px] bg-transparent text-white text-sm placeholder-zinc-500 outline-none"
            aria-label="Add tag"
          />
        )}
      </div>

      {/* Helper text and counter */}
      <div className="flex items-center justify-between">
        <p className={`text-xs ${displayError ? 'text-red-400' : 'text-zinc-500'}`}>
          {displayError || 'Press Enter or comma to add. Max 10 tags, 20 chars each.'}
        </p>
        <span className="text-xs text-zinc-500">
          {tags.length}/{maxTags}
        </span>
      </div>
    </div>
  );
}
