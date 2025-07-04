<template>
  <div class="danh-muc-management">
    <div class="main-card">
      <div class="card-header">
        <h1 class="title">
          <i class="fas fa-sitemap me-2"></i> Quản Lý Danh Mục Sản Phẩm
        </h1>
        <p class="header-subtitle">Hệ thống quản lý danh mục sản phẩm</p>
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
              <i class="fas fa-plus-circle me-2"></i> Form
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
              <i class="fas fa-list me-2"></i> Danh Sách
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
                <i class="fas fa-edit me-2"></i> {{ editingItem ? 'Sửa Danh Mục' : 'Thêm Danh Mục' }}
              </h5>
            </div>
            <form @submit.prevent="saveDanhMuc" class="form-container">
              <div class="mb-3">
                <label class="form-label">Tên Danh Mục</label>
                <input v-model="formData.tenDanhMuc" type="text" class="form-control modern-input" required />
              </div>
              <div class="mb-3">
                <label class="form-label">Mô Tả</label>
                <textarea v-model="formData.moTa" class="form-control modern-input" rows="3"></textarea>
              </div>
              <div class="mb-3">
                <label class="form-label">Icon (URL hoặc tên icon)</label>
                <input v-model="formData.icon" type="text" class="form-control modern-input" placeholder="Nhập URL hoặc tên icon" />
              </div>
              <div class="d-flex justify-content-end gap-2">
                <button type="button" class="btn btn-secondary modern-btn" @click="resetForm">
                  <i class="fas fa-times me-2"></i>Hủy
                </button>
                <button type="submit" class="btn btn-primary modern-btn" :disabled="isProcessing">
                  <i class="fas fa-save me-2"></i>{{ editingItem ? 'Cập nhật' : 'Lưu' }}
                </button>
              </div>
            </form>
          </div>
        </div>

        <!-- List Tab -->
        <div class="tab-pane fade" id="list" role="tabpanel" aria-labelledby="list-tab">
          <div class="content-section">
            <div class="section-header">
              <h5 class="section-title">
                <i class="fas fa-list me-2"></i> Danh Sách Danh Mục
              </h5>
            </div>
            <div class="mb-3">
              <label class="form-label">Lọc theo tên:</label>
              <div class="input-group">
                <span class="input-group-text">
                  <i class="fas fa-search"></i>
                </span>
                <input
                  v-model="filterText"
                  type="text"
                  class="form-control search-input"
                  placeholder="Nhập tên danh mục..."
                  @input="filterDanhMuc"
                />
              </div>
            </div>
            <div class="table-container">
              <div class="table-responsive">
                <table class="table table-hover modern-table">
                  <thead>
                    <tr>
                      <th><i class="fas fa-hashtag me-2"></i>Mã Danh Mục</th>
                      <th><i class="fas fa-tag me-2"></i>Tên Danh Mục</th>
                      <th><i class="fas fa-info-circle me-2"></i>Mô Tả</th>
                      <th><i class="fas fa-image me-2"></i>Icon</th>
                      <th><i class="fas fa-toggle-on me-2"></i>Trạng Thái</th>
                      <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="item in filteredList" :key="item.maDanhMuc" class="table-row">
                      <td class="fw-bold text-primary">{{ item.maDanhMuc }}</td>
                      <td class="fw-medium">{{ item.tenDanhMuc }}</td>
                      <td class="text-muted">{{ item.moTa }}</td>
                      <td>{{ item.icon || 'N/A' }}</td>
                      <td>
                        <span :class="item.daXoa ? 'badge bg-danger' : 'badge bg-success'">
                          <i :class="item.daXoa ? 'fas fa-times' : 'fas fa-check'" class="me-1"></i>
                          {{ item.daXoa ? 'Đã xóa' : 'Hoạt động' }}
                        </span>
                      </td>
                      <td>
                        <div v-if="!item.daXoa" class="btn-group" role="group">
                          <button @click="editDanhMuc(item)" class="btn btn-warning btn-sm action-btn">
                            <i class="fas fa-edit"></i>
                          </button>
                          <button @click="deleteDanhMuc(item.maDanhMuc)" class="btn btn-danger btn-sm action-btn">
                            <i class="fas fa-trash"></i>
                          </button>
                        </div>
                        <div v-else>
                          <button @click="activateDanhMuc(item.maDanhMuc)" class="btn btn-success btn-sm action-btn">
                            <i class="fas fa-undo me-1"></i> Kích hoạt lại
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

      <!-- Toast Notifications -->
      <div class="toast-container position-fixed bottom-0 end-0 p-3">
        <div v-if="showToast" :class="`toast show bg-${toastType} text-white`" role="alert">
          <div class="toast-header">
            <i :class="`fas ${toastType === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'} me-2`"></i>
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
import axios from 'axios';
import { api } from "../../services/api"; // 👉 Import từ file api.js

