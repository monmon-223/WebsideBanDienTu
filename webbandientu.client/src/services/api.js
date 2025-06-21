import axios, { AxiosError, AxiosRequestConfig } from "axios";

// 🔍 Xác định môi trường theo domain
const isLocalhost = window.location.hostname.includes("localhost");
const isProduction = window.location.hostname.includes("webbandientu.vn");

// 🌐 Gán URL API phù hợp với môi trường
let API_URL = "";
if (isLocalhost) {
  API_URL = "http://localhost:8080/api"; // Môi trường local
} else if (isProduction) {
  API_URL = "https://webbandientu.vn/api"; // Môi trường thật
}

// 🧾 Ghi log thông tin môi trường
console.log("🌐 Môi trường đang chạy:", isLocalhost ? "Local" : "Production");
console.log("🔗 API URL:", API_URL);

// 🏗️ Tạo instance Axios
const axiosInstance = axios.create({
  baseURL: API_URL,
  withCredentials: true, // Gửi cookie nếu có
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

// 🚨 Xử lý lỗi khi nhận response
axiosInstance.interceptors.response.use(
  (response) => {
    // Nếu response trả về định dạng đặc biệt từ .NET Core
    if (response.data && response.data.$values) {
      console.log("🧩 Phát hiện định dạng .NET – trích mảng từ $values");
      return response.data;
    }
    return response.data; // Trả lại data bình thường
  },
  (error) => {
    // Nếu token hết hạn hoặc không hợp lệ → xóa token
    if (error.response?.status === 401) {
      localStorage.removeItem("token");
      console.warn("🔐 Token hết hạn hoặc sai – đã xóa khỏi localStorage");
    }

    // Ghi log chi tiết lỗi
    console.error("❌ Lỗi API:", {
      message: error.message,
      url: error.config?.url,
      status: error.response?.status,
      data: JSON.stringify(error.response?.data || {}).slice(0, 300),
    });

    // Trả lỗi chi tiết để xử lý bên ngoài
    return Promise.reject(
      error.response ? { ...error, data: error.response.data } : error
    );
  }
);

// 🛠️ Chuẩn hoá URL trước khi gọi API (tránh lỗi lặp /api/api)
const normalizeUrl = (url) => {
  if (url.includes("/api/api")) url = url.replace("/api/api", "/api");
  return url.startsWith("/") ? url.substring(1) : url;
};

// 📦 Các phương thức gọi API
export const api = {
  get: (url, config) =>
    axiosInstance.get(normalizeUrl(url), config),

  post: (url, data, config) =>
    axiosInstance.post(normalizeUrl(url), data, config),

  put: (url, data, config) => {
    // Gửi PUT dưới dạng POST + header override
    return axiosInstance.post(normalizeUrl(url), data, {
      ...config,
      headers: {
        ...config?.headers,
        "X-HTTP-Method-Override": "PUT",
      },
    });
  },

  patch: (url, data, config) => {
    return axiosInstance.post(normalizeUrl(url), data, {
      ...config,
      headers: {
        ...config?.headers,
        "X-HTTP-Method-Override": "PATCH",
      },
    });
  },

  delete: (url, config) => {
    return axiosInstance.post(normalizeUrl(url), {}, {
      ...config,
      headers: {
        ...config?.headers,
        "X-HTTP-Method-Override": "DELETE",
      },
    });
  },

  // 📤 Upload file có thể kèm thêm dữ liệu bổ sung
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
