```vue
<template>
  <div class="account-management">
    <div class="main-card">
      <div class="card-header">
        <h1 class="title">
          <i class="fas fa-users me-2"></i> Quản Lý Tài Khoản
        </h1>
        <p class="header-subtitle">Hệ thống quản lý tài khoản nhân viên và khách hàng</p>
      </div>

      <div class="nav-container">
        <ul class="nav nav-pills nav-justified mb-3" id="myTab" role="tablist">
          <li class="nav-item">
            <button
              class="nav-link active"
              id="nhanvien-tab"
              data-bs-toggle="tab"
              data-bs-target="#nhanvien"
              type="button"
              role="tab"
              aria-controls="nhanvien"
              aria-selected="true"
            >
              <i class="fas fa-user-tie me-1"></i> Nhân Viên
            </button>
          </li>
          <li class="nav-item">
            <button
              class="nav-link"
              id="khachhang-tab"
              data-bs-toggle="tab"
              data-bs-target="#khachhang"
              type="button"
              role="tab"
              aria-controls="khachhang"
              aria-selected="false"
            >
              <i class="fas fa-user me-1"></i> Khách Hàng
            </button>
          </li>
        </ul>
      </div>

      <div class="tab-content" id="myTabContent">
        <div class="tab-pane fade show active" id="nhanvien" role="tabpanel" aria-labelledby="nhanvien-tab">
          <div class="content-section">
            <div class="section-header d-flex justify-content-between align-items-center mb-3">
              <h5 class="section-title">
                <i class="fas fa-list me-1"></i> Danh Sách Tài Khoản Nhân Viên
              </h5>
              <button class="btn btn-primary modern-btn" @click="openCreateTaiKhoanModal('QuanTri')">
                <i class="fas fa-plus me-1"></i> Thêm
              </button>
            </div>

            <div class="search-container mb-3">
              <div class="input-group">
                <span class="input-group-text bg-light">
                  <i class="fas fa-search"></i>
                </span>
                <input
                  v-model="filterNhanVienText"
                  type="text"
                  class="form-control"
                  placeholder="Tìm theo email..."
                  @input="filterNhanVien"
                />
              </div>
            </div>

            <div class="table-container">
              <div class="table-responsive">
                <table class="table table-striped modern-table">
                  <thead>
                    <tr>
                      <th>Mã TK</th>
                      <th>Email</th>
                      <th>Vai Trò</th>
                      <th>Trạng Thái</th>
                      <th>Hành Động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="tk in filteredNhanVienList" :key="tk.maTaiKhoan" class="table-row">
                      <td class="fw-bold text-primary">{{ tk.maTaiKhoan }}</td>
                      <td>
                        <strong>{{ tk.hoTen || 'Chưa có tên' }}</strong><br />
                        <small class="text-muted d-inline-flex align-items-center">
                          <i class="fas fa-envelope me-1"></i> {{ tk.email || 'Chưa nhập' }}
                        </small>
                      </td>
                      <td>
                        {{
                          tk.vaiTro === 'QuanTri' ? 'Quản Trị' :
                          tk.vaiTro === 'NhanVien' ? 'Nhân Viên' :
                          'Khách Hàng'
                        }}
                      </td>

                      <td>
                        <span :class="tk.daXoa ? 'badge bg-danger' : 'badge bg-success'">
                          <i :class="tk.daXoa ? 'fas fa-times' : 'fas fa-check'" class="me-1"></i>
                          {{ tk.daXoa ? 'Đã xóa' : 'Hoạt động' }}
                        </span>
                      </td>
                      <td>
                        <div class="btn-group">
                          <button @click="viewThongTin(tk.maTaiKhoan)" class="btn btn-info btn-sm me-1">
                            <i class="fas fa-eye"></i>
                          </button>
                          <button v-if="!tk.daXoa" @click="editTaiKhoan(tk)" class="btn btn-warning btn-sm me-1">
                            <i class="fas fa-edit"></i>
                          </button>
                          <button
                            v-if="!tk.daXoa && tk.maTaiKhoan !== currentUserId"
                            @click="deleteTaiKhoan(tk.maTaiKhoan)"
                            class="btn btn-danger btn-sm me-1"
                          >
                            <i class="fas fa-trash"></i>
                          </button>
                          <button v-if="tk.daXoa" @click="activateTaiKhoan(tk.maTaiKhoan)" class="btn btn-success btn-sm">
                            <i class="fas fa-play"></i>
                          </button>
                        </div>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>

        <div class="tab-pane fade" id="khachhang" role="tabpanel" aria-labelledby="khachhang-tab">
          <div class="content-section">
            <div class="section-header d-flex justify-content-between align-items-center mb-3">
              <h5 class="section-title">
                <i class="fas fa-list me-1"></i> Danh Sách Tài Khoản Khách Hàng
              </h5>
              <button class="btn btn-primary modern-btn" @click="openCreateTaiKhoanModal('KhachHang')">
                <i class="fas fa-plus me-1"></i> Thêm
              </button>
            </div>

            <div class="search-container mb-3">
              <div class="input-group">
                <span class="input-group-text bg-light">
                  <i class="fas fa-search"></i>
                </span>
                <input
                  v-model="filterKhachHangText"
                  type="text"
                  class="form-control"
                  placeholder="Tìm theo email..."
                  @input="filterKhachHang"
                />
              </div>
            </div>

            <div class="table-container">
              <div class="table-responsive">
                <table class="table table-striped modern-table">
                  <thead>
                    <tr>
                      <th>Mã TK</th>
                      <th>Email</th>
                      <th>Vai Trò</th>
                      <th>Trạng Thái</th>
                      <th>Hành Động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="tk in filteredKhachHangList" :key="tk.maTaiKhoan" class="table-row">
                      <td class="fw-bold text-primary">{{ tk.maTaiKhoan }}</td>
                      <td>
                        <strong>{{ tk.hoTen || 'Chưa có tên' }}</strong><br />
                        <small class="text-muted d-inline-flex align-items-center">
                          <i class="fas fa-envelope me-1"></i> {{ tk.email || 'Chưa nhập' }}
                        </small>
                      </td>
                      <td>
                          {{
                            tk.vaiTro === 'QuanTri' ? 'Quản Trị' :
                            tk.vaiTro === 'NhanVien' ? 'Nhân Viên' :
                            'Khách Hàng'
                          }}
                        </td>

                      <td>
                        <span :class="tk.daXoa ? 'badge bg-danger' : 'badge bg-success'">
                          <i :class="tk.daXoa ? 'fas fa-times' : 'fas fa-check'" class="me-1"></i>
                          {{ tk.daXoa ? 'Đã xóa' : 'Hoạt động' }}
                        </span>
                      </td>
                      <td>
                        <div class="btn-group">
                          <button @click="viewThongTin(tk.maTaiKhoan)" class="btn btn-info btn-sm me-1">
                            <i class="fas fa-eye"></i>
                          </button>
                          <button v-if="!tk.daXoa" @click="editTaiKhoan(tk)" class="btn btn-warning btn-sm me-1">
                            <i class="fas fa-edit"></i>
                          </button>
                          <button
                            v-if="!tk.daXoa && tk.maTaiKhoan !== currentUserId"
                            @click="deleteTaiKhoan(tk.maTaiKhoan)"
                            class="btn btn-danger btn-sm me-1"
                          >
                            <i class="fas fa-trash"></i>
                          </button>
                          <button v-if="tk.daXoa" @click="activateTaiKhoan(tk.maTaiKhoan)" class="btn btn-success btn-sm">
                            <i class="fas fa-play"></i>
                          </button>
                        </div>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Tạo Tài Khoản -->
      <div v-if="showCreateTaiKhoanModal" class="modal-wrapper">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content modern-modal">
            <div class="modal-header bg-gradient-primary text-white">
              <h5 class="modal-title">
                <i class="fas fa-plus me-1"></i> Thêm Tài Khoản
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeCreateTaiKhoanModal"></button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="createTaiKhoan" class="form-container">
                <div class="form-row">
                  <div class="form-group">
                    <label class="form-label">Email</label>
                    <input v-model="createTaiKhoanForm.email" type="email" class="form-control" required />
                  </div>
                  <div class="form-group">
                    <label class="form-label">Mật Khẩu</label>
                    <input v-model="createTaiKhoanForm.matKhau" type="password" class="form-control" required />
                  </div>
                </div>
                <div class="form-row">
                  <div class="form-group">
                    <label class="form-label">Vai Trò</label>
                    <select v-model="createTaiKhoanForm.vaiTro" class="form-select" required>
                      <option value="KhachHang">Khách Hàng</option>
                      <option value="NhanVien">Nhân Viên</option> <!-- ✅ THÊM DÒNG NÀY -->
                      <option value="QuanTri">Quản Trị</option>
                    </select>

                  </div>
                  <div class="form-group">
                    <label class="form-label">Trạng Thái</label>
                    <select v-model="createTaiKhoanForm.daXoa" class="form-select">
                      <option :value="false">Hoạt động</option>
                      <option :value="true">Đã xóa</option>
                    </select>
                  </div>
                </div>
                <div class="d-flex justify-content-end gap-2 mt-3">
                  <button type="button" class="btn btn-secondary" @click="closeCreateTaiKhoanModal">
                    <i class="fas fa-times me-1"></i>Hủy
                  </button>
                  <button type="submit" class="btn btn-primary" :disabled="isProcessing">
                    <i class="fas fa-save me-1"></i>{{ isProcessing ? 'Đang lưu...' : 'Lưu' }}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Chỉnh sửa Tài Khoản -->
      <div v-if="showEditTaiKhoanModal" class="modal-wrapper">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content modern-modal">
            <div class="modal-header bg-gradient-warning text-white">
              <h5 class="modal-title">
                <i class="fas fa-edit me-1"></i> Chỉnh sửa Tài Khoản
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeEditTaiKhoanModal"></button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="updateTaiKhoan" class="form-container">
                <div class="form-row">
                  <div class="form-group">
                    <label class="form-label">Email</label>
                    <input v-model="editTaiKhoanForm.email" type="email" class="form-control" required />
                  </div>
                </div>
                <div class="form-row">
                  <div class="form-group">
                    <label class="form-label">Vai Trò</label>
                    <select v-model="editTaiKhoanForm.vaiTro" class="form-select" required>
                      <option value="KhachHang">Khách Hàng</option>
                      <option value="NhanVien">Nhân Viên</option> <!-- ✅ THÊM DÒNG NÀY -->
                      <option value="QuanTri">Quản Trị</option>
                    </select>

                  </div>
                </div>
                <div class="d-flex justify-content-end gap-2 mt-3">
                  <button type="button" class="btn btn-secondary" @click="closeEditTaiKhoanModal">
                    <i class="fas fa-times me-1"></i>Hủy
                  </button>
                  <button type="submit" class="btn btn-primary" :disabled="isProcessing">
                    <i class="fas fa-save me-1"></i>{{ isProcessing ? 'Đang lưu...' : 'Lưu' }}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Xem Thông Tin -->
      <div v-if="showThongTinModal" class="modal-wrapper">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content modern-modal">
            <div class="modal-header bg-gradient-info text-white">
              <h5 class="modal-title">
                <i class="fas fa-user me-1"></i> Thông Tin Chi Tiết
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeThongTinModal"></button>
            </div>
            <div class="modal-body">
              <div class="info-container">
                <div class="info-grid">
                  <div class="info-item">
                    <label class="form-label">Họ Tên</label>
                    <p class="form-control-plaintext">{{ thongTinForm.hoTen || 'Chưa nhập' }}</p>
                  </div>
                  <div class="info-item">
                    <label class="form-label">Email</label>
                    <p class="form-control-plaintext">{{ thongTinForm.email || 'Chưa nhập' }}</p>
                  </div>
                  <div class="info-item">
                    <label class="form-label">Số Điện Thoại</label>
                    <p class="form-control-plaintext">{{ thongTinForm.soDienThoai || 'Chưa nhập' }}</p>
                  </div>
                  <div class="info-item">
                    <label class="form-label">Địa Chỉ</label>
                    <p class="form-control-plaintext">{{ thongTinForm.diaChi || 'Chưa nhập' }}</p>
                  </div>
                  <div class="info-item full-width">
                    <label class="form-label">Ảnh Đại Diện</label>
                    <div v-if="thongTinForm.avatar" class="preview-container">
                      <img :src="getAvatarUrl(thongTinForm.avatar)" alt="Ảnh Đại Diện" class="preview-image" />
                    </div>
                    <p v-else class="form-control-plaintext">Chưa nhập</p>
                  </div>
                </div>
                <div class="d-flex justify-content-end mt-3">
                  <button type="button" class="btn btn-secondary" @click="closeThongTinModal">
                    <i class="fas fa-times me-1"></i>Đóng
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Toast Notifications -->
      <div class="toast-container position-fixed bottom-0 end-0 p-3">
        <div v-if="showToast" :class="`toast show bg-${toastType} text-white`" role="alert">
          <div class="toast-header">
            <i :class="`fas ${toastType === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'} me-1`"></i>
            <strong class="me-auto">{{ toastTitle }}</strong>
            <button type="button" class="btn-close btn-close-white" @click="hideToast"></button>
          </div>
          <div class="toast-body">
            {{ toastMessage }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { api } from '@/services/api';

const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080';


export default {
  data() {
    return {
      taiKhoanList: [],
      filteredNhanVienList: [],
      filteredKhachHangList: [],
      filterNhanVienText: '',
      filterKhachHangText: '',
      showCreateTaiKhoanModal: false,
      showEditTaiKhoanModal: false,
      showThongTinModal: false,
      createTaiKhoanForm: { email: '', matKhau: '', vaiTro: 'KhachHang', daXoa: false },
      editTaiKhoanForm: { maTaiKhoan: '', email: '', vaiTro: '' },
      thongTinForm: { hoTen: '', email: '', soDienThoai: '', diaChi: '', avatar: '' },
      selectedFile: null,
      previewAvatar: null,
      isProcessing: false,
      showToast: false,
      toastType: 'success',
      toastTitle: '',
      toastMessage: '',
    };
  },
  mounted() {
    const currentUser = JSON.parse(localStorage.getItem("user"));
    this.currentUserId = currentUser?.maTaiKhoan || null;
    this.fetchTaiKhoanList();
  },
  methods: {
    async fetchTaiKhoanList() {
  try {
    const response = await api.get('/admin/taikhoan');
    const rawList = Array.isArray(response) ? response : [];

    // Lấy thêm thông tin chi tiết từng tài khoản
    const withFullInfo = await Promise.all(rawList.map(async (tk) => {
      let hoTen = '';
      try {
        const res = await api.get(`/admin/taikhoan/${tk.maTaiKhoan}/thongtin`);
        hoTen = res?.hoTen || '';
      } catch (e) {
        console.warn(`Không lấy được hoTen cho ${tk.maTaiKhoan}`);
      }
      return { ...tk, hoTen };
    }));

    this.taiKhoanList = withFullInfo;

    this.filteredNhanVienList = withFullInfo.filter(tk => 
      tk.vaiTro === 'QuanTri' || tk.vaiTro === 'NhanVien'
    );
    this.filteredKhachHangList = withFullInfo.filter(tk => 
      tk.vaiTro === 'KhachHang'
    );
  } catch (error) {
    console.error('Lỗi khi tải danh sách tài khoản:', error);
    this.showNotification('error', 'Lỗi', 'Không thể tải danh sách tài khoản');
  }
},
    filterNhanVien() {
      this.filteredNhanVienList = this.taiKhoanList
        .filter(tk => tk.vaiTro === 'QuanTri' || tk.vaiTro === 'NhanVien')
        .filter(tk => tk.email.toLowerCase().includes(this.filterNhanVienText.toLowerCase()));

    },
    filterKhachHang() {
      this.filteredKhachHangList = this.taiKhoanList
        .filter(tk => tk.vaiTro === 'KhachHang')
        .filter(tk => tk.email.toLowerCase().includes(this.filterKhachHangText.toLowerCase()));
    },
    openCreateTaiKhoanModal(vaiTro) {
      this.createTaiKhoanForm = { email: '', matKhau: '', vaiTro, daXoa: false };
      this.showCreateTaiKhoanModal = true;
    },
    closeCreateTaiKhoanModal() {
      this.showCreateTaiKhoanModal = false;
      this.createTaiKhoanForm = { email: '', matKhau: '', vaiTro: 'KhachHang', daXoa: false };
    },
    editTaiKhoan(tk) {
      this.editTaiKhoanForm = { maTaiKhoan: tk.maTaiKhoan, email: tk.email, vaiTro: tk.vaiTro };
      this.showEditTaiKhoanModal = true;
    },
    closeEditTaiKhoanModal() {
      this.showEditTaiKhoanModal = false;
      this.editTaiKhoanForm = { maTaiKhoan: '', email: '', vaiTro: '' };
    },
    async viewThongTin(maTaiKhoan) {
      try {
        const response = await api.get(`/admin/taikhoan/${maTaiKhoan}/thongtin`);
        this.thongTinForm = response || { hoTen: '', email: '', soDienThoai: '', diaChi: '', avatar: '' };
        this.thongTinForm.maTaiKhoan = maTaiKhoan;
        this.showThongTinModal = true;
      } catch (error) {
        console.error('Lỗi khi tải thông tin chi tiết:', error);
        this.showNotification('error', 'Lỗi', 'Không thể tải thông tin chi tiết');
      }
    },
    closeThongTinModal() {
      this.showThongTinModal = false;
      this.thongTinForm = { hoTen: '', email: '', soDienThoai: '', diaChi: '', avatar: '' };
    },
    async createTaiKhoan() {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        await api.post('/admin/taikhoan', this.createTaiKhoanForm);
        this.closeCreateTaiKhoanModal();
        this.showNotification('success', 'Thành công', 'Tạo tài khoản thành công');
        await this.fetchTaiKhoanList();
      } catch (error) {
        console.error('Lỗi khi tạo tài khoản:', error);
        this.showNotification('error', 'Lỗi', 'Không thể tạo tài khoản');
      } finally {
        this.isProcessing = false;
      }
    },
    async updateTaiKhoan() {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        await api.put(`/admin/taikhoan/${this.editTaiKhoanForm.maTaiKhoan}`, this.editTaiKhoanForm);
        this.closeEditTaiKhoanModal();
        this.showNotification('success', 'Thành công', 'Cập nhật tài khoản thành công');
        await this.fetchTaiKhoanList();
      } catch (error) {
        console.error('Lỗi khi cập nhật tài khoản:', error);
        this.showNotification('error', 'Lỗi', 'Không thể cập nhật tài khoản');
      } finally {
        this.isProcessing = false;
      }
    },
    async deleteTaiKhoan(maTaiKhoan) {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        await api.delete(`/admin/taikhoan/${maTaiKhoan}`);
        this.showNotification('success', 'Thành công', 'Xóa tài khoản thành công');
        await this.fetchTaiKhoanList();
      } catch (error) {
        console.error('Lỗi khi xóa tài khoản:', error);
        this.showNotification('error', 'Lỗi', 'Không thể xóa tài khoản');
      } finally {
        this.isProcessing = false;
      }
    },
    async activateTaiKhoan(maTaiKhoan) {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        await api.put(`/admin/taikhoan/${maTaiKhoan}/activate`);
        this.showNotification('success', 'Thành công', 'Kích hoạt tài khoản thành công');
        await this.fetchTaiKhoanList();
      } catch (error) {
        console.error('Lỗi khi kích hoạt tài khoản:', error);
        this.showNotification('error', 'Lỗi', 'Không thể kích hoạt tài khoản');
      } finally {
        this.isProcessing = false;
      }
    },
    getAvatarUrl(avatar) {
      if (!avatar) return 'https://via.placeholder.com/150?text=No+Image';
      return avatar.startsWith('http') ? avatar : `${API_BASE}/${avatar}`;
    },
    showNotification(type, title, message) {
      this.toastType = type;
      this.toastTitle = title;
      this.toastMessage = message;
      this.showToast = true;
      setTimeout(() => {
        this.hideToast();
      }, 5000);
    },
    hideToast() {
      this.showToast = false;
    },
  },
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css');

