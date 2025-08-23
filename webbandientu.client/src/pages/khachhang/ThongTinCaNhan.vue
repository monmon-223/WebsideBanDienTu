<template>
  <div class="container my-5">
    <div class="row">
      <!-- Cột trái: Avatar & info -->
      <div class="col-md-3 text-center">
        <div class="card shadow border-0 p-3 ">
          <img :src="fullImageUrl(originalInfo.anhDaiDien || 'uploads/img/avatar/avata-mac-dinh.png')"
            class="rounded-circle m-auto mb-4 mt-2 border border-primary shadow" width="130" height="130"
            style="object-fit: cover; border-width: 3px !important; box-shadow: 0 0 0 4px rgba(13,110,253,0.5);" />
          <h5>{{ originalInfo.hoTen }}</h5>
          <p class="text-muted mb-1">{{ originalInfo.email }}</p>
          <p class="text-muted mb-1">{{ originalInfo.dienThoai }}</p>
          <p class="text-muted">{{ formatGioiTinh(originalInfo.gioiTinh) }}</p>
          <button class="btn btn-outline-primary mt-2" @click="openEditModal">
            <i class="fas fa-edit me-1"></i> Cập nhật thông tin
          </button>
        </div>
      </div>

      <!-- Cột phải: Tabs -->
      <div class="col-md-9">
        <div class="card shadow border-0 p-3">

          <div class="border-bottom mb-3">
            <ul class="nav" id="profileTabs" role="tablist">
              <li class="nav-item" role="presentation">
                <button class="nav-link d-flex align-items-center fw-semibold px-4 py-2 text-sm border-0" :class="[
                  activeTab === 'profile'
                    ? 'border-bottom border-2 border-primary text-primary'
                    : 'border-0 text-muted',
                  'tab-hover'
                ]" @click="activeTab = 'profile'">
                  <i class="fas fa-user-circle me-1 p-2"></i> Hồ sơ
                </button>
              </li>
              <li class="nav-item" role="presentation">
                <button class="nav-link d-flex align-items-center px-4 fw-semibold py-2 text-sm border-0" :class="[
                  activeTab === 'security'
                    ? 'border-bottom border-2 border-primary text-primary'
                    : 'border-0 text-muted',
                  'tab-hover'
                ]" @click="activeTab = 'security'">
                  <i class="fas fa-lock me-1 p-2"></i> Bảo mật
                </button>
              </li>
              <li class="nav-item" role="presentation">
                <button class="nav-link d-flex align-items-center px-4 py-2 fw-semibold text-sm border-0" :class="[
                  activeTab === 'settings'
                    ? 'border-bottom border-2 border-primary text-primary'
                    : 'border-0 text-muted',
                  'tab-hover'
                ]" @click="activeTab = 'settings'">
                  <i class="fas fa-cog me-1 p-2"></i> Cài đặt
                </button>
              </li>
            </ul>
          </div>



          <div class="tab-content">
            <!-- Hồ sơ -->
            <div v-show="activeTab === 'profile'">
              <h6 class="border-bottom pb-2 mb-3">Thông tin liên hệ</h6>
              <div class="row mb-3">
                <div class="col-md-6">
                  <p class="mb-1"><small class="text-muted">Email</small></p>
                  <p>{{ originalInfo.email }}</p>
                </div>
                <div class="col-md-6">
                  <p class="mb-1"><small class="text-muted">Số điện thoại</small></p>
                  <p>{{ originalInfo.dienThoai }}</p>
                </div>
              </div>

              <h6 class="border-bottom pb-2 mb-3">Chi tiết hồ sơ</h6>
              <div class="row mb-3">
                <div class="col-md-6">
                  <p class="mb-1"><small class="text-muted">Họ và tên</small></p>
                  <p>{{ originalInfo.hoTen }}</p>
                </div>
                <div class="col-md-6">
                  <p class="mb-1"><small class="text-muted">Giới tính</small></p>
                  <p>{{ formatGioiTinh(originalInfo.gioiTinh) }}</p>
                </div>
                <div class="col-md-6">
                  <p class="mb-1"><small class="text-muted">Ngày sinh</small></p>
                  <p>{{ originalInfo.ngaySinh }}</p>
                </div>
              </div>

              <h6 class="border-bottom pb-2 mb-3">Người giới thiệu</h6>
              <div class="row mb-3">
                <div class="col-md-8">
                  <p class="mb-1"><small class="text-muted">Email người giới thiệu</small></p>

                  <!-- Chưa nhập: cho phép nhập & xác nhận -->
                  <div v-if="!originalInfo.nguoiGioiThieuDaNhap" class="input-group">
                    <input
                      v-model="referralEmail"
                      type="email"
                      class="form-control"
                      placeholder="Nhập email người giới thiệu"
                      :disabled="applyingReferral"
                      @keyup.enter="applyReferral"
                    />
                    <button
                      class="btn btn-outline-success"
                      @click="applyReferral"
                      :disabled="applyingReferral"
                    >
                      <span v-if="applyingReferral" class="spinner-border spinner-border-sm me-2"></span>
                      {{ applyingReferral ? 'Đang xử lý...' : 'Xác nhận' }}
                    </button>
                  </div>

                  <!-- Đã nhập: hiển thị email (readonly) & khóa -->
                  <div v-else class="input-group">
                    <input
                      :value="originalInfo.emailNguoiGioiThieu || referralEmail"
                      type="email"
                      class="form-control"
                      disabled
                    />
                    <button class="btn btn-outline-secondary" disabled>Đã khóa</button>
                  </div>

                  <!-- Thông báo -->
                  <div v-if="referralNotice" class="mt-2" :class="['alert', `alert-${referralNoticeType}`]">
                    {{ referralNotice }}
                  </div>

                  <small v-if="originalInfo.nguoiGioiThieuDaNhap" class="text-success d-block mt-1">
                    Bạn đã nhập người giới thiệu: <strong>{{ originalInfo.emailNguoiGioiThieu }}</strong>
                  </small>
                </div>
              </div>




              <h6 class="border-bottom pb-2 mb-3">Ghi chú</h6>
              <p class="text-muted">
                Đây là hồ sơ chi tiết của bạn. Hãy cập nhật thông tin đầy đủ để sử dụng các tính năng tốt nhất.
              </p>
            </div>

            <!-- Bảo mật -->
            <div v-show="activeTab === 'security'">
              <h6>Đổi mật khẩu</h6>
              <button class="btn btn-warning mt-2" @click="openPasswordModal">
                <i class="fas fa-key me-1"></i> Đổi mật khẩu
              </button>
            </div>

            <!-- Cài đặt -->
            <div v-show="activeTab === 'settings'">
              <p class="text-muted">Chức năng cài đặt (ví dụ: thông báo, ngôn ngữ...) sẽ được bổ sung tại đây.</p>
            </div>

            <!-- <div v-show="activeTab === 'settings'">
              <h6 class="border-bottom pb-2 mb-3">Thông báo</h6>
              <div class="form-check form-switch mb-2">
                <input class="form-check-input" type="checkbox" id="notifyEmail" v-model="settings.notifyEmail">
                <label class="form-check-label" for="notifyEmail">Nhận thông báo qua Email</label>
              </div>
              <div class="form-check form-switch mb-4">
                <input class="form-check-input" type="checkbox" id="notifySMS" v-model="settings.notifySMS">
                <label class="form-check-label" for="notifySMS">Nhận thông báo qua SMS</label>
              </div>

              <h6 class="border-bottom pb-2 mb-3">Ngôn ngữ</h6>
              <select class="form-select w-auto mb-4" v-model="settings.language">
                <option value="vi">Tiếng Việt</option>
                <option value="en">English</option>
              </select>

              <h6 class="border-bottom pb-2 mb-3">Chủ đề</h6>
              <select class="form-select w-auto mb-4" v-model="settings.theme">
                <option value="light">Sáng</option>
                <option value="dark">Tối</option>
              </select>

              <h6 class="border-bottom pb-2 mb-3">Phiên hoạt động</h6>
              <p class="text-muted">Thiết bị hiện tại: Windows 10 - Chrome</p>
              <button class="btn btn-outline-danger btn-sm" @click="logoutOtherSessions">
                Đăng xuất tất cả các thiết bị khác
              </button>
            </div> -->

          </div>
        </div>
      </div>
    </div>

    <!-- Modal Cập nhật thông tin -->
    <div class="modal fade" id="editInfoModal" tabindex="-1" style="z-index: 999999999;" aria-hidden="true">
      <div class="modal-dialog modal-lg">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Cập nhật thông tin cá nhân</h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <div class="modal-body">
            <div class="row">
              <div class="col-md-6 mb-3">
                <label>Họ tên</label>
                <input v-model="form.hoTen" class="form-control" placeholder="Nhập họ tên" />
              </div>
              <div class="col-md-6 mb-3">
                <label>Số điện thoại</label>
                <input v-model="form.dienThoai" class="form-control" placeholder="Nhập số điện thoại" />
              </div>
              <div class="col-md-6 mb-3">
                <label>Giới tính</label>
                <select v-model="form.gioiTinh" class="form-select">
                  <option value="">-- Chọn giới tính --</option>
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
                <div v-if="avatarPreview" class="mt-2 text-center">
                  <img :src="avatarPreview" alt="Preview" class="rounded-circle shadow" width="100" height="100"
                    style="object-fit: cover;" />
                </div>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
            <button class="btn btn-success" @click="saveInfo">
              <i class="fas fa-save me-1"></i> Lưu
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal Đổi mật khẩu -->
    <div class="modal fade" id="passwordModal" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Đổi mật khẩu</h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <div class="modal-body">
            <div class="mb-3">
              <label>Mật khẩu cũ</label>
              <input v-model="password.oldPassword" type="password" class="form-control"
                placeholder="Nhập mật khẩu cũ" />
            </div>
            <div class="mb-3">
              <label>Mật khẩu mới</label>
              <input v-model="password.newPassword" type="password" class="form-control"
                placeholder="Nhập mật khẩu mới" />
            </div>
            <div class="mb-3">
              <label>Xác nhận mật khẩu mới</label>
              <input v-model="password.confirmPassword" type="password" class="form-control"
                placeholder="Xác nhận mật khẩu mới" />
            </div>
            <div class="text-end">
              <a href="/quen-mat-khau" class="text-decoration-none text-primary">Quên mật khẩu?</a>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
            <button class="btn btn-success" @click="changePassword">
              <i class="fas fa-check me-1"></i> Xác nhận
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useToast } from 'vue-toastification';
import { api } from '../../services/api';

