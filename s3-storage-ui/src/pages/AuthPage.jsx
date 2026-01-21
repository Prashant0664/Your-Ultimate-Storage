import { useState, useEffect, useRef, useCallback } from 'react';
import { useAuth } from '../context/AuthContext';
import AuthTabs from '../components/auth/AuthTabs';
import LoginForm from '../components/auth/LoginForm';
import SignupForm from '../components/auth/SignupForm';
import bgMain from '../assets/3copy2.png';
import bgCircle from '../assets/BG_Circle.png';
import logo from '../assets/Logo.png';

export default function AuthPage() {
  const [activeTab, setActiveTab] = useState('login');
  const { loginWithGoogle, loading, error, clearError } = useAuth();

  // Circle rotation state
  const [rotation, setRotation] = useState(0);
  const [rotationSpeed, setRotationSpeed] = useState(0.2); // Base minimum speed (degrees per frame)
  const lastMousePos = useRef({ x: 0, y: 0 });
  const lastMouseTime = useRef(Date.now());
  const animationRef = useRef(null);

  // Configuration for rotation speed
  const MIN_SPEED = 0.2; // Minimum rotation speed (degrees per frame)
  const MAX_SPEED = 3; // Maximum rotation speed
  const SPEED_DECAY = 0.98; // How quickly speed returns to minimum (0.98 = slow decay)
  const MOUSE_SENSITIVITY = 0.02; // How much mouse movement affects speed

  // Track mouse movement and calculate speed
  const handleMouseMove = useCallback((e) => {
    const currentTime = Date.now();
    const timeDelta = currentTime - lastMouseTime.current;

    if (timeDelta > 0) {
      const dx = e.clientX - lastMousePos.current.x;
      const dy = e.clientY - lastMousePos.current.y;
      const distance = Math.sqrt(dx * dx + dy * dy);
      const mouseSpeed = distance / timeDelta; // pixels per millisecond

      // Calculate new rotation speed based on mouse speed
      const speedBoost = mouseSpeed * MOUSE_SENSITIVITY;
      setRotationSpeed((prev) => Math.min(MAX_SPEED, Math.max(MIN_SPEED, prev + speedBoost)));
    }

    lastMousePos.current = { x: e.clientX, y: e.clientY };
    lastMouseTime.current = currentTime;
  }, []);

  // Animation loop for rotation
  useEffect(() => {
    const animate = () => {
      setRotation((prev) => (prev + rotationSpeed) % 360);
      // Gradually decay speed back to minimum
      setRotationSpeed((prev) => Math.max(MIN_SPEED, prev * SPEED_DECAY));
      animationRef.current = requestAnimationFrame(animate);
    };

    animationRef.current = requestAnimationFrame(animate);

    return () => {
      if (animationRef.current) {
        cancelAnimationFrame(animationRef.current);
      }
    };
  }, [rotationSpeed]);

  // Add mouse move listener
  useEffect(() => {
    window.addEventListener('mousemove', handleMouseMove);
    return () => {
      window.removeEventListener('mousemove', handleMouseMove);
    };
  }, [handleMouseMove]);

  const handleTabChange = (tab) => {
    setActiveTab(tab);
    clearError();
  };

  const handleGoogleSuccess = async (response) => {
    try {
      // response.credential is the ID Token (JWT) - starts with "eyJ..."
      await loginWithGoogle(response.credential);
    } catch {
      // Error is handled in context
    }
  };

  const handleGoogleError = (error) => {
    console.error('Google OAuth Error:', error);
  };

  return (
    <div
      className="min-h-screen w-full relative overflow-hidden"
      style={{
        background: 'linear-gradient(215deg, #071320 0%, #0a1628 25%, #0d1117 50%, #0a0a0f 75%, #000000 100%)',
      }}
    >
      {/* Grid pattern overlay */}
      <div
        className="absolute inset-0 opacity-[0.03]"
        style={{
          backgroundImage:
            'linear-gradient(rgba(255,255,255,0.05) 1px, transparent 1px), linear-gradient(90deg, rgba(255,255,255,0.05) 1px, transparent 1px)',
          backgroundSize: '60px 60px',
        }}
      ></div>

      {/* BG_MAIN.png overlay */}
      <div
        className="absolute inset-0 opacity-40"
        style={{
          backgroundImage: `url(${bgMain})`,
          backgroundSize: 'cover',
          backgroundPosition: 'center',
          backgroundRepeat: 'no-repeat',
        }}
      ></div>

      {/* Subtle radial glow - flipped to left */}
      <div
        className="absolute top-0 left-0 w-[600px] h-[600px] opacity-30"
        style={{
          background: 'radial-gradient(circle at center, rgba(30, 58, 138, 0.15) 0%, transparent 70%)',
        }}
      ></div>
      <div
        className="absolute bottom-0 right-0 w-[500px] h-[500px] opacity-20"
        style={{
          background: 'radial-gradient(circle at center, rgba(15, 23, 42, 0.3) 0%, transparent 70%)',
        }}
      ></div>

      {/* Rotating circle - bottom left */}
      <div
        className="absolute -bottom-32 -left-32 w-[400px] h-[400px] md:w-[500px] md:h-[500px] lg:w-[600px] lg:h-[600px] opacity-30 pointer-events-none"
        style={{
          transform: `rotate(${rotation}deg)`,
          willChange: 'transform',
        }}
      >
        <img
          src={bgCircle}
          alt=""
          className="w-full h-full object-contain"
          draggable={false}
        />
      </div>

      {/* Main Container */}
      <div className="relative z-10 min-h-screen flex flex-col lg:flex-row">
        {/* Left Side - Tagline (Hidden on mobile, shown on desktop) */}
        <div className="hidden lg:flex lg:w-1/2 xl:w-3/5 items-center justify-center p-8 lg:p-16">
          <div className="max-w-xl">
            {/* Logo */}
            <div className="flex items-center gap-3 mb-12">
              <img src={logo} alt="Your Ultimate Storage" className="w-12 h-12 object-contain" />
              <span className="text-white font-bold text-xl">Your Ultimate Storage</span>
            </div>

            {/* Tagline */}
            <h1 className="text-4xl xl:text-5xl font-bold text-white leading-tight mb-6">
              Beyond the Cloud.
              <br />
              <span className="text-zinc-400">Below the Chunks.</span>
              <br />
              <span className="bg-gradient-to-r from-blue-400 to-cyan-400 bg-clip-text text-transparent">
                Total Data Sovereignty.
              </span>
            </h1>

            {/* Paragraph */}
            <p className="text-zinc-400 text-lg leading-relaxed mb-8">
              Welcome back to your private data ecosystem. Sign in to manage your distributed nodes and ensure your
              files are exactly where they belong—under your control.
            </p>

            {/* Feature highlights */}
            <div className="flex flex-wrap gap-4">
              {['Distributed Storage', 'End-to-End Encrypted', 'Self-Hosted'].map((feature, index) => (
                <div
                  key={index}
                  className="flex items-center gap-2 text-zinc-500 text-sm"
                >
                  <svg className="w-4 h-4 text-zinc-600" fill="currentColor" viewBox="0 0 20 20">
                    <path
                      fillRule="evenodd"
                      d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z"
                      clipRule="evenodd"
                    />
                  </svg>
                  {feature}
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Right Side - Auth Form */}
        <div className="flex-1 lg:w-1/2 xl:w-2/5 flex items-center justify-center p-4 sm:p-8">
          <div className="w-full max-w-md">
            {/* Card */}
            <div className="bg-zinc-950/80 backdrop-blur-sm border border-zinc-800 rounded-2xl shadow-2xl p-8 sm:p-10">
              {/* Logo/Brand - Only on mobile */}
              <div className="text-center mb-8">
                <div className="lg:hidden inline-flex items-center justify-center w-16 h-16 mb-4">
                  <img src={logo} alt="Your Ultimate Storage" className="w-16 h-16 object-contain" />
                </div>
                <h1 className="text-2xl font-bold text-white mb-2">
                  {activeTab === 'login' ? 'Welcome Back' : 'Create Account'}
                </h1>
                <p className="text-zinc-500 text-sm">
                  {activeTab === 'login' ? 'Sign in to access your storage' : 'Sign up to get started with Your Ultimate Storage'}
                </p>
              </div>

              {/* Tabs */}
              <AuthTabs activeTab={activeTab} onTabChange={handleTabChange} />

              {/* Forms */}
              {activeTab === 'login' ? (
                <LoginForm
                  onGoogleSuccess={handleGoogleSuccess}
                  onGoogleError={handleGoogleError}
                  loading={loading}
                  error={error}
                />
              ) : (
                <SignupForm
                  onGoogleSuccess={handleGoogleSuccess}
                  onGoogleError={handleGoogleError}
                  loading={loading}
                  error={error}
                />
              )}
            </div>

            {/* Footer */}
            <p className="text-center text-zinc-600 text-sm mt-6">
              &copy; {new Date().getFullYear()} Your Ultimate Storage. All rights reserved.
            </p>
          </div>
        </div>

        {/* Mobile Tagline Section - Below the form */}
        <div className="lg:hidden px-6 pb-12 pt-4">
          <div className="border-t border-zinc-800/50 pt-8">
            {/* Tagline */}
            <h2 className="text-2xl font-bold text-white leading-tight mb-4 text-center">
              Beyond the Cloud.{' '}
              <span className="text-zinc-400">Below the Chunks.</span>{' '}
              <span className="bg-gradient-to-r from-blue-400 to-cyan-400 bg-clip-text text-transparent">
                Total Data Sovereignty.
              </span>
            </h2>

            {/* Paragraph */}
            <p className="text-zinc-500 text-sm leading-relaxed text-center">
              Welcome back to your private data ecosystem. Sign in to manage your distributed nodes and ensure your
              files are exactly where they belong—under your control.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
