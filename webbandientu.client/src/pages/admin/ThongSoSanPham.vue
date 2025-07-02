<template>
  <div class="container-fluid mt-4">
    <div class="row justify-content-center">
      <div class="col-12 col-xl-11">
        <div class="main-card">
          <!-- Header -->
          <div class="card-header text-center">
            <h1 class="title mb-2">
              <i class="fas fa-cogs me-3"></i>
              Quản Lý Thông Số Sản Phẩm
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
                  <i class="fas fa-list me-2"></i>
                  Danh Sách Sản Phẩm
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
                  <i class="fas fa-sliders-h me-2"></i>
                  Thông Số Sản Phẩm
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
                    <i class="fas fa-box me-2"></i>
                    Danh Sách Sản Phẩm
                  </h5>
                </div>

                <!-- Search Bar -->
                <div class="search-container mb-4">
                  <div class="input-group">
                    <span class="input-group-text">
                      <i class="fas fa-search"></i>
                    </span>
                    <input 
                      v-model="filterText" 
                      type="text" 
                      class="form-control search-input" 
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
                              class="btn btn-primary btn-sm action-btn"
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
                <div class="d-flex justify-content-end mb-4">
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
                                    class="btn btn-warning btn-sm action-btn"
                                  >
                                    <i class="fas fa-edit"></i>
                                  </button>
                                  <button 
                                    @click="confirmDeleteThongSo(item.maThongSo)" 
                                    class="btn btn-danger btn-sm action-btn"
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
                                class="btn btn-success btn-sm action-btn"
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
      </div>
    </div>

    <!-- Modal Tạo/Sửa Thông Số -->
    <div v-if="showModal" class="modal fade show d-block" tabindex="-1" @click.self="closeModal">
      <div class="modal-overlay"></div>
      <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content modern-modal">
          <div class="modal-header" :class="{'bg-primary': mode === 'create', 'bg-warning': mode === 'edit'}">
            <h5 class="modal-title text-white">
              <i :class="mode === 'create' ? 'fas fa-plus' : 'fas fa-edit'" class="me-2"></i>
              {{ mode === 'create' ? 'Tạo Thông Số Mới' : 'Chỉnh Sửa Thông Số' }}
            </h5>
            <button type="button" class="btn-close btn-close-white" @click="closeModal"></button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="saveThongSo">
              <div class="mb-4">
                <label class="form-label">
                  <i class="fas fa-folder me-2"></i>Danh Mục Thông Số
                </label>
                <select v-model="thongSoForm.maDanhMucThongSo" class="form-select modern-input" required>
                  <option v-for="danhMuc in danhMucList" :key="danhMuc.maDanhMucThongSo" :value="danhMuc.maDanhMucThongSo">
                    {{ danhMuc.tenDanhMuc || 'Chưa có tên' }}
                  </option>
                </select>
              </div>
              <div class="mb-4">
                <label class="form-label">
                  <i class="fas fa-tag me-2"></i>Tên Thông Số
                </label>
                <input v-model="thongSoForm.tenThongSo" type="text" class="form-control modern-input" required />
              </div>
              <div class="mb-4">
                <label class="form-label">
                  <i class="fas fa-info-circle me-2"></i>Giá Trị
                </label>
                <input v-model="thongSoForm.giaTri" type="text" class="form-control modern-input" required />
              </div>
              <div class="mb-4">
                <label class="form-label">
                  <i class="fas fa-sort-numeric-up me-2"></i>Thứ Tự
                </label>
                <input v-model.number="thongSoForm.thuTu" type="number" class="form-control modern-input" />
              </div>
              <div class="d-flex justify-content-end gap-3">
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
    <div v-if="showDeleteModal" class="modal fade show d-block" tabindex="-1" @click.self="closeDeleteModal">
      <div class="modal-overlay"></div>
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content modern-modal">
          <div class="modal-header bg-danger text-white">
            <h5 class="modal-title">
              <i class="fas fa-exclamation-triangle me-2"></i>Xác Nhận Xóa
            </h5>
            <button type="button" class="btn-close btn-close-white" @click="closeDeleteModal"></button>
          </div>
          <div class="modal-body text-center">
            <div class="warning-icon mb-3">
              <i class="fas fa-trash-alt text-danger"></i>
            </div>
            <p class="mb-0">Bạn có chắc muốn xóa thông số này?</p>
            <small class="text-muted">Thông số sẽ được chuyển vào danh sách đã xóa và có thể khôi phục sau.</small>
          </div>
          <div class="modal-footer">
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

    <!-- Toast Notification -->
    <div class="toast-container position-fixed bottom-0 end-0 p-3">
      <div v-if="showToast" :class="`toast show ${toastType === 'success' ? 'bg-success' : toastType === 'error' ? 'bg-danger' : 'bg-warning'} text-white`" role="alert">
        <div class="toast-header">
          <i :class="`fas ${toastType === 'success' ? 'fa-check-circle' : toastType === 'error' ? 'fa-exclamation-circle' : 'fa-exclamation-triangle'} me-2`"></i>
          <strong class="me-auto">{{ toastTitle }}</strong>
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
      toastType: 'info',
      toastTitle: '',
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
        console.error('Lỗi khi tải danh sách sản phẩm:', error);
        this.showNotification('error', 'Lỗi', 'Đã xảy ra lỗi khi tải danh sách sản phẩm');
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
          this.showNotification('warning', 'Cảnh báo', 'Không có danh mục thông số nào để chọn. Vui lòng thêm danh mục trước!');
        }
        this.danhMucMap = this.danhMucList.reduce((map, item) => {
          map[item.maDanhMucThongSo] = item.tenDanhMuc || 'Chưa có tên';
          return map;
        }, {});
      } catch (error) {
        console.error('Lỗi khi tải danh mục thông số:', error);
        this.showNotification('error', 'Lỗi', 'Đã xảy ra lỗi khi tải danh mục thông số');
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
          console.error('Lỗi khi tải thông số:', error);
          this.showNotification('error', 'Lỗi', 'Đã xảy ra lỗi khi tải thông số sản phẩm');
        }
      }
    },
    openCreateModal() {
      if (this.danhMucList.length === 0) {
        this.showNotification('warning', 'Cảnh báo', 'Vui lòng thêm ít nhất một danh mục thông số trước khi tạo thông số!');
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
        this.showNotification('warning', 'Cảnh báo', 'Vui lòng chọn mã danh mục thông số!');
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
          this.showNotification('success', 'Thành công', 'Thêm thông số thành công!');
        } else {
          await axios.put(`${this.apiUrlThongSo}/${this.thongSoForm.maThongSo}`, dataToSend);
          this.showNotification('success', 'Thành công', 'Cập nhật thông số thành công!');
        }
        this.closeModal();
        this.fetchThongSoList();
      } catch (error) {
        console.error('Lỗi khi lưu thông số:', error);
        this.showNotification('error', 'Lỗi', 'Đã xảy ra lỗi khi lưu thông số');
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
        console.error('Lỗi khi tải thông số để sửa:', error);
        this.showNotification('error', 'Lỗi', 'Đã xảy ra lỗi khi tải thông số');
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
        this.showNotification('success', 'Thành công', 'Xóa thông số thành công!');
        this.fetchThongSoList();
        this.closeDeleteModal();
      } catch (error) {
        console.error('Lỗi khi xóa thông số:', error);
        this.showNotification('error', 'Lỗi', 'Đã xảy ra lỗi khi xóa thông số');
      }
    },
    async activateThongSo(maThongSo) {
      try {
        await axios.put(`${this.apiUrlThongSo}/activate/${maThongSo}`);
        this.showNotification('success', 'Thành công', 'Khôi phục thông số thành công!');
        this.fetchThongSoList();
      } catch (error) {
        console.error('Lỗi khi kích hoạt thông số:', error);
        this.showNotification('error', 'Lỗi', 'Đã xảy ra lỗi khi kích hoạt thông số');
      }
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
  font-size: 1.3rem;
  margin: 0;
}

.category-title {
  color: #2d3748;
  font-weight: 700;
  font-size: 1.2rem;
  padding: 1rem 1.5rem;
  border-radius: 8px 8px 0 0;
  background: #f8f9fa;
}

.category-title.bg-danger {
  background: #dc3545;
  color: white;
}

/* Search container */
.search-container {
  max-width: 500px;
}

.search-input {
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  padding: 0.75rem 1rem;
  font-size: 0.95rem;
  transition: all 0.3s ease;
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