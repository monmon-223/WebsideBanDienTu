<template>
  <form @submit.prevent="handleLogin" class="p-4 bg-white rounded">
    <!-- Email -->
    <div class="form-floating mb-3">
      <input type="email" v-model="email" class="form-control" placeholder=" " required />
      <label>Email</label>
    </div>

    <!-- Mật khẩu -->
    <div class="form-floating mb-3 position-relative">
      <input
        :type="showPass ? 'text' : 'password'"
        v-model="password"
        class="form-control"
        placeholder=" "
        required
      />
      <label>Mật khẩu</label>
      <span
        class="position-absolute top-50 end-0 translate-middle-y me-3"
        @click="togglePassword"
        style="cursor: pointer;"
      >
        <i :class="showPass ? 'far fa-eye-slash' : 'far fa-eye'"></i>
      </span>
    </div>

    <!-- Ghi nhớ & Quên mật khẩu -->
    <div class="d-flex justify-content-between align-items-center mb-3">
      <div class="form-check">
        <input class="form-check-input" type="checkbox" id="remember" />
        <label class="form-check-label" for="remember">Ghi nhớ đăng nhập</label>
      </div>
      <router-link to="/quen-mat-khau" class="custom-link">Quên mật khẩu?</router-link>
    </div>

    <!-- Nút đăng nhập -->
    <button type="submit" class="btn btn-primary w-100 p-2" :disabled="loading">
      {{ loading ? "Đang đăng nhập..." : "Đăng nhập" }}
    </button>

    <!-- Chia cách -->
    <div class="position-relative text-gray-500 my-4">
      <hr class="m-0" />
      <div class="position-absolute top-50 start-50 translate-middle px-2 bg-white text-muted">
        Hoặc đăng nhập bằng
      </div>
    </div>

    <!-- Social -->
    <div class="text-center">
      <!-- Sửa lại không dùng slot nữa -->

      <GoogleSignInButton @success="loginWithGoogle" @error="loginWithGoogleError" />

<!--       
      <button type="button" class="btn btn-gg-fb flex-fill d-flex align-items-center justify-content-center" @click="loginWithFacebook">
        <img src="https://www.facebook.com/favicon.ico" alt="Facebook" style="height: 20px; margin-right: 8px;" />
        Facebook
      </button> -->
    </div>

    <!-- Lỗi -->
    <div v-if="errorMessage" class="alert alert-danger text-center mt-3 p-2">
      {{ errorMessage }}
    </div>
  </form>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '@/services/api'
import { useAuth } from '@/context/useAuth'
import { GoogleSignInButton } from 'vue3-google-signin'

const googleClientId = '12275791632-a6oa5h5ii1nas4ddam7rv64rm980b7bi.apps.googleusercontent.com'



const email = ref('')
const password = ref('')
const showPass = ref(false)
const loading = ref(false)
const errorMessage = ref('')
const router = useRouter()
const { login } = useAuth()

const togglePassword = () => {
  showPass.value = !showPass.value
}

const handleLogin = async () => {

  errorMessage.value = ''
  loading.value = true
  try {
    const res = await api.post('/auth/login', {
      email: email.value,
      matKhau: password.value,
    })

    localStorage.setItem('token', res.token)
    localStorage.setItem('role', res.role)
    localStorage.setItem('maTaiKhoan', res.maTaiKhoan)

    login({
      username: res.hoTen,
      role: res.role,
      maTaiKhoan: res.maTaiKhoan,
      gioiTinh: res.gioiTinh,
      anhDaiDien: res.anhDaiDien,
      email: res.email,
      soDienThoai: res.soDienThoai,
    })

    if (res.role === 'QuanTri' || res.role === 'NhanVien') {
      router.push('/admin').then(() => window.location.reload())
    } else {
      router.push('/').then(() => window.location.reload())
    }

  } catch (err) {
    errorMessage.value = err?.response?.data?.message || 'Đăng nhập thất bại. Vui lòng thử lại.'
  } finally {
    loading.value = false
  }
}

const loginWithGoogle = async (response) => {
  const credential = response.credential


  try {
    const res = await api.post('/auth/google', { credential })


    localStorage.setItem('token', res.token)
    localStorage.setItem('role', res.role)
    localStorage.setItem('maTaiKhoan', res.maTaiKhoan)

    login({
      username: res.hoTen,
      role: res.role,
      maTaiKhoan: res.maTaiKhoan,
      gioiTinh: res.gioiTinh,
      anhDaiDien: res.anhDaiDien,
      email: res.email,
      soDienThoai: res.soDienThoai,
    })

    if (res.role === 'QuanTri' || res.role === 'NhanVien') {
      router.push('/admin').then(() => window.location.reload())
    } else {
      router.push('/').then(() => window.location.reload())
    }

  } catch (err) {
    alert('Đăng nhập Google thất bại.')
  }
}

const loginWithGoogleError = () => {
  alert('Google login thất bại.')
}

// const loginWithFacebook = () => {
//   FB.login(async function (response) {
//     if (response.authResponse) {
//       const accessToken = response.authResponse.accessToken;

//       try {
//         const res = await api.post('/auth/facebook', { accessToken });

//         localStorage.setItem('token', res.token)
//         localStorage.setItem('role', res.role)
//         localStorage.setItem('maTaiKhoan', res.maTaiKhoan)

//         login({
//           username: res.hoTen,
//           role: res.role,
//           maTaiKhoan: res.maTaiKhoan,
//           gioiTinh: res.gioiTinh,
//           anhDaiDien: res.anhDaiDien,
//           email: res.email,
//           soDienThoai: res.soDienThoai,
//         })

//         router.push(res.role === 'QuanTri' ? '/admin' : '/').then(() => window.location.reload())
//       } catch (err) {
//         alert('Đăng nhập Facebook thất bại.')
//       }
//     } else {
//       alert('Bạn đã huỷ đăng nhập Facebook.')
//     }
//   }, { scope: 'email,public_profile' });
// }

</script>





<style scoped>
.custom-link {
  text-decoration: none;
  position: relative;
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
.position-relative{
  font-size: 0.9rem;
}
.btn-gg-fb{
  background-color: #ffffff;
  color: #28292b;
  border: 1px solid #ced4da;
  transition: background-color 0.3s, color 0.3s;
}
.btn-gg-fb:hover {
  background-color: #e9ecef95;
  color: #212529;
  border: 1px solid #ced4da;
}
.btn-gg-fb {
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fff;
  color: #28292b;
  border: 1px solid #ced4da;
  padding: 0.5rem 1rem;
  gap: 0.5rem;
  font-weight: 500;
  cursor: pointer;
}




</style>
