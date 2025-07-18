<template>
  <div class="container py-5">
    <div class="card mx-auto shadow-lg rounded-4 border-0" style="max-width: 500px;">
      <!-- Tiêu đề -->
      <div
        class="card-header text-white text-center py-4 rounded-top-4"
        style="background: linear-gradient(135deg, #3b82f6 0%, #6366f1 100%);"
      >
        <!-- Icon từng bước -->
        <div v-if="step === 1" class="rounded-circle bg-white bg-opacity-25 d-flex align-items-center justify-content-center mx-auto mb-3" style="width: 80px; height: 80px;">
          <i class="fas fa-key fs-3 text-white"></i>
        </div>
        <div v-else-if="step === 2" class="rounded-circle bg-white bg-opacity-25 d-flex align-items-center justify-content-center mx-auto mb-3 animate__animated animate__pulse" style="width: 80px; height: 80px;">
          <i class="fas fa-mail-bulk fs-3 text-white"></i>
        </div>
        <div v-else-if="step === 3" class="rounded-circle bg-white bg-opacity-25 d-flex align-items-center justify-content-center mx-auto mb-3" style="width: 80px; height: 80px;">
          <i class="fas fa-lock fs-3 text-white"></i>
        </div>
        <div v-else-if="step === 4" class="rounded-circle bg-success-subtle d-flex align-items-center justify-content-center mx-auto mb-3" style="width: 80px; height: 80px;">
          <i class="fas fa-check-circle fs-3 text-success"></i>
        </div>

        <!-- Tiêu đề động -->
        <h2 class="h5 fw-bold mb-0">
          {{ step === 1 ? 'Quên mật khẩu' : step === 2 ? 'Xác minh OTP' : step === 3 ? 'Đặt lại mật khẩu' : 'Hoàn tất' }}
        </h2>
        <small class="opacity-75">
          {{
            step === 1
              ? 'Nhập email để nhận mã xác minh'
              : step === 2
              ? 'Nhập mã OTP gửi đến email của bạn'
              : step === 3
              ? 'Nhập mật khẩu mới để hoàn tất'
              : 'Bạn đã đặt lại mật khẩu thành công'
          }}
        </small>
      </div>


      <!-- Form nhập email -->
      <div class="card-body px-4">
        <form @submit.prevent="handleSendOtp" v-if="step === 1" style="min-height: 200px;">
          <div class="mb-3 mt-4">
            <label class="form-label mb-3">Địa chỉ email</label>
            <div class="input-group mb-4">
              <input type="email" class="form-control" v-model="email" required placeholder="your@email.com" />
              <span class="input-group-text"><i class="fas fa-envelope text-muted"></i></span>
            </div>
          </div>

          <button type="submit" class="btn btn-primary w-100" :disabled="loading">
            <span v-if="!loading">Gửi mã xác minh</span>
            <span v-else><i class="fas fa-spinner fa-spin me-2"></i>Đang gửi...</span>
          </button>

          <div class="text-center mt-3">
            <router-link to="/auth" class=" underline-hover text-decoration-none small text-primary">Quay lại đăng nhập</router-link>
          </div>
        </form>

        <!-- Form xác minh OTP -->
        <form @submit.prevent="handleVerifyOtp" v-if="step === 2">
          <label class="form-label">Nhập mã OTP gồm 6 chữ số:</label>
          <div class="d-flex justify-content-center gap-2 mb-3">
            <input
              v-for="(digit, index) in otpDigits"
              :key="index"
              v-model="otpDigits[index]"
              maxlength="1"
              type="text"
              class="form-control text-center otp-box"
              ref="otpRefs"
              :ref="el => otpRefs[index] = el"
              :class="{
                'otp-filled': otpDigits[index] !== '',
                'otp-empty': otpDigits[index] === ''
              }"
              @input="handleOtpInput(index, $event)"
              @keydown.backspace="handleBackspace(index, $event)"
              @paste="handlePaste"
            />
            

          </div>


          <div class="text-center small text-muted mb-3">
            <span v-if="countdown > 0">Bạn có thể gửi lại mã sau {{ countdown }} giây</span>
            <button v-else type="button" class="btn btn-link p-0 small" @click="handleResendOtp">Gửi lại mã</button>
          </div>

          <button type="submit" class="btn btn-primary w-100" :disabled="loading">
            <span v-if="!loading">Xác minh mã</span>
            <span v-else><i class="fas fa-spinner fa-spin me-2"></i>Đang xác minh...</span>
          </button>

          <div class="text-center mt-3">
            <button type="button" class="underline-hover border-0 bg-white btn-link small p-0" @click="step = 1">Thay đổi email</button>
          </div>

          <div class="pt-3 text-center text-muted small">
            <p class="mb-0">Mã OTP sẽ hết hạn sau 5 phút vì lý do bảo mật.</p>
          </div>
        </form>

        <!-- Form đặt lại mật khẩu -->
        <form @submit.prevent="handleResetPassword" v-if="step === 3">
          <div class="form-floating mb-3">
            <input type="password" v-model="newPassword" class="form-control" placeholder="Mật khẩu mới" required />
            <label>Mật khẩu mới</label>
          </div>

          <div class="form-floating mb-3">
            <input type="password" v-model="confirmPassword" class="form-control" placeholder="Xác nhận mật khẩu" required />
            <label>Xác nhận mật khẩu</label>
          </div>

          <button type="submit" class="btn btn-success w-100" :disabled="loading">
            <span v-if="!loading">Đặt lại mật khẩu</span>
            <span v-else><i class="fas fa-spinner fa-spin me-2"></i>Đang xử lý...</span>
          </button>

          <div class="text-center mt-3">
            <router-link to="/auth" class=" underline-hover text-decoration-none small text-success">Quay lại đăng nhập</router-link>
          </div>
        </form>

        <!-- Thông báo -->
        <div v-if="message" :class="['alert mt-1', messageType === 'success' ? 'alert-success' : 'alert-danger']">
          <i :class="messageType === 'success' ? 'fas fa-check-circle me-2' : 'fas fa-exclamation-circle me-2'"></i>
          {{ message }}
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
const handleBackspace = (index, event) => {
  if (event.key === "Backspace") {
    if (otpDigits.value[index] === "") {
      if (index > 0) {
        nextTick(() => {
          otpRefs.value[index - 1]?.focus();
        });
      }
    } else {
      // Nếu ô hiện tại có giá trị thì xoá
      otpDigits.value[index] = "";
    }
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
.otp-box {
  border: 2px solid #cfe2ff; /* Mặc định xanh dương nhạt */
  transition: border 0.2s, box-shadow 0.2s;
  width: 45px;
  height: 55px;
  font-size: 22px;
  border: 2px solid #e2e8f0;
  transition: all 0.3s;
}

.otp-box:focus {
  border-color: #372bdcb9 !important;        /* Đỏ khi focus */
  box-shadow: 0 0 0 0.2rem rgba(13, 110, 253, 0.25); /* Bóng xanh dương */
}

.otp-filled {
  border-color: #198754 !important; /* Xanh lá khi đã nhập */
}
.otp-filled:focus {
  border-color: #198754 !important; /* Xanh lá khi đã nhập */
}

.otp-empty {
  border-color: #cfe2ff; /* Xanh dương nhạt khi chưa nhập */
}
.btn {
  transition: all 0.3s ease-in-out;
  transform: scale(1);
}

.btn:hover {
  transform: scale(1.02);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
}
.underline-hover {
  position: relative;
  display: inline-block;
  color: #0d6efd;
  text-decoration: none;
  transition: color 0.3s ease;
}
.underline-hover {
  font-weight: 600; /* hoặc 700 cho bold */
}


.underline-hover::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: -2px;
  width: 0%;
  height: 2px;
  background-color: #0d6efd;
  transition: width 0.3s ease;
}

.underline-hover:hover::after {
  width: 100%;
}



</style>
