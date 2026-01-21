import GoogleLoginButton from './GoogleLoginButton';

// Rocket Icon
const RocketIcon = () => (
  <svg className="w-10 h-10 text-zinc-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path
      strokeLinecap="round"
      strokeLinejoin="round"
      strokeWidth={1.5}
      d="M15.59 14.37a6 6 0 01-5.84 7.38v-4.8m5.84-2.58a14.98 14.98 0 006.16-12.12A14.98 14.98 0 009.631 8.41m5.96 5.96a14.926 14.926 0 01-5.841 2.58m-.119-8.54a6 6 0 00-7.381 5.84h4.8m2.581-5.84a14.927 14.927 0 00-2.58 5.84m2.699 2.7c-.103.021-.207.041-.311.06a15.09 15.09 0 01-2.448-2.448 14.9 14.9 0 01.06-.312m-2.24 2.39a4.493 4.493 0 00-1.757 4.306 4.493 4.493 0 004.306-1.758M16.5 9a1.5 1.5 0 11-3 0 1.5 1.5 0 013 0z"
    />
  </svg>
);

// Database Icon
const DatabaseIcon = () => (
  <svg className="w-10 h-10 text-zinc-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path
      strokeLinecap="round"
      strokeLinejoin="round"
      strokeWidth={1.5}
      d="M4 7v10c0 2.21 3.582 4 8 4s8-1.79 8-4V7M4 7c0 2.21 3.582 4 8 4s8-1.79 8-4M4 7c0-2.21 3.582-4 8-4s8 1.79 8 4m0 5c0 2.21-3.582 4-8 4s-8-1.79-8-4"
    />
  </svg>
);

// Globe Icon
const GlobeIcon = () => (
  <svg className="w-10 h-10 text-zinc-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path
      strokeLinecap="round"
      strokeLinejoin="round"
      strokeWidth={1.5}
      d="M21 12a9 9 0 01-9 9m9-9a9 9 0 00-9-9m9 9H3m9 9a9 9 0 01-9-9m9 9c1.657 0 3-4.03 3-9s-1.343-9-3-9m0 18c-1.657 0-3-4.03-3-9s1.343-9 3-9m-9 9a9 9 0 019-9"
    />
  </svg>
);

// Sparkles Icon
const SparklesIcon = () => (
  <svg className="w-16 h-16 text-zinc-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path
      strokeLinecap="round"
      strokeLinejoin="round"
      strokeWidth={1.5}
      d="M9.813 15.904L9 18.75l-.813-2.846a4.5 4.5 0 00-3.09-3.09L2.25 12l2.846-.813a4.5 4.5 0 003.09-3.09L9 5.25l.813 2.846a4.5 4.5 0 003.09 3.09L15.75 12l-2.846.813a4.5 4.5 0 00-3.09 3.09zM18.259 8.715L18 9.75l-.259-1.035a3.375 3.375 0 00-2.455-2.456L14.25 6l1.036-.259a3.375 3.375 0 002.455-2.456L18 2.25l.259 1.035a3.375 3.375 0 002.456 2.456L21.75 6l-1.035.259a3.375 3.375 0 00-2.456 2.456zM16.894 20.567L16.5 21.75l-.394-1.183a2.25 2.25 0 00-1.423-1.423L13.5 18.75l1.183-.394a2.25 2.25 0 001.423-1.423l.394-1.183.394 1.183a2.25 2.25 0 001.423 1.423l1.183.394-1.183.394a2.25 2.25 0 00-1.423 1.423z"
    />
  </svg>
);

export default function SignupForm({ onGoogleSuccess, onGoogleError, loading, error }) {
  const benefits = [
    { icon: <RocketIcon />, title: 'Quick Setup', desc: 'Get started in seconds' },
    { icon: <DatabaseIcon />, title: 'Free Storage', desc: '5GB free forever' },
    { icon: <GlobeIcon />, title: 'Global Access', desc: 'Access from anywhere' },
  ];

  return (
    <div className="space-y-6">
      {/* Error Message */}
      {error && (
        <div className="p-4 bg-red-950 border border-red-900 rounded-xl text-red-400 text-sm">
          {error}
        </div>
      )}

      {/* Welcome Icon */}
      <div className="flex justify-center py-4">
        <div className="w-24 h-24 rounded-full bg-gradient-to-br from-zinc-800 to-zinc-900 border-2 border-zinc-700 flex items-center justify-center">
          <SparklesIcon />
        </div>
      </div>

      {/* Welcome Text */}
      <div className="text-center space-y-2">
        <p className="text-zinc-400 text-sm">
          Create your account with Google and start using Your Ultimate Storage
        </p>
      </div>

      {/* Google Sign Up Button */}
      <div className="pt-2">
        <GoogleLoginButton
          onSuccess={onGoogleSuccess}
          onError={onGoogleError}
          text="Sign up with Google"
          loading={loading}
        />
      </div>

      {/* Divider */}
      <div className="relative py-4">
        <div className="absolute inset-0 flex items-center">
          <div className="w-full border-t border-zinc-800"></div>
        </div>
        <div className="relative flex justify-center text-sm">
          <span className="px-4 bg-zinc-950 text-zinc-600">What you get</span>
        </div>
      </div>

      {/* Benefits */}
      <div className="grid grid-cols-3 gap-3">
        {benefits.map((benefit, index) => (
          <div
            key={index}
            className="flex flex-col items-center text-center p-3 rounded-xl bg-zinc-900/50 border border-zinc-800/50"
          >
            <div className="mb-2 opacity-60">{benefit.icon}</div>
            <span className="text-xs font-medium text-zinc-400">{benefit.title}</span>
            <span className="text-[10px] text-zinc-600 mt-0.5">{benefit.desc}</span>
          </div>
        ))}
      </div>

      {/* Terms Notice */}
      <p className="text-center text-zinc-600 text-xs pt-2">
        By signing up, you agree to our{' '}
        <a href="#" className="text-zinc-400 hover:text-white transition-colors">
          Terms of Service
        </a>{' '}
        and{' '}
        <a href="#" className="text-zinc-400 hover:text-white transition-colors">
          Privacy Policy
        </a>
      </p>
    </div>
  );
}