export default {
  data() {
    return {
      danhMucList: [],
      filteredList: [],
      formData: {
        tenDanhMuc: "",
        moTa: "",
        icon: ""
      },
      editingItem: null,
      filterText: '',
      isProcessing: false,
      showToast: false,
      toastType: 'success',
      toastTitle: '',
      toastMessage: '',
      apiUrl: 'http://localhost:8080/api/admin/danh-muc'
    };
  },
  mounted() {
    this.fetchDanhMucList();
  },
  methods: {
    async fetchDanhMucList() {
      try {
        const data = await api.get("admin/danh-muc");
        this.danhMucList = data;
        this.filteredList = [...this.danhMucList];
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách danh mục.');
        console.error('Lỗi khi tải danh sách:', error);
      }
    },
    filterDanhMuc() {
      this.filteredList = this.danhMucList.filter(item =>
        item.tenDanhMuc.toLowerCase().includes(this.filterText.toLowerCase())
      );
    },
    async saveDanhMuc() {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        const payload = {
          tenDanhMuc: this.formData.tenDanhMuc,
          moTa: this.formData.moTa,
          icon: this.formData.icon
        };
        if (this.editingItem) {
          await axios.put(`${this.apiUrl}/${this.editingItem.maDanhMuc}`, payload);
          this.showNotification('success', 'Thành công', 'Cập nhật danh mục thành công.');
        } else {
          await axios.post(this.apiUrl, payload);
          this.showNotification('success', 'Thành công', 'Thêm danh mục thành công.');
        }
        this.fetchDanhMucList();
        this.resetForm();
      } catch (error) {
        this.showNotification('error', 'Lỗi', `Không thể lưu danh mục: ${error.message}`);
        console.error('Lỗi khi lưu danh mục:', error);
      } finally {
        this.isProcessing = false;
      }
    },
    editDanhMuc(item) {
      this.editingItem = { ...item };
      this.formData = { ...item };
      const tab = new bootstrap.Tab(document.querySelector('#form-tab'));
      tab.show();
    },
    async deleteDanhMuc(maDanhMuc) {
      if (confirm("Bạn có chắc muốn xóa danh mục này?")) {
        try {
          await api.delete(`admin/danh-muc/${maDanhMuc}`);
          this.fetchDanhMucList();
          this.showNotification('success', 'Thành công', 'Xóa danh mục thành công.');
        } catch (error) {
          this.showNotification('error', 'Lỗi', 'Không thể xóa danh mục.');
          console.error('Lỗi khi xóa danh mục:', error);
        }
      }
    },
    async activateDanhMuc(maDanhMuc) {
      try {
        await api.put(`admin/danh-muc/activate/${maDanhMuc}`);
        this.fetchDanhMucList();
        this.showNotification('success', 'Thành công', 'Kích hoạt lại danh mục thành công.');
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể kích hoạt lại danh mục.');
        console.error('Lỗi khi kích hoạt lại:', error);
      }
    },
    resetForm() {
      this.formData = { tenDanhMuc: '', moTa: '', icon: '' };
      this.editingItem = null;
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
    }
  }
};
</script>


<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css');

/* Main container */
.danh-muc-management {
  width: 100%;
  padding: 0 0.5rem;
}

/* Card */
.main-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* Card Header */
.card-header {
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  color: white;
  padding: 1.5rem;
  text-align: center;
  border: none;
}

