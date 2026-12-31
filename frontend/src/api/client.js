import axios from 'axios';

const BASE_URL = import.meta.env.VITE_API_BASE_URL || '';

export const api = axios.create({ baseURL: BASE_URL });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('cp_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && !err.config?.url?.includes('/api/auth/')) {
      localStorage.removeItem('cp_token');
      localStorage.removeItem('cp_user');
      window.location.href = import.meta.env.VITE_RECRUITER_FRONTEND === 'true' ? '/#/login' : '/login';
    }
    return Promise.reject(err);
  }
);
