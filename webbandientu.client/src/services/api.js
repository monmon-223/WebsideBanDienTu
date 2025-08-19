import axios from "axios";

// 🔍 Xác định môi trường theo domain
const isLocalhost = window.location.hostname.includes("localhost");
const isProduction = window.location.hostname.includes("tech-store.io.vn");

// 🌐 Gán URL API phù hợp với môi trường
let API_URL = "";
if (isLocalhost) {
  API_URL = "https://tech-store.io.vn/be/api";
} else if (isProduction) {
  API_URL = "https://tech-store.io.vn/be/api";
}

console.log("🌐 Môi trường đang chạy:", isLocalhost ? "Local" : "Production");
console.log("🔗 API URL:", API_URL);

// 🏗️ Tạo instance Axios
const axiosInstance = axios.create({
  baseURL: API_URL,
  withCredentials: true,
  headers: {
    "Content-Type": "application/json",
    Accept: "application/json",
  },
});

// 🔐 Gắn token Authorization nếu có
axiosInstance.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token && config.headers) {
    config.headers.Authorization = `Bearer ${token}`;
    console.log("✅ Đã gắn token vào header:", token.length, "ký tự");
  } else {
    console.warn("⚠️ Không tìm thấy token trong localStorage.");
  }
  return config;
}, Promise.reject);

// 🚨 Xử lý response
axiosInstance.interceptors.response.use(
  (response) => {
    if (response.data && response.data.status && response.data.data !== undefined) {
      return response.data.data;
    }
    if (response.data && response.data.$values) {
      console.log("🧩 Phát hiện định dạng – trích mảng từ $values");
      return response.data.$values;
    }
    return response.data;
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem("token");
      console.warn("🔐 Token hết hạn hoặc sai – đã xóa khỏi localStorage");
    }

    console.error("❌ Lỗi API:", {
      message: error.message,
      url: error.config?.url,
      status: error.response?.status,
      data: JSON.stringify(error.response?.data || {}).slice(0, 300),
    });

    return Promise.reject(
      error.response ? { ...error, data: error.response.data } : error
    );
  }
);

// 🛠️ Chuẩn hoá URL
const normalizeUrl = (url) => {
  if (url.includes("/api/api")) url = url.replace("/api/api", "/api");
  return url.startsWith("/") ? url.substring(1) : url;
};

// 📦 Các phương thức gọi API
export const api = {
  get: (url, config = {}) =>
    axiosInstance.get(normalizeUrl(url), config),

  post: (url, data, config = {}) =>
    axiosInstance.post(normalizeUrl(url), data, config),

  put: (url, data, config = {}) =>
    axiosInstance.put(normalizeUrl(url), data, config),

  patch: (url, data, config = {}) =>
    axiosInstance.patch(normalizeUrl(url), data, config),

  delete: (url, config = {}) =>
    axiosInstance.delete(normalizeUrl(url), config),

  uploadFile: (url, file, extraData = {}) => {
    const formData = new FormData();
    formData.append("file", file);
    for (const key in extraData) {
      formData.append(key, extraData[key]);
    }
    return axiosInstance.post(normalizeUrl(url), formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    });
  },
};
