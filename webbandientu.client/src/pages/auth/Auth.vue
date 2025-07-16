<template>

    <div class=" py-5 d-flex justify-content-center align-items-center min-vh-100 position-relative">
      
      <div class="card shadow-lg border-0 rounded-4 overflow-hidden" style="width: 100%; max-width: 500px;">
        <div class="bg-primary" style="height: 5px;"></div>
        <div class="card-body p-4">
          <h2 class="text-center fw-bold mb-3">{{ flipped ? 'Đăng ký' : 'Đăng nhập' }}</h2>
          <p class="text-center text-muted mb-2">{{ flipped ? 'Vui lòng nhập thông tin đăng ký' : 'Vui lòng nhập thông tin đăng nhập của bạn' }}</p>

          <!-- Flip container -->
          <div class="form-container position-relative" style="height: 560px;">
            <div :class="['form', { flipped }]" style="width: 100%; height: 100%;">
              <!-- Front: Login -->
              <div class="form-front position-absolute w-100 h-100">
                <transition name="fade">
                  <div 
                    v-if="successMessage" 
                    class="alert alert-success d-flex align-items-center px-3 py-2 rounded-3 shadow-sm mx-auto"
                    role="alert"
                    style="max-width: 400px;"
                  >
                    <i class="fa-solid fa-circle-check me-2 fs-5"></i>
                    <div class="flex-grow-1">{{ successMessage }}</div>
                  </div>
                </transition>
                <DangNhap />
                <div class="text-center mt-2">
                  <p class="m-0">
                    Bạn chưa có tài khoản?
                    <button type="button" @click="flipForm" class="btn btn-link custom-link p-0 align-baseline">Đăng ký ngay</button>
                  </p>
                </div>

              </div>

              <!-- Back: Register -->
              <div class="form-back position-absolute w-100 h-100">
                <DangKy />
                <div class="text-center mt-0">
                  <p class="m-0">
                    Bạn đã có tài khoản?
                    <button type="button" @click="flipForm" class="btn btn-link custom-link p-0 align-baseline">Đăng nhập ngay</button>
                  </p>
                </div>

              </div>
            </div>
          </div>

        </div>
      </div>
    </div>

</template>

<script setup>
import { ref, watchEffect, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import DangNhap from './DangNhap.vue';
import DangKy from './DangKy.vue';

const flipped = ref(false);
const route = useRoute();
const successMessage = ref("");

watchEffect(() => {
  const tab = route.query.tab;
  if (tab === 'register') {
    flipped.value = true;
  } else {
    flipped.value = false;
  }
});

onMounted(() => {
  if (route.query.successMessage) {
    successMessage.value = route.query.successMessage;

    // Auto hide sau 3 giây
    setTimeout(() => {
      successMessage.value = "";
    }, 5000);

  }
});


function flipForm() {
  flipped.value = !flipped.value;
}



</script>



<style scoped>
.form-container {
  perspective: 1000px;
}
.form {
  transition: transform 0.8s;
  transform-style: preserve-3d;
  position: relative;
  width: 100%;
  height: 100%;
}
.form.flipped {
  transform: rotateY(180deg);
}
.form-front, .form-back {
  backface-visibility: hidden;
  position: absolute;
  top: 0;
  left: 0;
}
.form-back {
  transform: rotateY(180deg);
}
.custom-link {
  text-decoration: none;
  position: relative;
  font-weight: 600;
}
.custom-link::after {
  content: "";
  position: absolute;
  left: 0;
  bottom: 0;
  width: 0%;
  height: 2px;
  background-color: #0d6efd;
  transition: width 0.3s;
}
.custom-link:hover::after {
  width: 100%;
}
.custom-link:hover {
  text-decoration: none;
  color: #0d6efd;
}


</style>
