import axios from 'axios';

// Backend address. Change it in frontend/.env (VITE_API_URL) if your backend uses another port.
const client = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
});

// Attach the JWT token to every request
client.interceptors.request.use((config) => {
  const token = localStorage.getItem('cinebook_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// If the token is expired/invalid the server answers 401 -> log the user out
client.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && localStorage.getItem('cinebook_token')) {
      localStorage.removeItem('cinebook_token');
      localStorage.removeItem('cinebook_user');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

/** Turns any axios error into a readable message */
export const errMsg = (e) =>
  e.response?.data?.fieldErrors
    ? Object.values(e.response.data.fieldErrors).join('. ')
    : e.response?.data?.message || (e.request ? 'Cannot reach the server. Is the backend running on port 8080?' : e.message);

export default client;
