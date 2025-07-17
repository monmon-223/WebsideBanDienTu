<template>
  <div class="container">
    <div class="card shadow-lg w-100 mt-5 mb-5 bg-white rounded-4 mx-auto border-0" style="max-width: 500px;">
      <div
        class="card-header text-white text-center bg-gradient-primary py-4 rounded-top-4"
        style="background: linear-gradient(135deg, #3b82f6 0%, #6366f1 100%);"
      >
        <h2 class="h4 fw-bold mb-1">{{ headerTitle }}</h2>
        <p class="mb-0 pt-2 medium" style="color: rgba(255, 255, 255, 0.8); font-weight: 400;">
          {{ headerSubtitle }}
        </p>
      </div>
      

      <!-- icon -->
      <!-- Icon thay đổi theo bước -->
      <div v-if="step === 1 || step === 3" class="rounded-circle d-flex align-items-center justify-content-center mx-auto mt-4 mb-3"
          style="width: 80px; height: 80px; background-color: #e8f0fe;">
        <!-- Step 1: Nhập email -->
        <svg  xmlns="http://www.w3.org/2000/svg" class="text-primary" fill="none" viewBox="0 0 24 24" stroke="currentColor" style="width: 40px; height: 40px;">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
        </svg>

      </div>

      <div v-if="step === 2" class="rounded-circle bg-success bg-opacity-10 d-flex align-items-center mt-4 mb-2 justify-content-center mx-auto " style="width: 80px; height: 80px;">
          <i class="fas fa-envelope text-success fs-3"></i>
      </div>
      
      <div class="card-body">
        <!-- Step 1 -->
        <form @submit.prevent="handleSendOtp" v-if="step === 1">
          <div class="form-floating mb-4">
            <input type="email" v-model="email" class="form-control" placeholder=" " required />
            <label>Email</label>
          </div>
          <button type="submit" class="btn text-white w-100" :disabled="loading" style="background: linear-gradient(135deg, #3b82f6 0%, #6366f1 100%);">
            <i v-if="loading" class="fas fa-spinner fa-spin me-2"></i>
            {{ loading ? "Đang gửi OTP..." : "Gửi OTP" }}
          </button>
        </form>

        <!-- Step 2 -->
        <form @submit.prevent="handleVerifyOtp" v-if="step === 2">
          <div class="mb-3 d-flex justify-content-between otp-inputs">
            <input v-for="(digit, index) in otpDigits" :key="index" ref="otpRefs" type="text" class="form-control text-center border-2"
              maxlength="1" v-model="otpDigits[index]" @input="handleOtpInput(index, $event)" />
          </div>

          <!-- Timer hoặc nút gửi lại -->
          <div class="mb-3 text-center">
            <span v-if="countdown > 0" class="text-muted small">Bạn có thể gửi lại OTP sau {{ countdown }} giây</span>
            <button v-else type="button" class="btn btn-link p-0 custom-link small" @click="handleResendOtp">Gửi lại OTP</button>
          </div>

          <button type="submit" class="btn btn-primary w-100" :disabled="loading" style="background: linear-gradient(135deg, #3b82f6 0%, #6366f1 100%);">
            <i v-if="loading" class="fas fa-spinner fa-spin me-2"></i>
            {{ loading ? "Đang xác minh..." : "Xác minh OTP" }}
          </button>
          <div class=" pt-3 text-center text-muted small">
            <p class="mb-0">Vì lý do bảo mật, mã OTP này sẽ hết hạn sau 5 phút.</p>
          </div>
        </form>

        <!-- Step 3 -->
        <form @submit.prevent="handleResetPassword" v-if="step === 3">
          <div class="form-floating mb-3">
            <input type="password" v-model="newPassword" class="form-control" placeholder=" " required />
            <label>Mật khẩu mới</label>
          </div>
          <div class="form-floating mb-3">
            <input type="password" v-model="confirmPassword" class="form-control" placeholder=" " required />
            <label>Xác nhận mật khẩu mới</label>
          </div>
          <button type="submit" class="btn btn-success w-100" :disabled="loading" style="background: linear-gradient(135deg, #3b82f6 0%, #6366f1 100%);">
            <i v-if="loading" class="fas fa-spinner fa-spin me-2"></i>
            {{ loading ? "Đang đặt lại..." : "Đặt lại mật khẩu" }}
          </button>
        </form>

        <!-- Alert -->
        <div v-if="message" :class="['alert-custom ', alertTypeClass, 'd-flex', 'align-items-start', 'p-3', 'mt-3']" role="alert" style="margin-right: 30px; margin-left: 30px;">
          <i :class="iconClass" class="flex-shrink-0 fs-5"></i>
          <div class="ms-3">
            <h6 :class="['fw-semibold', textColorClass, 'mb-1']">{{ alertTitle }}</h6>
            <p :class="[textColorClass, 'mb-0', 'small']">{{ message }}</p>
          </div>
        </div>

        <div class="mt-3 mb-3 text-center">
          <router-link to="/auth" class="custom-link">Quay lại đăng nhập</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue';
import { api } from "../../services/api";
import { useRouter } from 'vue-router';

const email = ref("");
const otpDigits = ref(["", "", "", "", "", ""]);
const newPassword = ref("");
const confirmPassword = ref("");
const step = ref(1);
const loading = ref(false);
const message = ref("");
const messageType = ref("");
const countdown = ref(60);
let countdownInterval = null;

const otpRefs = ref([]);

const router = useRouter();

