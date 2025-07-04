```vue
<template>
  <div class="product-management">
    <div class="main-card">
      <!-- Header -->
      <div class="card-header">
        <h1 class="title">
          <i class="fas fa-sliders-h me-2"></i> Quản Lý Thông Số Sản Phẩm
        </h1>
        <p class="header-subtitle">Hệ thống quản lý thông số và danh mục sản phẩm</p>
      </div>

      <!-- Navigation Pills -->
      <div class="nav-container">
        <ul class="nav nav-pills nav-justified mb-3" id="myTab" role="tablist">
          <li class="nav-item" role="presentation">
            <button 
              class="nav-link active" 
              id="list-tab" 
              data-bs-toggle="tab" 
              data-bs-target="#list" 
              type="button" 
              role="tab" 
              aria-controls="list" 
              aria-selected="true"
            >
              <i class="fas fa-list me-2"></i> Danh Sách Sản Phẩm
            </button>
          </li>
          <li class="nav-item" role="presentation">
            <button 
              class="nav-link" 
              id="detail-tab" 
              data-bs-toggle="tab" 
              data-bs-target="#detail" 
              type="button" 
              role="tab" 
              aria-controls="detail" 
              aria-selected="false"
            >
              <i class="fas fa-sliders-h me-2"></i> Thông Số Sản Phẩm
            </button>
          </li>
        </ul>
      </div>

      <!-- Tab Content -->
      <div class="tab-content" id="myTabContent">
        <!-- Tab Danh Sách Sản Phẩm -->
        <div class="tab-pane fade show active" id="list" role="tabpanel" aria-labelledby="list-tab">
          <div class="content-section">
            <div class="section-header">
              <h5 class="section-title">
                <i class="fas fa-box me-2"></i> Danh Sách Sản Phẩm
              </h5>
            </div>

            <!-- Search Bar -->
            <div class="filter-container mb-4">
              <div class="input-group" style="max-width: 400px;">
                <span class="input-group-text">
                  <i class="fas fa-search"></i>
                </span>
                <input 
                  v-model="filterText" 
                  type="text" 
                  class="form-control modern-input" 
                  placeholder="Tìm kiếm sản phẩm theo tên..." 
                  @input="filterSanPham"
                />
              </div>
            </div>

            <!-- Products Table -->
            <div class="table-container">
              <div class="table-responsive">
                <table class="table table-hover modern-table">
                  <thead>
                    <tr>
                      <th><i class="fas fa-box me-2"></i>Tên Sản Phẩm</th>
                      <th><i class="fas fa-dollar-sign me-2"></i>Giá (VNĐ)</th>
                      <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="item in filteredList" :key="item.maSanPham" class="table-row">
                      <td class="fw-bold text-primary">{{ item.tenSanPham }}</td>
                      <td>
                        <span class="badge bg-info rounded-pill">{{ item.gia.toLocaleString('vi-VN') }} đ</span>
                      </td>
                      <td>
                        <button 
                          @click="goToThongSo(item.maSanPham)" 
                          class="btn btn-primary modern-btn btn-sm"
                        >
                          <i class="fas fa-plus me-1"></i>Thêm Thông Số
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>

            <!-- Empty State -->
            <div v-if="filteredList.length === 0" class="empty-state">
              <div class="empty-state-content">
                <i class="fas fa-box-open empty-state-icon"></i>
                <h5 class="empty-state-title">Không có sản phẩm nào</h5>
                <p class="empty-state-text">Danh sách sản phẩm hiện đang trống.</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Tab Thông Số Sản Phẩm -->
        <div class="tab-pane fade" id="detail" role="tabpanel" aria-labelledby="detail-tab">
          <div class="content-section">
            <div class="section-header">
              <h5 class="section-title">
                <i class="fas fa-sliders-h me-2"></i>
                Quản Lý Thông Số
                <span v-if="selectedMaSanPham" class="text-primary">- Sản phẩm {{ selectedMaSanPham }}</span>
              </h5>
            </div>

            <!-- Action Button -->
            <div class="button-group mb-4 d-flex justify-content-end gap-3">
              <button 
                @click="openCreateModal" 
                class="btn btn-primary modern-btn" 
                :disabled="!selectedMaSanPham || !danhMucList.length"
              >
                <i class="fas fa-plus me-1"></i>Tạo Thông Số Mới
              </button>
            </div>

            <!-- Active Parameters by Category -->
            <div v-if="thongSoList.length > 0">
              <div v-for="(group, maDanhMuc) in groupedThongSoActive" :key="maDanhMuc" class="category-section">
                <h5 class="category-title">
                  <i class="fas fa-folder me-2"></i>
                  {{ danhMucMap[maDanhMuc] || 'Danh mục chưa xác định' }}
                </h5>
                <div class="table-container">
                  <div class="table-responsive">
                    <table class="table table-hover modern-table">
                      <thead>
                        <tr>
                          <th><i class="fas fa-tag me-2"></i>Tên Thông Số</th>
                          <th><i class="fas fa-info-circle me-2"></i>Giá Trị</th>
                          <th><i class="fas fa-sort-numeric-up me-2"></i>Thứ Tự</th>
                          <th><i class="fas fa-toggle-on me-2"></i>Trạng Thái</th>
                          <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="item in group.sort((a, b) => (a.thuTu || 0) - (b.thuTu || 0))" :key="item.maThongSo" class="table-row">
                          <td class="fw-bold text-primary">{{ item.tenThongSo || 'Chưa có' }}</td>
                          <td class="text-muted">{{ item.giaTri || 'Chưa có' }}</td>
                          <td>
                            <span class="badge bg-info rounded-pill">{{ item.thuTu !== null ? item.thuTu : 'Chưa đặt' }}</span>
                          </td>
                          <td>
                            <span class="badge bg-success">
                              <i class="fas fa-check me-1"></i>Hoạt động
                            </span>
                          </td>
                          <td>
                            <div class="btn-group" role="group">
                              <button 
                                @click="editThongSo(item.maThongSo)" 
                                class="btn btn-warning modern-btn btn-sm action-btn"
                              >
                                <i class="fas fa-edit"></i>
                              </button>
                              <button 
                                @click="confirmDeleteThongSo(item.maThongSo)" 
                                class="btn btn-danger modern-btn btn-sm action-btn"
                              >
                                <i class="fas fa-trash"></i>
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

            <!-- Empty State for Parameters -->
            <div v-else-if="selectedMaSanPham" class="empty-state">
              <div class="empty-state-content">
                <i class="fas fa-sliders-h empty-state-icon"></i>
                <h5 class="empty-state-title">Chưa có thông số nào</h5>
                <p class="empty-state-text">Hãy thêm thông số đầu tiên cho sản phẩm này.</p>
              </div>
            </div>

            <!-- Deleted Parameters Section -->
            <div v-if="thongSoList.some(item => item.daXoa)" class="category-section mt-5">
              <h5 class="category-title bg-danger text-white">
                <i class="fas fa-trash me-2"></i>Thông Số Đã Xóa
              </h5>
              <div class="table-container">
                <div class="table-responsive">
                  <table class="table table-hover modern-table">
                    <thead>
                      <tr>
                        <th><i class="fas fa-tag me-2"></i>Tên Thông Số</th>
                        <th><i class="fas fa-info-circle me-2"></i>Giá Trị</th>
                        <th><i class="fas fa-sort-numeric-up me-2"></i>Thứ Tự</th>
                        <th><i class="fas fa-toggle-on me-2"></i>Trạng Thái</th>
                        <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="item in thongSoList.filter(item => item.daXoa)" :key="item.maThongSo" class="table-row">
                        <td class="fw-bold"><del>{{ item.tenThongSo || 'Chưa có' }}</del></td>
                        <td><del>{{ item.giaTri || 'Chưa có' }}</del></td>
                        <td>
                          <span class="badge bg-secondary rounded-pill"><del>{{ item.thuTu !== null ? item.thuTu : 'Chưa đặt' }}</del></span>
                        </td>
                        <td>
                          <span class="badge bg-danger">
                            <i class="fas fa-times me-1"></i>Đã xóa
                          </span>
                        </td>
                        <td>
                          <button 
                            @click="activateThongSo(item.maThongSo)" 
                            class="btn btn-success modern-btn btn-sm action-btn"
                          >
                            <i class="fas fa-undo me-1"></i>Khôi phục
                          </button>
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
    </div>

    <!-- Modal Tạo/Sửa Thông Số -->
    <div v-if="showModal" class="modal-overlay-container">
      <div class="modal-overlay"></div>
      <div class="modal-dialog modal-dialog-centered" style="max-width: 600px; min-width: 300px;">
        <div class="modal-content highlighted-modal">
          <div class="modal-header" :class="{'bg-primary': mode === 'create', 'bg-warning': mode === 'edit'}" style="padding: 1rem;">
            <h5 class="modal-title text-white">
              <i :class="mode === 'create' ? 'fas fa-plus' : 'fas fa-edit'" class="me-2"></i>
              {{ mode === 'create' ? 'Tạo Thông Số Mới' : 'Chỉnh Sửa Thông Số' }}
            </h5>
            <button type="button" class="btn-close btn-close-white" @click="closeModal"></button>
          </div>
          <div class="modal-body" style="max-height: 70vh; overflow-y: auto; padding: 1.5rem;">
            <form @submit.prevent="saveThongSo" class="d-flex flex-column align-items-center">
              <div class="mb-4 w-100" style="max-width: 400px;">
                <label class="form-label">
                  <i class="fas fa-folder me-2"></i>Danh Mục Thông Số
                </label>
                <select v-model="thongSoForm.maDanhMucThongSo" class="form-select modern-input" required>
                  <option v-for="danhMuc in danhMucList" :key="danhMuc.maDanhMucThongSo" :value="danhMuc.maDanhMucThongSo">
                    {{ danhMuc.tenDanhMuc || 'Chưa có tên' }}
                  </option>
                </select>
              </div>
              <div class="mb-4 w-100" style="max-width: 400px;">
                <label class="form-label">
                  <i class="fas fa-tag me-2"></i>Tên Thông Số
                </label>
                <input v-model="thongSoForm.tenThongSo" type="text" class="form-control modern-input" required />
              </div>
              <div class="mb-4 w-100" style="max-width: 400px;">
                <label class="form-label">
                  <i class="fas fa-info-circle me-2"></i>Giá Trị
                </label>
                <input v-model="thongSoForm.giaTri" type="text" class="form-control modern-input" required />
              </div>
              <div class="mb-4 w-100" style="max-width: 400px;">
                <label class="form-label">
                  <i class="fas fa-sort-numeric-up me-2"></i>Thứ Tự
                </label>
                <input v-model.number="thongSoForm.thuTu" type="number" class="form-control modern-input" />
              </div>
              <div class="d-flex justify-content-end gap-3 w-100" style="max-width: 400px;">
                <button type="button" class="btn btn-secondary modern-btn" @click="closeModal">
                  <i class="fas fa-times me-2"></i>Hủy
                </button>
                <button type="submit" class="btn btn-primary modern-btn">
                  <i class="fas fa-save me-2"></i>Lưu Thông Số
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal Xác Nhận Xóa -->
    <div v-if="showDeleteModal" class="modal-overlay-container">
      <div class="modal-overlay"></div>
      <div class="modal-dialog modal-dialog-centered" style="max-width: 400px; min-width: 300px;">
        <div class="modal-content highlighted-modal">
          <div class="modal-header" style="background-color: #dc2626; padding: 1rem;">
            <h5 class="modal-title text-white">
              <i class="fas fa-exclamation-triangle me-2"></i>Xác Nhận Xóa
            </h5>
            <button type="button" class="btn-close btn-close-white" @click="closeDeleteModal"></button>
          </div>
          <div class="modal-body text-center" style="padding: 1.5rem; display: flex; flex-direction: column; align-items: center;">
            <div class="warning-icon mb-3">
              <i class="fas fa-trash-alt text-danger"></i>
            </div>
            <p class="mb-0">Bạn có chắc muốn xóa thông số này?</p>
            <small class="text-muted">Thông số sẽ được chuyển vào danh sách đã xóa và có thể khôi phục sau.</small>
          </div>
          <div class="modal-footer d-flex justify-content-center">
            <button type="button" class="btn btn-secondary modern-btn" @click="closeDeleteModal">
              <i class="fas fa-times me-2"></i>Hủy
            </button>
            <button type="button" class="btn btn-danger modern-btn" @click="deleteThongSoConfirmed">
              <i class="fas fa-trash me-2"></i>Xác Nhận Xóa
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Toast Notifications -->
    <div class="toast-container position-fixed bottom-0 end-0 p-3">
      <div v-if="showToast" :class="`toast show ${toastType === 'success' ? 'bg-success' : 'bg-danger'}`" role="alert">
        <div class="toast-header">
          <i :class="`fas ${toastType === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'} me-2`"></i>
          <strong class="me-auto">{{ toastType === 'success' ? 'Thành công' : 'Lỗi' }}</strong>
          <button type="button" class="btn-close btn-close-white" @click="hideToast"></button>
        </div>
        <div class="toast-body">
          {{ toastMessage }}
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
      sanPhamList: [],
      filteredList: [],
      filterText: '',
      selectedMaSanPham: '',
      thongSoList: [],
      danhMucList: [],
      danhMucMap: {},
      showModal: false,
      mode: 'create',
      thongSoForm: {
        maThongSo: '',
        maSanPham: '',
        maDanhMucThongSo: '',
        tenThongSo: '',
        giaTri: '',
        thuTu: null
      },
      showDeleteModal: false,
      selectedMaThongSo: '',
      showToast: false,
      toastType: 'success',
      toastMessage: '',
      apiUrlSanPham: 'http://localhost:8080/api/admin/san-pham',
      apiUrlThongSo: 'http://localhost:8080/api/admin/thong-so-san-pham',
      apiUrlDanhMucThongSo: 'http://localhost:8080/api/admin/danh-muc-thong-so'
    };
  },
  computed: {
    groupedThongSoActive() {
      const grouped = {};
      this.thongSoList.filter(item => !item.daXoa).forEach(item => {
        const key = item.maDanhMucThongSo || 'Chưa phân loại';
        if (!grouped[key]) grouped[key] = [];
        grouped[key].push(item);
      });
      return grouped;
    }
  },
  mounted() {
    this.fetchSanPhamList();
    this.fetchDanhMucThongSoList();
  },
  methods: {
    async fetchSanPhamList() {
      try {
        const response = await axios.get(this.apiUrlSanPham);
        this.sanPhamList = response.data.filter(item => !item.daXoa);
        this.filteredList = [...this.sanPhamList];
      } catch (error) {
        this.showNotification('Lỗi', 'Đã xảy ra lỗi khi tải danh sách sản phẩm', 'danger');
        console.error('Lỗi khi tải danh sách sản phẩm:', error);
      }
    },
    filterSanPham() {
      this.filteredList = this.sanPhamList.filter(item =>
        item.tenSanPham.toLowerCase().includes(this.filterText.toLowerCase())
      );
    },
    async fetchDanhMucThongSoList() {
      try {
        const response = await axios.get(this.apiUrlDanhMucThongSo);
        this.danhMucList = response.data.filter(item => !item.daXoa);
        if (this.danhMucList.length === 0) {
          this.showNotification('Cảnh báo', 'Không có danh mục thông số nào để chọn. Vui lòng thêm danh mục trước!', 'danger');
        }
        this.danhMucMap = this.danhMucList.reduce((map, item) => {
          map[item.maDanhMucThongSo] = item.tenDanhMuc || 'Chưa có tên';
          return map;
        }, {});
      } catch (error) {
        this.showNotification('Lỗi', 'Đã xảy ra lỗi khi tải danh mục thông số', 'danger');
        console.error('Lỗi khi tải danh mục thông số:', error);
      }
    },
    goToThongSo(maSanPham) {
      this.selectedMaSanPham = maSanPham;
      this.fetchThongSoList();
      const tab = new bootstrap.Tab(document.querySelector('#detail-tab'));
      tab.show();
    },
    async fetchThongSoList() {
      if (this.selectedMaSanPham) {
        try {
          const response = await axios.get(`${this.apiUrlThongSo}/by-san-pham/${this.selectedMaSanPham}`);
          this.thongSoList = response.data;
        } catch (error) {
          this.showNotification('Lỗi', 'Đã xảy ra lỗi khi tải thông số sản phẩm', 'danger');
          console.error('Lỗi khi tải thông số:', error);
        }
      }
    },
    openCreateModal() {
      if (this.danhMucList.length === 0) {
        this.showNotification('Cảnh báo', 'Vui lòng thêm ít nhất một danh mục thông số trước khi tạo thông số!', 'danger');
        return;
      }
      this.thongSoForm = {
        maThongSo: '',
        maSanPham: this.selectedMaSanPham,
        maDanhMucThongSo: this.danhMucList[0].maDanhMucThongSo,
        tenThongSo: '',
        giaTri: '',
        thuTu: null
      };
      this.mode = 'create';
      this.showModal = true;
    },
    closeModal() {
      this.showModal = false;
    },
    async saveThongSo() {
      if (!this.thongSoForm.maDanhMucThongSo) {
        this.showNotification('Cảnh báo', 'Vui lòng chọn mã danh mục thông số!', 'danger');
        return;
      }
      try {
        const dataToSend = {
          maSanPham: this.thongSoForm.maSanPham,
          maDanhMucThongSo: this.thongSoForm.maDanhMucThongSo,
          tenThongSo: this.thongSoForm.tenThongSo,
          giaTri: this.thongSoForm.giaTri,
          thuTu: this.thongSoForm.thuTu
        };
        if (this.mode === 'create') {
          await axios.post(this.apiUrlThongSo, dataToSend);
          this.showNotification('Thành công', 'Thêm thông số thành công!', 'success');
        } else {
          await axios.put(`${this.apiUrlThongSo}/${this.thongSoForm.maThongSo}`, dataToSend);
          this.showNotification('Thành công', 'Cập nhật thông số thành công!', 'success');
        }
        this.closeModal();
        this.fetchThongSoList();
      } catch (error) {
        this.showNotification('Lỗi', 'Đã xảy ra lỗi khi lưu thông số', 'danger');
        console.error('Lỗi khi lưu thông số:', error);
      }
    },
    async editThongSo(maThongSo) {
      try {
        const response = await axios.get(`${this.apiUrlThongSo}/${maThongSo}`);
        const thongSo = response.data;
        this.thongSoForm = {
          maThongSo: thongSo.maThongSo,
          maSanPham: thongSo.maSanPham,
          maDanhMucThongSo: thongSo.maDanhMucThongSo,
          tenThongSo: thongSo.tenThongSo,
          giaTri: thongSo.giaTri,
          thuTu: thongSo.thuTu
        };
        this.mode = 'edit';
        this.showModal = true;
      } catch (error) {
        this.showNotification('Lỗi', 'Đã xảy ra lỗi khi tải thông số', 'danger');
        console.error('Lỗi khi tải thông số để sửa:', error);
      }
    },
    confirmDeleteThongSo(maThongSo) {
      this.selectedMaThongSo = maThongSo;
      this.showDeleteModal = true;
    },
    closeDeleteModal() {
      this.showDeleteModal = false;
      this.selectedMaThongSo = '';
    },
    async deleteThongSoConfirmed() {
      try {
        await axios.delete(`${this.apiUrlThongSo}/${this.selectedMaThongSo}`);
        this.showNotification('Thành công', 'Xóa thông số thành công!', 'success');
        this.fetchThongSoList();
        this.closeDeleteModal();
      } catch (error) {
        this.showNotification('Lỗi', 'Đã xảy ra lỗi khi xóa thông số', 'danger');
        console.error('Lỗi khi xóa thông số:', error);
      }
    },
    async activateThongSo(maThongSo) {
      try {
        await axios.put(`${this.apiUrlThongSo}/activate/${maThongSo}`);
        this.showNotification('Thành công', 'Khôi phục thông số thành công!', 'success');
        this.fetchThongSoList();
      } catch (error) {
        this.showNotification('Lỗi', 'Đã xảy ra lỗi khi kích hoạt thông số', 'danger');
        console.error('Lỗi khi kích hoạt thông số:', error);
      }
    },
    showNotification(title, message, type) {
      this.toastType = type;
      this.toastMessage = `${title}: ${message}`;
      this.showToast = true;
      setTimeout(() => {
        this.hideToast();
      }, 3000);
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
.product-management {
  width: 100%;
  padding: 0 0.5rem;
  background: #f7fafc;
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

/* Filter container */
.filter-container {
  background: #f7fafc;
  padding: 1rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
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
  table-layout: fixed; /* Đảm bảo các cột có độ rộng đồng đều */
  width: 100%; /* Bảng chiếm toàn bộ chiều rộng */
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
  overflow: hidden; /* Ẩn nội dung tràn */
  text-overflow: ellipsis; /* Thêm dấu ba chấm nếu nội dung quá dài */
  white-space: nowrap; /* Giữ tiêu đề trên một dòng */
}

.modern-table td {
  font-size: 0.95rem;
  padding: 1rem;
  vertical-align: middle;
  border-bottom: 1px solid #e2e8f0;
  word-wrap: break-word; /* Tự động xuống dòng khi nội dung dài */
  word-break: break-word; /* Đảm bảo xuống dòng cho từ dài */
  max-width: 0; /* Giới hạn chiều rộng tối đa để kích hoạt xuống dòng */
  overflow: hidden; /* Ẩn nội dung tràn */
  text-overflow: ellipsis; /* Thêm dấu ba chấm cho nội dung tràn */
}

/* Quy định độ rộng cho bảng Danh Sách Sản Phẩm */
#list .modern-table th:nth-child(1),
#list .modern-table td:nth-child(1) {
  width: 50%; /* Tên Sản Phẩm */
}

#list .modern-table th:nth-child(2),
#list .modern-table td:nth-child(2) {
  width: 25%; /* Giá */
}

#list .modern-table th:nth-child(3),
#list .modern-table td:nth-child(3) {
  width: 25%; /* Hành Động */
}

