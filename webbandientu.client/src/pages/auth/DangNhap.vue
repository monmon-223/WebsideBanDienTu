<template>
  <div class="login-wrapper">
    <div class="login-card">
      <h2>🔐 Đăng nhập hệ thống</h2>

      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-group">
          <label>Email</label>
          <input type="email" v-model="email" placeholder="Nhập email" required />
        </div>

        <div class="form-group">
          <label>Mật khẩu</label>
          <input type="password" v-model="matKhau" placeholder="Nhập mật khẩu" required />
        </div>

        <button type="submit" :disabled="loading">
          {{ loading ? "⏳ Đang đăng nhập..." : "🔓 Đăng nhập" }}
        </button>

        <p v-if="errorMessage" class="error-message">⚠️ {{ errorMessage }}</p>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { api } from "../../services/api";
import { useRouter } from "vue-router";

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

    localStorage.setItem("token", res.token);
    localStorage.setItem("role", res.role);
    localStorage.setItem("maTaiKhoan", res.maTaiKhoan);

    if (res.role === "ADMIN") {
      router.push("/admin");
    } else {
      router.push("/");
    }
  } catch (err) {
    errorMessage.value = err?.data || "Đăng nhập thất bại. Vui lòng thử lại.";
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #3498db, #8e44ad);
}

.login-card {
  background-color: #fff;
  padding: 32px 40px;
  border-radius: 16px;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 400px;
  animation: fadeIn 0.5s ease;
}

h2 {
  margin-bottom: 24px;
  text-align: center;
  color: #333;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

label {
  font-weight: 600;
  margin-bottom: 6px;
  color: #444;
}

input {
  padding: 12px;
  font-size: 15px;
  border: 1px solid #ccc;
  border-radius: 8px;
  transition: border 0.3s;
}

input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.2);
}

button {
  padding: 12px;
  font-size: 16px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
  transition: background-color 0.3s ease;
}

button:hover {
  background-color: #2980b9;
}

button:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

.error-message {
  color: #e74c3c;
  background: #fceae9;
  padding: 10px;
  border-radius: 6px;
  font-size: 14px;
  margin-top: 8px;
  text-align: center;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-15px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
