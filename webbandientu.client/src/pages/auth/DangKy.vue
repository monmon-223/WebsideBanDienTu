<template>
  <form @submit.prevent="handleRegister" class="p-4 bg-white rounded">
    <!-- Họ và tên -->
    <div class="form-floating mb-3">
      <input
        type="text"
        id="register-name"
        v-model="hoTen"
        class="form-control"
        placeholder="Họ và tên"
        required
      />
      <label for="register-name">Họ và tên</label>
    </div>

    <!-- Email -->
    <div class="form-floating mb-3">
      <input
        type="email"
        id="register-email"
        v-model="email"
        class="form-control"
        placeholder="Email"
        required
      />
      <label for="register-email">Email</label>
    </div>

    <!-- Mật khẩu -->
    <div class="form-floating mb-3 position-relative">
      <input
        :type="showPassword ? 'text' : 'password'"
        id="register-password"
        v-model="matKhau"
        class="form-control"
        placeholder="Mật khẩu"
        required
      />
      <label for="register-password">Mật khẩu</label>
      <i
        class="fa fa-eye toggle-password"
        @click="showPassword = !showPassword"
        style="position: absolute; top: 50%; right: 15px; transform: translateY(-50%); cursor: pointer;"
      ></i>
    </div>

    <!-- Xác nhận mật khẩu -->
    <div class="form-floating mb-3 position-relative">
      <input
        :type="showConfirmPassword ? 'text' : 'password'"
        id="confirm-password"
        v-model="confirmPassword"
        class="form-control"
        placeholder="Xác nhận mật khẩu"
        required
      />
      <label for="confirm-password">Xác nhận mật khẩu</label>
      <i
        class="fa fa-eye toggle-password"
        @click="showConfirmPassword = !showConfirmPassword"
        style="position: absolute; top: 50%; right: 15px; transform: translateY(-50%); cursor: pointer;"
      ></i>
    </div>

    <!-- Số điện thoại -->
    <div class="form-floating mb-3">
      <input
        type="tel"
        id="register-phone"
        v-model="dienThoai"
        class="form-control"
        placeholder="Số điện thoại"
        required
      />
      <label for="register-phone">Số điện thoại</label>
    </div>

    <!-- Giới tính -->
    <div class="mb-3">
      <label class="form-label d-block">Giới tính</label>
      <div class="form-check form-check-inline">
        <input class="form-check-input" type="radio" v-model="gioiTinh" id="male" value="Nam" />
        <label class="form-check-label" for="male">Nam</label>
      </div>
      <div class="form-check form-check-inline">
        <input class="form-check-input" type="radio" v-model="gioiTinh" id="female" value="Nữ" />
        <label class="form-check-label" for="female">Nữ</label>
      </div>
      <div class="form-check form-check-inline">
        <input class="form-check-input" type="radio" v-model="gioiTinh" id="other" value="Khác" />
        <label class="form-check-label" for="other">Khác</label>
      </div>
    </div>

    <!-- Error -->
    <div v-if="errorMessage" class="alert alert-danger text-center p-2">
      {{ errorMessage }}
    </div>

    <!-- Button -->
    <button type="submit" class="btn btn-primary w-100 p-2" :disabled="loading">
      {{ loading ? "Đang đăng ký..." : "Đăng ký" }}
    </button>
  </form>
</template>

<script setup>
import { ref } from "vue";
import { api } from "../../services/api";
import { useToast } from "vue-toastification";

const toast = useToast();


const email = ref("");
const matKhau = ref("");
const hoTen = ref("");
const dienThoai = ref("");
const gioiTinh = ref("Nam");
const confirmPassword = ref("");

const showPassword = ref(false);
const showConfirmPassword = ref(false);

const loading = ref(false);
const errorMessage = ref("");

const handleRegister = async () => {
  errorMessage.value = "";

  if (matKhau.value !== confirmPassword.value) {
    errorMessage.value = "Mật khẩu xác nhận không khớp.";
    return;
  }

  loading.value = true;
  try {
    await api.post("/auth/register", {
      email: email.value,
      matKhau: matKhau.value,
      hoTen: hoTen.value,
      dienThoai: dienThoai.value,
      gioiTinh: gioiTinh.value,
    });


    toast.success("🎉 Đăng ký thành công! Bạn có thể đăng nhập ngay bây giờ.");
    router.push({ path: '/auth', query: { tab: 'login' } });


    email.value = "";
    matKhau.value = "";
    hoTen.value = "";
    dienThoai.value = "";
    gioiTinh.value = "Nam";
    confirmPassword.value = "";
  } catch (err) {
    errorMessage.value = err?.data?.message || "Đăng ký thất bại.";
  } finally {
    loading.value = false;
  }
};
</script>
