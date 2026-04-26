import React, { createContext, useContext, useMemo, useState } from 'react';
import { api } from './api';
import { clearTokens, getUser, setTokens, setUser, type UserInfo } from './tokens';

type AuthState = {
  user: UserInfo | null;
  login: (email: string, password: string) => Promise<void>;
  register: (payload: {
    orgName: string;
    orgDomain: string;
    orgPlan: string;
    name: string;
    email: string;
    password: string;
  }) => Promise<void>;
  logout: () => Promise<void>;
};

const Ctx = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUserState] = useState<UserInfo | null>(() => getUser());

  const value = useMemo<AuthState>(
    () => ({
      user,
      async login(email, password) {
        const res = await api.post('/auth/login', { email, password });
        setTokens({ accessToken: res.data.accessToken, refreshToken: res.data.refreshToken });
        setUser(res.data.user);
        setUserState(res.data.user);
      },
      async register(payload) {
        const res = await api.post('/auth/register', payload);
        setTokens({ accessToken: res.data.accessToken, refreshToken: res.data.refreshToken });
        setUser(res.data.user);
        setUserState(res.data.user);
      },
      async logout() {
        const refreshToken = localStorage.getItem('saas_refresh_token');
        try {
          if (refreshToken) await api.post('/auth/logout', { refreshToken });
        } finally {
          clearTokens();
          setUserState(null);
        }
      },
    }),
    [user],
  );

  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}

export function useAuth() {
  const v = useContext(Ctx);
  if (!v) throw new Error('useAuth must be used within AuthProvider');
  return v;
}

