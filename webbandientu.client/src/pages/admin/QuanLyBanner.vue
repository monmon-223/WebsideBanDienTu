
<template>
  <div class="banner-management">
    <div class="main-card">
      <div class="card-header">
        <h1 class="title">
          <i class="fas fa-flag me-2"></i> Quản Lý Banner
        </h1>
        <p class="header-subtitle">Hệ thống quản lý thông tin banner</p>
        <div class="d-flex justify-content-end">
          <button @click="toggleDarkMode" class="btn btn-outline-secondary btn-sm modern-btn">
            <i class="fas fa-moon me-2"></i> {{ darkMode ? 'Chế độ sáng' : 'Chế độ tối' }}
          </button>
        </div>
      </div>

      <!-- Bảng Banner Hoạt Động -->
      <div class="content-section">
        <div class="section-header">
          <h5 class="section-title">
            <i class="fas fa-flag me-2"></i> Banner Hoạt Động
          </h5>
        </div>
        <div class="row mb-4 g-3">
          <div class="col-md-4 col-sm-12">
            <div class="search-container">
              <div class="input-group">
                <span class="input-group-text">
                  <i class="fas fa-filter"></i>
                </span>
                <select v-model="filterStatusActive" class="form-control search-input" @change="fetchBannerList">
                  <option value="">Tất cả trạng thái</option>
                  <option value="true">Hoạt động</option>
                  <option value="false">Không hoạt động</option>
                </select>
              </div>
            </div>
          </div>
          <div class="col-md-4 col-sm-12">
            <div class="search-container">
              <div class="input-group">
                <span class="input-group-text">
                  <i class="fas fa-calendar-alt"></i>
                </span>
                <input v-model="filterStartDateActive" type="date" class="form-control search-input" @change="fetchBannerList" placeholder="Ngày hoạt động" />
              </div>
            </div>
          </div>
          <div class="col-md-4 col-sm-12">
            <div class="search-container">
              <button @click="openAddBannerModal" class="btn btn-success w-100 modern-btn">
                <i class="fas fa-plus-circle me-2"></i> Thêm Banner
              </button>
            </div>
          </div>
        </div>

        <div class="table-container">
          <div class="table-responsive">
            <table class="table table-hover modern-table">
              <thead>
                <tr>
                  <th><i class="fas fa-hashtag me-2"></i>Mã Banner</th>
                  <th><i class="fas fa-tag me-2"></i>Tên Banner</th>
                  <th><i class="fas fa-image me-2"></i>Hình Ảnh</th>
                  <th><i class="fas fa-box me-2"></i>Sản Phẩm</th>
                  <th><i class="fas fa-toggle-on me-2"></i>Trạng Thái</th>
                  <th><i class="fas fa-calendar-alt me-2"></i>Ngày Bắt Đầu</th>
                  <th><i class="fas fa-calendar-alt me-2"></i>Ngày Kết Thúc</th>
                  <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="banner in activeBannerList" :key="banner.maBanner" class="table-row">
                  <td class="fw-bold text-primary">{{ banner.maBanner }}</td>
                  <td class="fw-medium">{{ banner.tenBanner }}</td>
                  <td>
                    <div class="image-container">
                      <img
                        :src="getImageUrl(banner.maBanner, banner.duongDanHinhAnh)"
                        :alt="banner.tenBanner"
                        class="media-thumbnail"
                        @error="onImageError"
                        @load="onImageLoad"
                      />
                    </div>
                  </td>
                  <td>{{ banner.sanPhamId || 'Không có' }}</td>
                  <td>
                    <span :class="calculateActiveStatus(banner.ngayBatDau, banner.ngayKetThuc) ? 'badge bg-success' : 'badge bg-secondary'">
                      <i :class="calculateActiveStatus(banner.ngayBatDau, banner.ngayKetThuc) ? 'fas fa-check' : 'fas fa-times'" class="me-1"></i>
                      {{ calculateActiveStatus(banner.ngayBatDau, banner.ngayKetThuc) ? 'Hoạt động' : 'Không hoạt động' }}
                    </span>
                  </td>
                  <td>{{ formatDate(banner.ngayBatDau) }}</td>
                  <td>{{ formatDate(banner.ngayKetThuc) }}</td>
                  <td>
                    <div class="btn-group" role="group">
                      <button
                        @click="openEditBannerModal(banner.maBanner)"
                        class="btn btn-warning btn-sm action-btn"
                        title="Sửa"
                      >
                        <i class="fas fa-edit"></i>
                      </button>
                      <button
                        @click="confirmDeleteBanner(banner.maBanner)"
                        class="btn btn-danger btn-sm action-btn"
                        title="Xóa"
                      >
                        <i class="fas fa-trash"></i>
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
            <p v-if="activeBannerList.length === 0" class="text-muted text-center py-3">Không có banner hoạt động nào để hiển thị.</p>
          </div>
        </div>
      </div>

      <!-- Bảng Banner Đã Xóa -->
      <div v-if="deletedBannerList.length > 0" class="content-section">
        <div class="section-header">
          <h5 class="section-title">
            <i class="fas fa-trash-alt me-2"></i> Banner Đã Xóa
          </h5>
        </div>
        <div class="row mb-4 g-3">
          <div class="col-md-4 col-sm-12">
            <div class="search-container">
              <div class="input-group">
                <span class="input-group-text">
                  <i class="fas fa-filter"></i>
                </span>
                <select v-model="filterStatusDeleted" class="form-control search-input" @change="fetchBannerList">
                  <option value="">Tất cả trạng thái</option>
                  <option value="true">Hoạt động</option>
                  <option value="false">Không hoạt động</option>
                </select>
              </div>
            </div>
          </div>
          <div class="col-md-4 col-sm-12">
            <div class="search-container">
              <div class="input-group">
                <span class="input-group-text">
                  <i class="fas fa-calendar-alt"></i>
                </span>
                <input v-model="filterStartDateDeleted" type="date" class="form-control search-input" @change="fetchBannerList" placeholder="Ngày hoạt động" />
              </div>
            </div>
          </div>
        </div>

        <div class="table-container">
          <div class="table-responsive">
            <table class="table table-hover modern-table">
              <thead>
                <tr>
                  <th><i class="fas fa-hashtag me-2"></i>Mã Banner</th>
                  <th><i class="fas fa-tag me-2"></i>Tên Banner</th>
                  <th><i class="fas fa-image me-2"></i>Hình Ảnh</th>
                  <th><i class="fas fa-box me-2"></i>Sản Phẩm</th>
                  <th><i class="fas fa-toggle-on me-2"></i>Trạng Thái</th>
                  <th><i class="fas fa-calendar-alt me-2"></i>Ngày Bắt Đầu</th>
                  <th><i class="fas fa-calendar-alt me-2"></i>Ngày Kết Thúc</th>
                  <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="banner in deletedBannerList" :key="banner.maBanner" class="table-row">
                  <td class="fw-bold text-primary">{{ banner.maBanner }}</td>
                  <td class="fw-medium">{{ banner.tenBanner }}</td>
                  <td>
                    <div class="image-container">
                      <img
                        :src="getImageUrl(banner.maBanner, banner.duongDanHinhAnh)"
                        :alt="banner.tenBanner"
                        class="media-thumbnail"
                        @error="onImageError"
                        @load="onImageLoad"
                      />
                    </div>
                  </td>
                  <td>{{ banner.sanPhamId || 'Không có' }}</td>
                  <td>
                    <span :class="calculateActiveStatus(banner.ngayBatDau, banner.ngayKetThuc) ? 'badge bg-success' : 'badge bg-secondary'">
                      <i :class="calculateActiveStatus(banner.ngayBatDau, banner.ngayKetThuc) ? 'fas fa-check' : 'fas fa-times'" class="me-1"></i>
                      {{ calculateActiveStatus(banner.ngayBatDau, banner.ngayKetThuc) ? 'Hoạt động' : 'Không hoạt động' }}
                    </span>
                  </td>
                  <td>{{ formatDate(banner.ngayBatDau) }}</td>
                  <td>{{ formatDate(banner.ngayKetThuc) }}</td>
                  <td>
                    <div class="btn-group" role="group">
                      <button
                        @click="activateBanner(banner.maBanner)"
                        class="btn btn-success btn-sm action-btn"
                        title="Kích hoạt lại"
                      >
                        <i class="fas fa-undo"></i>
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- Modal Thêm/Sửa Banner -->
      <div v-if="showBannerModal" class="modal fade show d-block" tabindex="-1" @click.self="closeBannerModal">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-lg">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" :style="{'background-color': editingBanner ? '#b5bc26' : '#154592', 'padding': '1rem'}">
              <h5 class="modal-title" style="color: white;">
                <i class="fas fa-edit me-2"></i>
                {{ editingBanner ? 'Sửa Banner' : 'Thêm Banner Mới' }}
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeBannerModal"></button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="saveBanner" enctype="multipart/form-data" class="form-container">
                <div class="row g-3">
                  <div v-if="editingBanner" class="col-md-6">
                    <label class="form-label">
                      <i class="fas fa-hashtag me-2"></i>Mã Banner
                    </label>
                    <input v-model="bannerForm.maBanner" type="text" class="form-control modern-input" readonly />
                  </div>
                  <div :class="editingBanner ? 'col-md-6' : 'col-md-12'">
                    <label class="form-label">
                      <i class="fas fa-tag me-2"></i>Tên Banner <span class="text-danger">*</span>
                    </label>
                    <input
                      v-model="bannerForm.tenBanner"
                      type="text"
                      class="form-control modern-input"
                      required
                      :class="{ 'is-invalid': submitted && !bannerForm.tenBanner }"
                    />
                    <div v-if="submitted && !bannerForm.tenBanner" class="invalid-feedback">Tên banner không được để trống.</div>
                  </div>
                  <div class="col-md-6">
                    <label class="form-label">
                      <i class="fas fa-link me-2"></i>Liên Kết
                    </label>
                    <input v-model="bannerForm.lienKet" type="text" class="form-control modern-input" />
                  </div>
                  <div class="col-md-6">
                    <label class="form-label">
                      <i class="fas fa-sort-numeric-up me-2"></i>Thứ Tự <span class="text-danger">*</span>
                    </label>
                    <input
                      v-model.number="bannerForm.thuTu"
                      type="number"
                      class="form-control modern-input"
                      required
                      :class="{ 'is-invalid': submitted && !bannerForm.thuTu }"
                    />
                    <div v-if="submitted && !bannerForm.thuTu" class="invalid-feedback">Thứ tự không được để trống.</div>
                  </div>
                  <div class="col-md-6">
                    <label class="form-label">
                      <i class="fas fa-box me-2"></i>Sản Phẩm <span class="text-danger">*</span>
                    </label>
                    <button type="button" class="btn btn-outline-primary w-100 text-start modern-btn" @click="openProductSelectionModal">
                      <i class="fas fa-box me-2"></i> {{ bannerForm.tenSanPham || 'Chọn sản phẩm' }}
                    </button>
                    <div v-if="submitted && !bannerForm.sanPhamId" class="invalid-feedback">Vui lòng chọn sản phẩm.</div>
                  </div>
                  <div class="col-md-6">
                    <label class="form-label">
                      <i class="fas fa-calendar-alt me-2"></i>Ngày Bắt Đầu <span class="text-danger">*</span>
                    </label>
                    <input
                      v-model="bannerForm.ngayBatDau"
                      type="datetime-local"
                      class="form-control modern-input"
                      required
                      :class="{ 'is-invalid': submitted && !bannerForm.ngayBatDau }"
                      @input="updateActiveStatus"
                    />
                    <div v-if="submitted && !bannerForm.ngayBatDau" class="invalid-feedback">Ngày bắt đầu không được để trống.</div>
                  </div>
                  <div class="col-md-6">
                    <label class="form-label">
                      <i class="fas fa-calendar-alt me-2"></i>Ngày Kết Thúc <span class="text-danger">*</span>
                    </label>
                    <input
                      v-model="bannerForm.ngayKetThuc"
                      type="datetime-local"
                      class="form-control modern-input"
                      required
                      :class="{ 'is-invalid': submitted && !bannerForm.ngayKetThuc }"
                      @input="updateActiveStatus"
                    />
                    <div v-if="submitted && !bannerForm.ngayKetThuc" class="invalid-feedback">Ngày kết thúc không được để trống.</div>
                  </div>
                  <div class="col-12">
                    <label class="form-label">
                      <i class="fas fa-upload me-2"></i>Hình Ảnh
                    </label>
                    <input
                      type="file"
                      class="form-control modern-input"
                      @change="handleImageUpload"
                      accept="image/*"
                    />
                    <div v-if="bannerForm.previewImage" class="preview-container mt-3">
                      <img :src="bannerForm.previewImage" alt="Preview" class="preview-image" />
                      <button type="button" class="btn btn-sm btn-outline-danger remove-preview" @click="removePreview">
                        <i class="fas fa-times"></i>
                      </button>
                    </div>
                  </div>
                </div>
                <div class="d-flex justify-content-end gap-3 mt-4">
                  <button type="button" class="btn btn-secondary modern-btn" @click="closeBannerModal">
                    <i class="fas fa-times me-2"></i>Hủy
                  </button>
                  <button type="submit" class="btn btn-primary modern-btn" :disabled="isProcessing">
                    <i class="fas fa-save me-2"></i>{{ isProcessing ? 'Đang lưu...' : 'Lưu' }}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Chọn Sản Phẩm -->
      <div v-if="showProductModal" class="modal fade show d-block" tabindex="-1" @click.self="closeProductModal">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-xl">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" style="background-color: #10b981; padding: 1rem;">
              <h5 class="modal-title" style="color: white;">
                <i class="fas fa-box me-2"></i>Chọn Sản Phẩm
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeProductModal"></button>
            </div>
            <div class="modal-body">
              <div class="row mb-4 g-3">
                <div class="col-md-4 col-sm-12">
                  <div class="search-container">
                    <div class="input-group">
                      <span class="input-group-text">
                        <i class="fas fa-search"></i>
                      </span>
                      <input
                        v-model="filterProductName"
                        type="text"
                        class="form-control search-input"
                        @input="filterProducts"
                        placeholder="Tìm kiếm tên sản phẩm..."
                      />
                    </div>
                  </div>
                </div>
                <div class="col-md-4 col-sm-12">
                  <div class="search-container">
                    <div class="input-group">
                      <span class="input-group-text">
                        <i class="fas fa-dollar-sign"></i>
                      </span>
                      <select v-model="filterProductPriceRange" class="form-control search-input" @change="filterProducts">
                        <option value="">Tất cả khoảng giá</option>
                        <option value="0-99000">0 - 99,000 VND</option>
                        <option value="100000-199000">100,000 - 199,000 VND</option>
                        <option value="200000-299000">200,000 - 299,000 VND</option>
                        <option value="300000-399000">300,000 - 399,000 VND</option>
                        <option value="400000+">400,000 VND trở lên</option>
                      </select>
                    </div>
                  </div>
                </div>
                <div class="col-md-4 col-sm-12">
                  <div class="search-container">
                    <button @click="closeProductModal" class="btn btn-secondary w-100 modern-btn">
                      <i class="fas fa-times me-2"></i>Đóng
                    </button>
                  </div>
                </div>
              </div>
              <div class="table-container">
                <div class="table-responsive">
                  <table class="table table-hover modern-table">
                    <thead>
                      <tr>
                        <th><i class="fas fa-hashtag me-2"></i>Mã Sản Phẩm</th>
                        <th><i class="fas fa-tag me-2"></i>Tên Sản Phẩm</th>
                        <th><i class="fas fa-dollar-sign me-2"></i>Giá</th>
                        <th><i class="fas fa-dollar-sign me-2"></i>Giá Khuyến Mãi</th>
                        <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="product in filteredProductList" :key="product.maSanPham" @click="selectProduct(product)" class="table-row cursor-pointer">
                        <td class="fw-bold text-primary">{{ product.maSanPham }}</td>
                        <td class="fw-medium">{{ product.tenSanPham }}</td>
                        <td>{{ product.gia ? product.gia.toLocaleString('vi-VN') + ' VNĐ' : 'N/A' }}</td>
                        <td>{{ product.giaKhuyenMai ? product.giaKhuyenMai.toLocaleString('vi-VN') + ' VNĐ' : 'N/A' }}</td>
                        <td>
                          <button class="btn btn-primary btn-sm action-btn" @click.stop="selectProduct(product)">
                            <i class="fas fa-check-circle me-1"></i>Chọn
                          </button>
                        </td>
                      </tr>
                    </tbody>
                  </table>
                  <p v-if="filteredProductList.length === 0" class="text-muted text-center py-3">Không có sản phẩm nào.</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Xác Nhận Xóa -->
      <div v-if="showDeleteModal && bannerForm.maBanner" class="modal fade show d-block" tabindex="-1" @click.self="closeDeleteModal">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-md">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" style="background-color: #dc2626; padding: 1rem;">
              <h5 class="modal-title" style="color: white;">
                <i class="fas fa-exclamation-triangle me-2"></i>Xác Nhận Xóa
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeDeleteModal"></button>
            </div>
            <div class="modal-body">
              <div class="warning-icon mb-3">
                <i class="fas fa-trash-alt text-danger"></i>
              </div>
              <p class="mb-0">Bạn có chắc muốn xóa banner <strong>{{ bannerForm.maBanner }}</strong>?</p>
              <small class="text-muted">Hành động này sẽ chuyển banner sang trạng thái đã xóa!</small>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary modern-btn" @click="closeDeleteModal">
                <i class="fas fa-times me-2"></i>Hủy
              </button>
              <button type="button" class="btn btn-danger modern-btn" @click="deleteBannerConfirmed" :disabled="isProcessing">
                <i class="fas fa-trash me-2"></i>{{ isProcessing ? 'Đang xóa...' : 'Xác Nhận' }}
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

