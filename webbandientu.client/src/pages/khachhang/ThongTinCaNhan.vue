<template>
  <Layout>
    <!-- Tổng quan -->
    <div class="card mb-4">
      <div class="card-body">
        <h5 class="card-title">Tổng quan</h5>
        <div class="row">
          <div class="col-md-8">
            <p><strong>Email:</strong> {{ originalInfo.email }}</p>
            <p><strong>Họ và tên:</strong> {{ originalInfo.hoTen }}</p>
            <p><strong>Số điện thoại:</strong> {{ originalInfo.dienThoai }}</p>
            <p><strong>Giới tính:</strong> {{ originalInfo.gioiTinh }}</p>
            <p><strong>Ngày sinh:</strong> {{ originalInfo.ngaySinh }}</p>
          </div>
          <div class="col-md-4 text-center">
            <img :src="fullImageUrl(originalInfo.anhDaiDien)" class="rounded-circle mb-2" width="100" height="100" />
          </div>
        </div>
      </div>
    </div>

    <!-- Cập nhật thông tin -->
    <div class="card mb-4">
      <div class="card-body">
        <h5 class="card-title">Cập nhật thông tin cá nhân</h5>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label>Họ tên</label>
            <input v-model="form.hoTen" class="form-control" />
          </div>
          <div class="col-md-6 mb-3">
            <label>Số điện thoại</label>
            <input v-model="form.dienThoai" class="form-control" />
          </div>
          <div class="col-md-6 mb-3">
            <label>Giới tính</label>
            <select v-model="form.gioiTinh" class="form-select">
              <option value="Nam">Nam</option>
              <option value="Nu">Nữ</option>
              <option value="Khac">Khác</option>
            </select>
          </div>
          <div class="col-md-6 mb-3">
            <label>Ngày sinh</label>
            <input v-model="form.ngaySinh" type="date" class="form-control" />
          </div>
          <div class="col-md-6 mb-3">
            <label>Ảnh đại diện</label>
            <input type="file" @change="handleAvatar" class="form-control" />
            <small class="text-muted">Vui lòng chọn ảnh nhỏ hơn 5MB</small>
          </div>
        </div>
        <button class="btn btn-primary" @click="saveInfo">Lưu thay đổi</button>
      </div>
    </div>

    <!-- Đổi mật khẩu -->
    <div class="card">
      <div class="card-body">
        <h5 class="card-title">Đổi mật khẩu</h5>
        <div class="row">
          <div class="col-md-4 mb-3">
            <label>Mật khẩu cũ</label>
            <input v-model="password.oldPassword" type="password" class="form-control" />
          </div>
          <div class="col-md-4 mb-3">
            <label>Mật khẩu mới</label>
            <input v-model="password.newPassword" type="password" class="form-control" />
          </div>
          <div class="col-md-4 mb-3">
            <label>Xác nhận mật khẩu mới</label>
            <input v-model="password.confirmPassword" type="password" class="form-control" />
          </div>
        </div>
        <button class="btn btn-warning" @click="changePassword">Đổi mật khẩu</button>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { useToast } from 'vue-toastification';
import Layout from '@/layouts/Layout.vue';

const toast = useToast();
const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080';

const originalInfo = ref({
  hoTen: '',
  dienThoai: '',
  gioiTinh: '',
  ngaySinh: '',
  email: '',
  anhDaiDien: ''
});

const form = ref({
  hoTen: '',
  dienThoai: '',
  gioiTinh: '',
  ngaySinh: ''
});

const avatarFile = ref(null);

const password = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

function fullImageUrl(path) {
  if (!path) return '';
  return `${API_BASE}/${path}`;
}

async function loadUserInfo() {
  try {
    const res = await axios.get('/api/user/info');
    const data = res.data;

    originalInfo.value = {
      hoTen: data.hoTen || '',
      dienThoai: data.dienThoai || '',
      gioiTinh: data.gioiTinh || '',
      ngaySinh: data.ngaySinh ? data.ngaySinh.substring(0, 10) : '',
      email: data.email || '',
      anhDaiDien: data.anhDaiDien || ''
    };

    form.value = {
      hoTen: data.hoTen || '',
      dienThoai: data.dienThoai || '',
      gioiTinh: data.gioiTinh || '',
      ngaySinh: data.ngaySinh ? data.ngaySinh.substring(0, 10) : ''
    };
  } catch (error) {
    toast.error("Không thể tải thông tin người dùng");
    console.error(error);
  }
}

function handleAvatar(e) {
  avatarFile.value = e.target.files[0];

  const formData = new FormData();
  formData.append('file', avatarFile.value);

  axios.post('/api/user/upload-avatar', formData)
    .then(res => {
      toast.success('Cập nhật ảnh thành công');
      originalInfo.value.anhDaiDien = res.data.path;
    })
    .catch(() => {
      toast.error('Lỗi khi upload ảnh đại diện');
    });
}

function saveInfo() {
  axios.post('/api/user/update', form.value) // 👉 Nếu bạn đã đổi trên BE từ PUT → POST
    .then(() => {
      toast.success('Cập nhật thông tin thành công');
      Object.assign(originalInfo.value, form.value);
    })
    .catch(() => {
      toast.error('Lỗi khi cập nhật thông tin');
    });
}

function changePassword() {
  const oldPass = password.value.oldPassword.trim();
  const newPass = password.value.newPassword.trim();
  const confirmPass = password.value.confirmPassword.trim();

  if (!oldPass || !newPass || !confirmPass) {
    toast.error("Vui lòng nhập đầy đủ các trường");
    return;
  }

  if (newPass !== confirmPass) {
    toast.error("Mật khẩu xác nhận không khớp");
    return;
  }

  axios.post('/api/user/change-password', {
    oldPassword: oldPass,
    newPassword: newPass
  })
    .then(() => {
      toast.success("Đổi mật khẩu thành công");
      password.value.oldPassword = '';
      password.value.newPassword = '';
      password.value.confirmPassword = '';
    })
    .catch(err => {
      toast.error(err.response?.data || "Lỗi khi đổi mật khẩu");
    });
}

onMounted(loadUserInfo);
</script>

<style scoped>
img.rounded-circle {
  object-fit: cover;
}
</style>
