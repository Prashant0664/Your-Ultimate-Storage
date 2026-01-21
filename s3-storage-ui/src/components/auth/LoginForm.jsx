import GoogleLoginButton from './GoogleLoginButton';

// Shield Icon
const ShieldIcon = () => (
  <svg className="w-12 h-12 text-zinc-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path
      strokeLinecap="round"
      strokeLinejoin="round"
      strokeWidth={1.5}
      d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"
    />
  </svg>
);

// Cloud Icon
const CloudIcon = () => (
  <svg className="w-10 h-10 text-zinc-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path
      strokeLinecap="round"
      strokeLinejoin="round"
      strokeWidth={1.5}
      d="M3 15a4 4 0 004 4h9a5 5 0 10-.1-9.999 5.002 5.002 0 10-9.78 2.096A4.001 4.001 0 003 15z"
    />
  </svg>
);

// Lock Icon
const LockIcon = () => (
  <svg className="w-10 h-10 text-zinc-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path
      strokeLinecap="round"
      strokeLinejoin="round"
      strokeWidth={1.5}
      d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"
    />
  </svg>
);

export default function LoginForm({ onGoogleSuccess, onGoogleError, loading, error }) {
  const features = [
    { icon: <ShieldIcon />, title: 'Secure Access', desc: 'Enterprise-grade security' },
    { icon: <CloudIcon />, title: 'Cloud Storage', desc: 'Access files anywhere' },
    { icon: <LockIcon />, title: 'Encrypted', desc: 'End-to-end protection' },
  ];

  return (
    <div className="space-y-6">
      {/* Error Message */}
      {error && (
        <div className="p-4 bg-red-950 border border-red-900 rounded-xl text-red-400 text-sm">
          {error}
        </div>
      )}

      {/* Profile Avatar Placeholder */}
      <div className="flex justify-center py-4">
        <div className="w-24 h-24 rounded-full bg-gradient-to-br from-zinc-800 to-zinc-900 border-2 border-zinc-700 flex items-center justify-center">
          <svg className="w-12 h-12 text-zinc-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={1.5}
              d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"
            />
          </svg>
        </div>
      </div>

      {/* Welcome Text */}
      <div className="text-center space-y-2">
        <p className="text-zinc-400 text-sm">
          Sign in with your Google account to access Your Ultimate Storage
        </p>
      </div>

      {/* Google Login Button */}
      <div className="pt-2">
        <GoogleLoginButton
          onSuccess={onGoogleSuccess}
          onError={onGoogleError}
          text="Sign in with Google"
          loading={loading}
        />
      </div>

      {/* Divider */}
      <div className="relative py-4">
        <div className="absolute inset-0 flex items-center">
          <div className="w-full border-t border-zinc-800"></div>
        </div>
        <div className="relative flex justify-center text-sm">
          <span className="px-4 bg-zinc-950 text-zinc-600">Why choose us?</span>
        </div>
      </div>

      {/* Feature Highlights */}
      <div className="grid grid-cols-3 gap-3">
        {features.map((feature, index) => (
          <div
            key={index}
            className="flex flex-col items-center text-center p-3 rounded-xl bg-zinc-900/50 border border-zinc-800/50"
          >
            <div className="mb-2 opacity-60">{feature.icon}</div>
            <span className="text-xs font-medium text-zinc-400">{feature.title}</span>
            <span className="text-[10px] text-zinc-600 mt-0.5">{feature.desc}</span>
          </div>
        ))}
      </div>

      {/* Terms Notice */}
      <p className="text-center text-zinc-600 text-xs pt-2">
        By signing in, you agree to our{' '}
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
