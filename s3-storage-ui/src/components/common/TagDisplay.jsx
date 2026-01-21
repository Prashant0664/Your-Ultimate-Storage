/**
 * TagDisplay Component - Display tags on file cards with click-to-search functionality
 *
 * @param {Object} props - Component props
 * @param {string[]} props.tags - Array of tag strings
 * @param {number} props.maxVisible - Maximum number of tags to show before "+X more" (default: 3)
 * @param {function} props.onTagClick - Callback when a tag is clicked (receives tag string)
 * @param {'sm' | 'md'} props.size - Size variant (default: 'sm')
 */
export default function TagDisplay({
  tags = [],
  maxVisible = 3,
  onTagClick,
  size = 'sm',
}) {
  if (!tags || tags.length === 0) {
    return null;
  }

  const visibleTags = tags.slice(0, maxVisible);
  const remainingTags = tags.slice(maxVisible);
  const remainingCount = remainingTags.length;

  // Size-based styles
  const sizeStyles = {
    sm: {
      chip: 'px-1.5 py-0.5 text-xs',
      container: 'gap-1',
    },
    md: {
      chip: 'px-2 py-1 text-sm',
      container: 'gap-1.5',
    },
  };

  const styles = sizeStyles[size] || sizeStyles.sm;

  const handleTagClick = (tag, e) => {
    e.stopPropagation(); // Prevent card click
    if (onTagClick) {
      onTagClick(tag);
    }
  };

  return (
    <div className={`flex flex-wrap ${styles.container}`}>
      {visibleTags.map((tag) => (
        <button
          key={tag}
          onClick={(e) => handleTagClick(tag, e)}
          className={`${styles.chip} bg-zinc-800/80 text-zinc-400 rounded-full
                     hover:bg-zinc-700 hover:text-white transition-colors
                     focus:outline-none focus:ring-1 focus:ring-zinc-500`}
          title={`Search for files tagged with "${tag}"`}
        >
          <span className="text-zinc-500">#</span>{tag}
        </button>
      ))}

      {remainingCount > 0 && (
        <span
          className={`${styles.chip} text-zinc-500 cursor-help`}
          title={remainingTags.map(t => `#${t}`).join(', ')}
        >
          +{remainingCount} more
        </span>
      )}
    </div>
  );
}