.title {
  font-family: 'Roboto', sans-serif;
  font-size: 1.75rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.header-subtitle {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  color: #e2e8f0;
}

/* Navigation */
.nav-container {
  background: #f7fafc;
  padding: 1rem;
}

.nav-pills .nav-link {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  font-weight: 500;
  color: #4a5568;
  background: transparent;
  border-radius: 10px;
  padding: 0.75rem 1.5rem;
  transition: all 0.3s ease;
}

.nav-pills .nav-link:hover {
  background: rgba(45, 55, 72, 0.1);
  color: #2d3748;
}

.nav-pills .nav-link.active {
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* Content Section */
.content-section {
  padding: 1.5rem;
}

.section-header {
  margin-bottom: 1rem;
  border-bottom: 2px solid #e2e8f0;
  padding-bottom: 0.5rem;
}

.section-title {
  font-family: 'Roboto', sans-serif;
  font-size: 1.3rem;
  font-weight: 600;
  color: #2d3748;
}

/* Search Bar */
.search-container {
  max-width: 450px;
}

.input-group-text {
  background: #f7fafc;
  border: 1px solid #e2e8f0;
  border-right: none;
  border-radius: 10px 0 0 10px;
  color: #718096;
  padding: 0.75rem;
}

.search-input {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  border: 1px solid #e2e8f0;
  border-radius: 0 10px 10px 0;
  padding: 0.75rem;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.search-input:focus {
  border-color: #2d3748;
  box-shadow: 0 0 0 4px rgba(45, 55, 72, 0.1);
}

/* Table */
.table-container {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.modern-table {
  font-family: 'Roboto', sans-serif;
  background: #ffffff;
}

.modern-table thead {
  background: linear-gradient(135deg, #f7fafc 0%, #edf2f7 100%);
}

.modern-table th {
  font-size: 0.9rem;
  font-weight: 600;
  color: #2d3748;
  padding: 1rem;
  text-transform: uppercase;
}

.modern-table td {
  font-size: 0.95rem;
  padding: 1rem;
  vertical-align: middle;
  border-bottom: 1px solid #e2e8f0;
}

.table-row:hover {
  background: rgba(45, 55, 72, 0.05);
}

/* Buttons */
.action-btn {
  font-family: 'Roboto', sans-serif;
  font-size: 0.9rem;
  padding: 0.6rem 1rem;
  border-radius: 10px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.modern-btn {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  font-weight: 500;
  padding: 0.75rem 1.5rem;
  border-radius: 10px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.modern-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.btn-primary {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  border: none;
  color: white;
}

.btn-secondary {
  background: #9ca3af;
  border: none;
  color: white;
}

.btn-danger {
  background: #ef4444;
  border: none;
  color: white;
}

.btn-success {
  background: #10b981;
  border: none;
  color: white;
}

.btn-warning {
  background: #f59e0b;
  border: none;
  color: white;
}

/* Badges */
.badge {
  font-family: 'Roboto', sans-serif;
  font-size: 0.9rem;
  padding: 0.5rem 1rem;
  border-radius: 10px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

/* Form */
.form-container {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  background-color: #ffffff;
  color: #2d3748;
}

.form-label {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  font-weight: 500;
  color: #2d3748;
  margin-bottom: 0.25rem;
}

.modern-input {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  padding: 0.75rem;
  background-color: #ffffff;
  color: #2d3748;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.modern-input:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.2);
}

/* Toast Notifications */
.toast-container {
  z-index: 1050;
}

.toast {
  font-family: 'Roboto', sans-serif;
  background: #2d3748;
  border: 2px solid #4a5568;
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
  animation: fadeIn 0.3s ease-out;
}

.toast-header {
  background: transparent;
  border: none;
  padding: 1rem;
}

.toast-body {
  padding: 1rem;
}

.bg-success {
  background: #10b981 !important;
}

.bg-error {
  background: #ef4444 !important;
}

/* Animations */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Responsive */
@media (max-width: 768px) {
  .danh-muc-management {
    padding: 0;
  }

  .card-header {
    padding: 1rem;
  }

  .title {
    font-size: 1.5rem;
  }

  .section-title {
    font-size: 1.2rem;
  }

  .nav-pills .nav-link {
    font-size: 0.9rem;
    padding: 0.5rem 1rem;
  }

  .modern-table th,
  .modern-table td {
    font-size: 0.85rem;
    padding: 0.75rem;
  }

  .action-btn {
    padding: 0.5rem;
    font-size: 0.8rem;
  }

  .btn-group {
    flex-direction: column;
    gap: 0.5rem;
  }

  .btn-group .action-btn {
    width: 100%;
  }

  .modern-input {
    padding: 0.5rem;
  }
}
</style>
