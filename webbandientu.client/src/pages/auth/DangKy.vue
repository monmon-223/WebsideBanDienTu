<template>
  <form class="auth-form" @submit.prevent="handleRegister">
    <!-- Họ tên -->
    <div class="mb-3">
      <label class="form-label">Họ và tên</label>
      <input
        type="text"
        class="form-control"
        v-model="hoTen"
        placeholder="Nhập họ tên đầy đủ"
        required
      />
    </div>

    <!-- Email -->
    <div class="mb-3">
      <label class="form-label">Email</label>
      <input
        type="email"
        class="form-control"
        v-model="email"
        placeholder="Nhập email"
        required
      />
    </div>

    <!-- Mật khẩu -->
    <div class="mb-3">
      <label class="form-label">Mật khẩu</label>
      <input
        type="password"
        class="form-control"
        v-model="matKhau"
        placeholder="Nhập mật khẩu"
        required
      />
    </div>

    <!-- Số điện thoại -->
    <div class="mb-3">
      <label class="form-label">Số điện thoại</label>
      <input
        type="text"
        class="form-control"
        v-model="dienThoai"
        placeholder="Nhập số điện thoại"
      />
    </div>

    <!-- Giới tính -->
    <div class="mb-3">
      <label class="form-label">Giới tính</label>
      <select class="form-select" v-model="gioiTinh">
        <option value="Nam">Nam</option>
        <option value="Nữ">Nữ</option>
        <option value="Khác">Khác</option>
      </select>
    </div>

    <!-- Nút đăng ký -->
    <button type="submit" class="btn btn-success w-100" :disabled="loading">
      {{ loading ? "⏳ Đang đăng ký..." : "Đăng ký" }}
    </button>

    <!-- Thông báo lỗi -->
    <div v-if="errorMessage" class="alert alert-danger mt-3 text-center">
      ⚠️ {{ errorMessage }}
    </div>

    <!-- Gợi ý đăng nhập -->
    <div class="text-center mt-3">
      Đã có tài khoản?
      <button type="button" class="btn btn-link p-0" @click="$emit('switch-tab', 'login')">
        Đăng nhập ngay
      </button>
    </div>

    <!-- Tính năng -->
    <ul class="list-group list-group-flush mt-4">
      <li class="list-group-item d-flex align-items-center">
        <span class="me-2 text-success">✔</span> Nhận ưu đãi khi đăng ký mới
      </li>
      <li class="list-group-item d-flex align-items-center">
        <span class="me-2 text-success">✔</span> Theo dõi đơn hàng và quản lý tài khoản
      </li>
      <li class="list-group-item d-flex align-items-center">
        <span class="me-2 text-success">✔</span> Hỗ trợ 24/7 cho khách hàng thân thiết
      </li>
    </ul>
  </form>
</template>

<script setup>
import { ref } from "vue";
import { api } from "../../services/api";

const email = ref("");
const matKhau = ref("");
const hoTen = ref("");
const dienThoai = ref("");
const gioiTinh = ref("Nam");
const loading = ref(false);
const errorMessage = ref("");

const handleRegister = async () => {
  errorMessage.value = "";
  loading.value = true;
  try {
    await api.post("/auth/register", {
      email: email.value,
      matKhau: matKhau.value,
      hoTen: hoTen.value,
      dienThoai: dienThoai.value,
      gioiTinh: gioiTinh.value,
    });
    alert("🎉 Đăng ký thành công! Bạn có thể đăng nhập.");
  } catch (err) {
    errorMessage.value = err?.data || "Đăng ký thất bại.";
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
