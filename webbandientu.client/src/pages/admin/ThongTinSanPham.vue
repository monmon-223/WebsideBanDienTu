<template>
  <div class="product-management">
    <div class="main-card">
      <div class="card-header">
        <h1 class="title">
          <i class="fas fa-box-open me-2"></i> Quản Lý Thông Tin Sản Phẩm
        </h1>
        <p class="header-subtitle">Hệ thống quản lý thông tin sản phẩm</p>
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
              <i class="fas fa-info-circle me-2"></i> Nội Dung Chi Tiết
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
                <i class="fas fa-list me-2"></i> Danh Sách Sản Phẩm
              </h5>
            </div>
            <div class="search-container mb-3">
              <div class="input-group">
                <span class="input-group-text">
                  <i class="fas fa-search"></i>
                </span>
                <input
                  v-model="filterText"
                  type="text"
                  class="form-control search-input"
                  placeholder="Tìm theo tên sản phẩm..."
                  @input="filterSanPham"
                />
              </div>
            </div>
            <div class="table-container">
              <div class="table-responsive">
                <table class="table table-hover modern-table">
                  <thead>
                    <tr>
                      <th><i class="fas fa-tag me-2"></i> Tên Sản Phẩm</th>
                      <th><i class="fas fa-money-bill-wave me-2"></i> Giá (VNĐ)</th>
                      <th><i class="fas fa-cogs me-2"></i> Hành Động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="item in filteredList" :key="item.maSanPham" class="table-row">
                      <td class="fw-medium">{{ item.tenSanPham }}</td>
                      <td>{{ item.gia.toLocaleString('vi-VN') }}</td>
                      <td>
                        <button @click="checkThongTin(item.maSanPham)" class="btn btn-info btn-sm action-btn">
                          <i class="fas fa-search me-2"></i> Kiểm Tra
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>

            <!-- Modal Form Thông Tin Sản Phẩm -->
            <div v-if="showFormModal" class="modal fade show d-block" tabindex="-1" @click.self="closeFormModal">
              <div class="modal-overlay"></div>
              <div class="modal-dialog modal-dialog-centered modal-lg">
                <div class="modal-content modern-modal" style="z-index: 1051;">
                  <div class="modal-header" style="background-color: #154592; padding: 1rem;">
                    <h5 class="modal-title" style="color: white;">
                      <i class="fas fa-plus me-2" v-if="formMode === 'create'"></i>
                      <i class="fas fa-eye me-2" v-else></i>
                      {{ formMode === 'create' ? 'Tạo Mới Thông Tin Sản Phẩm' : 'Chi Tiết Thông Tin Sản Phẩm' }}
                    </h5>
                    <button type="button" class="btn-close btn-close-white" @click="closeFormModal"></button>
                  </div>
                  <div class="modal-body">
                    <form @submit.prevent="saveThongTin" v-if="formMode !== 'view'">
                      <div class="mb-4">
                        <label class="form-label">Mô Tả</label>
                        <textarea v-model="thongTinForm.moTa" class="form-control modern-input" rows="4" :disabled="formMode === 'edit' && !isEditing" required></textarea>
                      </div>
                      <div class="mb-4">
                        <label class="form-label">Danh Sách Đặc Tính</label>
                        <textarea v-model="thongTinForm.danhSachDacTinh" class="form-control modern-input" rows="4" :disabled="formMode === 'edit' && !isEditing" required></textarea>
                      </div>
                      <div class="d-flex justify-content-end gap-3">
                        <button v-if="formMode === 'create'" type="submit" class="btn btn-primary modern-btn">
                          <i class="fas fa-save me-2"></i> Lưu Thông Tin
                        </button>
                        <button v-if="formMode === 'edit' && !isEditing" type="button" class="btn btn-warning modern-btn" @click="enableEdit">
                          <i class="fas fa-edit me-2"></i> Chỉnh Sửa Thông Tin
                        </button>
                        <button v-if="formMode === 'edit' && isEditing" type="submit" class="btn btn-primary modern-btn">
                          <i class="fas fa-save me-2"></i> Cập Nhật Thông Tin
                        </button>
                        <button v-if="formMode === 'view'" type="button" class="btn btn-info modern-btn" @click="viewDetails">
                          <i class="fas fa-eye me-2"></i> Xem Nội Dung Chi Tiết
                        </button>
                        <button v-if="formMode === 'view'" type="button" class="btn btn-warning modern-btn" @click="editThongTin(thongTinForm.maSanPham)">
                          <i class="fas fa-edit me-2"></i> Sửa
                        </button>
                      </div>
                    </form>
                    <div v-else class="text-center">
                      <p class="fw-bold">Mô Tả: {{ thongTinForm.moTa }}</p>
                      <p class="fw-bold">Danh Sách Đặc Tính: {{ thongTinForm.danhSachDacTinh }}</p>
                      <div class="d-flex justify-content-center gap-3 mt-4">
                        <button type="button" class="btn btn-info modern-btn" @click="viewDetails">
                          <i class="fas fa-eye me-2"></i> Xem Nội Dung Chi Tiết
                        </button>
                        <button type="button" class="btn btn-warning modern-btn" @click="editThongTin(thongTinForm.maSanPham)">
                          <i class="fas fa-edit me-2"></i> Sửa
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Tab Nội Dung Chi Tiết -->
        <div class="tab-pane fade" id="detail" role="tabpanel" aria-labelledby="detail-tab">
          <div class="content-section">
            <div class="section-header d-flex justify-content-between align-items-center">
              <h5 class="section-title">
                <i class="fas fa-info-circle me-2"></i> Nội Dung Chi Tiết
              </h5>
              <button @click="openAddDetailModal" class="btn btn-success btn-sm action-btn">
                <i class="fas fa-plus me-2"></i> Thêm Nội Dung Chi Tiết
              </button>
            </div>

            <!-- Bảng Nội Dung Đang Hoạt Động -->
            <h4 class="mb-3">Nội Dung Đang Hoạt Động</h4>
            <div v-if="sortedNoiDungChiTietList.length > 0 && sortedNoiDungChiTietList.some(item => !item.daXoa)" class="table-container">
              <div class="table-responsive">
                <table class="table table-hover modern-table">
                  <thead>
                    <tr>
                      <th style="width: 15%;"><i class="fas fa-heading me-2"></i> Tên Phần</th>
                      <th style="width: 35%;"><i class="fas fa-align-left me-2"></i> Nội Dung</th>
                      <th style="width: 10%;"><i class="fas fa-sort-numeric-up me-2"></i> Thứ Tự</th>
                      <th style="width: 20%;"><i class="fas fa-image me-2"></i> Media</th>
                      <th style="width: 20%;"><i class="fas fa-cogs me-2"></i> Hành Động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="item in sortedNoiDungChiTietList.filter(item => !item.daXoa)" :key="item.maNoiDung" class="table-row">
                      <td>{{ item.tenPhan || 'Chưa có' }}</td>
                      <td class="text-muted">{{ item.noiDung || 'Chưa có' }}</td>
                      <td>{{ item.thuTu !== null ? item.thuTu : 'Chưa đặt' }}</td>
                      <td>
                        <div v-if="item.media && item.media.length > 0" class="image-container">
                          <img
                            :src="getImageUrl(item.media.find(m => m.maMedia === item.maMedia)?.duongDan || '')"
                            alt="Media"
                            class="media-thumbnail"
                            @error="onImageError"
                          />
                        </div>
                        <span v-else class="no-image">
                          <i class="fas fa-image"></i>
                          <span>Không có</span>
                        </span>
                      </td>
                      <td>
                        <button @click="editDetail(item.maNoiDung)" class="btn btn-warning btn-sm action-btn">
                          <i class="fas fa-edit me-2"></i> Sửa
                        </button>
                        <button @click="confirmDeleteDetail(item.maNoiDung)" class="btn btn-danger btn-sm action-btn">
                          <i class="fas fa-trash me-2"></i> Xóa
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
            <p v-else class="text-muted">Không có nội dung đang hoạt động.</p>

            <!-- Bảng Nội Dung Đã Xóa -->
            <h4 class="mb-3">Nội Dung Đã Xóa</h4>
            <div v-if="sortedNoiDungChiTietList.length > 0 && sortedNoiDungChiTietList.some(item => item.daXoa)" class="table-container">
              <div class="table-responsive">
                <table class="table table-hover modern-table">
                  <thead>
                    <tr>
                      <th style="width: 15%;"><i class="fas fa-heading me-2"></i> Tên Phần</th>
                      <th style="width: 35%;"><i class="fas fa-align-left me-2"></i> Nội Dung</th>
                      <th style="width: 10%;"><i class="fas fa-sort-numeric-up me-2"></i> Thứ Tự</th>
                      <th style="width: 20%;"><i class="fas fa-image me-2"></i> Media</th>
                      <th style="width: 20%;"><i class="fas fa-cogs me-2"></i> Hành Động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="item in sortedNoiDungChiTietList.filter(item => item.daXoa)" :key="item.maNoiDung" class="table-row">
                      <td>{{ item.tenPhan || 'Chưa có' }}</td>
                      <td class="text-muted">{{ item.noiDung || 'Chưa có' }}</td>
                      <td>{{ item.thuTu !== null ? item.thuTu : 'Chưa đặt' }}</td>
                      <td>
                        <div v-if="item.media && item.media.length > 0" class="image-container">
                          <img
                            :src="getImageUrl(item.media.find(m => m.maMedia === item.maMedia)?.duongDan || '')"
                            alt="Media"
                            class="media-thumbnail"
                            @error="onImageError"
                          />
                        </div>
                        <span v-else class="no-image">
                          <i class="fas fa-image"></i>
                          <span>Không có</span>
                        </span>
                      </td>
                      <td>
                        <button @click="activateDetail(item.maNoiDung)" class="btn btn-success btn-sm action-btn">
                          <i class="fas fa-undo me-2"></i> Kích Hoạt
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
            <p v-else class="text-muted">Không có nội dung đã xóa.</p>

            <!-- Modal Thêm/Sửa Nội Dung Chi Tiết -->
            <div v-if="showDetailModal" class="modal fade show d-block" tabindex="-1" @click.self="closeDetailModal">
              <div class="modal-overlay"></div>
              <div class="modal-dialog modal-dialog-centered modal-lg">
                <div class="modal-content modern-modal" style="z-index: 1051;">
                  <div class="modal-header" style="background-color: #10b981; padding: 1rem;">
                    <h5 class="modal-title" style="color: white;">
                      <i class="fas fa-plus me-2" v-if="detailMode === 'add'"></i>
                      <i class="fas fa-edit me-2" v-else></i>
                      {{ detailMode === 'add' ? 'Thêm Nội Dung Chi Tiết' : 'Sửa Nội Dung Chi Tiết' }}
                    </h5>
                    <button type="button" class="btn-close btn-close-white" @click="closeDetailModal"></button>
                  </div>
                  <div class="modal-body">
                    <form @submit.prevent="saveDetail" class="form-container">
                      <div class="row g-4">
                        <div class="col-12">
                          <label class="form-label">Tên Phần</label>
                          <input v-model="detailForm.tenPhan" type="text" class="form-control modern-input" required />
                        </div>
                        <div class="col-12">
                          <label class="form-label">Nội Dung</label>
                          <textarea v-model="detailForm.noiDung" class="form-control modern-input" rows="4" required></textarea>
                        </div>
                        <div class="col-md-6 col-12">
                          <label class="form-label">Thứ Tự</label>
                          <input v-model.number="detailForm.thuTu" type="number" class="form-control modern-input" />
                        </div>
                        <div class="col-md-6 col-12">
                          <label class="form-label">Media</label>
                          <div class="media-preview-container mb-3">
                            <div v-if="selectedMediaPreview" class="media-preview" style="z-index: 1052;">
                              <img :src="selectedMediaPreview" alt="Preview" class="preview-image" />
                            </div>
                            <div v-else-if="existingMedia && existingMedia.length > 0" class="media-preview">
                              <img :src="getImageUrl(existingMedia[0].duongDan)" alt="Current Media" class="preview-image" />
                              <button v-if="detailMode === 'edit' && detailForm.maMedia" @click="removeMedia(detailForm.maMedia)" type="button" class="btn btn-danger btn-sm remove-btn">
                                <i class="fas fa-trash"></i>
                              </button>
                            </div>
                            <div v-else class="no-image">
                              <i class="fas fa-image"></i>
                              <span>Chưa chọn ảnh</span>
                            </div>
                          </div>
                          <input type="file" class="form-control modern-input" @change="handleMediaFileChange" />
                          <button
                            type="button"
                            class="btn btn-primary modern-btn mt-3 w-100"
                            @click="detailMode === 'add' ? addMedia() : updateMedia()"
                            :disabled="!selectedMediaFile"
                          >
                            <i class="fas fa-upload me-2"></i> {{ detailMode === 'add' ? 'Thêm Media' : 'Cập Nhật Media' }}
                          </button>
                          <small class="text-muted">Chọn file để xem trước và tải lên.</small>
                        </div>
                      </div>
                      <div class="d-flex justify-content-end gap-3 mt-4">
                        <button type="submit" class="btn btn-primary modern-btn">
                          <i class="fas fa-save me-2"></i> Lưu Thay Đổi
                        </button>
                      </div>
                    </form>
                  </div>
                </div>
              </div>
            </div>

            <!-- Modal Xác Nhận Xóa -->
            <div v-if="showDeleteConfirmModal" class="modal fade show d-block" tabindex="-1" @click.self="closeDeleteConfirmModal">
              <div class="modal-overlay"></div>
              <div class="modal-dialog modal-dialog-centered modal-md">
                <div class="modal-content modern-modal" style="z-index: 1051;">
                  <div class="modal-header" style="background-color: #ef4444; padding: 1rem;">
                    <h5 class="modal-title" style="color: white;">
                      <i class="fas fa-exclamation-triangle me-2"></i> Xác Nhận Xóa
                    </h5>
                    <button type="button" class="btn-close btn-close-white" @click="closeDeleteConfirmModal"></button>
                  </div>
                  <div class="modal-body">
                    <div class="warning-icon mb-3">
                      <i class="fas fa-trash-alt text-danger"></i>
                    </div>
                    <p class="mb-0">Bạn có chắc muốn xóa nội dung chi tiết này?</p>
                  </div>
                  <div class="modal-footer">
                    <button type="button" class="btn btn-secondary modern-btn" @click="closeDeleteConfirmModal">
                      <i class="fas fa-times me-2"></i> Hủy
                    </button>
                    <button type="button" class="btn btn-danger modern-btn" @click="deleteDetailConfirmed">
                      <i class="fas fa-trash me-2"></i> Xác Nhận Xóa
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Notification Area -->
      <div class="toast-container position-fixed bottom-0 end-0 p-3">
        <div v-if="notification.show" :class="`toast show bg-${notification.type} text-white`" role="alert">
          <div class="toast-header">
            <i :class="`fas ${notification.type === 'success' ? 'fa-check-circle' : notification.type === 'error' ? 'fa-exclamation-circle' : 'fa-info-circle'} me-2`"></i>
            <strong class="me-auto">{{ notification.type === 'success' ? 'Thành công' : notification.type === 'error' ? 'Lỗi' : 'Cảnh báo' }}</strong>
            <button type="button" class="btn-close btn-close-white" @click="clearNotification"></button>
          </div>
          <div class="toast-body">
            {{ notification.message }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { api } from '../../services/api';
const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080';

export default {
  data() {
    return {
      sanPhamList: [],
      filteredList: [],
      filterText: '',
      showFormModal: false,
      formMode: 'view',
      isEditing: false,
      thongTinForm: {
        maThongTin: '',
        moTa: '',
        danhSachDacTinh: '',
        maSanPham: ''
      },
      selectedMaThongTin: '',
      showDetailModal: false,
      detailMode: 'add',
      detailForm: {
        maNoiDung: '',
        tenPhan: '',
        noiDung: '',
        thuTu: null,
        maThongTin: '',
        maMedia: null
      },
      selectedMaNoiDung: '',
      noiDungChiTietList: [],
      existingMedia: [],
      selectedMediaFile: null,
      selectedMediaPreview: '',
      showDeleteConfirmModal: false,
      notification: { message: '', type: 'success', show: false }
    };
  },
  computed: {
    sortedNoiDungChiTietList() {
      return [...this.noiDungChiTietList].sort((a, b) => {
        if (a.thuTu === null) return 1;
        if (b.thuTu === null) return -1;
        return a.thuTu - b.thuTu;
      });
    }
  },
  mounted() {
    this.fetchSanPhamList();
  },
  methods: {
    async fetchSanPhamList() {
      try {
        const res = await api.get('admin/san-pham');
        this.sanPhamList = res.filter(item => !item.daXoa);
        this.filteredList = [...this.sanPhamList];
      } catch (e) {
        this.showNotification('Không thể tải danh sách sản phẩm', 'error');
      }
    },
    filterSanPham() {
      this.filteredList = this.sanPhamList.filter(item =>
        item.tenSanPham.toLowerCase().includes(this.filterText.toLowerCase())
      );
    },
    async checkThongTin(maSanPham) {
      try {
        const checkRes = await api.get(`admin/thong-tin-san-pham/check/${maSanPham}`);
        if (checkRes) {
          const infoRes = await api.get(`admin/thong-tin-san-pham/by-ma-san-pham/${maSanPham}`);
          this.thongTinForm = {
            maThongTin: infoRes[0].maThongTin,
            moTa: infoRes[0].moTa || '',
            danhSachDacTinh: infoRes[0].danhSachDacTinh || '',
            maSanPham
          };
          this.formMode = 'view';
        } else {
          this.thongTinForm = { maThongTin: '', moTa: '', danhSachDacTinh: '', maSanPham };
          this.formMode = 'create';
        }
        this.isEditing = false;
        this.showFormModal = true;
      } catch (e) {
        this.showNotification('Lỗi khi kiểm tra thông tin sản phẩm', 'error');
      }
    },
    async editThongTin(maSanPham) {
      try {
        const infoRes = await api.get(`admin/thong-tin-san-pham/by-ma-san-pham/${maSanPham}`);
        this.thongTinForm = {
          maThongTin: infoRes[0].maThongTin,
          moTa: infoRes[0].moTa || '',
          danhSachDacTinh: infoRes[0].danhSachDacTinh || '',
          maSanPham
        };
        this.formMode = 'edit';
        this.isEditing = true;
        this.showFormModal = true;
      } catch (e) {
        this.showNotification('Lỗi khi tải thông tin sản phẩm', 'error');
      }
    },
    enableEdit() {
      this.formMode = 'edit';
      this.isEditing = true;
    },
    async saveThongTin() {
      try {
        const data = {
          moTa: this.thongTinForm.moTa,
          danhSachDacTinh: this.thongTinForm.danhSachDacTinh,
          sanPham: { maSanPham: this.thongTinForm.maSanPham }
        };
        if (this.formMode === 'create') {
          const res = await api.post('admin/thong-tin-san-pham', data);
          this.thongTinForm.maThongTin = res.maThongTin;
          this.showNotification('Lưu thông tin thành công!', 'success');
        } else if (this.formMode === 'edit' && this.isEditing) {
          await api.put(`admin/thong-tin-san-pham/${this.thongTinForm.maThongTin}`, data);
          this.showNotification('Cập nhật thông tin thành công!', 'success');
        }
        this.showFormModal = false;
        this.isEditing = false;
        await this.fetchNoiDungChiTietList();
      } catch (e) {
        this.showNotification('Lỗi khi lưu thông tin sản phẩm', 'error');
      }
    },
    async fetchNoiDungChiTietList() {
      if (!this.selectedMaThongTin) return;
      try {
        const res = await api.get(`admin/noi-dung-chi-tiet/by-thong-tin/${this.selectedMaThongTin}`);
        this.noiDungChiTietList = res.map(d => ({ ...d, media: [] }));
        for (const d of this.noiDungChiTietList) {
          try {
            const mediaRes = await api.get(`admin/media-san-pham/by-noi-dung/${d.maNoiDung}`);
            d.media = Array.isArray(mediaRes) ? mediaRes : [];
          } catch {
            d.media = [];
          }
        }
      } catch (e) {
        this.showNotification('Lỗi khi tải nội dung chi tiết', 'error');
      }
    },
    viewDetails() {
      this.selectedMaThongTin = this.thongTinForm.maThongTin;
      this.fetchNoiDungChiTietList();
      const tab = new bootstrap.Tab(document.querySelector('#detail-tab'));
      tab.show();
    },
    openAddDetailModal() {
      // Fix ở đây: luôn gán maThongTin từ thongTinForm hoặc selectedMaThongTin
      this.detailForm = {
        maNoiDung: '',
        tenPhan: '',
        noiDung: '',
        thuTu: null,
        maThongTin: this.thongTinForm.maThongTin,
        maMedia: null
      };
      this.detailMode = 'add';
      this.existingMedia = [];
      this.selectedMediaFile = null;
      this.selectedMediaPreview = '';
      this.showDetailModal = true;
      
    },
    async saveDetail() {
  try {
    let maMedia = this.detailForm.maMedia;

    // Nếu có file mới
    if (this.selectedMediaFile) {
      // 👉 Sử dụng api.uploadFile chuẩn
      const mediaRes = await api.uploadFile(
        'admin/media-san-pham/upload',
        this.selectedMediaFile,
        {
          maSanPham: this.thongTinForm.maSanPham,
          maNoiDung: this.detailForm.maNoiDung || ''
        }
      );

      maMedia = mediaRes.maMedia;
      this.existingMedia = [{ maMedia, duongDan: mediaRes.duongDan }];
    }

    // Dữ liệu text
    const data = {
      tenPhan: this.detailForm.tenPhan,
      noiDung: this.detailForm.noiDung,
      thuTu: this.detailForm.thuTu,
      maThongTin: this.detailForm.maThongTin,
      maMedia: maMedia || null
    };


    console.log('🟢 Sending data to API:', data);

    if (this.detailMode === 'add') {
      const res = await api.post('admin/noi-dung-chi-tiet', data);
      this.detailForm.maNoiDung = res.maNoiDung;
      this.noiDungChiTietList.push({ ...this.detailForm, media: this.existingMedia });
      this.showNotification('Thêm nội dung thành công!', 'success');
    } else {
      await api.put(`admin/noi-dung-chi-tiet/${this.detailForm.maNoiDung}`, data);
      const index = this.noiDungChiTietList.findIndex(i => i.maNoiDung === this.detailForm.maNoiDung);
      if (index !== -1) this.noiDungChiTietList[index] = { ...this.detailForm, media: this.existingMedia };
      this.showNotification('Cập nhật nội dung thành công!', 'success');
    }

    this.closeDetailModal();
    await this.fetchNoiDungChiTietList();
  } catch (e) {
    this.showNotification('Lỗi khi lưu nội dung chi tiết', 'error');
  }
},


    async deleteDetailConfirmed() {
      try {
        await api.delete(`admin/noi-dung-chi-tiet/${this.selectedMaNoiDung}`);
        this.showNotification('Xóa nội dung thành công!', 'success');
        this.closeDeleteConfirmModal();
        await this.fetchNoiDungChiTietList();
      } catch (e) {
        this.showNotification('Lỗi khi xóa nội dung', 'error');
      }
    },
    async activateDetail(maNoiDung) {
      try {
        await api.put(`admin/noi-dung-chi-tiet/activate/${maNoiDung}`);
        this.showNotification('Kích hoạt nội dung thành công!', 'success');
        await this.fetchNoiDungChiTietList();
      } catch (e) {
        this.showNotification('Lỗi khi kích hoạt nội dung', 'error');
      }
    },
    handleMediaFileChange(e) {
      this.selectedMediaFile = e.target.files[0];
      this.selectedMediaPreview = this.selectedMediaFile ? URL.createObjectURL(this.selectedMediaFile) : '';
    },


    // Kiểm tra xem chuỗi ảnh có bắt đầu bằng "http", "https" hoặc "//" không
    getImageUrl(anhChinh) {
      if (!anhChinh) {
        return "https://via.placeholder.com/300x200?text=No+Image";
      }
      const isLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
      if (isLink) {
        return anhChinh;
      }
      return `${API_BASE}/${anhChinh}`;
    },

    onImageError(e) {
      e.target.src = '';
    },
    showNotification(message, type = 'success') {
      this.notification = { message, type, show: true };
      setTimeout(() => this.clearNotification(), 3000);
    },
    clearNotification() {
      this.notification = { message: '', type: 'success', show: false };
    },
    closeFormModal() {
      this.showFormModal = false;
      this.isEditing = false;
    },
    closeDetailModal() {
      this.showDetailModal = false;
      this.selectedMediaFile = null;
      this.selectedMediaPreview = '';
      this.existingMedia = [];
    },
    confirmDeleteDetail(maNoiDung) {
      this.selectedMaNoiDung = maNoiDung;
      this.showDeleteConfirmModal = true;
    },
    closeDeleteConfirmModal() {
      this.showDeleteConfirmModal = false;
      this.selectedMaNoiDung = '';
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

.no-image {
  width: 70px;
  height: 70px;
  background: #f7fafc;
  border: 2px dashed #cbd5e0;
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #718096;
  font-size: 0.9rem;
}

.no-image i {
  font-size: 1.2rem;
  margin-bottom: 0.25rem;
}

.preview-image {
  max-width: 200px;
  max-height: 200px;
  object-fit: cover;
  border-radius: 10px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.preview-image:hover {
  transform: scale(1.05);
}

/* Media Preview in Form */
.media-preview-container {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 0.5rem;
  position: relative;
}

.media-preview {
  position: relative;
  display: inline-block;
}

.media-preview img {
  max-width: 200px;
  max-height: 200px;
  object-fit: cover;
}

.media-preview .remove-btn {
  position: absolute;
  top: -5px;
  right: -5px;
  width: 20px;
  height: 20px;
  padding: 0;
  font-size: 0.8rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.media-preview .remove-btn:hover {
  background-color: #dc2626;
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

.btn-danger {
  background: #ef4444;
  border: none;
  color: white;
}

.btn-info {
  background: #3b82f6;
  border: none;
  color: white;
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

.form-container {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  background-color: #ffffff;
  color: #2d3748;
}

.row {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
}

.col-md-6 {
  flex: 0 0 calc(50% - 0.75rem);
}

.col-12 {
  flex: 0 0 100%;
}

.form-label {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  font-weight: 500;
  color: #2d3748;
  margin-bottom: 0.5rem;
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
    max-width: 150px;
    max-height: 150px;
  }

  .col-md-6 {
    flex: 0 0 100%;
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

  .preview-image {
    max-width: 120px;
    max-height: 120px;
  }
}

/* Animations */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>