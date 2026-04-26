import axios from 'axios';
import { clearTokens, getAccessToken, getRefreshToken, setTokens, setUser } from './tokens';

export const api = axios.create({
  baseURL: '/api',
});

api.interceptors.request.use((config) => {
  const token = getAccessToken();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

let refreshing: Promise<string | null> | null = null;

async function refreshAccessToken(): Promise<string | null> {
  const refreshToken = getRefreshToken();
  if (!refreshToken) return null;

  const res = await axios.post('/api/auth/refresh', { refreshToken });
  const { accessToken, refreshToken: newRefresh, user } = res.data;
  setTokens({ accessToken, refreshToken: newRefresh });
  setUser(user);
  return accessToken;
}

api.interceptors.response.use(
  (res) => res,
  async (err) => {
    const original = err.config;
    if (err.response?.status === 401 && !original?._retry) {
      original._retry = true;
      refreshing ??= refreshAccessToken().finally(() => {
        refreshing = null;
      });
      const token = await refreshing;
      if (!token) {
        clearTokens();
        return Promise.reject(err);
      }
      original.headers.Authorization = `Bearer ${token}`;
      return api(original);
    }
    return Promise.reject(err);
  },
);

