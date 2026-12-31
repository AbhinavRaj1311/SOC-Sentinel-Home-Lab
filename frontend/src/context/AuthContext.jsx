import React, { createContext, useCallback, useEffect, useMemo, useState } from 'react';
import { authService } from '../services/authService';
import { setUnauthorizedHandler } from '../services/apiClient';
import { tokenStorage } from '../utils/storage';

export const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => tokenStorage.getUser());
  const [token, setToken] = useState(() => tokenStorage.getToken());
  const [initializing, setInitializing] = useState(Boolean(tokenStorage.getToken()));

  const clearSession = useCallback(() => {
    tokenStorage.clearAll();
    setToken(null);
    setUser(null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      clearSession();
    });
  }, [clearSession]);

  useEffect(() => {
    let active = true;
    async function verifySession() {
      const savedToken = tokenStorage.getToken();
      if (!savedToken) {
        if (active) setInitializing(false);
        return;
      }
      try {
        const profile = await authService.me();
        if (active) {
          tokenStorage.setUser(profile);
          setUser(profile);
          setToken(savedToken);
        }
      } catch {
        if (active) {
          clearSession();
        }
      } finally {
        if (active) setInitializing(false);
      }
    }
    verifySession();
    return () => {
      active = false;
    };
  }, [clearSession]);

  const login = useCallback(async (credentials) => {
    const result = await authService.login(credentials);
    tokenStorage.setToken(result.accessToken);
    tokenStorage.setUser(result.user);
    setToken(result.accessToken);
    setUser(result.user);
    return result.user;
  }, []);

  const logout = useCallback(async () => {
    try {
      if (tokenStorage.getToken()) {
        await authService.logout();
      }
    } catch {
      // Ignore network/expiry errors on logout and clear local session anyway.
    } finally {
      clearSession();
    }
  }, [clearSession]);

  const refreshUser = useCallback(async () => {
    const profile = await authService.me();
    tokenStorage.setUser(profile);
    setUser(profile);
    return profile;
  }, []);

  const hasRole = useCallback(
    (allowedRoles) => {
      if (!allowedRoles || allowedRoles.length === 0) return true;
      if (!user?.roles) return false;
      return user.roles.some((r) => allowedRoles.includes(r));
    },
    [user]
  );

  const value = useMemo(
    () => ({
      user,
      token,
      initializing,
      isAuthenticated: Boolean(token && user),
      login,
      logout,
      refreshUser,
      hasRole,
    }),
    [user, token, initializing, login, logout, refreshUser, hasRole]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