const toast = useToast();
const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080';
const activeTab = ref('profile');
const referralEmail = ref("");
const applyingReferral = ref(false);               //  trạng thái đang xử lý
const referralNotice = ref("");                    // nội dung alert
const referralNoticeType = ref("success");     

const originalInfo = ref({
  hoTen: '',
  dienThoai: '',
  gioiTinh: '',
  ngaySinh: '',
  email: '',
  anhDaiDien: '',
  maTaiKhoan: '',
  role: '',
  nguoiGioiThieuDaNhap: false,     
  emailNguoiGioiThieu: ''       
});

const form = ref({});
const avatarFile = ref(null);
const avatarPreview = ref('');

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
    const data = await api.get('/user/info');
    originalInfo.value = {
      hoTen: data.hoTen || '',
      dienThoai: data.dienThoai || '',
      gioiTinh: data.gioiTinh || '',
      ngaySinh: data.ngaySinh ? data.ngaySinh.substring(0, 10) : '',
      email: data.email || '',
      anhDaiDien: data.anhDaiDien || '',
      maTaiKhoan: data.maTaiKhoan || '',
      role: data.role || 'KhachHang',
      nguoiGioiThieuDaNhap: !!data.nguoiGioiThieuDaNhap,
      emailNguoiGioiThieu: data.emailNguoiGioiThieu || ''
    };
    form.value = { ...originalInfo.value };
    avatarPreview.value = fullImageUrl(data.anhDaiDien || '');
    referralEmail.value = originalInfo.value.emailNguoiGioiThieu || '';

    // 🌟 Lưu vào localStorage
    localStorage.setItem("user", JSON.stringify({
      username: originalInfo.value.hoTen,
      email: originalInfo.value.email,
      soDienThoai: originalInfo.value.dienThoai,
      gioiTinh: originalInfo.value.gioiTinh,
      maTaiKhoan: originalInfo.value.maTaiKhoan,
      role: originalInfo.value.role,
      anhDaiDien: originalInfo.value.anhDaiDien
    }));
  } catch (error) {
    toast.error("Không thể tải thông tin người dùng");
  }
}