/* Quy định độ rộng cho bảng Thông Số Sản Phẩm */
#detail .modern-table th:nth-child(1),
#detail .modern-table td:nth-child(1) {
  width: 25%; /* Tên Thông Số */
}

#detail .modern-table th:nth-child(2),
#detail .modern-table td:nth-child(2) {
  width: 30%; /* Giá Trị */
}

#detail .modern-table th:nth-child(3),
#detail .modern-table td:nth-child(3) {
  width: 15%; /* Thứ Tự */
}

#detail .modern-table th:nth-child(4),
#detail .modern-table td:nth-child(4) {
  width: 15%; /* Trạng Thái */
}

#detail .modern-table th:nth-child(5),
#detail .modern-table td:nth-child(5) {
  width: 15%; /* Hành Động */
}

/* Căn chỉnh văn bản trong bảng */
.modern-table th,
.modern-table td {
  text-align: left; /* Căn trái để dễ đọc */
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 2rem;
}

.empty-state-content {
  max-width: 400px;
  margin: 0 auto;
}

.empty-state-icon {
  font-size: 2.5rem;
  color: #718096;
  margin-bottom: 1rem;
}

.empty-state-title {
  color: #4a5568;
  font-weight: 600;
  font-size: 1.2rem;
}

.empty-state-text {
  color: #718096;
  font-size: 0.95rem;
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
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  border: none;
  color: white;
}

