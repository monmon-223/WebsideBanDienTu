<template>
  <div class="danh-muc-management">
    <div class="main-card">
      <div class="card-header">
        <h1 class="title"><i class="fas fa-sitemap me-2"></i> Quản Lý Danh Mục Sản Phẩm</h1>
        <p class="header-subtitle">Hệ thống quản lý danh mục sản phẩm</p>
      </div>

      <!-- Tabs -->
      <div class="nav-container">
        <ul class="nav nav-pills nav-justified mb-3">
          <li class="nav-item">
            <button class="nav-link active" id="form-tab" data-bs-toggle="tab" data-bs-target="#form">
              <i class="fas fa-plus-circle me-2"></i> Form
            </button>
          </li>
          <li class="nav-item">
            <button class="nav-link" id="list-tab" data-bs-toggle="tab" data-bs-target="#list">
              <i class="fas fa-list me-2"></i> Danh Sách
            </button>
          </li>
        </ul>
      </div>

      <div class="tab-content">
        <!-- Form -->
        <div class="tab-pane fade show active" id="form">
          <div class="content-section">
            <h5 class="section-title">
              <i class="fas fa-edit me-2"></i> {{ editingItem ? 'Sửa Danh Mục' : 'Thêm Danh Mục' }}
            </h5>
            <form @submit.prevent="saveDanhMuc" class="form-container">
              <div class="mb-3">
                <label class="form-label">Tên Danh Mục</label>
                <input v-model="formData.tenDanhMuc" type="text" class="form-control modern-input" required />
              </div>
              <div class="mb-3">
                <label class="form-label">Mô Tả</label>
                <textarea v-model="formData.moTa" rows="3" class="form-control modern-input"></textarea>
              </div>
              <div class="mb-3">
                <label class="form-label">Icon (URL hoặc class FontAwesome)</label>
                <input v-model="formData.icon" type="text" class="form-control modern-input" />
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

        <!-- Danh Sách -->
        <div class="tab-pane fade" id="list">
          <div class="content-section">
            <h5 class="section-title"><i class="fas fa-list me-2"></i> Danh Sách Danh Mục</h5>

            <div class="mb-3">
              <label class="form-label">Lọc theo tên:</label>
              <div class="input-group">
                <span class="input-group-text"><i class="fas fa-search"></i></span>
                <input v-model="filterText" class="form-control search-input" placeholder="Nhập tên danh mục..." @input="filterDanhMuc" />
              </div>
            </div>

            <div class="table-responsive table-container">
              <table class="table table-hover modern-table">
                <thead>
                  <tr>
                    <th>Mã</th>
                    <th>Tên</th>
                    <th>Mô Tả</th>
                    <th>Icon</th>
                    <th>Trạng Thái</th>
                    <th>Hành Động</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in filteredList" :key="item.maDanhMuc">
                    <td class="fw-bold text-primary">{{ item.maDanhMuc }}</td>
                    <td>{{ item.tenDanhMuc }}</td>
                    <td>{{ item.moTa || '...' }}</td>
                    <td>
                      <img v-if="item.icon?.startsWith('http')" :src="item.icon" width="32" height="32" />
                      <i v-else :class="item.icon || 'fas fa-image'"></i>
                    </td>
                    <td>
                      <span :class="item.daXoa ? 'badge bg-danger' : 'badge bg-success'">
                        <i :class="item.daXoa ? 'fas fa-times' : 'fas fa-check'" class="me-1"></i>
                        {{ item.daXoa ? 'Đã xóa' : 'Hoạt động' }}
                      </span>
                    </td>
                    <td>
                      <div v-if="!item.daXoa" class="btn-group">
                        <button class="btn btn-warning btn-sm" @click="editDanhMuc(item)"><i class="fas fa-edit"></i></button>
                        <button class="btn btn-danger btn-sm" @click="deleteDanhMuc(item.maDanhMuc)"><i class="fas fa-trash"></i></button>
                      </div>
                      <div v-else>
                        <button class="btn btn-success btn-sm" @click="activateDanhMuc(item.maDanhMuc)">
                          <i class="fas fa-undo me-1"></i> Kích hoạt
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

      <!-- Toast -->
      <div class="toast-container position-fixed bottom-0 end-0 p-3">
        <div v-if="showToast" :class="`toast show text-white bg-${toastType}`" role="alert">
          <div class="toast-header">
            <i :class="`fas ${toastType === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'} me-2`"></i>
            <strong class="me-auto">{{ toastTitle }}</strong>
            <button type="button" class="btn-close btn-close-white" @click="hideToast"></button>
          </div>
          <div class="toast-body">{{ toastMessage }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { api } from "../../services/api"; // ✅ Import đúng như bạn yêu cầu

export default {
  data() {
    return {
      danhMucList: [],
      filteredList: [],
      formData: { tenDanhMuc: '', moTa: '', icon: '' },
      editingItem: null,
      filterText: '',
      isProcessing: false,
      showToast: false,
      toastType: 'success',
      toastTitle: '',
      toastMessage: ''
    };
  },
  mounted() {
    this.fetchDanhMucList();
  },
  methods: {
    async fetchDanhMucList() {
      try {
        const data = await api.get('admin/danh-muc');
        this.danhMucList = data;
        this.filteredList = [...data];
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể tải danh mục');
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
      const payload = { ...this.formData };
      try {
        if (this.editingItem) {
          await api.put(`admin/danh-muc/${this.editingItem.maDanhMuc}`, payload);
          this.showNotification('success', 'Thành công', 'Cập nhật danh mục thành công.');
        } else {
          await api.post(`admin/danh-muc`, payload);
          this.showNotification('success', 'Thành công', 'Thêm danh mục thành công.');
        }
        await this.fetchDanhMucList();
        this.resetForm();
      } catch (error) {
        this.showNotification('error', 'Lỗi', `Không thể lưu danh mục: ${error.response?.data?.message || error.message}`);
        console.error('Lỗi khi lưu danh mục:', error);
      } finally {
        this.isProcessing = false;
      }
    },
    async deleteDanhMuc(id) {
      if (!confirm('Bạn có chắc chắn muốn xóa?')) return;
      try {
        await api.delete(`admin/danh-muc/${id}`);
        await this.fetchDanhMucList();
        this.showNotification('success', 'Thành công', 'Đã xóa danh mục');
      } catch {
        this.showNotification('error', 'Lỗi', 'Không thể xóa danh mục');
      }
    },
    async activateDanhMuc(id) {
      try {
        await api.put(`admin/danh-muc/activate/${id}`);
        await this.fetchDanhMucList();
        this.showNotification('success', 'Thành công', 'Đã kích hoạt lại');
      } catch {
        this.showNotification('error', 'Lỗi', 'Không thể kích hoạt');
      }
    },
    editDanhMuc(item) {
      this.editingItem = { ...item };
      this.formData = { ...item };
      const tab = new bootstrap.Tab(document.querySelector('#form-tab'));
      tab.show();
    },
    resetForm() {
      this.editingItem = null;
      this.formData = { tenDanhMuc: '', moTa: '', icon: '' };
    },
    showNotification(type, title, message) {
      this.toastType = type;
      this.toastTitle = title;
      this.toastMessage = message;
      this.showToast = true;
      setTimeout(this.hideToast, 4000);
    },
    hideToast() {
      this.showToast = false;
    }
  }
};
</script>



<style scoped>
/* CSS giữ nguyên như bạn cũ, có thể bổ sung thêm nếu cần */
</style>
