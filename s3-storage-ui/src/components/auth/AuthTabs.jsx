export default function AuthTabs({ activeTab, onTabChange }) {
  return (
    <div className="flex bg-zinc-900 rounded-xl p-1 mb-8">
      <button
        type="button"
        onClick={() => onTabChange('login')}
        className={`flex-1 py-3 px-4 rounded-lg font-medium text-sm transition-all duration-200
          ${
            activeTab === 'login'
              ? 'bg-white text-black'
              : 'text-zinc-400 hover:text-white'
          }`}
      >
        Sign In
      </button>
      <button
        type="button"
        onClick={() => onTabChange('signup')}
        className={`flex-1 py-3 px-4 rounded-lg font-medium text-sm transition-all duration-200
          ${
            activeTab === 'signup'
              ? 'bg-white text-black'
              : 'text-zinc-400 hover:text-white'
          }`}
      >
        Sign Up
      </button>
    </div>
  );
}
