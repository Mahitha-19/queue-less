import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { decodeJwt, isExpired } from '../utils/jwt';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => {
    const t = localStorage.getItem('token');
    return t && !isExpired(t) ? t : null;
  });

  const claims = useMemo(() => (token ? decodeJwt(token) : null), [token]);

  const login = (t) => {
    localStorage.setItem('token', t);
    setToken(t);
  };
  const logout = () => {
    localStorage.removeItem('token');
    setToken(null);
  };

  // Auto-logout exactly when the 15-minute token expires.
  useEffect(() => {
    if (!claims?.exp) return;
    const ms = Math.max(claims.exp * 1000 - Date.now(), 0);
    const id = setTimeout(logout, ms);
    return () => clearTimeout(id);
  }, [claims]);

  const value = {
    token,
    isAuthenticated: !!token,
    role: claims?.role || null,       // "PATIENT" | "CLINIC_OWNER"
    ownerId: claims?.ownerId || null,
    login,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);