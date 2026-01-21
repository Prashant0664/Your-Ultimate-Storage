import { useState, useRef, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useSearch } from '../../context/SearchContext';
import logo from '../../assets/Logo.png';

// Search Icon
const SearchIcon = () => (
  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
  </svg>
);

// Upload Icon
const UploadIcon = () => (
  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12" />
  </svg>
);

// Close Icon
const CloseIcon = () => (
  <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
  </svg>
);

// User Icon (for non-authenticated users or placeholder)
const UserIcon = () => (
  <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
  </svg>
);

export default function Header({ onUploadClick }) {
  const { user, isAuthenticated, logout } = useAuth();
  const { searchQuery, setSearchQuery, clearSearch, isSearching, searchType, setSearchTypeFilter } = useSearch();
  const [isProfileMenuOpen, setIsProfileMenuOpen] = useState(false);
  const [localSearchValue, setLocalSearchValue] = useState(searchQuery);
  const profileMenuRef = useRef(null);
  const navigate = useNavigate();

  // Sync local search value with context
  useEffect(() => {
    setLocalSearchValue(searchQuery);
  }, [searchQuery]);

  // Close profile menu when clicking outside
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (profileMenuRef.current && !profileMenuRef.current.contains(event.target)) {
        setIsProfileMenuOpen(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  // Debounced search - update context after typing stops
  useEffect(() => {
    const timer = setTimeout(() => {
      setSearchQuery(localSearchValue);
    }, 300);

    return () => clearTimeout(timer);
  }, [localSearchValue, setSearchQuery]);

  const handleSearchChange = (e) => {
    setLocalSearchValue(e.target.value);
  };

  const handleClearSearch = () => {
    setLocalSearchValue('');
    clearSearch();
  };

  const handleLogout = () => {
    logout();
    setIsProfileMenuOpen(false);
    navigate('/');
  };

  const handleUploadClick = () => {
    if (isAuthenticated) {
      onUploadClick();
    } else {
      navigate('/login', { state: { from: window.location.pathname, action: 'upload' } });
    }
  };

  return (
    <header className="fixed top-0 left-0 right-0 z-50 bg-black/80 backdrop-blur-md border-b border-zinc-800/50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16 gap-4">
          {/* Left Section - Logo */}
          <Link to="/" className="flex items-center gap-3 flex-shrink-0" onClick={handleClearSearch}>
            <img src={logo} alt="Your Ultimate Storage" className="w-9 h-9 object-contain" />
            <span className="text-white font-bold text-lg hidden sm:block">Your Ultimate Storage</span>
          </Link>

          {/* Center Section - Search Bar with Type Toggle */}
          <div className="flex-1 max-w-xl flex items-center gap-2">
            {/* Search Input */}
            <div className="relative flex-1 min-w-0">
              <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-zinc-500">
                {isSearching ? (
                  <svg className="w-5 h-5 animate-spin" fill="none" viewBox="0 0 24 24">
                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                  </svg>
                ) : (
                  <SearchIcon />
                )}
              </div>
              <input
                type="text"
                value={localSearchValue}
                onChange={handleSearchChange}
                placeholder={searchType === 'tag' ? "Search by tag..." : "Search files..."}
                className="w-full pl-10 pr-10 py-2.5 bg-zinc-900 border border-zinc-800 rounded-xl
                         text-white placeholder-zinc-500
                         focus:outline-none focus:ring-2 focus:ring-zinc-700 focus:border-transparent
                         transition-all duration-200"
              />
              {localSearchValue && (
                <button
                  onClick={handleClearSearch}
                  className="absolute inset-y-0 right-0 pr-3 flex items-center text-zinc-500 hover:text-white transition-colors"
                >
                  <CloseIcon />
                </button>
              )}
            </div>

            {/* Search Type Toggle - Icons on mobile, text on larger screens */}
            <div className="flex bg-zinc-900 border border-zinc-800 rounded-lg p-0.5 flex-shrink-0">
              <button
                onClick={() => setSearchTypeFilter('filename')}
                className={`flex items-center justify-center px-2 sm:px-3 py-1.5 text-sm font-medium rounded-md transition-colors ${
                  searchType === 'filename'
                    ? 'bg-zinc-700 text-white'
                    : 'text-zinc-400 hover:text-white'
                }`}
                title="Search by filename"
              >
                {/* File icon for mobile */}
                <svg className="w-4 h-4 sm:hidden" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                </svg>
                <span className="hidden sm:inline">Name</span>
              </button>
              <button
                onClick={() => setSearchTypeFilter('tag')}
                className={`flex items-center justify-center px-2 sm:px-3 py-1.5 text-sm font-medium rounded-md transition-colors ${
                  searchType === 'tag'
                    ? 'bg-zinc-700 text-white'
                    : 'text-zinc-400 hover:text-white'
                }`}
                title="Search by tag"
              >
                {/* Tag icon for mobile */}
                <svg className="w-4 h-4 sm:hidden" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z" />
                </svg>
                <span className="hidden sm:inline">Tag</span>
              </button>
            </div>
          </div>

          {/* Right Section */}
          <div className="flex items-center gap-3">
            {/* Upload Button - Always visible */}
            <button
              onClick={handleUploadClick}
              className="flex items-center gap-2 px-4 py-2 bg-white text-black font-medium rounded-lg
                       hover:bg-zinc-200 transition-colors"
            >
              <UploadIcon />
              <span className="hidden sm:inline">Upload</span>
            </button>

            {isAuthenticated ? (
              <>
                {/* Profile Menu */}
                <div className="relative" ref={profileMenuRef}>
                  <button
                    onClick={() => setIsProfileMenuOpen(!isProfileMenuOpen)}
                    className="flex items-center justify-center w-10 h-10 rounded-full overflow-hidden
                             border-2 border-zinc-700 hover:border-zinc-500 transition-colors"
                  >
                    {user?.pictureUrl ? (
                      <img
                        src={user.pictureUrl}
                        alt={user.name}
                        className="w-full h-full object-cover"
                        referrerPolicy="no-referrer"
                      />
                    ) : (
                      <div className="w-full h-full bg-zinc-800 flex items-center justify-center text-zinc-400">
                        <UserIcon />
                      </div>
                    )}
                  </button>

                  {/* Dropdown Menu */}
                  {isProfileMenuOpen && (
                    <div className="absolute right-0 mt-2 w-64 bg-zinc-900 border border-zinc-800 rounded-xl shadow-xl overflow-hidden">
                      {/* User Info */}
                      <div className="px-4 py-3 border-b border-zinc-800 flex items-center gap-3">
                        {user?.pictureUrl ? (
                          <img
                            src={user.pictureUrl}
                            alt={user.name}
                            className="w-10 h-10 rounded-full object-cover flex-shrink-0"
                            referrerPolicy="no-referrer"
                          />
                        ) : (
                          <div className="w-10 h-10 rounded-full bg-zinc-800 flex items-center justify-center text-zinc-400 flex-shrink-0">
                            <UserIcon />
                          </div>
                        )}
                        <div className="min-w-0">
                          <p className="text-white font-medium truncate">{user?.name || 'User'}</p>
                          <p className="text-zinc-500 text-sm truncate">{user?.email}</p>
                        </div>
                      </div>

                      {/* Menu Items */}
                      <div className="py-2">
                        <Link
                          to="/my-files"
                          onClick={() => setIsProfileMenuOpen(false)}
                          className="flex items-center gap-3 px-4 py-2.5 text-zinc-300 hover:bg-zinc-800 hover:text-white transition-colors"
                        >
                          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z" />
                          </svg>
                          My Files
                        </Link>
                        <Link
                          to="/favourites"
                          onClick={() => setIsProfileMenuOpen(false)}
                          className="flex items-center gap-3 px-4 py-2.5 text-zinc-300 hover:bg-zinc-800 hover:text-white transition-colors"
                        >
                          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
                          </svg>
                          Favourites
                        </Link>
                        <Link
                          to="/profile"
                          onClick={() => setIsProfileMenuOpen(false)}
                          className="flex items-center gap-3 px-4 py-2.5 text-zinc-300 hover:bg-zinc-800 hover:text-white transition-colors"
                        >
                          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                          </svg>
                          Profile
                        </Link>
                      </div>

                      {/* Logout */}
                      <div className="border-t border-zinc-800 py-2">
                        <button
                          onClick={handleLogout}
                          className="flex items-center gap-3 w-full px-4 py-2.5 text-red-400 hover:bg-zinc-800 hover:text-red-300 transition-colors"
                        >
                          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
                          </svg>
                          Sign Out
                        </button>
                      </div>
                    </div>
                  )}
                </div>
              </>
            ) : (
              /* Sign In Button */
              <Link
                to="/login"
                className="flex items-center gap-2 px-4 py-2 bg-white text-black font-medium rounded-lg
                         hover:bg-zinc-200 transition-colors"
              >
                Sign In
              </Link>
            )}
          </div>
        </div>
      </div>
    </header>
  );
}
