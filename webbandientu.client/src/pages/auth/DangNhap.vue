<template>
  <div class="login-container">
    <h2>Đăng nhập hệ thống</h2>

    <form @submit.prevent="handleLogin" class="login-form">
      <div>
        <label>Email:</label>
        <input type="email" v-model="email" required />
      </div>

      <div>
        <label>Mật khẩu:</label>
        <input type="password" v-model="matKhau" required />
      </div>

      <button type="submit" :disabled="loading">
        {{ loading ? "Đang đăng nhập..." : "Đăng nhập" }}
      </button>
    </form>

    <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { api } from "../../services/api"; // đường dẫn tới file api.js
import { useRouter } from "vue-router";

console.log("Trang Đăng Nhập đã được tải");

const email = ref("");
const matKhau = ref("");
const loading = ref(false);
const errorMessage = ref("");

const router = useRouter();

const handleLogin = async () => {
  errorMessage.value = "";
  loading.value = true;

  try {
    const res = await api.post("/auth/login", {
      email: email.value,
      matKhau: matKhau.value,
    });

    // ✅ Lưu token vào localStorage
    localStorage.setItem("token", res.token);
    localStorage.setItem("role", res.role);
    localStorage.setItem("maTaiKhoan", res.maTaiKhoan);

    // 👉 Chuyển hướng theo vai trò
    if (res.role === "ADMIN") {
      router.push("/admin/dashboard");
    } else {
      router.push("/trang-chu");
    }
  } catch (err) {
    errorMessage.value =
      err?.data || "Đăng nhập thất bại. Vui lòng thử lại.";
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-container {
  max-width: 400px;
  margin: 60px auto;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 12px;
  background: #fff;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

input {
  padding: 10px;
  border-radius: 6px;
  border: 1px solid #ccc;
  font-size: 16px;
}

button {
  padding: 10px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.error {
  color: red;
  margin-top: 10px;
}
</style>
