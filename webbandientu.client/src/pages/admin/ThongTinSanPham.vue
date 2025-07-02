<template>
  <div class="container-fluid mt-4">
    <div class="row justify-content-center">
      <div class="col-12 col-xl-11">
        <div class="main-card">
          <div class="card-header text-center">
            <h1 class="title mb-2">
              <i class="fas fa-box-open me-3"></i>Quản Lý Thông Tin Sản Phẩm
            </h1>
            <p class="header-subtitle">Hệ thống quản lý thông tin sản phẩm</p>
          </div>

          <!-- Tabs -->
          <div class="nav-container">
            <ul class="nav nav-pills nav-justified mb-3" id="myTab" role="tablist">
              <li class="nav-item" role="presentation">
                <button class="nav-link active" id="list-tab" data-bs-toggle="tab" data-bs-target="#list" type="button" role="tab" aria-controls="list" aria-selected="true">
                  <i class="fas fa-list me-2"></i>Danh Sách Sản Phẩm
                </button>
              </li>
              <li class="nav-item" role="presentation">
                <button class="nav-link" id="detail-tab" data-bs-toggle="tab" data-bs-target="#detail" type="button" role="tab" aria-controls="detail" aria-selected="false">
                  <i class="fas fa-info-circle me-2"></i>Nội Dung Chi Tiết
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
                    <i class="fas fa-list me-2"></i>Danh Sách Sản Phẩm
                  </h5>
                </div>
                <div class="mb-3">
                  <input v-model="filterText" type="text" class="form-control modern-input w-50" placeholder="Tìm theo tên sản phẩm..." @input="filterSanPham" />
                </div>
                <div class="table-container">
                  <div class="table-responsive">
                    <table class="table table-hover modern-table">
                      <thead>
                        <tr>
                          <th>Tên Sản Phẩm</th>
                          <th>Giá (VNĐ)</th>
                          <th>Hành Động</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="item in filteredList" :key="item.maSanPham" class="table-row align-middle">
                          <td>{{ item.tenSanPham }}</td>
                          <td>{{ item.gia.toLocaleString('vi-VN') }}</td>
                          <td>
                            <button @click="checkThongTin(item.maSanPham)" class="btn btn-info modern-btn btn-sm">
                              <i class="fas fa-search me-2"></i>Kiểm Tra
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
                    <div class="modal-content modern-modal">
                      <div class="modal-header bg-primary text-white">
                        <h5 class="modal-title">
                          <i class="fas fa-plus me-2" v-if="formMode === 'create'"></i>
                          <i class="fas fa-eye me-2" v-else></i>{{ formMode === 'create' ? 'Tạo Mới Thông Tin Sản Phẩm' : 'Chi Tiết Thông Tin Sản Phẩm' }}
                        </h5>
                        <button type="button" class="btn-close btn-close-white" @click="closeFormModal"></button>
                      </div>
                      <div class="modal-body">
                        <form @submit.prevent="saveThongTin" v-if="formMode !== 'view'">
                          <div class="row mb-3">
                            <div class="col-12">
                              <label class="form-label fw-bold">
                                <i class="fas fa-align-left me-2"></i>Mô Tả
                              </label>
                              <textarea v-model="thongTinForm.moTa" class="form-control modern-input" rows="4" :disabled="formMode === 'edit' && !isEditing" required></textarea>
                            </div>
                          </div>
                          <div class="row mb-3">
                            <div class="col-12">
                              <label class="form-label fw-bold">
                                <i class="fas fa-list-ul me-2"></i>Danh Sách Đặc Tính
                              </label>
                              <textarea v-model="thongTinForm.danhSachDacTinh" class="form-control modern-input" rows="4" :disabled="formMode === 'edit' && !isEditing" required></textarea>
                            </div>
                          </div>
                          <div class="d-flex justify-content-end gap-3">
                            <button v-if="formMode === 'create'" type="submit" class="btn btn-success modern-btn">
                              <i class="fas fa-save me-2"></i>Lưu Thông Tin
                            </button>
                            <button v-if="formMode === 'edit' && !isEditing" type="button" class="btn btn-warning modern-btn" @click="enableEdit">
                              <i class="fas fa-edit me-2"></i>Chỉnh Sửa Thông Tin
                            </button>
                            <button v-if="formMode === 'edit' && isEditing" type="submit" class="btn btn-success modern-btn">
                              <i class="fas fa-save me-2"></i>Cập Nhật Thông Tin
                            </button>
                            <button v-if="formMode === 'view'" type="button" class="btn btn-primary modern-btn" @click="viewDetails">
                              <i class="fas fa-eye me-2"></i>Xem Nội Dung Chi Tiết
                            </button>
                            <button v-if="formMode === 'view'" type="button" class="btn btn-warning modern-btn" @click="editThongTin(thongTinForm.maSanPham)">
                              <i class="fas fa-edit me-2"></i>Sửa
                            </button>
                          </div>
                        </form>
                        <div v-else class="text-center">
                          <p class="fw-bold">Mô Tả: {{ thongTinForm.moTa }}</p>
                          <p class="fw-bold">Danh Sách Đặc Tính: {{ thongTinForm.danhSachDacTinh }}</p>
                          <div class="d-flex justify-content-center gap-3 mt-3">
                            <button type="button" class="btn btn-primary modern-btn" @click="viewDetails">
                              <i class="fas fa-eye me-2"></i>Xem Nội Dung Chi Tiết
                            </button>
                            <button type="button" class="btn btn-warning modern-btn" @click="editThongTin(thongTinForm.maSanPham)">
                              <i class="fas fa-edit me-2"></i>Sửa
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
                    <i class="fas fa-info-circle me-2"></i>Nội Dung Chi Tiết
                  </h5>
                  <button @click="openAddDetailModal" class="btn btn-success modern-btn">
                    <i class="fas fa-plus me-2"></i>Thêm Nội Dung Chi Tiết
                  </button>
                </div>

                <!-- Bảng Nội Dung Đang Hoạt Động -->
                <h4 class="mb-3">Nội Dung Đang Hoạt Động</h4>
                <div v-if="noiDungChiTietList.length > 0 && noiDungChiTietList.some(item => !item.daXoa)" class="table-container">
                  <div class="table-responsive">
                    <table class="table table-hover modern-table">
                      <thead>
                        <tr>
                          <th style="width: 15%;">Tên Phần</th>
                          <th style="width: 35%;">Nội Dung</th>
                          <th style="width: 10%;">Thứ Tự</th>
                          <th style="width: 20%;">Media</th>
                          <th style="width: 20%;">Hành Động</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="item in noiDungChiTietList.filter(item => !item.daXoa)" :key="item.maNoiDung" class="table-row align-middle">
                          <td>{{ item.tenPhan || 'Chưa có' }}</td>
                          <td class="content-cell">
                            <div class="content-wrapper">
                              {{ item.noiDung || 'Chưa có' }}
                            </div>
                          </td>
                          <td>{{ item.thuTu !== null ? item.thuTu : 'Chưa đặt' }}</td>
                          <td class="media-cell">
                            <div v-if="item.media && item.media.length > 0" class="image-container">
                              <img :src="getImageUrl(item.media.find(m => m.maMedia === item.maMedia)?.duongDan || '')" alt="Media" class="media-thumbnail" @error="onImageError" />
                            </div>
                            <span v-else class="no-image">
                              <i class="fas fa-image"></i>
                              <span>Không có</span>
                            </span>
                          </td>
                          <td>
                            <button @click="editDetail(item.maNoiDung)" class="btn btn-warning modern-btn btn-sm me-2">
                              <i class="fas fa-edit me-2"></i>Sửa
                            </button>
                            <button @click="confirmDeleteDetail(item.maNoiDung)" class="btn btn-danger modern-btn btn-sm">
                              <i class="fas fa-trash me-2"></i>Xóa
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
                <div v-if="noiDungChiTietList.length > 0 && noiDungChiTietList.some(item => item.daXoa)" class="table-container">
                  <div class="table-responsive">
                    <table class="table table-hover modern-table">
                      <thead>
                        <tr>
                          <th style="width: 15%;">Tên Phần</th>
                          <th style="width: 35%;">Nội Dung</th>
                          <th style="width: 10%;">Thứ Tự</th>
                          <th style="width: 20%;">Media</th>
                          <th style="width: 20%;">Hành Động</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="item in noiDungChiTietList.filter(item => item.daXoa)" :key="item.maNoiDung" class="table-row align-middle">
                          <td>{{ item.tenPhan || 'Chưa có' }}</td>
                          <td class="content-cell">
                            <div class="content-wrapper">
                              {{ item.noiDung || 'Chưa có' }}
                            </div>
                          </td>
                          <td>{{ item.thuTu !== null ? item.thuTu : 'Chưa đặt' }}</td>
                          <td class="media-cell">
                            <div v-if="item.media && item.media.length > 0" class="image-container">
                              <img :src="getImageUrl(item.media.find(m => m.maMedia === item.maMedia)?.duongDan || '')" alt="Media" class="media-thumbnail" @error="onImageError" />
                            </div>
                            <span v-else class="no-image">
                              <i class="fas fa-image"></i>
                              <span>Không có</span>
                            </span>
                          </td>
                          <td>
                            <button @click="activateDetail(item.maNoiDung)" class="btn btn-success modern-btn btn-sm">
                              <i class="fas fa-undo me-2"></i>Kích Hoạt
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
                    <div class="modal-content modern-modal">
                      <div class="modal-header bg-success text-white">
                        <h5 class="modal-title">
                          <i class="fas fa-plus me-2" v-if="detailMode === 'add'"></i>
                          <i class="fas fa-edit me-2" v-else></i>{{ detailMode === 'add' ? 'Thêm Nội Dung Chi Tiết' : 'Sửa Nội Dung Chi Tiết' }}
                        </h5>
                        <button type="button" class="btn-close btn-close-white" @click="closeDetailModal"></button>
                      </div>
                      <div class="modal-body">
                        <form @submit.prevent="saveDetail">
                          <div class="row mb-3">
                            <div class="col-12">
                              <label class="form-label fw-bold">
                                <i class="fas fa-heading me-2"></i>Tên Phần
                              </label>
                              <input v-model="detailForm.tenPhan" type="text" class="form-control modern-input" required />
                            </div>
                          </div>
                          <div class="row mb-3">
                            <div class="col-12">
                              <label class="form-label fw-bold">
                                <i class="fas fa-align-left me-2"></i>Nội Dung
                              </label>
                              <textarea v-model="detailForm.noiDung" class="form-control modern-input" rows="4" required></textarea>
                            </div>
                          </div>
                          <div class="row mb-3">
                            <div class="col-6">
                              <label class="form-label fw-bold">
                                <i class="fas fa-sort-numeric-up me-2"></i>Thứ Tự
                              </label>
                              <input v-model.number="detailForm.thuTu" type="number" class="form-control modern-input" />
                            </div>
                          </div>
                          <div class="row mb-3">
                            <div class="col-12">
                              <label class="form-label fw-bold">
                                <i class="fas fa-image me-2"></i>Media
                              </label>
                              <div v-if="detailMode === 'add' || (detailMode === 'edit' && !detailForm.maMedia)">
                                <input type="file" class="form-control modern-input" @change="handleMediaFileChange" />
                                <button type="button" class="btn btn-primary modern-btn mt-2" @click="addMedia" :disabled="!selectedMediaFile">
                                  <i class="fas fa-plus me-2"></i>Thêm Media
                                </button>
                                <div v-if="selectedMediaFile" class="mt-2">
                                  <img :src="selectedMediaPreview" alt="Preview" class="preview-image" />
                                  <small class="text-muted">Xem trước ảnh đã chọn.</small>
                                </div>
                                <small class="text-muted">Chọn file và nhấn "Thêm Media" để gắn media.</small>
                              </div>
                              <div v-if="detailMode === 'edit' && detailForm.maMedia">
                                <input type="file" class="form-control modern-input" @change="handleMediaFileChange" />
                                <button type="button" class="btn btn-primary modern-btn mt-2" @click="updateMedia" :disabled="!selectedMediaFile">
                                  <i class="fas fa-upload me-2"></i>Cập Nhật Media
                                </button>
                                <div v-if="existingMedia && existingMedia.length > 0" class="mt-3">
                                  <img :src="getImageUrl(existingMedia[0].duongDan)" alt="Media Preview" class="preview-image" />
                                  <small class="text-muted">Chọn file để cập nhật media hiện tại.</small>
                                </div>
                                <div v-else>
                                  <span>Không có media</span>
                                </div>
                              </div>
                            </div>
                          </div>
                          <div class="d-flex justify-content-end gap-3">
                            <button type="submit" class="btn btn-primary modern-btn">
                              <i class="fas fa-save me-2"></i>Lưu Thay Đổi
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
                  <div class="modal-dialog modal-dialog-centered">
                    <div class="modal-content modern-modal">
                      <div class="modal-header bg-danger text-white">
                        <h5 class="modal-title">
                          <i class="fas fa-exclamation-triangle me-2"></i>Xác Nhận Xóa
                        </h5>
                        <button type="button" class="btn-close btn-close-white" @click="closeDeleteConfirmModal"></button>
                      </div>
                      <div class="modal-body text-center">
                        <div class="warning-icon mb-3">
                          <i class="fas fa-trash-alt text-danger"></i>
                        </div>
                        <p class="mb-0">Bạn có chắc muốn xóa nội dung chi tiết này?</p>
                      </div>
                      <div class="modal-footer">
                        <button type="button" class="btn btn-secondary modern-btn" @click="closeDeleteConfirmModal">
                          <i class="fas fa-times me-2"></i>Hủy
                        </button>
                        <button type="button" class="btn btn-danger modern-btn" @click="deleteDetailConfirmed">
                          <i class="fas fa-trash me-2"></i>Xác Nhận Xóa
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Notification Area -->
        <div class="notification-container" v-if="notification.message">
          <div class="notification" :class="notification.type">
            <span>{{ notification.message }}</span>
            <button @click="clearNotification" class="close-btn">×</button>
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
      sanPhamList: [],
      filteredList: [],
      filterText: '',
      showFormModal: false,
      formMode: 'view', // 'create', 'edit', 'view'
      isEditing: false,
      thongTinForm: {
        maThongTin: '',
        moTa: '',
        danhSachDacTinh: '',
        maSanPham: ''
      },
      selectedMaThongTin: '',
      showDetailModal: false,
      detailMode: 'add', // 'add', 'edit'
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
      mediaName: '',
      showDeleteConfirmModal: false,
      apiUrlThongTin: 'http://localhost:8080/api/admin/thong-tin-san-pham',
      apiUrlNoiDung: 'http://localhost:8080/api/admin/noi-dung-chi-tiet',
      apiUrlMedia: 'http://localhost:8080/api/admin/media-san-pham',
      notification: {
        message: '',
        type: 'success',
        show: false
      }
    };
  },
  mounted() {
    this.fetchSanPhamList();
  },
  methods: {
    async fetchSanPhamList() {
      try {
        const response = await axios.get('http://localhost:8080/api/san-pham');
        this.sanPhamList = response.data.filter(item => !item.daXoa);
        this.filteredList = [...this.sanPhamList];
      } catch (error) {
        console.error('Lỗi khi tải danh sách sản phẩm:', error);
      }
    },
    filterSanPham() {
      this.filteredList = this.sanPhamList.filter(item =>
        item.tenSanPham.toLowerCase().includes(this.filterText.toLowerCase())
      );
    },
    async checkThongTin(maSanPham) {
      try {
        const checkResponse = await axios.get(`${this.apiUrlThongTin}/check/${maSanPham}`);
        if (checkResponse.data) {
          const thongTinResponse = await axios.get(`${this.apiUrlThongTin}/by-ma-san-pham/${maSanPham}`);
          this.thongTinForm = {
            maThongTin: thongTinResponse.data[0].maThongTin,
            moTa: thongTinResponse.data[0].moTa || '',
            danhSachDacTinh: thongTinResponse.data[0].danhSachDacTinh || '',
            maSanPham
          };
          this.formMode = 'view';
          this.isEditing = false;
        } else {
          this.thongTinForm = { maThongTin: '', moTa: '', danhSachDacTinh: '', maSanPham };
          this.formMode = 'create';
        }
        this.showFormModal = true;
      } catch (error) {
        console.error('Lỗi khi kiểm tra thông tin:', error);
        this.showNotification('Đã xảy ra lỗi khi kiểm tra thông tin sản phẩm.', 'error');
      }
    },
    async editThongTin(maSanPham) {
      try {
        const thongTinResponse = await axios.get(`${this.apiUrlThongTin}/by-ma-san-pham/${maSanPham}`);
        this.thongTinForm = {
          maThongTin: thongTinResponse.data[0].maThongTin,
          moTa: thongTinResponse.data[0].moTa || '',
          danhSachDacTinh: thongTinResponse.data[0].danhSachDacTinh || '',
          maSanPham
        };
        this.formMode = 'edit';
        this.isEditing = true;
        this.showFormModal = true;
      } catch (error) {
        console.error('Lỗi khi tải thông tin để sửa:', error);
        this.showNotification('Đã xảy ra lỗi khi tải thông tin sản phẩm.', 'error');
      }
    },
    closeFormModal() {
      this.showFormModal = false;
      this.isEditing = false;
    },
    enableEdit() {
      this.formMode = 'edit';
      this.isEditing = true;
    },
    async saveThongTin() {
      try {
        const dataToSend = {
          moTa: this.thongTinForm.moTa,
          danhSachDacTinh: this.thongTinForm.danhSachDacTinh,
          sanPham: { maSanPham: this.thongTinForm.maSanPham }
        };
        if (this.formMode === 'create') {
          const response = await axios.post(this.apiUrlThongTin, dataToSend);
          this.thongTinForm.maThongTin = response.data.maThongTin;
          this.formMode = 'view';
          this.showNotification('Lưu thông tin sản phẩm thành công!', 'success');
        } else if (this.formMode === 'edit' && this.isEditing) {
          await axios.put(`${this.apiUrlThongTin}/${this.thongTinForm.maThongTin}`, dataToSend);
          this.isEditing = false;
          this.showNotification('Cập nhật thông tin sản phẩm thành công!', 'success');
        }
        this.showFormModal = false;
        await this.fetchNoiDungChiTietList();
      } catch (error) {
        console.error('Lỗi khi lưu thông tin:', error);
        this.showNotification('Đã xảy ra lỗi khi lưu thông tin sản phẩm.', 'error');
      }
    },
    viewDetails() {
      this.selectedMaThongTin = this.thongTinForm.maThongTin;
      this.fetchNoiDungChiTietList();
      const tab = new bootstrap.Tab(document.querySelector('#detail-tab'));
      tab.show();
    },
    async fetchNoiDungChiTietList() {
      try {
        if (this.selectedMaThongTin) {
          const response = await axios.get(`${this.apiUrlNoiDung}/by-thong-tin/${this.selectedMaThongTin}`);
          this.noiDungChiTietList = response.data.map(item => ({
            ...item,
            media: []
          }));
          for (const detail of this.noiDungChiTietList) {
            try {
              const mediaResponse = await axios.get(`${this.apiUrlMedia}/by-noi-dung/${detail.maNoiDung}`);
              detail.media = Array.isArray(mediaResponse.data) ? mediaResponse.data : [];
              if (detail.maMedia) {
                const matchedMedia = detail.media.find(m => m.maMedia === detail.maMedia);
                detail.media = matchedMedia ? [matchedMedia] : [];
              } else {
                detail.media = [];
              }
            } catch (error) {
              console.error(`Lỗi khi tải media cho maNoiDung ${detail.maNoiDung}:`, error);
              detail.media = [];
            }
          }
        }
      } catch (error) {
        console.error('Lỗi khi tải nội dung chi tiết:', error);
        this.showNotification('Đã xảy ra lỗi khi tải nội dung chi tiết.', 'error');
      }
    },
    openAddDetailModal() {
      this.detailForm = {
        maNoiDung: '',
        tenPhan: '',
        noiDung: '',
        thuTu: null,
        maThongTin: this.selectedMaThongTin,
        maMedia: null
      };
      this.detailMode = 'add';
      this.existingMedia = [];
      this.selectedMediaFile = null;
      this.selectedMediaPreview = '';
      this.showDetailModal = true;
    },
    closeDetailModal() {
      this.showDetailModal = false;
      this.selectedMediaFile = null;
      this.selectedMediaPreview = '';
      this.existingMedia = [];
    },
    async saveDetail() {
      try {
        let maMedia = this.detailForm.maMedia;
        if (this.selectedMediaFile && !maMedia) {
          const formData = new FormData();
          formData.append('file', this.selectedMediaFile);
          formData.append('maSanPham', this.thongTinForm.maSanPham);
          formData.append('maNoiDung', this.detailForm.maNoiDung || '');
          const mediaResponse = await axios.post(this.apiUrlMedia + '/upload', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
          maMedia = mediaResponse.data.maMedia;
          this.existingMedia = [{ maMedia: mediaResponse.data.maMedia, tenMedia: this.selectedMediaFile.name, duongDan: mediaResponse.data.duongDan }];
        }

        const dataToSend = {
          tenPhan: this.detailForm.tenPhan,
          noiDung: this.detailForm.noiDung,
          thuTu: this.detailForm.thuTu,
          thongTinSanPham: { maThongTin: this.detailForm.maThongTin },
          media: maMedia ? { maMedia: maMedia } : null
        };

        if (this.detailMode === 'add') {
          const response = await axios.post(this.apiUrlNoiDung, dataToSend);
          this.detailForm.maNoiDung = response.data.maNoiDung;
          const newDetail = { ...this.detailForm, maNoiDung: response.data.maNoiDung, media: this.existingMedia };
          this.noiDungChiTietList.push(newDetail);
          this.showNotification('Thêm nội dung chi tiết thành công!', 'success');
        } else {
          await axios.put(`${this.apiUrlNoiDung}/${this.detailForm.maNoiDung}`, dataToSend);
          const index = this.noiDungChiTietList.findIndex(item => item.maNoiDung === this.detailForm.maNoiDung);
          if (index !== -1) {
            this.noiDungChiTietList[index] = { ...this.detailForm, media: this.existingMedia };
          }
          this.showNotification('Cập nhật nội dung chi tiết thành công!', 'success');
        }

        this.closeDetailModal();
        await this.fetchNoiDungChiTietList(); // Làm mới bảng sau khi lưu
      } catch (error) {
        console.error('Lỗi khi lưu nội dung chi tiết:', error);
        this.showNotification('Đã xảy ra lỗi khi lưu nội dung chi tiết.', 'error');
      }
    },
    async editDetail(maNoiDung) {
      const detail = this.noiDungChiTietList.find(item => item.maNoiDung === maNoiDung);
      this.detailForm = {
        maNoiDung: detail.maNoiDung,
        tenPhan: detail.tenPhan,
        noiDung: detail.noiDung,
        thuTu: detail.thuTu,
        maThongTin: this.selectedMaThongTin,
        maMedia: detail.maMedia
      };
      this.detailMode = 'edit';
      this.existingMedia = detail.media || [];
      this.selectedMediaFile = null;
      this.selectedMediaPreview = '';
      this.showDetailModal = true;
    },
    async addMedia() {
      if (this.selectedMediaFile) {
        const formData = new FormData();
        formData.append('file', this.selectedMediaFile);
        formData.append('maSanPham', this.thongTinForm.maSanPham);
        formData.append('maNoiDung', this.detailForm.maNoiDung || '');
        try {
          const response = await axios.post(this.apiUrlMedia + '/upload', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
          this.detailForm.maMedia = response.data.maMedia;
          this.existingMedia = [{ maMedia: response.data.maMedia, tenMedia: this.selectedMediaFile.name, duongDan: response.data.duongDan }];
          if (this.detailForm.maNoiDung) {
            const index = this.noiDungChiTietList.findIndex(item => item.maNoiDung === this.detailForm.maNoiDung);
            if (index !== -1) {
              this.noiDungChiTietList[index].maMedia = this.detailForm.maMedia;
              this.noiDungChiTietList[index].media = this.existingMedia;
            }
          }
          this.selectedMediaFile = null;
          this.selectedMediaPreview = '';
          await this.fetchNoiDungChiTietList(); // Làm mới bảng sau khi thêm media
          this.showNotification('Thêm media thành công!', 'success');
        } catch (error) {
          console.error('Lỗi khi thêm media:', error);
          this.showNotification('Đã xảy ra lỗi khi thêm media.', 'error');
        }
      } else {
        this.showNotification('Vui lòng chọn file để thêm media!', 'warning');
      }
    },
    async updateMedia() {
      if (this.selectedMediaFile && this.detailForm.maMedia) {
        const formData = new FormData();
        formData.append('file', this.selectedMediaFile);
        const mediaData = {
          maSanPham: this.thongTinForm.maSanPham,
          maNoiDung: this.detailForm.maNoiDung || '',
        };
        formData.append('media', new Blob([JSON.stringify(mediaData)], { type: 'application/json' }));

        try {
          const response = await axios.put(`${this.apiUrlMedia}/${this.detailForm.maMedia}`, formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
          this.existingMedia = [{ ...response.data, tenMedia: this.selectedMediaFile.name }];
          if (this.detailForm.maNoiDung) {
            const index = this.noiDungChiTietList.findIndex(item => item.maNoiDung === this.detailForm.maNoiDung);
            if (index !== -1) {
              this.noiDungChiTietList[index].maMedia = this.detailForm.maMedia;
              this.noiDungChiTietList[index].media = this.existingMedia;
            }
          }
          this.selectedMediaFile = null;
          this.selectedMediaPreview = '';
          await this.fetchNoiDungChiTietList(); // Làm mới bảng sau khi cập nhật media
          this.showNotification('Cập nhật media thành công!', 'success');
        } catch (error) {
          console.error('Lỗi khi cập nhật media:', error);
          this.showNotification('Đã xảy ra lỗi khi cập nhật media.', 'error');
        }
      } else {
        this.showNotification('Vui lòng chọn file để cập nhật media!', 'warning');
      }
    },
    async removeMedia(maMedia) {
      try {
        await axios.delete(`${this.apiUrlMedia}/${maMedia}`);
        this.existingMedia = this.existingMedia.filter(m => m.maMedia !== maMedia);
        this.detailForm.maMedia = null;
        if (this.detailForm.maNoiDung) {
          const index = this.noiDungChiTietList.findIndex(item => item.maNoiDung === this.detailForm.maNoiDung);
          if (index !== -1) {
            this.noiDungChiTietList[index].maMedia = null;
            this.noiDungChiTietList[index].media = [];
          }
        }
        await this.fetchNoiDungChiTietList();
        this.showNotification('Xóa media thành công!', 'success');
      } catch (error) {
        console.error('Lỗi khi xóa media:', error);
        this.showNotification('Đã xảy ra lỗi khi xóa media.', 'error');
      }
    },
    confirmDeleteDetail(maNoiDung) {
      this.selectedMaNoiDung = maNoiDung;
      this.showDeleteConfirmModal = true;
    },
    closeDeleteConfirmModal() {
      this.showDeleteConfirmModal = false;
      this.selectedMaNoiDung = '';
    },
    async deleteDetailConfirmed() {
      try {
        await axios.delete(`${this.apiUrlNoiDung}/${this.selectedMaNoiDung}`);
        this.noiDungChiTietList = this.noiDungChiTietList.filter(item => item.maNoiDung !== this.selectedMaNoiDung);
        await this.fetchNoiDungChiTietList(); // Làm mới bảng sau khi xóa
        this.closeDeleteConfirmModal();
        this.showNotification('Xóa nội dung chi tiết thành công!', 'success');
      } catch (error) {
        console.error('Lỗi khi xóa nội dung:', error);
        this.showNotification('Đã xảy ra lỗi khi xóa nội dung chi tiết.', 'error');
      }
    },
    handleMediaFileChange(event) {
      this.selectedMediaFile = event.target.files[0];
      if (this.selectedMediaFile) {
        this.selectedMediaPreview = URL.createObjectURL(this.selectedMediaFile);
      } else {
        this.selectedMediaPreview = '';
      }
    },
    getImageUrl(duongDan) {
      if (!duongDan) return '';
      return `http://localhost:8080${duongDan}?t=${Date.now()}`;
    },
    onImageError(event) {
      event.target.src = '';
    },
    async activateDetail(maNoiDung) {
      try {
        await axios.put(`${this.apiUrlNoiDung}/activate/${maNoiDung}`);
        await this.fetchNoiDungChiTietList(); // Làm mới bảng sau khi kích hoạt
        this.showNotification('Kích hoạt nội dung chi tiết thành công!', 'success');
      } catch (error) {
        console.error('Lỗi khi kích hoạt nội dung chi tiết:', error);
        this.showNotification('Đã xảy ra lỗi khi kích hoạt nội dung chi tiết.', 'error');
      }
    },
    showNotification(message, type = 'success') {
      this.notification = { message, type, show: true };
      setTimeout(() => {
        this.clearNotification();
      }, 3000);
    },
    clearNotification() {
      this.notification = { message: '', type: 'success', show: false };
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
  background: #f7fafc;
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

.content-cell {
  max-width: 0;
}

.content-wrapper {
  word-break: break-word;
  white-space: normal;
  line-height: 1.4;
  text-align: left;
}

.media-cell {
  text-align: center;
  vertical-align: middle;
}

.image-container {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.media-thumbnail {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.media-thumbnail:hover {
  transform: scale(1.05);
  border-color: #5a67d8;
  box-shadow: 0 2px 8px rgba(90, 103, 216, 0.2);
}

.no-image {
  width: 60px;
  height: 60px;
  background: #f7fafc;
  border: 2px dashed #cbd5e0;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #a0aec0;
  font-size: 0.8rem;
}

.no-image i {
  font-size: 1.2rem;
  margin-bottom: 0.2rem;
}

.preview-image {
  max-width: 180px;
  max-height: 180px;
  object-fit: cover;
  border: 2px solid #e2e8f0;
  border-radius: 6px;
  margin-top: 0.5rem;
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

.warning-icon {
  font-size: 1.8rem;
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

.form-label {
  font-weight: 500;
  color: #2d3748;
  margin-bottom: 0.4rem;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
}

.notification-container {
  position: fixed;
  bottom: 1rem;
  right: 1rem;
  z-index: 1050;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.notification {
  padding: 0.8rem 1.2rem;
  border-radius: 8px;
  color: white;
  font-weight: 500;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  animation: fadeIn 0.3s ease-in-out, fadeOut 0.3s ease-in-out 2.7s forwards;
  max-width: 300px;
}

.notification.success {
  background: #38a169;
}

.notification.error {
  background: #e53e3e;
}

.notification.warning {
  background: #ecc94b;
  color: #2d3748;
}

.close-btn {
  background: none;
  border: none;
  color: white;
  font-size: 1.2rem;
  cursor: pointer;
  padding: 0 0.2rem;
}

.close-btn:hover {
  color: #a0aec0;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes fadeOut {
  from { opacity: 1; }
  to { opacity: 0; }
}

@keyframes modalFadeIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1.01); }
}

.table-row {
  animation: fadeIn 0.2s ease-out;
}

.modern-modal {
  animation: modalFadeIn 0.2s ease-out;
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

  .media-thumbnail {
    width: 50px;
    height: 50px;
  }

  .modern-btn {
    width: 100%;
    margin-bottom: 0.5rem;
  }

  .modal-dialog {
    margin: 0.5rem;
  }

  .preview-image {
    max-width: 150px;
    max-height: 150px;
  }

  .notification-container {
    bottom: 0.5rem;
    right: 0.5rem;
  }

  .notification {
    max-width: 250px;
    padding: 0.6rem 1rem;
    font-size: 0.85rem;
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

  .media-thumbnail {
    width: 40px;
    height: 40px;
  }

  .preview-image {
    max-width: 120px;
    max-height: 120px;
  }
} </style>