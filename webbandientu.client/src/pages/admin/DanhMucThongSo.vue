<template>
  <div class="container-fluid mt-4">
    <div class="row justify-content-center">
      <div class="col-12 col-xl-11">
        <div class="main-card">
          <div class="card-header text-center">
            <h1 class="title mb-2">
              <i class="fas fa-list-alt me-3"></i>Quản Lý Danh Mục Thông Số
            </h1>
            <p class="header-subtitle">Hệ thống quản lý danh mục thông số sản phẩm</p>
          </div>

          <!-- Navigation Pills -->
          <div class="nav-container">
            <ul class="nav nav-pills nav-justified mb-3" id="myTab" role="tablist">
              <li class="nav-item" role="presentation">
                <button 
                  class="nav-link active" 
                  id="form-tab" 
                  data-bs-toggle="tab" 
                  data-bs-target="#form" 
                  type="button" 
                  role="tab" 
                  aria-controls="form" 
                  aria-selected="true"
                >
                  <i class="fas fa-plus-circle me-2"></i>
                  Form Nhập
                </button>
              </li>
              <li class="nav-item" role="presentation">
                <button 
                  class="nav-link" 
                  id="list-tab" 
                  data-bs-toggle="tab" 
                  data-bs-target="#list" 
                  type="button" 
                  role="tab" 
                  aria-controls="list" 
                  aria-selected="false"
                >
                  <i class="fas fa-list me-2"></i>
                  Danh Sách
                </button>
              </li>
            </ul>
          </div>

          <!-- Tab Content -->
          <div class="tab-content" id="myTabContent">
            <!-- Form Tab -->
            <div class="tab-pane fade show active" id="form" role="tabpanel" aria-labelledby="form-tab">
              <div class="content-section">
                <div class="section-header">
                  <h5 class="section-title">
                    <i class="fas fa-edit me-2"></i>
                    {{ editingItem ? 'Sửa Danh Mục Thông Số' : 'Thêm Danh Mục Thông Số' }}
                  </h5>
                </div>
                <form @submit.prevent="saveDanhMucThongSo" enctype="multipart/form-data">
                  <div v-if="editingItem" class="mb-4">
                    <label class="form-label">
                      <i class="fas fa-key me-2"></i>Mã Danh Mục Thông Số
                    </label>
                    <input v-model="formData.maDanhMucThongSo" type="text" class="form-control modern-input" readonly />
                  </div>
                  <div class="mb-4">
                    <label class="form-label">
                      <i class="fas fa-tag me-2"></i>Tên Danh Mục
                    </label>
                    <input v-model="formData.tenDanhMuc" type="text" class="form-control modern-input" required />
                  </div>
                  <div class="mb-4">
                    <label class="form-label">
                      <i class="fas fa-info-circle me-2"></i>Mô Tả
                    </label>
                    <textarea v-model="formData.moTa" class="form-control modern-input" rows="3" placeholder="Nhập mô tả..."></textarea>
                  </div>
                  <div class="d-flex justify-content-end gap-3">
                    <button type="button" class="btn btn-secondary modern-btn" @click="resetForm">
                      <i class="fas fa-times me-2"></i>Hủy
                    </button>
                    <button type="submit" class="btn btn-primary modern-btn">
                      <i class="fas fa-save me-2"></i>{{ editingItem ? 'Cập nhật' : 'Lưu' }}
                    </button>
                  </div>
                  <div v-if="errorMessage" class="alert alert-danger mt-3 modern-alert" role="alert">
                    <i class="fas fa-exclamation-circle me-2"></i>{{ errorMessage }}
                  </div>
                </form>
              </div>
            </div>

            <!-- List Tab -->
            <div class="tab-pane fade" id="list" role="tabpanel" aria-labelledby="list-tab">
              <div class="content-section">
                <div class="section-header">
                  <h5 class="section-title">
                    <i class="fas fa-list me-2"></i>Danh Sách Danh Mục Thông Số
                  </h5>
                </div>
                <div class="search-container mb-4">
                  <div class="input-group">
                    <span class="input-group-text">
                      <i class="fas fa-search"></i>
                    </span>
                    <input 
                      v-model="filterText" 
                      type="text" 
                      class="form-control search-input" 
                      placeholder="Tìm kiếm danh mục thông số theo tên..." 
                      @input="filterDanhMucThongSo" 
                    />
                  </div>
                </div>
                <div class="table-container">
                  <div class="table-responsive">
                    <table class="table table-hover modern-table">
                      <thead>
                        <tr>
                          <th><i class="fas fa-key me-2"></i>Mã Danh Mục</th>
                          <th><i class="fas fa-tag me-2"></i>Tên Danh Mục</th>
                          <th><i class="fas fa-info-circle me-2"></i>Mô Tả</th>
                          <th><i class="fas fa-calendar-alt me-2"></i>Ngày Tạo</th>
                          <th><i class="fas fa-shield-alt me-2"></i>Trạng Thái</th>
                          <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="item in filteredList" :key="item.maDanhMucThongSo" class="table-row">
                          <td class="fw-bold text-primary">{{ item.maDanhMucThongSo }}</td>
                          <td class="fw-medium">{{ item.tenDanhMuc }}</td>
                          <td class="text-muted">{{ item.moTa || 'Chưa có mô tả' }}</td>
                          <td>{{ formatDate(item.ngayTao) }}</td>
                          <td>
                            <span :class="item.daXoa ? 'badge bg-danger' : 'badge bg-success'">
                              <i :class="item.daXoa ? 'fas fa-times' : 'fas fa-check'" class="me-1"></i>
                              {{ item.daXoa ? 'Đã xóa' : 'Hoạt động' }}
                            </span>
                          </td>
                          <td>
                            <div v-if="!item.daXoa" class="btn-group" role="group">
                              <button @click="editDanhMucThongSo(item)" class="btn btn-warning btn-sm action-btn">
                                <i class="fas fa-edit"></i>
                              </button>
                              <button @click="openDeleteModal(item.maDanhMucThongSo)" class="btn btn-danger btn-sm action-btn">
                                <i class="fas fa-trash"></i>
                              </button>
                            </div>
                            <div v-else>
                              <button @click="activateDanhMucThongSo(item.maDanhMucThongSo)" class="btn btn-success btn-sm action-btn">
                                <i class="fas fa-undo me-1"></i>Kích hoạt
                              </button>
                            </div>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-if="filteredList.length === 0" class="empty-state">
                    <div class="empty-state-content">
                      <i class="fas fa-folder-open empty-state-icon"></i>
                      <h5 class="empty-state-title">Không có danh mục</h5>
                      <p class="empty-state-text">Không tìm thấy danh mục thông số nào.</p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Modal Xác Nhận Xóa -->
          <div v-if="showDeleteModal" class="modal fade show d-block" tabindex="-1" @click.self="showDeleteModal = false">
            <div class="modal-overlay"></div>
            <div class="modal-dialog modal-dialog-centered">
              <div class="modal-content modern-modal">
                <div class="modal-header bg-danger text-white">
                  <h5 class="modal-title">
                    <i class="fas fa-exclamation-triangle me-2"></i>Xác Nhận Xóa Danh Mục
                  </h5>
                  <button type="button" class="btn-close btn-close-white" @click="showDeleteModal = false"></button>
                </div>
                <div class="modal-body text-center">
                  <div class="warning-icon mb-3">
                    <i class="fas fa-trash-alt text-danger"></i>
                  </div>
                  <p class="mb-0">Bạn có chắc muốn xóa danh mục với mã: <strong>{{ deleteItem.maDanhMucThongSo }}</strong>?</p>
                  <small class="text-muted">Hành động này không thể hoàn tác.</small>
                </div>
                <div class="modal-footer">
                  <button type="button" class="btn btn-secondary modern-btn" @click="showDeleteModal = false">
                    <i class="fas fa-times me-2"></i>Hủy
                  </button>
                  <button type="button" class="btn btn-danger modern-btn" @click="confirmDelete">
                    <i class="fas fa-trash me-2"></i>Xác Nhận Xóa
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- Toast Notification -->
          <div class="toast-container position-fixed bottom-0 end-0 p-3">
            <div v-if="showToast" :class="`toast show ${toastType === 'success' ? 'bg-success' : 'bg-danger'} text-white`" role="alert">
              <div class="toast-header">
                <i :class="`fas ${toastType === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'} me-2`"></i>
                <strong class="me-auto">{{ toastTitle }}</strong>
                <button type="button" class="btn-close btn-close-white" @click="showToast = false"></button>
              </div>
              <div class="toast-body">
                {{ toastMessage }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      danhMucThongSoList: [],
      filteredList: [],
      formData: {
        maDanhMucThongSo: '',
        tenDanhMuc: '',
        moTa: ''
      },
      editingItem: null,
      filterText: '',
      showToast: false,
      toastType: '',
      toastTitle: '',
      toastMessage: '',
      showDeleteModal: false,
      deleteItem: null,
      errorMessage: '',
      apiUrl: 'http://localhost:8080/api/admin/danh-muc-thong-so'
    };
  },
  mounted() {
    this.fetchDanhMucThongSoList();
  },
  methods: {
    formatDate(date) {
      if (!date || !(date instanceof Date)) {
        return 'Chưa có ngày tạo';
      }
      return date.toISOString().split('T')[0];
    },
    async fetchDanhMucThongSoList() {
      try {
        const response = await axios.get(this.apiUrl);
        this.danhMucThongSoList = response.data.map(item => ({
          ...item,
          ngayTao: item.ngayTao ? new Date(item.ngayTao) : null
        }));
        this.filteredList = [...this.danhMucThongSoList];
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách danh mục thông số.');
        console.error('Lỗi khi tải danh sách:', error);
      }
    },
    filterDanhMucThongSo() {
      this.filteredList = this.danhMucThongSoList.filter(item =>
        item.tenDanhMuc.toLowerCase().includes(this.filterText.toLowerCase())
      );
    },
    async saveDanhMucThongSo() {
      this.errorMessage = '';
      const dataToSend = {
        tenDanhMuc: this.formData.tenDanhMuc,
        moTa: this.formData.moTa
      };

      try {
        if (this.editingItem) {
          await axios.put(`${this.apiUrl}/${this.editingItem.maDanhMucThongSo}`, dataToSend);
          this.showNotification('success', 'Thành công', 'Cập nhật danh mục thông số thành công.');
        } else {
          await axios.post(this.apiUrl, dataToSend);
          this.showNotification('success', 'Thành công', 'Th dựa danh mục thông số thành công.');
        }
        this.fetchDanhMucThongSoList();
        this.resetForm();
      } catch (error) {
        if (error.response && error.response.data && error.response.data.message) {
          this.errorMessage = error.response.data.message;
        } else {
          this.errorMessage = 'Đã xảy ra lỗi khi lưu danh mục thông số.';
        }
        console.error('Lỗi khi lưu danh mục thông số:', error);
      }
    },
    editDanhMucThongSo(item) {
      this.editingItem = { ...item };
      this.formData = {
        maDanhMucThongSo: item.maDanhMucThongSo,
        tenDanhMuc: item.tenDanhMuc,
        moTa: item.moTa || ''
      };
      this.errorMessage = '';
      const tab = new bootstrap.Tab(document.querySelector('#form-tab'));
      tab.show();
    },
    openDeleteModal(maDanhMucThongSo) {
      const item = this.danhMucThongSoList.find(dm => dm.maDanhMucThongSo === maDanhMucThongSo);
      this.deleteItem = { ...item };
      this.showDeleteModal = true;
    },
    async confirmDelete() {
      try {
        await axios.delete(`${this.apiUrl}/${this.deleteItem.maDanhMucThongSo}`);
        this.fetchDanhMucThongSoList();
        this.showNotification('success', 'Thành công', 'Xóa danh mục thông số thành công.');
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể xóa danh mục thông số.');
        console.error('Lỗi khi xóa danh mục thông số:', error);
      } finally {
        this.showDeleteModal = false;
      }
    },
    async activateDanhMucThongSo(maDanhMucThongSo) {
      try {
        await axios.put(`${this.apiUrl}/activate/${maDanhMucThongSo}`);
        this.fetchDanhMucThongSoList();
        this.showNotification('success', 'Thành công', 'Kích hoạt lại danh mục thông số thành công.');
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể kích hoạt lại danh mục thông số.');
        console.error('Lỗi khi kích hoạt lại:', error);
      }
    },
    resetForm() {
      this.formData = {
        maDanhMucThongSo: '',
        tenDanhMuc: '',
        moTa: ''
      };
      this.editingItem = null;
      this.errorMessage = '';
    },
    showNotification(type, title, message) {
      this.toastType = type;
      this.toastTitle = title;
      this.toastMessage = message;
      this.showToast = true;
      setTimeout(() => {
        this.showToast = false;
      }, 5000);
    }
  }
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css');