function handleAvatar(e) {
  const file = e.target.files[0];
  if (!file) return;
  avatarFile.value = file;
  avatarPreview.value = URL.createObjectURL(file);
}

async function applyReferral() {
  if (applyingReferral.value) return; // 👈 chặn double click
  referralNotice.value = "";
  referralNoticeType.value = "info";

  const email = (referralEmail.value || "").trim();
  if (!email) {
    referralNotice.value = "Vui lòng nhập email người giới thiệu";
    referralNoticeType.value = "warning";
    toast.error("Vui lòng nhập email người giới thiệu");
    return;
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email)) {
    referralNotice.value = "Email người giới thiệu không hợp lệ";
    referralNoticeType.value = "warning";
    toast.error("Email người giới thiệu không hợp lệ");
    return;
  }

  applyingReferral.value = true;
  try {
    const res = await api.post("/user/referral/apply", { referralEmail: email });

    const msgOk = res?.message || res?.data?.message || "Áp dụng người giới thiệu thành công";
    const code  = res?.voucherCode || res?.data?.voucherCode;
    const amount = res?.discountAmount || res?.data?.discountAmount;
    const expires = res?.expiresAt || res?.data?.expiresAt;

    // Cập nhật UI: khóa input + lưu email
    originalInfo.value.nguoiGioiThieuDaNhap = true;
    originalInfo.value.emailNguoiGioiThieu = email;

    // Thông báo
    let detail = msgOk;
    if (code) {
      const vnd = new Intl.NumberFormat('vi-VN').format(amount || 0);
      detail += ` — Voucher (giảm ${vnd}đ, HSD: ${expires})`;
    }
    referralNotice.value = detail;
    referralNoticeType.value = "success";
    toast.success(detail);
  } catch (err) {
    const msg = err?.response?.data?.error || err?.message || "Lỗi áp dụng giới thiệu";
    referralNotice.value = msg;
    referralNoticeType.value = "danger";
    toast.error(msg);
  } finally {
    applyingReferral.value = false;
  }
}


