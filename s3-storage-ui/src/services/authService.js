const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';
const VITE_API_GOOGLE_AUTHBASE_URL = import.meta.env.VITE_API_GOOGLE_AUTHBASE_URL || '/';

export const authService = {
  // Send Google ID Token (JWT credential) to backend for verification
  async googleAuth(idToken) {
    const response = await fetch(`${VITE_API_GOOGLE_AUTHBASE_URL}auth/google`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ idToken }),
    });

    if (!response.ok) {
      const error = await response.json().catch(() => ({}));
      throw new Error(error.message || 'Google authentication failed');
    }

    const data = await response.json();
    console.log('Backend auth response:', data);

    // Normalize response - backend might return user data at different keys
    // Expected format: { token: string, user: { email, name, picture } }
    // Or backend might return: { token: string, email, name, picture }
    let normalizedResponse = { token: data.token };

    if (data.user) {
      normalizedResponse.user = data.user;
    } else if (data.email) {
      // User data is at root level
      normalizedResponse.user = {
        email: data.email,
        name: data.name || data.displayName,
        picture: data.picture || data.photoUrl || data.avatar,
      };
    }

    return normalizedResponse;
  },

  // Traditional email/password login
  async login(email, password) {
    const response = await fetch(`${API_BASE_URL}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ email, password }),
    });

    if (!response.ok) {
      const error = await response.json().catch(() => ({}));
      throw new Error(error.message || 'Login failed');
    }

    return response.json();
  },

  // User registration
  async signup(userData) {
    const response = await fetch(`${API_BASE_URL}/auth/signup`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(userData),
    });

    if (!response.ok) {
      const error = await response.json().catch(() => ({}));
      throw new Error(error.message || 'Signup failed');
    }

    return response.json();
  },

  // Store token in localStorage
  setToken(token) {
    localStorage.setItem('authToken', token);
  },

  // Get stored token
  getToken() {
    return localStorage.getItem('authToken');
  },

  // Store user data
  setUser(user) {
    if (user && typeof user === 'object') {
      localStorage.setItem('user', JSON.stringify(user));
    } else {
      // Don't store undefined/null - remove instead
      console.warn('Attempted to store invalid user:', user);
      localStorage.removeItem('user');
    }
  },

  // Get stored user
  getUser() {
    try {
      const userStr = localStorage.getItem('user');
      // Check for null, empty string, or literal "undefined"/"null" string
      if (!userStr || userStr === 'undefined' || userStr === 'null') {
        return null;
      }
      return JSON.parse(userStr);
    } catch (error) {
      console.error('Failed to parse user from localStorage:', error);
      localStorage.removeItem('user');
      return null;
    }
  },

  // Remove token and user (logout)
  clearAuth() {
    localStorage.removeItem('authToken');
    localStorage.removeItem('user');
  },

  // Check if user is authenticated
  isAuthenticated() {
    return !!this.getToken();
  },
};
