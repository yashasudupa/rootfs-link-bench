import axios from 'axios';

// When hosted in production (e.g. Render), always use relative URL '' so requests hit the live server
const getBaseUrl = (): string => {
  if (typeof window !== 'undefined') {
    const host = window.location.hostname;
    if (host !== 'localhost' && host !== '127.0.0.1') {
      return '';
    }
  }
  const envUrl = import.meta.env.VITE_API_BASE_URL;
  if (envUrl && (envUrl.includes('127.0.0.1') || envUrl.includes('localhost'))) {
    if (typeof window !== 'undefined' && window.location.hostname !== 'localhost' && window.location.hostname !== '127.0.0.1') {
      return '';
    }
  }
  return envUrl || '';
};

export const apiClient = axios.create({
  baseURL: getBaseUrl(),
  timeout: 35000,
  headers: {
    'Accept': 'application/json',
  },
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    console.warn('[API Client Warning]', error.message, error.config?.url);
    return Promise.reject(error);
  }
);