async function saveInfo() {

  try {
    // ✅ Kiểm tra trước
    if (!validateForm()) return;

    // Upload avatar nếu có
    if (avatarFile.value) {
      const res = await api.uploadFile('/user/upload-avatar', avatarFile.value);
      form.value.anhDaiDien = res.path;
    }

    // Gửi dữ liệu cập nhật
    await api.put('/user/update', form.value);

    // Gọi lại API lấy thông tin chính xác từ server
    const updatedUser = await api.get('/user/info');

    originalInfo.value = {
      hoTen: updatedUser.hoTen || '',
      dienThoai: updatedUser.dienThoai || '',
      gioiTinh: updatedUser.gioiTinh || '',
      ngaySinh: updatedUser.ngaySinh ? updatedUser.ngaySinh.substring(0, 10) : '',
      email: updatedUser.email || '',
      anhDaiDien: updatedUser.anhDaiDien || '',
      maTaiKhoan: updatedUser.maTaiKhoan || '',
      role: updatedUser.role || 'KhachHang',
      
    };

    // Lưu lại localStorage
    localStorage.setItem("user", JSON.stringify({
      username: originalInfo.value.hoTen,
      email: originalInfo.value.email,
      soDienThoai: originalInfo.value.dienThoai,
      gioiTinh: originalInfo.value.gioiTinh,
      maTaiKhoan: originalInfo.value.maTaiKhoan,
      role: originalInfo.value.role,
      anhDaiDien: originalInfo.value.anhDaiDien
    }));

    toast.success('Cập nhật thành công');

    const modal = bootstrap.Modal.getInstance(document.getElementById('editInfoModal'));
    modal.hide();

    setTimeout(() => window.location.reload(), 200);

  } catch (error) {
    toast.error('Lỗi khi cập nhật');
  }
}