/* Main container and layout */
.container-fluid {
  background: linear-gradient(135deg, #e6f0fa 0%, #d6e4ff 100%);
  min-height: 100vh;
  padding: 2rem 1rem;
}

.main-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.card-header {
  background: linear-gradient(135deg, #4c6ef5 0%, #364fc7 100%);
  color: white;
  padding: 2rem;
  border: none;
}

.title {
  font-size: 2.2rem;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-subtitle {
  color: #718096;
  font-size: 1rem;
  font-weight: 400;
}

/* Navigation */
.nav-container {
  background: #f8f9fa;
  padding: 0.5rem 0;
}

.nav-pills .nav-link {
  border-radius: 0;
  background: transparent;
  color: #4a5568;
  font-weight: 600;
  padding: 1rem 1.5rem;
  border: none;
  transition: all 0.3s ease;
  font-size: 0.95rem;
}

.nav-pills .nav-link:hover {
  background: rgba(76, 110, 245, 0.1);
  color: #4c6ef5;
  transform: translateY(-2px);
}

.nav-pills .nav-link.active {
  background: linear-gradient(135deg, #4c6ef5 0%, #364fc7 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(76, 110, 245, 0.3);
}

.nav-pills .nav-link.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 0;
  border-left: 10px solid transparent;
  border-right: 10px solid transparent;
  border-bottom: 10px solid white;
}

/* Content sections */
.tab-content {
  background: white;
  border: none;
}

.content-section {
  padding: 2rem;
}

.section-header {
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #e2e8f0;
}

.section-title {
  color: #2d3748;
  font-weight: 700;
  font-size: 1.2rem;
  margin: 0;
}

/* Search container */
.search-container {
  max-width: 100%;
}

.search-input {
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  padding: 0.75rem 1rem;
  font-size: 0.95rem;
  transition: all 0.3s ease;
  width: 100%;
}

.search-input:focus {
  border-color: #4c6ef5;
  box-shadow: 0 0 0 4px rgba(76, 110, 245, 0.2);
}

.input-group-text {
  background: #f7fafc;
  border: 2px solid #e2e8f0;
  border-right: none;
  border-radius: 12px 0 0 12px;
  color: #718096;
  padding: 0.75rem 1rem;
}

/* Modern table styles */
.table-container {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.modern-table {
  margin: 0;
  border: none;
}

.modern-table thead {
  background: linear-gradient(135deg, #f7fafc 0%, #edf2f7 100%);
}

.modern-table thead th {
  border: none;
  padding: 1.2rem 1.5rem;
  font-weight: 700;
  color: #2d3748;
  font-size: 0.95rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.modern-table tbody td {
  border: none;
  padding: 1.2rem 1.5rem;
  vertical-align: middle;
  border-bottom: 1px solid #f1f5f9;
}

.table-row {
  transition: all 0.3s ease;
}

.table-row:hover {
  background: linear-gradient(135deg, #f7fafc 0%, #edf2f7 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* Buttons */
.action-btn {
  padding: 0.5rem 0.9rem;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
  border: none;
  margin: 0 0.25rem;
  font-size: 0.9rem;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.modern-btn {
  padding: 0.75rem 1.5rem;
  border-radius: 10px;
  font-weight: 600;
  border: none;
  transition: all 0.3s ease;
  font-size: 0.95rem;
}

.modern-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn-primary.modern-btn {
  background: linear-gradient(135deg, #4c6ef5 0%, #364fc7 100%);
}

.btn-secondary.modern-btn {
  background: #6c757d;
}

.btn-danger.modern-btn {
  background: #dc3545;
}

.btn-success.modern-btn {
  background: #28a745;
}

.btn-warning.modern-btn {
  background: #ffc107;
}

/* Badges */
.badge {
  font-size: 0.85rem;
  padding: 0.5rem 0.75rem;
  border-radius: 12px;
  font-weight: 600;
}

/* Modals */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.3);
  z-index: -1;
}

.modern-modal {
  border: none;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  transform: scale(1.02);
  background: white;
  animation: modalFadeIn 0.3s ease-out;
}

.modern-modal .modal-header {
  border: none;
  padding: 1.5rem 2rem;
}

.modern-modal .modal-body {
  padding: 2rem;
}

.modern-modal .modal-footer {
  border: none;
  padding: 1rem 2rem 2rem;
  background: #f8f9fa;
}

/* Form inputs */
.modern-input {
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  padding: 0.75rem 1rem;
  font-size: 0.95rem;
  transition: all 0.3s ease;
}

.modern-input:focus {
  border-color: #4c6ef5;
  box-shadow: 0 0 0 4px rgba(76, 110, 245, 0.2);
}

.form-label {
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 0.5rem;
  font-size: 0.95rem;
}

/* Alerts */
.modern-alert {
  border-radius: 10px;
  padding: 1rem;
  font-size: 0.95rem;
}

/* Empty state */
.empty-state {
  text-align: center;
  padding: 3rem 2rem;
}

.empty-state-content {
  max-width: 400px;
  margin: 0 auto;
}

.empty-state-icon {
  font-size: 3.5rem;
  color: #cbd5e0;
  margin-bottom: 1.5rem;
}

.empty-state-title {
  color: #4a5568;
  font-weight: 700;
  font-size: 1.2rem;
  margin-bottom: 0.75rem;
}

.empty-state-text {
  color: #718096;
  font-size: 1rem;
}

/* Warning icon in delete modal */
.warning-icon i {
  font-size: 3rem;
}

/* Toast notifications */
.toast-container {
  z-index: 1080;
}

.toast {
  border: none;
  border-radius: 10px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  min-width: 300px;
}

.toast-header {
  border: none;
  padding: 1rem 1.5rem 0.75rem;
  font-weight: 600;
}

.toast-body {
  padding: 0.75rem 1.5rem 1rem;
}

/* Responsive design */
@media (max-width: 768px) {
  .container-fluid {
    padding: 1.5rem 0.5rem;
  }

  .title {
    font-size: 1.8rem;
  }

  .card-header {
    padding: 1.5rem;
  }

  .content-section {
    padding: 1.5rem;
  }

  .nav-pills .nav-link {
    padding: 0.8rem 1rem;
    font-size: 0.9rem;
  }

  .modern-table thead th,
  .modern-table tbody td {
    padding: 0.8rem 1rem;
    font-size: 0.9rem;
  }

  .action-btn {
    padding: 0.4rem 0.7rem;
    font-size: 0.85rem;
  }

  .modal-dialog {
    margin: 0.5rem;
  }
}

@media (max-width: 576px) {
  .btn-group {
    flex-direction: column;
    gap: 0.3rem;
  }

  .btn-group .action-btn {
    margin: 0;
    width: 100%;
  }

  .table-responsive {
    font-size: 0.85rem;
  }

  .search-container {
    max-width: 100%;
  }
}

/* Animation keyframes */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1.02);
  }
}

.table-row {
  animation: fadeInUp 0.3s ease-out;
}

.modern-modal {
  animation: modalFadeIn 0.3s ease-out;
}

/* Custom scrollbar */
::-webkit-scrollbar {
  width: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 10px;
}

::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #4c6ef5 0%, #364fc7 100%);
  border-radius: 10px;
}

::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #3b5bdb 0%, #2b41a9 100%);
}
</style>