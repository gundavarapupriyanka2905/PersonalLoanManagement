import axios from 'axios';
import { tokenStore } from './tokenStore';

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const api = axios.create({ baseURL, timeout: 15000 });

function correlationId() {
  return (crypto.randomUUID && crypto.randomUUID()) || String(Date.now());
}

api.interceptors.request.use((config) => {
  const token = tokenStore.access;
  if (token) config.headers.Authorization = `Bearer ${token}`;
  config.headers['X-Correlation-Id'] = correlationId();
  return config;
});

let refreshing = null;

api.interceptors.response.use(
  (res) => res,
  async (error) => {
    const original = error.config;
    const status = error.response?.status;

    if (status === 401 && !original._retry && tokenStore.refresh && !original.url?.includes('/auth/')) {
      original._retry = true;
      try {
        refreshing = refreshing || axios.post(`${baseURL}/api/v1/auth/refresh`, {
          refreshToken: tokenStore.refresh,
        });
        const { data } = await refreshing;
        refreshing = null;
        tokenStore.updateAccess(data.accessToken, data.refreshToken);
        original.headers.Authorization = `Bearer ${data.accessToken}`;
        return api(original);
      } catch (e) {
        refreshing = null;
        tokenStore.clear();
        if (!location.pathname.startsWith('/login')) location.href = '/login';
        return Promise.reject(e);
      }
    }
    return Promise.reject(error);
  }
);

export function apiError(err, fallback = 'Something went wrong.') {
  return err?.response?.data?.message || err?.message || fallback;
}
