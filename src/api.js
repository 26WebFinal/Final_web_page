import axios from "axios";
import { mockAdapter } from "./mock";

export const USE_MOCK = import.meta.env.VITE_USE_MOCK !== "false";

export const API_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

const api = axios.create({
  baseURL: API_URL,
  withCredentials: true,
});

if (USE_MOCK) {
  api.defaults.adapter = mockAdapter;
} else {
  api.interceptors.request.use((config) => {
    const role = localStorage.getItem("mockRole");
    if (!role) {
      return Promise.reject({ response: { status: 401, data: { code: "UNAUTHORIZED", msg: "로그인이 필요합니다." } } });
    }
    config.headers["X-User-Role"] = role;
    config.headers["X-User-Id"] = localStorage.getItem("mockUserId") || "1";
    return config;
  });
}

export default api;
