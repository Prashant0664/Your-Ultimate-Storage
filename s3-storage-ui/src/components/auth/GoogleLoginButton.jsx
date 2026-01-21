import { GoogleLogin } from '@react-oauth/google';

export default function GoogleLoginButton({ onSuccess, onError, text = 'Continue with Google', loading = false }) {

  const handleSuccess = (credentialResponse) => {
    // credential is the ID Token (JWT) - starts with "eyJ..."
    console.log('Google Credential:', credentialResponse);
    onSuccess({ credential: credentialResponse.credential });
  };

  const handleError = () => {
    console.error('Google Login Failed');
    onError?.({ message: 'Google login failed' });
  };

  if (loading) {
    return (
      <div className="w-full flex items-center justify-center gap-3 px-4 py-3.5
                      bg-zinc-900 text-white font-medium rounded-xl
                      border border-zinc-800 opacity-50">
        <svg className="animate-spin h-5 w-5 text-white" viewBox="0 0 24 24">
          <circle
            className="opacity-25"
            cx="12"
            cy="12"
            r="10"
            stroke="currentColor"
            strokeWidth="4"
            fill="none"
          />
          <path
            className="opacity-75"
            fill="currentColor"
            d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
          />
        </svg>
        <span>Connecting...</span>
      </div>
    );
  }

  return (
    <div className="w-full flex justify-center">
      <GoogleLogin
        onSuccess={handleSuccess}
        onError={handleError}
        text={text === 'Sign up with Google' ? 'signup_with' : 'signin_with'}
        shape="rectangular"
        theme="filled_black"
        size="large"
        width="400"
        logo_alignment="left"
      />
    </div>
  );
}
