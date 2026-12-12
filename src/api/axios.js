import axios from 'axios';
import { isExpired } from '../utils/jwt';

const api = axios.create({ baseURL: '/api' });

// Attach the JWT. Expired tokens are NOT sent (the backend answers 401 even on public URLs).
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    if (isExpired(token)) localStorage.removeItem('token');
    else config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Any 401 = not logged in / token expired → go home.
api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token');
      if (window.location.pathname !== '/') window.location.href = '/';
    }
    return Promise.reject(err);
  }
);

// Turns any backend error into one readable string.
export function errMsg(err) {
  const d = err.response?.data;
  if (d?.messages) return Object.values(d.messages).join(', '); // validation errors
  if (d?.message) return d.message;
  if (!err.response) return 'Cannot reach the server. Is the backend running on port 8081?';
  return 'Something went wrong. Please try again.';
}

export default api;