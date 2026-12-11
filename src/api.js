import axios from "axios";

export const API_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

const USER_ID_KEY = "userId";

export function login(id) {
  localStorage.setItem(USER_ID_KEY, id);
}

export function logout() {
  localStorage.removeItem(USER_ID_KEY);
}

const api = axios.create({
  baseURL: API_URL,
});

api.interceptors.request.use((config) => {
  const id = localStorage.getItem(USER_ID_KEY);
  if (!id) {
    return Promise.reject({ response: { status: 401, data: { message: "로그인이 필요합니다." } } });
  }
  config.headers["X-User-Id"] = id;
  return config;
});

export default api;