.btn-secondary {
  background: linear-gradient(135deg, #718096 0%, #9ca3af 100%);
  border: none;
  color: white;
}

.btn-danger {
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  border: none;
  color: white;
}

.btn-success {
  background: linear-gradient(135deg, #065f46 0%, #10b981 100%);
  border: none;
  color: white;
}

.btn-warning {
  background: linear-gradient(135deg, #d97706 0%, #f59e0b 100%);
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

/* Modals */
.modal-overlay-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1040;
}

.modal-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1041;
}

.modal-dialog {
  max-width: 600px;
  min-width: 300px;
  margin: 1.75rem auto;
}

.highlighted-modal {
  position: relative;
  z-index: 1042;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
  border: none;
  overflow: hidden;
}

.modal-header {
  padding: 1rem;
  border-bottom: 2px solid #e2e8f0;
}

.modal-title {
  font-family: 'Roboto', sans-serif;
  font-size: 1.2rem;
  font-weight: 600;
}

.modal-body {
  padding: 1.5rem;
  max-height: 70vh;
  overflow-y: auto;
}

.modal-footer {
  padding: 1rem;
  border-top: 2px solid #e2e8f0;
  background-color: #f9fafb;
}

.warning-icon {
  font-size: 2rem;
  text-align: center;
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

.bg-danger {
  background: #ef4444 !important;
}

/* Animations */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Responsive */
@media (max-width: 768px) {
  .product-management {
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

  .modal-dialog {
    margin: 0.5rem;
    max-width: 90%;
  }

  .modal-body {
    padding: 1rem;
  }

  .modal-footer {
    padding: 0.5rem;
  }
}

@media (max-width: 576px) {
  .modal-dialog {
    margin: 0.25rem;
    max-width: 95%;
  }

  .section-title {
    font-size: 1.1rem;
  }

  .modern-input {
    padding: 0.5rem;
  }
}
</style>
