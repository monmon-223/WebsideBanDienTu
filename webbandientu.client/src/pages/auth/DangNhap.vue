<template>
  <form class="auth-form" @submit.prevent="handleLogin">
    <div v-if="errorMessage" class="alert alert-danger text-center">
      ⚠️ {{ errorMessage }}
    </div>

    <!-- Email -->
    <div class="mb-3">
      <label for="email" class="form-label">Email</label>
      <input
        type="email"
        id="email"
        class="form-control"
        v-model="email"
        placeholder="Nhập email"
        required
      />
    </div>

    <!-- Mật khẩu -->
    <div class="mb-3">
      <label for="matKhau" class="form-label">Mật khẩu</label>
      <input
        type="password"
        id="matKhau"
        class="form-control"
        v-model="matKhau"
        placeholder="Nhập mật khẩu"
        required
      />
    </div>

    <!-- Ghi nhớ + Quên mật khẩu -->
    <div class="d-flex justify-content-between align-items-center mb-3">
      <div class="form-check">
        <input type="checkbox" class="form-check-input" id="rememberMe" />
        <label class="form-check-label" for="rememberMe">Ghi nhớ đăng nhập</label>
      </div>
      <router-link to="/quen-mat-khau" class="text-decoration-none">
        Quên mật khẩu?
      </router-link>
    </div>

    <!-- Nút đăng nhập -->
    <button type="submit" class="btn btn-primary w-100" :disabled="loading">
      {{ loading ? "⏳ Đang xử lý..." : "Đăng nhập" }}
    </button>

    <!-- Gợi ý đăng ký -->
    <div class="text-center mt-3">
      Chưa có tài khoản?
      <button type="button" class="btn btn-link p-0" @click="$emit('switch-tab', 'register')">
        Đăng ký ngay
      </button>
    </div>

    <!-- Tính năng nổi bật -->
    <ul class="list-group list-group-flush mt-4">
        <li class="list-group-item d-flex align-items-center">
            <span class="me-2 text-success">✔</span> Sản phẩm điện tử chính hãng, bảo hành đầy đủ
        </li>
        <li class="list-group-item d-flex align-items-center">
            <span class="me-2 text-success">✔</span> Giao hàng toàn quốc – thanh toán linh hoạt
        </li>
        <li class="list-group-item d-flex align-items-center">
            <span class="me-2 text-success">✔</span> Ưu đãi hấp dẫn mỗi tuần
        </li>
    </ul>

  </form>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { api } from "../../services/api";
import { useAuth } from "@/context/useAuth"; // ✅ Thêm dòng này
import './auth.css';

const email = ref("");
const matKhau = ref("");
const loading = ref(false);
const errorMessage = ref("");

const router = useRouter();
const { login } = useAuth(); // ✅ Gọi login từ context
const emit = defineEmits(["switch-tab", "loading"]);
emit("loading", true); // khi bắt đầu login
emit("loading", false); // khi kết thúc login

const handleLogin = async () => {
  errorMessage.value = "";
  loading.value = true;

  try {
    const res = await api.post("/auth/login", {
      email: email.value,
      matKhau: matKhau.value,
    });

    // ✅ Lưu token vào localStorage (nếu muốn dùng cho request backend)
    localStorage.setItem("token", res.token);
    localStorage.setItem("role", res.role);
    localStorage.setItem("maTaiKhoan", res.maTaiKhoan);

    // ✅ Cập nhật context user
    login({
      username: res.hoTen,
      role: res.role,
      maTaiKhoan: res.maTaiKhoan,
      gioiTinh: res.gioiTinh,
    });

    // ✅ Chuyển trang sau đăng nhập
    router.push(res.role === "ADMIN" ? "/admin" : "/");
  } catch (err) {
    errorMessage.value =
      err?.data?.message || "Đăng nhập thất bại. Vui lòng thử lại.";
  } finally {
    loading.value = false;
  }
};
</script>


<style scoped>
.auth-form {
  animation: fadeIn 0.4s ease;
}
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
