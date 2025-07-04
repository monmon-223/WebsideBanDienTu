
<template>
  <div class="container-fluid mt-4">
    <div class="row justify-content-center">
      <div class="col-12 col-xl-11">
        <div class="main-card">
          <div class="card-header text-center">
            <h1 class="title mb-2">
              <i class="fas fa-box-open me-2"></i> Quản Lý Thương Hiệu Sản Phẩm
            </h1>
            <p class="header-subtitle">Hệ thống quản lý thông tin thương hiệu</p>
          </div>

          <!-- Tabs -->
          <div class="nav-container">
            <ul class="nav nav-pills nav-justified mb-3" id="myTab" role="tablist">
              <li class="nav-item" role="presentation">
                <button class="nav-link active" id="form-tab" data-bs-toggle="tab" data-bs-target="#form" type="button" role="tab" aria-controls="form" aria-selected="true">
                  <i class="fas fa-edit me-2"></i> Form
                </button>
              </li>
              <li class="nav-item" role="presentation">
                <button class="nav-link" id="list-tab" data-bs-toggle="tab" data-bs-target="#list" type="button" role="tab" aria-controls="list" aria-selected="false">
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
                    <i class="fas fa-edit me-2"></i> {{ editingItem ? 'Sửa Thương Hiệu' : 'Thêm Thương Hiệu' }}
                  </h5>
                </div>
                <form @submit.prevent="saveThuongHieu" enctype="multipart/form-data">
                  <div class="mb-3">
                    <label class="form-label fw-bold">
                      <i class="fas fa-tag me-2"></i> Tên Thương Hiệu
                    </label>
                    <input v-model="formData.tenThuongHieu" type="text" class="form-control modern-input" required />
                  </div>
                  <div class="mb-3">
                    <label class="form-label fw-bold">
                      <i class="fas fa-globe me-2"></i> Quốc Gia
                    </label>
                    <input v-model="formData.quocGia" type="text" class="form-control modern-input" />
                  </div>
                  <div class="mb-3">
                    <label class="form-label fw-bold">
                      <i class="fas fa-shield-alt me-2"></i> Thời Hạn Bảo Hành (tháng)
                    </label>
                    <select v-model.number="formData.thoiHanBaoHanh" class="form-select modern-input" :disabled="editingItem && !formData.thoiHanBaoHanh">
                      <option value=null>Chọn thời hạn bảo hành</option>
                      <option v-for="option in warrantyOptions" :key="option" :value="option">{{ option }}</option>
                    </select>
                  </div>
                  <div class="d-flex justify-content-end gap-2">
                    <button type="submit" class="btn btn-primary modern-btn" :disabled="isProcessing">
                      <i class="fas fa-save me-2"></i> {{ editingItem ? 'Cập nhật' : 'Lưu' }}
                    </button>
                    <button type="button" class="btn btn-secondary modern-btn" @click="resetForm">
                      <i class="fas fa-times me-2"></i> Hủy
                    </button>
                  </div>
                </form>
              </div>
            </div>

            <!-- List Tab -->
            <div class="tab-pane fade" id="list" role="tabpanel" aria-labelledby="list-tab">
              <div class="content-section">
                <div class="section-header d-flex justify-content-between align-items-center">
                  <h5 class="section-title">
                    <i class="fas fa-list me-2"></i> Danh Sách Thương Hiệu
                  </h5>
                </div>
                <div class="mb-3">
                  <input v-model="filterText" type="text" class="form-control modern-input w-50" placeholder="Nhập tên thương hiệu..." @input="filterThuongHieu" />
                </div>
                <div class="table-container">
                  <div class="table-responsive">
                    <table class="table table-hover modern-table">
                      <thead>
                        <tr>
                          <th><i class="fas fa-key me-2"></i> Mã Thương Hiệu</th>
                          <th><i class="fas fa-tag me-2"></i> Tên Thương Hiệu</th>
                          <th><i class="fas fa-globe me-2"></i> Quốc Gia</th>
                          <th><i class="fas fa-shield-alt me-2"></i> Thời Hạn Bảo Hành (tháng)</th>
                          <th><i class="fas fa-info-circle me-2"></i> Trạng thái</th>
                          <th><i class="fas fa-cog me-2"></i> Hành Động</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="item in filteredList" :key="item.maThuongHieu" class="table-row align-middle">
                          <td>{{ item.maThuongHieu }}</td>
                          <td>{{ item.tenThuongHieu }}</td>
                          <td>{{ item.quocGia || 'N/A' }}</td>
                          <td>{{ item.thoiHanBaoHanh || 'N/A' }}</td>
                          <td><span :class="{'badge bg-success': !item.daXoa, 'badge bg-danger': item.daXoa}">{{ item.daXoa ? 'Đã xóa' : 'Hoạt động' }}</span></td>
                          <td>
                            <div v-if="!item.daXoa" class="btn-group">
                              <button @click="editThuongHieu(item)" class="btn btn-warning btn-sm modern-btn me-2">
                                <i class="fas fa-edit me-1"></i> Sửa
                              </button>
                              <button @click="openDeleteModal(item.maThuongHieu)" class="btn btn-danger btn-sm modern-btn">
                                <i class="fas fa-trash me-1"></i> Xóa
                              </button>
                            </div>
                            <div v-else>
                              <button @click="activateThuongHieu(item.maThuongHieu)" class="btn btn-success btn-sm modern-btn">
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
        </div>

        <!-- Modal thông báo -->
        <div v-if="showModal" class="modal fade show d-block" tabindex="-1" @click.self="showModal = false">
          <div class="modal-overlay"></div>
          <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content modern-modal" style="z-index: 1051;">
              <div class="modal-header" style="background-color: #154592; padding: 1rem;">
                <h5 class="modal-title" style="color: white;">
                  {{ modalTitle }}
                </h5>
                <button type="button" class="btn-close btn-close-white" @click="showModal = false"></button>
              </div>
              <div class="modal-body">
                {{ modalMessage }}
              </div>
              <div class="modal-footer">
                <button type="button" class="btn btn-secondary modern-btn" @click="showModal = false">Đóng</button>
              </div>
            </div>
          </div>
        </div>

        <!-- Modal xác nhận xóa -->
        <div v-if="showDeleteModal" class="modal fade show d-block" tabindex="-1" @click.self="showDeleteModal = false">
          <div class="modal-overlay"></div>
          <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content modern-modal" style="z-index: 1051;">
              <div class="modal-header" style="background-color: #dc2626; padding: 1rem;">
                <h5 class="modal-title" style="color: white;">
                  <i class="fas fa-exclamation-triangle me-2"></i> Xác Nhận Xóa Thương Hiệu
                </h5>
                <button type="button" class="btn-close btn-close-white" @click="showDeleteModal = false"></button>
              </div>
              <div class="modal-body text-center">
                <p>Bạn có chắc muốn xóa thương hiệu sau?</p>
                <ul class="list-group">
                  <li class="list-group-item"><strong>Mã Thương Hiệu:</strong> {{ deleteItem.maThuongHieu }}</li>
                  <li class="list-group-item"><strong>Tên Thương Hiệu:</strong> {{ deleteItem.tenThuongHieu }}</li>
                  <li class="list-group-item"><strong>Quốc Gia:</strong> {{ deleteItem.quocGia || 'N/A' }}</li>
                  <li class="list-group-item"><strong>Thời Hạn Bảo Hành:</strong> {{ deleteItem.thoiHanBaoHanh || 'N/A' }} tháng</li>
                </ul>
              </div>
              <div class="modal-footer">
                <button type="button" class="btn btn-secondary modern-btn" @click="showDeleteModal = false">Hủy</button>
                <button type="button" class="btn btn-danger modern-btn" @click="confirmDelete">Xác Nhận Xóa</button>
              </div>
            </div>
          </div>
        </div>

        <!-- Toast Notifications (đồng bộ với MediaManagement.vue) -->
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
  </div>
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      thuongHieuList: [],
      filteredList: [],
      formData: {
        tenThuongHieu: '',
        quocGia: '',
        thoiHanBaoHanh: null
      },
      warrantyOptions: [6, 12, 24, 36, 48, 60],
      editingItem: null,
      filterText: '',
      showModal: false,
      modalTitle: '',
      modalMessage: '',
      showDeleteModal: false,
      deleteItem: null,
      isProcessing: false,
      showToast: false,
      toastType: 'success',
      toastTitle: '',
      toastMessage: '',
      apiUrl: 'http://localhost:8080/api/admin/thuong-hieu'
    };
  },
  mounted() {
    this.fetchThuongHieuList();
  },
  methods: {
    async fetchThuongHieuList() {
      try {
        const response = await axios.get(this.apiUrl);
        this.thuongHieuList = response.data;
        this.filteredList = [...this.thuongHieuList];
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách thương hiệu.');
        console.error('Lỗi khi tải danh sách:', error);
      }
    },
    filterThuongHieu() {
      this.filteredList = this.thuongHieuList.filter(item =>
        item.tenThuongHieu.toLowerCase().includes(this.filterText.toLowerCase())
      );
    },
    async saveThuongHieu() {
      if (this.isProcessing) return;
      this.isProcessing = true;
      const dataToSend = {
        tenThuongHieu: this.formData.tenThuongHieu,
        quocGia: this.formData.quocGia,
        thoiHanBaoHanh: this.formData.thoiHanBaoHanh
      };

      try {
        if (this.editingItem) {
          await axios.put(`${this.apiUrl}/${this.editingItem.maThuongHieu}`, dataToSend);
          this.showNotification('success', 'Thành công', 'Cập nhật thương hiệu thành công.');
        } else {
          await axios.post(this.apiUrl, dataToSend);
          this.showNotification('success', 'Thành công', 'Thêm thương hiệu thành công.');
        }
        this.fetchThuongHieuList();
        this.resetForm();
      } catch (error) {
        this.showNotification('error', 'Lỗi', `Không thể lưu thương hiệu: ${error.message}`);
        console.error('Lỗi khi lưu thương hiệu:', error);
      } finally {
        this.isProcessing = false;
      }
    },
    editThuongHieu(item) {
      this.editingItem = { ...item };
      this.formData = {
        tenThuongHieu: item.tenThuongHieu,
        quocGia: item.quocGia || '',
        thoiHanBaoHanh: item.thoiHanBaoHanh || null
      };
      const tab = new bootstrap.Tab(document.querySelector('#form-tab'));
      tab.show();
    },
    openDeleteModal(maThuongHieu) {
      const item = this.thuongHieuList.find(th => th.maThuongHieu === maThuongHieu);
      this.deleteItem = { ...item };
      this.showDeleteModal = true;
    },
    async confirmDelete() {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        await axios.delete(`${this.apiUrl}/${this.deleteItem.maThuongHieu}`);
        this.fetchThuongHieuList();
        this.showNotification('success', 'Thành công', 'Xóa thương hiệu thành công.');
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể xóa thương hiệu.');
        console.error('Lỗi khi xóa thương hiệu:', error);
      } finally {
        this.showDeleteModal = false;
        this.isProcessing = false;
      }
    },
    async activateThuongHieu(maThuongHieu) {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        await axios.put(`${this.apiUrl}/activate/${maThuongHieu}`);
        this.fetchThuongHieuList();
        this.showNotification('success', 'Thành công', 'Kích hoạt lại thương hiệu thành công.');
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể kích hoạt lại thương hiệu.');
        console.error('Lỗi khi kích hoạt lại:', error);
      } finally {
        this.isProcessing = false;
      }
    },
    resetForm() {
      this.formData = {
        tenThuongHieu: '',
        quocGia: '',
        thoiHanBaoHanh: null
      };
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

.container-fluid {
  background: linear-gradient(135deg, #f0f4f8 0%, #d9e2ec 100%);
  min-height: 100vh;
  padding: 2rem 1rem;
}

.main-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.card-header {
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  color: white;
  padding: 1.5rem;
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
  text-align: center;
}

.table-row:hover {
  background: rgba(45, 55, 72, 0.05);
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

.btn-primary.modern-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  border: none;
  color: white;
}

.btn-secondary.modern-btn {
  background: #9ca3af;
  border: none;
  color: white;
}

.btn-success.modern-btn {
  background: #10b981;
  border: none;
  color: white;
}

.btn-warning.modern-btn {
  background: #f59e0b;
  border: none;
  color: white;
}

.btn-danger.modern-btn {
  background: #ef4444;
  border: none;
  color: white;
}

.btn-info.modern-btn {
  background: #3b82f6;
  border: none;
  color: white;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1040;
  pointer-events: auto;
}

.modern-modal {
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
  background-color: #ffffff;
  border: none;
  overflow: hidden;
  z-index: 1051;
}

.modal-header {
  padding: 1rem;
  border-bottom: 2px solid #e2e8f0;
}

.modal-title {
  font-family: 'Roboto', sans-serif;
  font-size: 1.2rem;
  font-weight: 600;
  color: white;
}

.modal-body {
  padding: 1.5rem;
}

.modal-footer {
  padding: 1rem;
  border-top: 2px solid #e2e8f0;
  background-color: #f9fafb;
}

.badge {
  font-family: 'Roboto', sans-serif;
  font-size: 0.9rem;
  padding: 0.5rem 1rem;
  border-radius: 10px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.toast-container {
  z-index: 1050;
}

.toast {
  font-family: 'Roboto', sans-serif;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  animation: fadeIn 0.3s ease-out;
}

.toast-header {
  background: transparent;
  border: none;
  padding: 0.75rem 1rem;
  color: white;
}

.toast-body {
  padding: 0.75rem 1rem;
  color: white;
}

.bg-success {
  background: #10b981 !important;
}

.bg-error {
  background: #ef4444 !important;
}

@media (max-width: 768px) {
  .container-fluid {
    padding: 1rem 0.5rem;
  }

  .title {
    font-size: 1.5rem;
  }

  .card-header {
    padding: 1rem;
  }

  .content-section {
    padding: 1rem;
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

  .modern-btn {
    padding: 0.5rem 1rem;
    font-size: 0.9rem;
  }

  .btn-group {
    flex-direction: column;
    gap: 0.5rem;
  }

  .btn-group .modern-btn {
    width: 100%;
  }

  .modal-dialog {
    margin: 0.5rem;
  }
}

@media (max-width: 576px) {
  .nav-pills {
    flex-direction: column;
  }

  .nav-pills .nav-link {
    margin-bottom: 0.4rem;
  }

  .modern-table th,
  .modern-table td {
    font-size: 0.8rem;
    padding: 0.5rem;
  }

  .modal-dialog {
    margin: 0.25rem;
  }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
