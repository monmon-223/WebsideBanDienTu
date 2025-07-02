<template>
  <div class="container-fluid mt-4">
    <div class="row justify-content-center">
      <div class="col-12 col-xl-11">
        <div class="main-card">
          <div class="card-header text-center">
            <h1 class="title mb-2">
              <i class="fas fa-box-open me-3"></i>Quản Lý Thương Hiệu Sản Phẩm
            </h1>
            <p class="header-subtitle">Hệ thống quản lý thông tin thương hiệu</p>
          </div>

          <!-- Tabs -->
          <div class="nav-container">
            <ul class="nav nav-pills nav-justified mb-3" id="myTab" role="tablist">
              <li class="nav-item" role="presentation">
                <button class="nav-link active" id="form-tab" data-bs-toggle="tab" data-bs-target="#form" type="button" role="tab" aria-controls="form" aria-selected="true">
                  <i class="fas fa-edit me-2"></i>Form
                </button>
              </li>
              <li class="nav-item" role="presentation">
                <button class="nav-link" id="list-tab" data-bs-toggle="tab" data-bs-target="#list" type="button" role="tab" aria-controls="list" aria-selected="false">
                  <i class="fas fa-list me-2"></i>Danh Sách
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
                    <i class="fas fa-edit me-2"></i>{{ editingItem ? 'Sửa Thương Hiệu' : 'Thêm Thương Hiệu' }}
                  </h5>
                </div>
                <form @submit.prevent="saveThuongHieu" enctype="multipart/form-data">
                  <div class="mb-3">
                    <label class="form-label fw-bold">
                      <i class="fas fa-tag me-2"></i>Tên Thương Hiệu
                    </label>
                    <input v-model="formData.tenThuongHieu" type="text" class="form-control modern-input" required />
                  </div>
                  <div class="mb-3">
                    <label class="form-label fw-bold">
                      <i class="fas fa-globe me-2"></i>Quốc Gia
                    </label>
                    <input v-model="formData.quocGia" type="text" class="form-control modern-input" />
                  </div>
                  <div class="mb-3">
                    <label class="form-label fw-bold">
                      <i class="fas fa-shield-alt me-2"></i>Thời Hạn Bảo Hành (tháng)
                    </label>
                    <select v-model.number="formData.thoiHanBaoHanh" class="form-select modern-select" :disabled="editingItem && !formData.thoiHanBaoHanh">
                      <option value=null>Chọn thời hạn bảo hành</option>
                      <option v-for="option in warrantyOptions" :key="option" :value="option">{{ option }}</option>
                    </select>
                  </div>
                  <div class="d-flex justify-content-end gap-3">
                    <button type="submit" class="btn btn-success modern-btn">
                      <i class="fas fa-save me-2"></i>{{ editingItem ? 'Cập nhật' : 'Lưu' }}
                    </button>
                    <button type="button" class="btn btn-secondary modern-btn" @click="resetForm">
                      <i class="fas fa-times me-2"></i>Hủy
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
                    <i class="fas fa-list me-2"></i>Danh Sách Thương Hiệu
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
                          <th><i class="fas fa-key me-2"></i>Mã Thương Hiệu</th>
                          <th><i class="fas fa-tag me-2"></i>Tên Thương Hiệu</th>
                          <th><i class="fas fa-globe me-2"></i>Quốc Gia</th>
                          <th><i class="fas fa-shield-alt me-2"></i>Thời Hạn Bảo Hành (tháng)</th>
                          <th><i class="fas fa-info-circle me-2"></i>Trạng thái</th>
                          <th><i class="fas fa-cog me-2"></i>Hành Động</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="item in filteredList" :key="item.maThuongHieu" class="table-row align-middle">
                          <td>{{ item.maThuongHieu }}</td>
                          <td>{{ item.tenThuongHieu }}</td>
                          <td>{{ item.quocGia || 'N/A' }}</td>
                          <td>{{ item.thoiHanBaoHanh || 'N/A' }}</td>
                          <td><span :class="{'status-active': !item.daXoa, 'status-deleted': item.daXoa}">{{ item.daXoa ? 'Đã xóa' : 'Hoạt động' }}</span></td>
                          <td>
                            <div v-if="!item.daXoa" class="btn-group">
                              <button @click="editThuongHieu(item)" class="btn btn-warning modern-btn btn-sm me-2">
                                <i class="fas fa-edit me-2"></i>Sửa
                              </button>
                              <button @click="openDeleteModal(item.maThuongHieu)" class="btn btn-danger modern-btn btn-sm">
                                <i class="fas fa-trash me-2"></i>Xóa
                              </button>
                            </div>
                            <div v-else>
                              <button @click="activateThuongHieu(item.maThuongHieu)" class="btn btn-success modern-btn btn-sm">
                                <i class="fas fa-undo me-2"></i>Kích hoạt lại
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
            <div class="modal-content modern-modal">
              <div class="modal-header bg-primary text-white">
                <h5 class="modal-title">{{ modalTitle }}</h5>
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
            <div class="modal-content modern-modal">
              <div class="modal-header bg-danger text-white">
                <h5 class="modal-title">Xác Nhận Xóa Thương Hiệu</h5>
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
        this.showNotification('Lỗi', 'Không thể tải danh sách thương hiệu.');
        console.error('Lỗi khi tải danh sách:', error);
      }
    },
    filterThuongHieu() {
      this.filteredList = this.thuongHieuList.filter(item =>
        item.tenThuongHieu.toLowerCase().includes(this.filterText.toLowerCase())
      );
    },
    async saveThuongHieu() {
      const dataToSend = {
        tenThuongHieu: this.formData.tenThuongHieu,
        quocGia: this.formData.quocGia,
        thoiHanBaoHanh: this.formData.thoiHanBaoHanh
      };

      try {
        if (this.editingItem) {
          await axios.put(`${this.apiUrl}/${this.editingItem.maThuongHieu}`, dataToSend);
          this.showNotification('Thành công', 'Cập nhật thương hiệu thành công.');
        } else {
          await axios.post(this.apiUrl, dataToSend);
          this.showNotification('Thành công', 'Thêm thương hiệu thành công.');
        }
        this.fetchThuongHieuList();
        this.resetForm();
      } catch (error) {
        this.showNotification('Lỗi', `Không thể lưu thương hiệu: ${error.message}`);
        console.error('Lỗi khi lưu thương hiệu:', error);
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
      try {
        await axios.delete(`${this.apiUrl}/${this.deleteItem.maThuongHieu}`);
        this.fetchThuongHieuList();
        this.showNotification('Thành công', 'Xóa thương hiệu thành công.');
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể xóa thương hiệu.');
        console.error('Lỗi khi xóa thương hiệu:', error);
      } finally {
        this.showDeleteModal = false;
      }
    },
    async activateThuongHieu(maThuongHieu) {
      try {
        await axios.put(`${this.apiUrl}/activate/${maThuongHieu}`);
        this.fetchThuongHieuList();
        this.showNotification('Thành công', 'Kích hoạt lại thương hiệu thành công.');
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể kích hoạt lại thương hiệu.');
        console.error('Lỗi khi kích hoạt lại:', error);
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
    showNotification(title, message) {
      this.modalTitle = title;
      this.modalMessage = message;
      this.showModal = true;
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
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-header {
  background: linear-gradient(135deg, #5a67d8 0%, #4c51bf 100%);
  color: white;
  padding: 1.5rem;
  border: none;
}

.title {
  font-size: 2rem;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-subtitle {
  color: #a0aec0;
  font-size: 0.9rem;
  font-weight: 400;
}

.nav-container {
  background: #edf2f7;
  padding: 0.5rem 0;
}

.nav-pills .nav-link {
  border-radius: 8px;
  background: transparent;
  color: #4a5568;
  font-weight: 500;
  padding: 0.8rem 1.2rem;
  border: none;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.nav-pills .nav-link:hover {
  background: rgba(90, 103, 216, 0.1);
  color: #5a67d8;
  transform: translateY(-1px);
}

.nav-pills .nav-link.active {
  background: linear-gradient(135deg, #5a67d8 0%, #4c51bf 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(90, 103, 216, 0.2);
}

.content-section {
  padding: 1.5rem;
}

.section-header {
  margin-bottom: 1rem;
  padding-bottom: 0.8rem;
  border-bottom: 1px solid #e2e8f0;
}

.section-title {
  color: #2d3748;
  font-weight: 600;
  font-size: 1.1rem;
  margin: 0;
}

.table-container {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.03);
}

.modern-table {
  margin: 0;
  border: none;
}

.modern-table thead {
  background: linear-gradient(135deg, #5a67d8 0%, #4c51bf 100%);
}

.modern-table thead th {
  border: none;
  padding: 1rem 1.2rem;
  font-weight: 600;
  color: #2d3748;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.3px;
  white-space: nowrap;
  text-align: center;
}

.modern-table tbody td {
  border: none;
  padding: 1rem 1.2rem;
  vertical-align: middle;
  border-bottom: 1px solid #edf2f7;
  text-align: center;
}

.table-row {
  animation: fadeIn 0.2s ease-out;
}

.modern-input {
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  padding: 0.75rem;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.modern-input:focus {
  border-color: #5a67d8;
  box-shadow: 0 0 0 3px rgba(90, 103, 216, 0.2);
}

.modern-select {
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  padding: 0.75rem;
  transition: border-color 0.3s ease;
}

.modern-select:focus {
  border-color: #5a67d8;
  box-shadow: 0 0 0 3px rgba(90, 103, 216, 0.2);
}

.modern-btn {
  padding: 0.6rem 1.2rem;
  border-radius: 8px;
  font-weight: 600;
  border: none;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.modern-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.btn-primary.modern-btn {
  background: linear-gradient(135deg, #5a67d8 0%, #4c51bf 100%);
}

.btn-secondary.modern-btn {
  background: #6c757d;
}

.btn-success.modern-btn {
  background: #38a169;
}

.btn-warning.modern-btn {
  background: #ecc94b;
}

.btn-danger.modern-btn {
  background: #e53e3e;
}

.btn-info.modern-btn {
  background: #3182ce;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.2);
  z-index: -1;
}

.modern-modal {
  border: none;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  transform: scale(1.01);
  background: white;
  animation: modalFadeIn 0.2s ease-out;
}

.modern-modal .modal-header {
  border: none;
  padding: 1.2rem 1.5rem;
}

.modern-modal .modal-body {
  padding: 1.5rem;
}

.modern-modal .modal-footer {
  border: none;
  padding: 0.8rem 1.5rem 1.5rem;
  background: #f8fafc;
}

.status-active {
  color: #38a169;
  font-weight: 600;
}

.status-deleted {
  color: #e53e3e;
  font-weight: 600;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes modalFadeIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1.01); }
}

@media (max-width: 768px) {
  .container-fluid {
    padding: 1.5rem 0.5rem;
  }

  .title {
    font-size: 1.6rem;
  }

  .card-header {
    padding: 1.2rem;
  }

  .content-section {
    padding: 1rem;
  }

  .nav-pills .nav-link {
    padding: 0.6rem 1rem;
    font-size: 0.85rem;
  }

  .modern-table thead th,
  .modern-table tbody td {
    padding: 0.6rem 1rem;
    font-size: 0.85rem;
  }

  .modern-btn {
    width: 100%;
    margin-bottom: 0.5rem;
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

  .modern-table thead th,
  .modern-table tbody td {
    font-size: 0.8rem;
    padding: 0.5rem;
  }
}</style>