.account-management {
  width: 100%;
  padding: 1rem;
  background-color: #f8f9fa;
}

.main-card {
  background: #ffffff;
  border-radius: 10px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-header {
  background: linear-gradient(135deg, #2c3e50, #3498db);
  color: white;
  padding: 1.5rem;
  text-align: center;
}

.title {
  font-family: 'Roboto', sans-serif;
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.header-subtitle {
  font-family: 'Roboto', sans-serif;
  font-size: 0.9rem;
  color: #ecf0f1;
}

.nav-container {
  background: #ffffff;
  padding: 1rem;
  border-bottom: 1px solid #eee;
}

.nav-pills .nav-link {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  font-weight: 500;
  color: #2c3e50;
  background: transparent;
  border-radius: 6px;
  padding: 0.5rem 1rem;
  transition: all 0.3s ease;
}

.nav-pills .nav-link.active {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
}

.nav-pills .nav-link:hover {
  background: #f1f3f5;
  color: #2980b9;
}

.content-section {
  padding: 1.5rem;
}

.section-header {
  margin-bottom: 1rem;
}

.section-title {
  font-family: 'Roboto', sans-serif;
  font-size: 1.4rem;
  font-weight: 600;
  color: #2c3e50;
}

.search-container .input-group-text {
  background: #fff;
  border: 1px solid #ced4da;
  border-right: none;
  border-radius: 4px 0 0 4px;
}

.search-container .form-control {
  border: 1px solid #ced4da;
  border-left: none;
  border-radius: 0 4px 4px 0;
  padding: 0.5rem;
}

.table-container {
  border-radius: 6px;
  overflow: hidden;
}

.modern-table {
  font-family: 'Roboto', sans-serif;
}

.modern-table thead {
  background: #f8f9fa;
}

.modern-table th {
  font-size: 0.9rem;
  font-weight: 600;
  color: #2c3e50;
  padding: 0.75rem;
}

.modern-table td {
  font-size: 0.85rem;
  padding: 0.5rem;
}

.table-row:hover {
  background: #f1f3f5;
}

.btn {
  font-family: 'Roboto', sans-serif;
  font-size: 0.85rem;
  padding: 0.3rem 0.8rem;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.btn-primary {
  background: linear-gradient(135deg, #007bff, #0056b3);
  border: none;
  color: white;
}

.btn-secondary {
  background: linear-gradient(135deg, #6c757d, #5a6268);
  border: none;
  color: white;
}

.btn-danger {
  background: linear-gradient(135deg, #dc3545, #c82333);
  border: none;
  color: white;
}

.btn-success {
  background: linear-gradient(135deg, #28a745, #218838);
  border: none;
  color: white;
}

.btn-info {
  background: linear-gradient(135deg, #17a2b8, #138496);
  border: none;
  color: white;
}

.badge {
  font-family: 'Roboto', sans-serif;
  font-size: 0.75rem;
  padding: 0.2rem 0.6rem;
  border-radius: 4px;
}

.modal-wrapper {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1050;
  display: flex;
  justify-content: center;
  align-items: center;
}

.modal-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
}

.modal-content {
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  background: #fff;
  width: 90%;
  max-width: 600px;
}

.modal-header {
  padding: 1rem;
  border-bottom: 1px solid #eee;
}

.modal-title {
  font-family: 'Roboto', sans-serif;
  font-size: 1.2rem;
  font-weight: 600;
}

.bg-gradient-primary {
  background: linear-gradient(135deg, #007bff, #0056b3);
}

.bg-gradient-warning {
  background: linear-gradient(135deg, #ffc107, #e0a800);
}

.bg-gradient-info {
  background: linear-gradient(135deg, #17a2b8, #138496);
}

.form-container {
  padding: 1.5rem;
}

.form-row {
  display: flex;
  gap: 1.5rem;
  margin-bottom: 1.5rem;
}

.form-group {
  flex: 1;
  min-width: 0;
}

.form-label {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  font-weight: 500;
  color: #2c3e50;
}

.form-control, .form-select {
  border: 1px solid #ced4da;
  border-radius: 6px;
  padding: 0.6rem;
  font-size: 1rem;
  width: 100%;
}

.info-container {
  padding: 1.5rem;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.form-control-plaintext {
  background: #f8f9fa;
  padding: 0.6rem;
  border: 1px solid #ced4da;
  border-radius: 6px;
  font-size: 1rem;
}

.preview-container {
  display: inline-block;
  margin-top: 0.5rem;
}

.preview-image {
  max-width: 200px;
  max-height: 200px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #ced4da;
}

.toast-container {
  z-index: 1060;
}

.toast {
  font-family: 'Roboto', sans-serif;
  border-radius: 4px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

@media (max-width: 768px) {
  .title {
    font-size: 1.5rem;
  }
  .section-title {
    font-size: 1.2rem;
  }
  .nav-pills .nav-link {
    font-size: 0.9rem;
    padding: 0.3rem 0.8rem;
  }
  .modern-table th,
  .modern-table td {
    font-size: 0.8rem;
    padding: 0.4rem;
  }
  .btn {
    font-size: 0.8rem;
    padding: 0.2rem 0.6rem;
  }
  .modal-content {
    width: 95%;
    max-width: 450px;
  }
  .form-row {
    flex-direction: column;
    gap: 1rem;
  }
  .info-grid {
    grid-template-columns: 1fr;
  }
  .preview-image {
    max-width: 150px;
    max-height: 150px;
  }
}
</style>
```