const alertTitle = computed(() => messageType.value === "success" ? "Thành công!" : "Lỗi!");
const alertTypeClass = computed(() => messageType.value === "success" ? "alert-success-custom" : "alert-error-custom");
const iconClass = computed(() => messageType.value === "success" ? "fa-solid fa-circle-check icon-success" : "fa-solid fa-circle-xmark icon-error");
const textColorClass = computed(() => messageType.value === "success" ? "text-success-custom" : "text-error-custom");

const headerTitle = computed(() => {
  if (step.value === 1) return "Quên mật khẩu";
  if (step.value === 2) return "Xác minh OTP";
  if (step.value === 3) return "Đặt lại mật khẩu";
  return "Quên mật khẩu";
});

const headerSubtitle = computed(() => {
  if (step.value === 1) return "Nhập email để lấy lại mật khẩu";
  if (step.value === 2) return "Nhập mã OTP gửi đến email của bạn";
  if (step.value === 3) return "Nhập mật khẩu mới để hoàn tất";
  return "";
});

const startCountdown = () => {
  countdown.value = 60;
  clearInterval(countdownInterval);
  countdownInterval = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--;
    } else {
      clearInterval(countdownInterval);
    }
  }, 1000);
};

const handleOtpInput = (index, event) => {
  const value = event.target.value;
  if (/^\d$/.test(value) && index < otpDigits.value.length - 1) {
    nextTick(() => {
      otpRefs.value[index + 1]?.focus();
    });
  }
};

const handleSendOtp = async () => {
  message.value = "";
  loading.value = true;
  try {
    await api.post("/auth/send-otp-quen-mk", { email: email.value });
    messageType.value = "success";
    message.value = "Chúng tôi đã gửi mã OTP đến email của bạn. Vui lòng kiểm tra hộp thư.";
    step.value = 2;
    startCountdown();
  } catch (err) {
    messageType.value = "error";
    message.value = err?.data?.message || "Không thể gửi OTP.";
  } finally {
    loading.value = false;
  }
};

const handleVerifyOtp = async () => {
  const otp = otpDigits.value.join("");
  if (otp.length < 6) {
    messageType.value = "error";
    message.value = "Vui lòng nhập đầy đủ 6 số OTP.";
    return;
  }

  message.value = "";
  loading.value = true;
  try {
    await api.post("/auth/verify-otp-quen-mk", { email: email.value, otp });
    messageType.value = "success";
    message.value = "Xác minh OTP thành công, hãy đặt lại mật khẩu.";
    step.value = 3;
    clearInterval(countdownInterval);
  } catch (err) {
    messageType.value = "error";
    message.value = err?.data?.message || "OTP không đúng hoặc đã hết hạn.";
  } finally {
    loading.value = false;
  }
};

const handleResendOtp = async () => {
  await handleSendOtp();
};

const handleResetPassword = async () => {
  if (newPassword.value !== confirmPassword.value) {
    messageType.value = "error";
    message.value = "Mật khẩu xác nhận không khớp.";
    return;
  }
  loading.value = true;
  try {
    await api.post("/auth/reset-password-quen-mk", {
      email: email.value,
      otp: otpDigits.value.join(""),
      newPassword: newPassword.value,
    });
    messageType.value = "success";
    message.value = "Đặt lại mật khẩu thành công. Vui lòng đăng nhập lại.";

    router.push({ path: '/auth', query: { successMessage: "Đặt lại mật khẩu thành công." } });

    otpDigits.value = ["", "", "", "", "", ""];
    newPassword.value = "";
    confirmPassword.value = "";
    step.value = 1;
  } catch (err) {
    messageType.value = "error";
    message.value = err?.data?.message || "Không thể đặt lại mật khẩu.";
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
form{
  padding-right: 30px;
  padding-left: 30px;
}
.otp-inputs {
  display: flex;
  justify-content: center; /* ⭐ căn giữa theo chiều ngang */
  gap: 4px;                /* khoảng cách giữa các ô */
  text-align: center;
  width: 80%;            /* hoặc max-width: 300px nếu muốn cố định */
  margin: 0 auto;        /* ⭐ nếu cần căn giữa container chính */
}

.otp-inputs input {
  width: 42px;
  height: 48px;
  font-size: 20px;
  border-width: 2px;
  border-color: #c4c5c8; /* Màu xám nhạt */
}

.otp-inputs input {
  width: 40px;
  height: 45px;
  margin-right: 5px;
  font-size: 20px;
}
.otp-inputs input:focus {
  border-color: #5a94f1; /* Màu xanh dương */
  
}

.overlay-loading {
  position: fixed;
  top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(255, 255, 255, 0.5);
  display: flex; align-items: center; justify-content: center;
  z-index: 9999;
}
.custom-link { text-decoration: none; position: relative; }
.custom-link::after { content: ""; position: absolute; left: 0; bottom: 0; width: 0%; height: 2px; background-color: #0d6efd; transition: width 0.3s; }
.custom-link:hover::after { width: 100%; }
.custom-link:hover { color: #0d6efd; }
.btn { font-weight: 600; border-radius: 6px; padding: 12px 20px; font-size: 16px; }
.alert-custom { border-radius: 8px; padding-right: 30px;
  padding-left: 30px;}
.alert-success-custom { background-color: #f0fdf4; border: 1px solid #bbf7d0; }
.alert-error-custom { background-color: #fef2f2; border: 1px solid #fecaca; }
.icon-success { color: #22c55e; }
.icon-error { color: #ef4444; }
.text-success-custom { color: #16a34a; }
.text-error-custom { color: #dc2626; }
.fw-semibold { font-weight: 600; }
.text-sm { font-size: 0.95rem; }
</style>
