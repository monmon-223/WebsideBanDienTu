<template>
  <div class="container-fluid mt-4">
    <div class="row justify-content-center">
      <div class="col-12 col-xl-11">
        <div class="main-card">
          <div class="card-header text-center">
            <h1 class="title mb-2">
              <i class="fas fa-box-open me-3"></i>
              Quản Lý Sản Phẩm
            </h1>
            <p class="header-subtitle">Hệ thống quản lý thông tin sản phẩm</p>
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
                  <i class="fas fa-edit me-2"></i>
                  Form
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
                    <i class="fas fa-plus me-2"></i>
                    {{ editingItem ? 'Sửa Sản Phẩm' : 'Thêm Sản Phẩm' }}
                  </h5>
                </div>
                <form @submit.prevent="saveSanPham" enctype="multipart/form-data" class="form-container">
                  <div class="row g-4">
                    <div class="col-12 col-md-6">
                      <div class="form-group">
                        <label class="form-label">
                          <i class="fas fa-tag me-2"></i>Tên Sản Phẩm
                        </label>
                        <input v-model="formData.tenSanPham" type="text" class="form-control modern-input" required />
                      </div>
                    </div>
                    <div class="col-12 col-md-6">
                      <div class="form-group">
                        <label class="form-label">
                          <i class="fas fa-dollar-sign me-2"></i>Giá
                        </label>
                        <input v-model.number="formData.gia" type="number" step="0.01" class="form-control modern-input" required />
                      </div>
                    </div>
                    <div class="col-12 col-md-6">
                      <div class="form-group">
                        <label class="form-label">
                          <i class="fas fa-percentage me-2"></i>Giá Khuyến Mãi
                        </label>
                        <input v-model.number="formData.giaKhuyenMai" type="number" step="0.01" class="form-control modern-input" />
                      </div>
                    </div>
                    <div class="col-12 col-md-6">
                      <div class="form-group">
                        <label class="form-label">
                          <i class="fas fa-sort-numeric-up me-2"></i>Số Lượng
                        </label>
                        <input v-model.number="formData.soLuong" type="number" class="form-control modern-input" required />
                      </div>
                    </div>
                    <div class="col-12 col-md-6">
                      <div class="form-group">
                        <label class="form-label">
                          <i class="fas fa-trademark me-2"></i>Thương Hiệu
                        </label>
                        <select v-model="formData.maThuongHieu" class="form-select modern-input" required @change="onComboChange">
                          <option v-for="thuongHieu in thuongHieuList" :key="thuongHieu.maThuongHieu" :value="thuongHieu.maThuongHieu">
                            {{ thuongHieu.tenThuongHieu }}
                          </option>
                        </select>
                      </div>
                    </div>
                    <div class="col-12 col-md-6">
                      <div class="form-group">
                        <label class="form-label">
                          <i class="fas fa-list-ul me-2"></i>Danh Mục
                        </label>
                        <select v-model="formData.maDanhMuc" class="form-select modern-input" required @change="onComboChange">
                          <option v-for="danhMuc in danhMucList" :key="danhMuc.maDanhMuc" :value="danhMuc.maDanhMuc">
                            {{ danhMuc.tenDanhMuc }}
                          </option>
                        </select>
                      </div>
                    </div>
                  </div>
                  <div class="button-group mt-4 d-flex justify-content-end gap-3">
                    <button type="submit" class="btn btn-primary modern-btn">
                      <i class="fas fa-save me-2"></i>{{ editingItem ? 'Cập nhật' : 'Lưu' }}
                    </button>
                    <button v-if="editingItem" type="button" class="btn btn-secondary modern-btn" @click="resetForm">
                      <i class="fas fa-times me-2"></i>Hủy
                    </button>
                    <button v-if="formData.maSanPham" type="button" class="btn btn-info modern-btn" @click="openMediaForm">
                      <i class="fas fa-camera me-2"></i>{{ editingItem ? 'Cập nhật Ảnh Chính' : 'Thêm/Cập nhật Ảnh Chính' }}
                    </button>
                    <button type="button" class="btn btn-danger modern-btn" @click="clearForm">
                      <i class="fas fa-trash me-2"></i>Xóa Form
                    </button>
                  </div>
                  <div v-if="errorMessage" class="alert alert-danger mt-4" role="alert">
                    {{ errorMessage }}
                  </div>
                </form>

                <!-- Modal Thêm Nhóm Media -->
                <div v-if="showCreateNhomModal" class="modal fade show d-block" tabindex="-1" @click.self="showCreateNhomModal = false">
                  <div class="modal-overlay"></div>
                  <div class="modal-dialog modal-dialog-centered">
                    <div class="modal-content modern-modal">
                      <div class="modal-header bg-primary text-white">
                        <h5 class="modal-title">
                          <i class="fas fa-plus me-2"></i>Tạo Nhóm Media
                        </h5>
                        <button type="button" class="btn-close btn-close-white" @click="showCreateNhomModal = false"></button>
                      </div>
                      <div class="modal-body">
                        <form @submit.prevent="createNhomMedia">
                          <div class="mb-4">
                            <label class="form-label">
                              <i class="fas fa-tag me-2"></i>Tên Nhóm
                            </label>
                            <input v-model="nhomMediaForm.tenNhom" type="text" class="form-control modern-input" required />
                          </div>
                          <div class="mb-4">
                            <label class="form-label">
                              <i class="fas fa-info-circle me-2"></i>Mô Tả
                            </label>
                            <input v-model="nhomMediaForm.moTa" type="text" class="form-control modern-input" />
                          </div>
                          <div class="d-flex justify-content-end gap-3">
                            <button type="submit" class="btn btn-primary modern-btn">
                              <i class="fas fa-save me-2"></i>Lưu
                            </button>
                          </div>
                        </form>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Modal Upload Media -->
                <div v-if="showMediaUploadModal" class="modal fade show d-block" tabindex="-1" @click.self="showMediaUploadModal = false">
                  <div class="modal-overlay"></div>
                  <div class="modal-dialog modal-dialog-centered">
                    <div class="modal-content modern-modal">
                      <div class="modal-header" :class="{'bg-primary': !editingItem, 'bg-warning': editingItem}">
                        <h5 class="modal-title text-white">
                          <i class="fas fa-upload me-2"></i>{{ editingItem ? 'Cập nhật' : 'Thêm' }} Media Sản Phẩm
                        </h5>
                        <button v-if="editingItem" type="button" class="btn-close btn-close-white" @click="showMediaUploadModal = false"></button>
                      </div>
                      <div class="modal-body">
                        <form @submit.prevent="uploadMedia">
                          <div class="mb-4">
                            <label class="form-label">
                              <i class="fas fa-image me-2"></i>Ảnh Hiện Tại
                            </label>
                            <div class="current-image-container">
                              <img v-if="currentMainImage" :src="`http://localhost:8080${currentMainImage}?t=${Date.now()}`" alt="Ảnh hiện tại" class="current-image" @error="onImageError" />
                              <span v-else class="no-image">
                                <i class="fas fa-image"></i>
                                <span>Không có ảnh hiện tại</span>
                              </span>
                            </div>
                          </div>
                          <div class="mb-4">
                            <label class="form-label">
                              <i class="fas fa-upload me-2"></i>Chọn File Mới
                            </label>
                            <input type="file" class="form-control modern-input" @change="handleFileChange" required />
                            <div v-if="previewImage" class="mt-3">
                              <label class="form-label">Xem trước ảnh:</label>
                              <img :src="previewImage" alt="Xem trước" class="preview-image" />
                            </div>
                          </div>
                          <div class="d-flex justify-content-end gap-3">
                            <button type="submit" class="btn btn-primary modern-btn">
                              <i class="fas fa-upload me-2"></i>Tải Lên
                            </button>
                            <button v-if="editingItem" type="button" class="btn btn-secondary modern-btn" @click="showMediaUploadModal = false">
                              <i class="fas fa-times me-2"></i>Thoát
                            </button>
                          </div>
                        </form>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Toast Notifications -->
                <div ref="toastContainer" class="toast-container position-fixed bottom-0 end-0 p-3">
                  <div class="toast align-items-center text-white" :class="toastType === 'success' ? 'bg-success-custom' : 'bg-danger-custom'" role="alert" aria-live="assertive" aria-atomic="true" ref="toastElement">
                    <div class="d-flex">
                      <div class="toast-body">
                        {{ toastMessage }}
                      </div>
                      <button type="button" class="btn-close btn-close-white me-2 m-auto" @click="hideToast"></button>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- List Tab -->
            <div class="tab-pane fade" id="list" role="tabpanel" aria-labelledby="list-tab">
              <div class="content-section">
                <div class="section-header">
                  <h5 class="section-title">
                    <i class="fas fa-list me-2"></i>Danh Sách Sản Phẩm
                  </h5>
                </div>
                <div class="filter-container mb-4">
                  <div class="row g-3">
                    <div class="col-12 col-md-3">
                      <div class="form-group">
                        <label class="form-label">Tên</label>
                        <input v-model="filterText" type="text" class="form-control modern-input" placeholder="Tìm kiếm theo tên..." @input="applyFilters" />
                      </div>
                    </div>
                    <div class="col-12 col-md-3">
                      <div class="form-group">
                        <label class="form-label">Giá</label>
                        <select v-model="priceRange" class="form-select modern-input" @change="applyFilters">
                          <option value="">Tất cả</option>
                          <option value="0-1000000">Dưới 1 triệu</option>
                          <option value="1000000-3000000">1-3 triệu</option>
                          <option value="3000000-5000000">3-5 triệu</option>
                          <option value="5000000-10000000">5-10 triệu</option>
                          <option value="10000000-20000000">10-20 triệu</option>
                          <option value="20000000-30000000">20-30 triệu</option>
                          <option value="30000000-40000000">30-40 triệu</option>
                          <option value="40000000+">>40 triệu</option>
                        </select>
                      </div>
                    </div>
                    <div class="col-12 col-md-3">
                      <div class="form-group">
                        <label class="form-label">Thương Hiệu</label>
                        <select v-model="brandFilter" class="form-select modern-input" @change="applyFilters">
                          <option value="">Tất cả</option>
                          <option v-for="thuongHieu in thuongHieuList" :key="thuongHieu.maThuongHieu" :value="thuongHieu.maThuongHieu">
                            {{ thuongHieu.tenThuongHieu }}
                          </option>
                        </select>
                      </div>
                    </div>
                    <div class="col-12 col-md-3">
                      <div class="form-group">
                        <label class="form-label">Danh Mục</label>
                        <select v-model="categoryFilter" class="form-select modern-input" @change="applyFilters">
                          <option value="">Tất cả</option>
                          <option v-for="danhMuc in danhMucList" :key="danhMuc.maDanhMuc" :value="danhMuc.maDanhMuc">
                            {{ danhMuc.tenDanhMuc }}
                          </option>
                        </select>
                      </div>
                    </div>
                  </div>
                </div>
                <div class="table-container">
                  <div class="table-responsive">
                    <table class="table table-hover modern-table">
                      <thead>
                        <tr>
                          <th style="min-width: 100px;">Mã Sản Phẩm</th>
                          <th style="min-width: 150px;">Tên Sản Phẩm</th>
                          <th style="min-width: 100px;">Giá</th>
                          <th style="min-width: 120px;">Giá Khuyến Mãi</th>
                          <th style="min-width: 100px;">Số Lượng</th>
                          <th style="min-width: 120px;">Thương Hiệu</th>
                          <th style="min-width: 120px;">Danh Mục</th>
                          <th style="min-width: 100px;">Ảnh Chính</th>
                          <th style="min-width: 100px;">Trạng Thái</th>
                          <th style="min-width: 150px;">Hành Động</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="item in filteredList" :key="item.maSanPham" class="table-row">
                          <td class="fw-bold text-primary text-nowrap">{{ item.maSanPham }}</td>
                          <td class="fw-medium text-nowrap" style="max-width: 0;">{{ item.tenSanPham }}</td>
                          <td>{{ item.gia.toString() }} VNĐ</td>
                          <td>{{ item.giaKhuyenMai ? item.giaKhuyenMai.toString() + ' VNĐ' : 'N/A' }}</td>
                          <td>{{ item.soLuong }}</td>
                          <td>{{ getThuongHieuName(item.maThuongHieu) }}</td>
                          <td>{{ getDanhMucName(item.maDanhMuc) }}</td>
                          <td>
                            <div class="image-container">
                              <img v-if="item.mainImage" :src="`http://localhost:8080${item.mainImage}?t=${Date.now()}`" alt="Ảnh chính" class="media-thumbnail" @error="onImageError" />
                              <div v-else class="no-image">
                                <i class="fas fa-image"></i>
                                <span>N/A</span>
                              </div>
                            </div>
                          </td>
                          <td>
                            <span :class="item.daXoa ? 'badge bg-danger' : 'badge bg-success'">
                              <i :class="item.daXoa ? 'fas fa-times' : 'fas fa-check'" class="me-1"></i>
                              {{ item.daXoa ? 'Đã xóa' : 'Hoạt động' }}
                            </span>
                          </td>
                          <td>
                            <div v-if="!item.daXoa" class="btn-group" role="group">
                              <button @click="editSanPham(item)" class="btn btn-warning btn-sm action-btn">
                                <i class="fas fa-edit"></i>
                              </button>
                              <button @click="openDeleteModal(item.maSanPham)" class="btn btn-danger btn-sm action-btn">
                                <i class="fas fa-trash"></i>
                              </button>
                            </div>
                            <div v-else>
                              <button @click="activateSanPham(item.maSanPham)" class="btn btn-success btn-sm action-btn">
                                <i class="fas fa-undo me-1"></i>Kích hoạt lại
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
      </div>
    </div>

    <!-- Modal xác nhận xóa -->
    <div v-if="showDeleteModal" class="modal fade show d-block" tabindex="-1" @click.self="showDeleteModal = false">
      <div class="modal-overlay"></div>
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content modern-modal">
          <div class="modal-header bg-danger text-white">
            <h5 class="modal-title">
              <i class="fas fa-exclamation-triangle me-2"></i>Xác Nhận Xóa Sản Phẩm
            </h5>
            <button type="button" class="btn-close btn-close-white" @click="showDeleteModal = false"></button>
          </div>
          <div class="modal-body text-center">
            <div class="warning-icon mb-3">
              <i class="fas fa-trash-alt text-danger"></i>
            </div>
            <p class="mb-0">Bạn có chắc muốn xóa sản phẩm sau?</p>
            <ul class="list-group">
              <li class="list-group-item"><strong>Mã Sản Phẩm:</strong> {{ deleteItem.maSanPham }}</li>
              <li class="list-group-item"><strong>Tên Sản Phẩm:</strong> {{ deleteItem.tenSanPham }}</li>
              <li class="list-group-item"><strong>Giá:</strong> {{ deleteItem.gia }} VNĐ</li>
              <li class="list-group-item"><strong>Giá Khuyến Mãi:</strong> {{ deleteItem.giaKhuyenMai || 'N/A' }} VNĐ</li>
              <li class="list-group-item"><strong>Số Lượng:</strong> {{ deleteItem.soLuong }}</li>
            </ul>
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
  </div>
