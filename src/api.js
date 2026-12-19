import axios from "axios";

export const API_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

const USER_ID_KEY = "userId";
const USER_KEY = "user";
const TOKEN_KEY = "token";

export function login(user) {
  localStorage.setItem(TOKEN_KEY, user.token);
  localStorage.setItem(USER_ID_KEY, user.id);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function logout() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_ID_KEY);
  localStorage.removeItem(USER_KEY);
}

export function cachedUser() {
  try {
    return localStorage.getItem(USER_ID_KEY) ? JSON.parse(localStorage.getItem(USER_KEY)) : null;
  } catch {
    return null;
  }
}

const api = axios.create({
  baseURL: API_URL,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (!token) {
    return Promise.reject({ response: { status: 401, data: { message: "로그인이 필요합니다." } } });
  }
  config.headers.Authorization = "Bearer " + token;
  return config;
});

export default api;