function validateForm() {
  const hoTen = form.value.hoTen?.trim() || '';
  const dienThoai = form.value.dienThoai?.trim() || '';
  const gioiTinh = form.value.gioiTinh?.trim() || '';
  const ngaySinh = form.value.ngaySinh?.trim() || '';
  const email = originalInfo.value.email?.trim() || '';
  const anh = form.value.anhDaiDien?.trim() || avatarFile.value;

const sdtRegex = /^0[123456789][0-9]{8}$/; // chỉ cần 1 lần, không có dấu |

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  const gioiTinhOptions = ['Nam', 'Nu', 'Khac'];

  if (!hoTen || hoTen.length < 2 || hoTen.length > 50) {
    toast.error("Họ tên phải từ 2-50 ký tự");
    return false;
  }

  if (!dienThoai || !sdtRegex.test(dienThoai)) {
    toast.error("Số điện thoại không hợp lệ");
    return false;
  }

  if (!gioiTinh || !gioiTinhOptions.includes(gioiTinh)) {
    toast.error("Vui lòng chọn giới tính hợp lệ");
    return false;
  }

  if (!ngaySinh) {
    toast.error("Vui lòng nhập ngày sinh");
    return false;
  }

  if (!email || !emailRegex.test(email)) {
    toast.error("Email không hợp lệ");
    return false;
  }

  // if (!anh) {
  //   toast.error("Vui lòng chọn ảnh đại diện");
  //   return false;
  // }

  return true;
}

function changePassword() {
  const oldPass = password.value.oldPassword.trim();
  const newPass = password.value.newPassword.trim();
  const confirmPass = password.value.confirmPassword.trim();
  if (!oldPass || !newPass || !confirmPass) {
    toast.error("Vui lòng nhập đầy đủ");
    return;
  }
  if (newPass !== confirmPass) {
    toast.error("Mật khẩu xác nhận không khớp");
    return;
  }
  api.post('/user/change-password', { oldPassword: oldPass, newPassword: newPass })
    .then(() => {
      toast.success("Đổi mật khẩu thành công");
      password.value.oldPassword = '';
      password.value.newPassword = '';
      password.value.confirmPassword = '';
      const modal = bootstrap.Modal.getInstance(document.getElementById('passwordModal'));
      modal.hide();
    })
    .catch(err => {
      toast.error(err.data || "Lỗi đổi mật khẩu");
    });
}

function openEditModal() {
  avatarPreview.value = form.value.anhDaiDien ? fullImageUrl(form.value.anhDaiDien) : '';
  const modal = new bootstrap.Modal(document.getElementById('editInfoModal'));
  modal.show();
}

function openPasswordModal() {
  const modal = new bootstrap.Modal(document.getElementById('passwordModal'));
  modal.show();
}

function formatGioiTinh(value) {
  if (value === 'Nu') return 'Nữ';
  if (value === 'Nam') return 'Nam';
  if (value === 'Khac') return 'Khác';
  return value || '';
}


onMounted(loadUserInfo);
</script>



<style scoped>
img.rounded-circle {
  object-fit: cover;

}

.text-muted {
  color: rgb(137, 137, 137) !important;
}

.tab-content {
  min-height: 450px;
}

.tab-hover:hover {
  color: #0d6efd !important;
  /* Màu primary của Bootstrap */
}
</style>