export default {
  name: 'QuanLyBanner',
  data() {
    return {
      bannerList: [],
      productList: [],
      filteredProductList: [],
      filterStatusActive: '',
      filterStartDateActive: '',
      filterStatusDeleted: '',
      filterStartDateDeleted: '',
      filterProductName: '',
      filterProductPriceRange: '',
      showBannerModal: false,
      showProductModal: false,
      showDeleteModal: false,
      editingBanner: false,
      submitted: false,
      darkMode: localStorage.getItem('darkMode') === 'true',
      isProcessing: false,
      showToast: false,
      toastType: 'success',
      toastTitle: '',
      toastMessage: '',
      bannerForm: {
        maBanner: '',
        tenBanner: '',
        lienKet: '',
        thuTu: 1,
        ngayBatDau: '',
        ngayKetThuc: '',
        laHoatDong: true,
        sanPhamId: '',
        tenSanPham: '',
        image: null,
        previewImage: ''
      },
      imageRefreshKey: 0,
      apiUrl: 'http://localhost:8080/api/banner-quang-cao',
      productApiUrl: 'http://localhost:8080/api/admin/san-pham'
    };
  },
  computed: {
    activeBannerList() {
      let list = this.bannerList.filter(banner => !banner.daXoa);
      if (this.filterStatusActive) {
        list = list.filter(banner => this.calculateActiveStatus(banner.ngayBatDau, banner.ngayKetThuc) === (this.filterStatusActive === 'true'));
      }
      if (this.filterStartDateActive) {
        const selectedDate = new Date(this.filterStartDateActive);
        selectedDate.setHours(0, 0, 0, 0);
        const nextDay = new Date(selectedDate);
        nextDay.setDate(selectedDate.getDate() + 1);
        list = list.filter(banner => {
          const start = new Date(banner.ngayBatDau);
          const end = new Date(banner.ngayKetThuc);
          return start < nextDay && end >= selectedDate;
        });
      }
      return list;
    },
    deletedBannerList() {
      let list = this.bannerList.filter(banner => banner.daXoa);
      if (this.filterStatusDeleted) {
        list = list.filter(banner => this.calculateActiveStatus(banner.ngayBatDau, banner.ngayKetThuc) === (this.filterStatusDeleted === 'true'));
      }
      if (this.filterStartDateDeleted) {
        const selectedDate = new Date(this.filterStartDateDeleted);
        selectedDate.setHours(0, 0, 0, 0);
        const nextDay = new Date(selectedDate);
        nextDay.setDate(selectedDate.getDate() + 1);
        list = list.filter(banner => {
          const start = new Date(banner.ngayBatDau);
          const end = new Date(banner.ngayKetThuc);
          return start < nextDay && end >= selectedDate;
        });
      }
      return list;
    }
  },
  mounted() {
    this.fetchBannerList();
    this.fetchProductList();
  },
  methods: {
    toggleDarkMode() {
      this.darkMode = !this.darkMode;
      localStorage.setItem('darkMode', this.darkMode);
    },
    formatDate(date) {
      if (!date) return 'N/A';
      return new Date(date).toLocaleString('vi-VN', { timeZone: 'Asia/Ho_Chi_Minh' });
    },
    getImageUrl(maBanner, duongDan) {
      if (!duongDan) return '/images/error.png';
      const baseUrl = duongDan.startsWith('http') ? duongDan : `http://localhost:8080${duongDan}`;
      return `${baseUrl}?refresh=${this.imageRefreshKey}&t=${Date.now()}`;
    },
    onImageError(event) {
      console.error('Lỗi tải ảnh:', event.target.src);
      event.target.src = '/images/error.png';
    },
    onImageLoad(event) {
      console.log('Ảnh đã tải thành công:', event.target.src);
    },
    calculateActiveStatus(ngayBatDau, ngayKetThuc) {
      if (!ngayBatDau || !ngayKetThuc) return false;
      const now = new Date();
      const start = new Date(ngayBatDau);
      const end = new Date(ngayKetThuc);
      return now >= start && now <= end;
    },
    updateActiveStatus() {
      this.bannerForm.laHoatDong = this.calculateActiveStatus(this.bannerForm.ngayBatDau, this.bannerForm.ngayKetThuc);
    },
    async fetchBannerList() {
      try {
        const params = {};
        if (this.filterStatusActive) params.laHoatDong = this.filterStatusActive;
        if (this.filterStartDateActive) params.filterStartDate = this.filterStartDateActive;
        const response = await axios.get(this.apiUrl, { params });
        this.bannerList = response.data.map(banner => ({
          ...banner,
          ngayBatDau: banner.ngayBatDau || '',
          ngayKetThuc: banner.ngayKetThuc || '',
          duongDanHinhAnh: banner.duongDanHinhAnh || null,
          daXoa: banner.daXoa ?? false
        }));
        this.refreshImages();
      } catch (error) {
        console.error('Lỗi khi tải danh sách banner:', error);
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách banner');
      }
    },
    async fetchProductList() {
      try {
        const response = await axios.get(this.productApiUrl);
        this.productList = response.data.map(product => ({
          ...product,
          gia: product.gia || 0,
          giaKhuyenMai: product.giaKhuyenMai || null
        }));
        this.filterProducts();
      } catch (error) {
        console.error('Lỗi khi tải danh sách sản phẩm:', error);
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách sản phẩm');
      }
    },
    filterProducts() {
      let list = [...this.productList];
      if (this.filterProductName) {
        list = list.filter(product => product.tenSanPham?.toLowerCase().includes(this.filterProductName.toLowerCase()));
      }
      if (this.filterProductPriceRange) {
        const [min, max] = this.filterProductPriceRange.split('-');
        const gia = product => product.giaKhuyenMai || product.gia || 0;
        list = list.filter(product => {
          const price = gia(product);
          return (!min || price >= parseInt(min)) && (!max || max === '+' || price <= parseInt(max));
        });
      }
      this.filteredProductList = list;
    },
    async openAddBannerModal() {
      try {
        this.bannerForm = {
          maBanner: '',
          tenBanner: '',
          lienKet: '',
          thuTu: 1,
          ngayBatDau: '',
          ngayKetThuc: '',
          laHoatDong: true,
          sanPhamId: '',
          tenSanPham: '',
          image: null,
          previewImage: ''
        };
        this.editingBanner = false;
        this.submitted = false;
        this.showBannerModal = true; // Đảm bảo modal hiển thị
      } catch (error) {
        console.error('Lỗi khi mở modal thêm banner:', error);
        this.showNotification('error', 'Lỗi', 'Không thể mở modal thêm banner. Vui lòng thử lại.');
      }
    },
    async openEditBannerModal(maBanner) {
      if (!maBanner) {
        this.showNotification('error', 'Lỗi', 'Mã banner không hợp lệ');
        return;
      }
      try {
        const response = await axios.get(`${this.apiUrl}/${maBanner}`);
        const banner = response.data;
        if (!banner) {
          throw new Error('Không tìm thấy banner');
        }
        this.bannerForm = {
          maBanner: banner.maBanner || '',
          tenBanner: banner.tenBanner || '',
          lienKet: banner.lienKet || '',
          thuTu: banner.thuTu || 1,
          ngayBatDau: banner.ngayBatDau ? new Date(banner.ngayBatDau).toISOString().slice(0, 16) : '',
          ngayKetThuc: banner.ngayKetThuc ? new Date(banner.ngayKetThuc).toISOString().slice(0, 16) : '',
          laHoatDong: this.calculateActiveStatus(banner.ngayBatDau, banner.ngayKetThuc),
          sanPhamId: banner.sanPhamId || '',
          tenSanPham: banner.tenSanPham || this.getProductName(banner.sanPhamId),
          image: null,
          previewImage: banner.duongDanHinhAnh ? `http://localhost:8080${banner.duongDanHinhAnh}` : ''
        };
        this.editingBanner = true;
        this.submitted = false;
        this.showBannerModal = true;
      } catch (error) {
        console.error('Lỗi khi tải banner:', error);
        this.showNotification('error', 'Lỗi', 'Không thể tải thông tin banner để sửa');
      }
    },
    getProductName(sanPhamId) {
      const product = this.productList.find(p => p.maSanPham === sanPhamId);
      return product ? product.tenSanPham : '';
    },
    closeBannerModal() {
      this.showBannerModal = false;
      this.submitted = false;
      this.bannerForm.image = null;
      this.bannerForm.previewImage = '';
    },
    openProductSelectionModal() {
      this.showProductModal = true;
    },
    closeProductModal() {
      this.showProductModal = false;
    },
    selectProduct(product) {
      this.bannerForm.sanPhamId = product.maSanPham;
      this.bannerForm.tenSanPham = product.tenSanPham;
      this.closeProductModal();
    },
    handleImageUpload(event) {
      const file = event.target.files[0];
      if (file) {
        if (!file.type.startsWith('image/')) {
          this.showNotification('error', 'Lỗi', 'Vui lòng chọn file ảnh hợp lệ');
          return;
        }
        if (file.size > 5 * 1024 * 1024) {
          this.showNotification('error', 'Lỗi', 'Kích thước file không được vượt quá 5MB');
          return;
        }
        this.bannerForm.image = file;
        const reader = new FileReader();
        reader.onload = (e) => {
          this.bannerForm.previewImage = e.target.result;
        };
        reader.readAsDataURL(file);
      } else {
        this.bannerForm.previewImage = null;
        this.bannerForm.image = null;
      }
    },
    removePreview() {
      this.bannerForm.previewImage = null;
      this.bannerForm.image = null;
      const fileInput = document.querySelector('input[type="file"]');
      if (fileInput) {
        fileInput.value = '';
      }
    },
    async saveBanner() {
      this.submitted = true;
      if (!this.bannerForm.tenBanner || !this.bannerForm.thuTu || !this.bannerForm.ngayBatDau || !this.bannerForm.ngayKetThuc || !this.bannerForm.sanPhamId) {
        return;
      }
      this.isProcessing = true;
      try {
        const formData = new FormData();
        formData.append('banner', new Blob([JSON.stringify({
          tenBanner: this.bannerForm.tenBanner,
          lienKet: this.bannerForm.lienKet,
          thuTu: this.bannerForm.thuTu,
          ngayBatDau: this.bannerForm.ngayBatDau,
          ngayKetThuc: this.bannerForm.ngayKetThuc,
          laHoatDong: this.bannerForm.laHoatDong,
          sanPhamId: this.bannerForm.sanPhamId
        })], { type: 'application/json' }));
        if (this.bannerForm.image) {
          formData.append('image', this.bannerForm.image);
        }
        let response;
        if (this.editingBanner && this.bannerForm.maBanner) {
          response = await axios.put(`${this.apiUrl}/${this.bannerForm.maBanner}`, formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
        } else {
          response = await axios.post(this.apiUrl, formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
        }
        this.closeBannerModal();
        setTimeout(async () => {
          await this.fetchBannerList();
          this.showNotification('success', 'Thành công', this.editingBanner ? 'Cập nhật banner thành công' : 'Thêm banner thành công');
        }, 1500);
      } catch (error) {
        console.error('Lỗi khi lưu banner:', error);
        this.showNotification('error', 'Lỗi', 'Không thể lưu banner');
      } finally {
        this.isProcessing = false;
      }
    },
    async confirmDeleteBanner(maBanner) {
      if (!maBanner) {
        this.showNotification('error', 'Lỗi', 'Mã banner không hợp lệ');
        return;
      }
      this.bannerForm.maBanner = maBanner;
      this.showDeleteModal = true;
    },
    closeDeleteModal() {
      this.showDeleteModal = false;
      this.bannerForm.maBanner = '';
    },
    async deleteBannerConfirmed() {
      if (!this.bannerForm.maBanner) {
        this.showNotification('error', 'Lỗi', 'Mã banner không hợp lệ');
        return;
      }
      this.isProcessing = true;
      try {
        await axios.delete(`${this.apiUrl}/${this.bannerForm.maBanner}`);
        this.closeDeleteModal();
        await this.fetchBannerList();
        this.showNotification('success', 'Thành công', 'Xóa banner thành công');
      } catch (error) {
        console.error('Lỗi khi xóa banner:', error);
        this.showNotification('error', 'Lỗi', 'Không thể xóa banner');
      } finally {
        this.isProcessing = false;
      }
    },
    async activateBanner(maBanner) {
      if (!maBanner) {
        this.showNotification('error', 'Lỗi', 'Mã banner không hợp lệ');
        return;
      }
      try {
        await axios.put(`${this.apiUrl}/${maBanner}/activate`);
        await this.fetchBannerList();
        this.showNotification('success', 'Thành công', 'Kích hoạt lại banner thành công');
      } catch (error) {
        console.error('Lỗi khi kích hoạt lại banner:', error);
        this.showNotification('error', 'Lỗi', 'Không thể kích hoạt lại banner');
      }
    },
    refreshImages() {
      this.imageRefreshKey = Date.now();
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
.banner-management {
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

/* Images */
.image-container {
  display: flex;
  align-items: center;
  justify-content: center;
}

.media-thumbnail {
  width: 70px;
  height: 70px;
  object-fit: cover;
  border-radius: 10px;
  border: 2px solid #e2e8f0;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.media-thumbnail:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

/* Preview images */
.preview-container {
  position: relative;
  display: inline-block;
}

.preview-image {
  max-width: 350px;
  max-height: 250px;
  object-fit: cover;
  border-radius: 10px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.remove-preview {
  position: absolute;
  top: -10px;
  right: -10px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  padding: 0;
  background-color: #dc2626;
  color: white;
  border: none;
  transition: transform 0.3s ease;
  z-index: 1052;
}

.remove-preview:hover {
  transform: scale(1.1);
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

.btn-outline-primary {
  border: 2px solid #3b82f6;
  color: #3b82f6;
  background: transparent;
}

.btn-outline-primary:hover {
  background: rgba(59, 130, 246, 0.1);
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
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1040;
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

.bg-error {
  background: #ef4444 !important;
}

.bg-warning {
  background: #f59e0b !important;
}

/* Responsive */
@media (max-width: 768px) {
  .banner-management {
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

  .modern-table th,
  .modern-table td {
    font-size: 0.85rem;
    padding: 0.75rem;
  }

  .media-thumbnail {
    width: 50px;
    height: 50px;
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

  .modal-dialog {
    margin: 0.5rem;
  }

  .preview-image {
    max-width: 100%;
    max-height: 150px;
  }

  .modal-header {
    padding: 0.5rem;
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
  }

  .section-title {
    font-size: 1.1rem;
  }

  .modern-input {
    padding: 0.5rem;
  }
}

/* Animations */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