</template>

<script>
import axios from 'axios';
import { Toast } from 'bootstrap';

export default {
  data() {
    return {
      sanPhamList: [],
      filteredList: [],
      formData: {
        maSanPham: '',
        tenSanPham: '',
        gia: null,
        giaKhuyenMai: null,
        soLuong: 0,
        maThuongHieu: '',
        maDanhMuc: ''
      },
      editingItem: null,
      filterText: '',
      priceRange: '',
      brandFilter: '',
      categoryFilter: '',
      showToast: false,
      toastType: 'success',
      toastMessage: '',
      showDeleteModal: false,
      deleteItem: null,
      errorMessage: '',
      showCreateNhomModal: false,
      showMediaUploadModal: false,
      nhomMediaForm: {
        tenNhom: '',
        moTa: ''
      },
      mediaForm: {
        tenMedia: '',
        moTa: ''
      },
      selectedFile: null,
      previewImage: null,
      currentMainImage: null,
      currentMainMediaId: null,
      thuongHieuList: [],
      danhMucList: [],
      currentMaSanPham: '',
      currentMaNhomMedia: '',
      apiUrl: 'http://localhost:8080/api/admin/san-pham',
      mediaApiUrl: 'http://localhost:8080/api/admin',
      toastInstance: null
    };
  },
  mounted() {
    this.fetchSanPhamList();
    this.fetchThuongHieuList();
    this.fetchDanhMucList();
    this.initializeToast();
  },
  methods: {
    formatDate(date) {
      if (!date || !(date instanceof Date)) return 'N/A';
      return date.toISOString().split('T')[0];
    },
    async fetchSanPhamList() {
      try {
        const response = await axios.get(this.apiUrl);
        const sanPhamList = response.data.map(item => ({
          ...item,
          ngayTao: item.ngayTao ? new Date(item.ngayTao) : null
        }));
        const nhomResponse = await axios.get(`${this.mediaApiUrl}/nhom-media-san-pham`);
        const nhomData = Array.isArray(nhomResponse.data) ? nhomResponse.data : [];
        this.sanPhamList = await Promise.all(sanPhamList.map(async (sp) => {
          const nhomMedia = nhomData.find(nm => nm.maSanPham === sp.maSanPham && !nm.daXoa);
          let mainImage = null;
          let mainMediaId = null;
          if (nhomMedia && nhomMedia.mediaCount > 0) {
            const mediaResponse = await axios.get(`${this.mediaApiUrl}/media-san-pham/nhom/${nhomMedia.maNhomMedia}`);
            const mediaData = Array.isArray(mediaResponse.data) ? mediaResponse.data : [];
            const mainMedia = mediaData.find(m => m.laChinh);
            mainImage = mainMedia?.duongDan || null;
            mainMediaId = mainMedia?.maMedia || null;
          }
          return { ...sp, mainImage, mainMediaId };
        }));
        this.applyFilters();
        this.showNotification('Thành công', 'Danh sách sản phẩm đã được tải.', 'success');
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể tải danh sách sản phẩm. Chi tiết: ' + error.message, 'danger');
        console.error('Lỗi khi tải danh sách:', error);
      }
    },
    async fetchThuongHieuList() {
      try {
        const response = await axios.get('http://localhost:8080/api/thuong-hieu');
        this.thuongHieuList = response.data;
      } catch (error) {
        console.error('Lỗi khi tải thương hiệu:', error);
      }
    },
    async fetchDanhMucList() {
      try {
        const response = await axios.get('http://localhost:8080/api/danh-muc');
        this.danhMucList = response.data;
      } catch (error) {
        console.error('Lỗi khi tải danh mục:', error);
      }
    },
    applyFilters() {
      this.filteredList = this.sanPhamList.filter(item => {
        const nameMatch = !this.filterText || item.tenSanPham.toLowerCase().includes(this.filterText.toLowerCase());
        const priceMatch = !this.priceRange || this.checkPriceRange(parseFloat(item.gia), this.priceRange);
        const brandMatch = !this.brandFilter || item.maThuongHieu === this.brandFilter;
        const categoryMatch = !this.categoryFilter || item.maDanhMuc === this.categoryFilter;
        return nameMatch && priceMatch && brandMatch && categoryMatch;
      });
    },
    checkPriceRange(price, range) {
      if (isNaN(price)) return false;
      const [min, max] = range.split('-').map(val => val === '+' ? Infinity : parseInt(val, 10));
      if (max === Infinity) {
        return price >= min;
      }
      return price >= min && price < max;
    },
    async saveSanPham() {
      this.errorMessage = '';
      const dataToSend = {
        tenSanPham: this.formData.tenSanPham,
        gia: this.formData.gia,
        giaKhuyenMai: this.formData.giaKhuyenMai || null,
        soLuong: this.formData.soLuong,
        thuongHieu: { maThuongHieu: this.formData.maThuongHieu },
        danhMuc: { maDanhMuc: this.formData.maDanhMuc }
      };
      try {
        if (this.editingItem) {
          await axios.put(`${this.apiUrl}/${this.editingItem.maSanPham}`, dataToSend);
          this.showNotification('Thành công', 'Cập nhật sản phẩm thành công.', 'success');
        } else {
          const response = await axios.post(this.apiUrl, dataToSend);
          this.currentMaSanPham = response.data.maSanPham;
          this.formData.maSanPham = this.currentMaSanPham;
          this.showNotification('Thành công', 'Thêm sản phẩm thành công.', 'success');
          this.showCreateNhomModal = true;
        }
        await this.fetchSanPhamList();
      } catch (error) {
        this.errorMessage = error.response?.data?.message || 'Đã xảy ra lỗi khi lưu sản phẩm.';
        this.showNotification('Lỗi', this.errorMessage, 'danger');
        console.error('Lỗi khi lưu sản phẩm:', error.response ? error.response.data : error);
      }
    },
    editSanPham(item) {
      this.editingItem = { ...item };
      this.formData = {
        maSanPham: item.maSanPham,
        tenSanPham: item.tenSanPham,
        gia: item.gia,
        giaKhuyenMai: item.giaKhuyenMai || null,
        soLuong: item.soLuong,
        maThuongHieu: item.maThuongHieu || item.thuongHieu?.maThuongHieu || '',
        maDanhMuc: item.maDanhMuc || item.danhMuc?.maDanhMuc || ''
      };
      this.errorMessage = '';
      this.currentMaSanPham = item.maSanPham;
      this.currentMainImage = item.mainImage || null;
      this.currentMainMediaId = item.mainMediaId || null;
      const tab = new bootstrap.Tab(document.querySelector('#form-tab'));
      tab.show();
    },
    openDeleteModal(maSanPham) {
      const item = this.sanPhamList.find(sp => sp.maSanPham === maSanPham);
      this.deleteItem = { ...item };
      this.showDeleteModal = true;
    },
    async confirmDelete() {
      try {
        await axios.delete(`${this.apiUrl}/${this.deleteItem.maSanPham}`);
        await this.fetchSanPhamList();
        this.showNotification('Thành công', 'Xóa sản phẩm thành công.', 'success');
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể xóa sản phẩm.', 'danger');
        console.error('Lỗi khi xóa sản phẩm:', error);
      } finally {
        this.showDeleteModal = false;
      }
    },
    async activateSanPham(maSanPham) {
      try {
        await axios.put(`${this.apiUrl}/activate/${maSanPham}`);
        await this.fetchSanPhamList();
        this.showNotification('Thành công', 'Kích hoạt lại sản phẩm thành công.', 'success');
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể kích hoạt lại sản phẩm.', 'danger');
        console.error('Lỗi khi kích hoạt lại:', error);
      }
    },
    resetForm() {
      this.formData = {
        maSanPham: this.currentMaSanPham,
        tenSanPham: '',
        gia: null,
        giaKhuyenMai: null,
        soLuong: 0,
        maThuongHieu: '',
        maDanhMuc: ''
      };
      this.editingItem = null;
      this.errorMessage = '';
      this.currentMainImage = null;
      this.currentMainMediaId = null;
    },
    clearForm() {
      this.formData = {
        maSanPham: '',
        tenSanPham: '',
        gia: null,
        giaKhuyenMai: null,
        soLuong: 0,
        maThuongHieu: '',
        maDanhMuc: ''
      };
      this.editingItem = null;
      this.errorMessage = '';
      this.currentMainImage = null;
      this.currentMainMediaId = null;
      this.showNotification('Thành công', 'Form đã được xóa.', 'success');
    },
    showNotification(title, message, type) {
      this.toastType = type;
      this.toastMessage = `${title}: ${message}`;
      this.showToast = true;
      if (this.toastInstance) {
        this.toastInstance.show();
      }
      setTimeout(() => {
        this.hideToast();
      }, 3000);
    },
    hideToast() {
      this.showToast = false;
      if (this.toastInstance) {
        this.toastInstance.hide();
      }
    },
    initializeToast() {
      const toastElement = this.$refs.toastElement;
      if (toastElement) {
        this.toastInstance = new Toast(toastElement, {
          autohide: false
        });
      }
    },
    async openMediaForm() {
      if (!this.formData.maSanPham) {
        this.showNotification('Lỗi', 'Vui lòng lưu sản phẩm trước khi thêm ảnh.', 'danger');
        return;
      }
      try {
        const response = await axios.get(`${this.apiUrl}/${this.formData.maSanPham}`);
        const sanPham = response.data;
        const nhomResponse = await axios.get(`${this.mediaApiUrl}/nhom-media-san-pham`);
        let nhomData = nhomResponse.data;
        if (nhomResponse.status === 200 && Array.isArray(nhomData)) {
          const nhomMedia = nhomData.find(nm => nm.maSanPham === sanPham.maSanPham && !nm.daXoa);
          if (nhomMedia && nhomMedia.mediaCount > 0) {
            const mediaResponse = await axios.get(`${this.mediaApiUrl}/media-san-pham/nhom/${nhomMedia.maNhomMedia}`);
            const mediaData = Array.isArray(mediaResponse.data) ? mediaResponse.data : [];
            const mainMedia = mediaData.find(m => m.laChinh);
            this.showMediaUploadModal = true;
            this.currentMaNhomMedia = nhomMedia.maNhomMedia;
            this.currentMainImage = mainMedia?.duongDan || null;
            this.currentMainMediaId = mainMedia?.maMedia || null;
          } else {
            this.showCreateNhomModal = true;
          }
        } else {
          console.error('Dữ liệu từ API /nhom-media-san-pham không hợp lệ hoặc lỗi server:', nhomData, nhomResponse.status);
          this.showNotification('Lỗi', 'Không thể tải danh sách nhóm media. Vui lòng tạo mới.', 'danger');
          this.showCreateNhomModal = true;
        }
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể kiểm tra nhóm media. Chi tiết: ' + error.message, 'danger');
        console.error('Lỗi trong openMediaForm:', error);
        this.showCreateNhomModal = true;
      }
    },
    handleFileChange(event) {
      this.selectedFile = event.target.files[0];
      if (this.selectedFile) {
        const reader = new FileReader();
        reader.onload = (e) => {
          this.previewImage = e.target.result;
        };
        reader.readAsDataURL(this.selectedFile);
      }
    },
    async createNhomMedia() {
      const dataToSend = {
        tenNhom: this.nhomMediaForm.tenNhom,
        moTa: this.nhomMediaForm.moTa,
        maSanPham: this.currentMaSanPham
      };
      try {
        const response = await axios.post(`${this.mediaApiUrl}/nhom-media-san-pham`, dataToSend, {
          headers: {
            'Content-Type': 'application/json'
          }
        });
        this.showCreateNhomModal = false;
        this.nhomMediaForm = { tenNhom: '', moTa: '' };
        this.currentMaNhomMedia = response.data.maNhomMedia;
        this.showMediaUploadModal = true;
        this.showNotification('Thành công', 'Tạo nhóm media thành công.', 'success');
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể tạo nhóm media. Chi tiết: ' + error.message, 'danger');
        console.error('Lỗi khi tạo nhóm media:', error.response ? error.response.data : error);
      }
    },
    async uploadMedia() {
      if (!this.formData.maSanPham || !this.currentMaNhomMedia) return;

      const formData = new FormData();
      if (this.selectedFile) {
        formData.append('file', this.selectedFile);
      }

      const mediaData = {
        laChinh: true,
        tenMedia: this.formData.tenSanPham,
        moTa: `Ảnh chính của ${this.formData.tenSanPham}`
      };
      formData.append('media', new Blob([JSON.stringify(mediaData)], { type: 'application/json' }));
      formData.append('maSanPham', this.formData.maSanPham);
      formData.append('maNhomMedia', this.currentMaNhomMedia);

      try {
        let response;
        if (this.editingItem && this.currentMainMediaId) {
          response = await axios.put(`${this.mediaApiUrl}/media-san-pham/${this.currentMainMediaId}`, formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
          this.showNotification('Thành công', 'Cập nhật media thành công.', 'success');
        } else {
          response = await axios.post(`${this.mediaApiUrl}/media-san-pham/upload`, formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
          this.showNotification('Thành công', 'Tải lên media thành công.', 'success');
        }

        // Cập nhật trực tiếp sản phẩm trong danh sách
        this.currentMainImage = response.data.duongDan || null;
        this.currentMainMediaId = response.data.maMedia || null;
        const updatedSanPhamIndex = this.sanPhamList.findIndex(sp => sp.maSanPham === this.formData.maSanPham);
        if (updatedSanPhamIndex !== -1) {
          this.sanPhamList[updatedSanPhamIndex].mainImage = this.currentMainImage;
          this.sanPhamList[updatedSanPhamIndex].mainMediaId = this.currentMainMediaId;
          this.filteredList = [...this.sanPhamList]; // Cập nhật filteredList
        }
        this.showMediaUploadModal = false;
        this.selectedFile = null;
        this.previewImage = null;
        if (!this.editingItem) this.resetForm();
      } catch (error) {
        this.showNotification('Lỗi', `Không thể tải lên/cập nhật media. Chi tiết: ${error.response?.data?.message || error.message}`, 'danger');
        console.error('Lỗi khi tải lên/cập nhật media:', error.response ? error.response.data : error);
      }
    },
    onImageError(event) {
      console.error('Lỗi tải ảnh:', event.target.src);
      event.target.src = '';
    },
    onComboChange() {
      console.log('Combo changed - FormData:', this.formData);
    },
    getThuongHieuName(maThuongHieu) {
      const thuongHieu = this.thuongHieuList.find(th => th.maThuongHieu === maThuongHieu);
      return thuongHieu ? thuongHieu.tenThuongHieu : 'N/A';
    },
    getDanhMucName(maDanhMuc) {
      const danhMuc = this.danhMucList.find(dm => dm.maDanhMuc === maDanhMuc);
      return danhMuc ? danhMuc.tenDanhMuc : 'N/A';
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

/* Form container */
.form-container {
  background: linear-gradient(135deg, #ffffff 0%, #f9fbff 100%);
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
}

.form-group {
  margin-bottom: 1rem;
}

.form-label {
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 0.5rem;
  font-size: 0.95rem;
  display: flex;
  align-items: center;
}

.modern-input {
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  padding: 0.75rem 1rem;
  font-size: 0.95rem;
  transition: all 0.3s ease;
  background: #f9fafb;
}

.modern-input:focus {
  border-color: #4c6ef5;
  box-shadow: 0 0 0 4px rgba(76, 110, 245, 0.2);
  background: white;
}

.button-group {
  margin-top: 1.5rem;
}

/* Filter container */
.filter-container {
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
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
  white-space: nowrap;
}

.modern-table tbody td {
  border: none;
  padding: 1.2rem 1.5rem;
  vertical-align: middle;
  border-bottom: 1px solid #f1f5f9;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.table-row {
  transition: all 0.3s ease;
}

.table-row:hover {
  background: linear-gradient(135deg, #f7fafc 0%, #edf2f7 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* Image handling */
.image-container {
  display: flex;
  align-items: center;
  justify-content: center;
}

.media-thumbnail {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border: 3px solid #e2e8f0;
  border-radius: 12px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.media-thumbnail:hover {
  transform: scale(1.1);
  border-color: #4c6ef5;
  box-shadow: 0 4px 12px rgba(76, 110, 245, 0.3);
}

.no-image {
  width: 50px;
  height: 50px;
  background: #f7fafc;
  border: 2px dashed #cbd5e0;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #a0aec0;
  font-size: 0.75rem;
}

.no-image i {
  font-size: 1.2rem;
  margin-bottom: 0.25rem;
}

/* Current and preview images */
.current-image-container {
  position: relative;
  display: inline-block;
}

.current-image {
  max-width: 200px;
  max-height: 200px;
  object-fit: cover;
  border: 3px solid #e2e8f0;
  border-radius: 16px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.preview-image {
  max-width: 200px;
  max-height: 200px;
  object-fit: cover;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  margin-top: 0.5rem;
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

.btn-info.modern-btn {
  background: #17a2b8;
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

/* Toast Notifications */
.toast-container {
  z-index: 1100;
}

.toast {
  min-width: 320px;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  margin-bottom: 1rem;
  overflow: hidden;
  animation: slideInUp 0.3s ease-out;
}

.bg-success-custom {
  background: linear-gradient(135deg, #4c6ef5 0%, #ffffff 100%);
  color: #ffffff;
}

.bg-danger-custom {
  background: linear-gradient(135deg, #dc3545 0%, #ffffff 100%);
  color: #ffffff;
}

.toast-body {
  padding: 1rem 1.5rem;
  font-size: 1rem;
  font-weight: 500;
}

.btn-close {
  filter: brightness(10);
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

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(50px);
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

  .media-thumbnail {
    width: 40px;
    height: 40px;
  }

  .action-btn {
    padding: 0.4rem 0.7rem;
    font-size: 0.85rem;
  }

  .modal-dialog {
    margin: 0.5rem;
  }

  .current-image {
    max-width: 150px;
    max-height: 150px;
  }

  .form-container {
    padding: 1rem;
  }

  .form-group {
    margin-bottom: 0.75rem;
  }

  .button-group {
    flex-direction: column;
    gap: 0.5rem;
  }

  .modern-btn {
    width: 100%;
  }

  .toast {
    min-width: 250px;
  }

  .filter-container .row > div {
    flex: 0 0 50%;
    max-width: 50%;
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

  .row > div {
    flex: 0 0 100%;
    max-width: 100%;
  }

  .preview-image {
    max-width: 150px;
    max-height: 150px;
  }

  .filter-container .row > div {
    flex: 0 0 100%;
    max-width: 100%;
  }
}
</style>