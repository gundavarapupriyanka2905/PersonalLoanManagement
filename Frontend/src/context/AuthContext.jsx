import { createContext, useContext, useMemo, useState, useCallback } from 'react';
import { tokenStore } from '../api/tokenStore';
import { authApi } from '../api/endpoints';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => tokenStore.user);

  const login = useCallback(async (email, password) => {
    const session = await authApi.login({ email, password });
    tokenStore.set(session);
    setUser({ userId: session.userId, email: session.email, roles: session.roles || [] });
    return session;
  }, []);

  const logout = useCallback(async () => {
    try { await authApi.logout(); } catch { /* best effort */ }
    tokenStore.clear();
    setUser(null);
  }, []);

  const value = useMemo(() => ({
    user,
    roles: user?.roles || [],
    isAuthenticated: !!user,
    login,
    logout,
  }), [user, login, logout]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
