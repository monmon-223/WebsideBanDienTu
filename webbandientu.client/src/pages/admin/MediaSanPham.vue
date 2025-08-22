<template>
  <div class="media-management">
    <div class="main-card">
      <div class="card-header">
        <h1 class="title">
          <i class="fas fa-photo-video me-2"></i> Quản Lý Media
        </h1>
        <p class="header-subtitle">Hệ thống quản lý nhóm và chi tiết media</p>
      </div>

      <!-- Navigation Pills -->
      <div class="nav-container">
        <ul class="nav nav-pills nav-justified mb-3" id="myTab" role="tablist">
          <li class="nav-item" role="presentation">
            <button
              class="nav-link active"
              id="nhom-tab"
              data-bs-toggle="tab"
              data-bs-target="#nhom"
              type="button"
              role="tab"
              aria-controls="nhom"
              aria-selected="true"
            >
              <i class="fas fa-layer-group me-2"></i> Nhóm Media
            </button>
          </li>
          <li class="nav-item" role="presentation">
            <button
              class="nav-link"
              id="media-tab"
              data-bs-toggle="tab"
              data-bs-target="#media"
              type="button"
              role="tab"
              aria-controls="media"
              aria-selected="false"
            >
              <i class="fas fa-images me-2"></i> Chi Tiết Media
            </button>
          </li>
        </ul>
      </div>

      <!-- Tab Content -->
      <div class="tab-content" id="myTabContent">
        <!-- Tab Nhóm Media -->
        <div class="tab-pane fade show active" id="nhom" role="tabpanel" aria-labelledby="nhom-tab">
          <div class="content-section">
            <div class="section-header">
              <h5 class="section-title">
                <i class="fas fa-list me-2"></i> Danh Sách Nhóm Media
              </h5>
            </div>

            <!-- Search Bar -->
            <div class="search-container mb-3">
              <div class="input-group">
                <span class="input-group-text">
                  <i class="fas fa-search"></i>
                </span>
                <input
                  v-model="filterNhomText"
                  type="text"
                  class="form-control search-input"
                  placeholder="Tìm kiếm nhóm media theo tên, mã hoặc mô tả..."
                  @input="filterNhomMedia"
                />
              </div>
            </div>

            <!-- Data Table -->
            <div class="table-container">
              <div class="table-responsive">
                <table class="table table-hover modern-table">
                  <thead>
                    <tr>
                      <th><i class="fas fa-hashtag me-2"></i>Mã Nhóm</th>
                      <th><i class="fas fa-tag me-2"></i>Tên Nhóm</th>
                      <th><i class="fas fa-info-circle me-2"></i>Mô Tả</th>
                      <th><i class="fas fa-counter me-2"></i>Số Media</th>
                      <th><i class="fas fa-toggle-on me-2"></i>Trạng Thái</th>
                      <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="nhom in filteredNhomList" :key="nhom.maNhomMedia" class="table-row">
                      <td class="fw-bold text-primary">{{ nhom.maNhomMedia }}</td>
                      <td class="fw-medium">{{ nhom.tenNhom }}</td>
                      <td class="text-muted">{{ nhom.moTa || 'Chưa có mô tả' }}</td>
                      <td>
                        <span class="badge bg-info rounded-pill">{{ nhom.mediaCount || 0 }}</span>
                      </td>
                      <td>
                        <span :class="nhom.daXoa ? 'badge bg-danger' : 'badge bg-success'">
                          <i :class="nhom.daXoa ? 'fas fa-times' : 'fas fa-check'" class="me-1"></i>
                          {{ nhom.daXoa ? 'Đã xóa' : 'Hoạt động' }}
                        </span>
                      </td>
                      <td>
                        <div class="btn-group" role="group">
                          <button @click="editNhomMedia(nhom)" class="btn btn-warning btn-sm action-btn">
                            <i class="fas fa-edit"></i>
                          </button>
                          <button @click="viewMedia(nhom.maNhomMedia)" class="btn btn-info btn-sm action-btn">
                            <i class="fas fa-eye"></i>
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

        <!-- Tab Chi Tiết Media -->
        <div class="tab-pane fade" id="media" role="tabpanel" aria-labelledby="media-tab">
          <div class="content-section">
            <div class="section-header">
              <h5 class="section-title">
                <i class="fas fa-images me-2"></i> Danh Sách Media
                <span v-if="selectedNhomMa" class="text-primary">- Nhóm {{ selectedNhomMa }}</span>
              </h5>
              <button
                v-if="selectedNhomMa"
                @click="openAddMediaModal"
                class="btn btn-primary modern-btn ms-3"
              >
                <i class="fas fa-plus me-2"></i> Thêm Media
              </button>
            </div>

            <div v-if="selectedNhomMa">
              <!-- Search Bar -->
              <div class="search-container mb-3">
                <div class="input-group">
                  <span class="input-group-text">
                    <i class="fas fa-search"></i>
                  </span>
                  <input
                    v-model="filterMediaText"
                    type="text"
                    class="form-control search-input"
                    placeholder="Tìm kiếm media theo tên, mã, mô tả hoặc trạng thái..."
                    @input="filterMedia"
                  />
                </div>
              </div>

              <!-- Loading Indicator -->
              <div v-if="isLoadingMedia" class="text-center py-3">
                <div class="spinner-border text-primary" role="status">
                  <span class="visually-hidden">Đang tải...</span>
                </div>
              </div>

              <!-- Data Table -->
              <div v-else class="table-container">
                <div class="table-responsive">
                  <table class="table table-hover modern-table">
                    <thead>
                      <tr>
                        <th><i class="fas fa-hashtag me-2"></i>Mã Media</th>
                        <th><i class="fas fa-tag me-2"></i>Tên Media</th>
                        <th><i class="fas fa-info-circle me-2"></i>Mô Tả</th>
                        <th><i class="fas fa-image me-2"></i>Ảnh</th>
                        <th><i class="fas fa-star me-2"></i>Là Chính</th>
                        <th><i class="fas fa-toggle-on me-2"></i>Trạng Thái</th>
                        <th><i class="fas fa-cogs me-2"></i>Hành Động</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="media in filteredMediaList" :key="`${media.maMedia}-${imageRefreshKey}`" class="table-row">
                        <td class="fw-bold text-primary">{{ media.maMedia }}</td>
                        <td class="fw-medium">{{ media.tenMedia }}</td>
                        <td class="text-muted">{{ media.moTa || 'Chưa có mô tả' }}</td>
                        <td>
                          <div class="image-container">
                            <img
                              v-if="media.duongDan !== null && media.duongDan.trim() !== ''"
                              :src="getImageUrl(media.maMedia, media.duongDan)"
                              :alt="media.tenMedia"
                              :key="`img-${media.maMedia}-${imageRefreshKey}`"
                              class="media-thumbnail"
                              @load="onImageLoad"
                              @click="openImagePreview(getImageUrl(media.maMedia, media.duongDan))"
                            />
                            <div v-else class="no-image">
                              <i class="fas fa-image"></i>
                              <span>N/A</span>
                            </div>
                          </div>
                        </td>
                        <td>
                          <div class="form-check form-switch d-flex align-items-center justify-content-center">
                            <input 
                              class="form-check-input" 
                              type="checkbox" 
                              :checked="media.laChinh"
                              @change="toggleLaChinh(media)"
                            >
                          </div>
                        </td>
                        <td>
                          <span :class="media.daXoa ? 'badge bg-danger' : 'badge bg-success'">
                            <i :class="media.daXoa ? 'fas fa-times' : 'fas fa-check'" class="me-1"></i>
                            {{ media.daXoa ? 'Đã xóa' : 'Hoạt động' }}
                          </span>
                        </td>
                        <td>
                          <div v-if="!media.daXoa" class="btn-group" role="group">
                            <button @click="openUpdateMediaModal(media)" class="btn btn-warning btn-sm action-btn">
                              <i class="fas fa-edit"></i>
                            </button>
                            <button @click="openDeleteMediaModal(media.maMedia)" class="btn btn-danger btn-sm action-btn">
                              <i class="fas fa-trash"></i>
                            </button>
                          </div>
                          <div v-else>
                            <button @click="activateMedia(media.maMedia)" class="btn btn-success btn-sm action-btn">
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

            <div v-else class="empty-state">
              <div class="empty-state-content">
                <i class="fas fa-folder-open empty-state-icon"></i>
                <h5 class="empty-state-title">Chưa chọn nhóm media</h5>
                <p class="empty-state-text">Vui lòng chọn một nhóm media từ tab "Nhóm Media" để xem chi tiết.</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Chỉnh sửa Nhóm Media -->
      <div v-if="showEditNhomModal" class="modal fade show d-block" tabindex="-1" @click.self="closeEditNhomModal">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-md">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" style="background-color: #154592; padding: 1rem;">
              <h5 class="modal-title" style="color: white;">
                <i class="fas fa-edit me-2"></i> Chỉnh sửa Nhóm Media
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeEditNhomModal"></button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="saveNhomMedia" class="form-container">
                <div class="mb-3">
                  <label class="form-label">Tên Nhóm</label>
                  <input v-model="editNhomForm.tenNhom" type="text" class="form-control modern-input" required />
                </div>
                <div class="mb-3">
                  <label class="form-label">Mô Tả</label>
                  <textarea v-model="editNhomForm.moTa" class="form-control modern-input" rows="2" placeholder="Nhập mô tả..."></textarea>
                </div>
                <div class="d-flex justify-content-end gap-2">
                  <button type="button" class="btn btn-secondary modern-btn" @click="closeEditNhomModal">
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

      <!-- Modal Thêm Media -->
      <div v-if="showAddMediaModal" class="modal fade show d-block" tabindex="-1" @click.self="closeAddMediaModal">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-lg">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" style="background-color: #22c55e; padding: 1rem;">
              <h5 class="modal-title" style="color: white;">
                <i class="fas fa-plus me-2"></i> Thêm Media
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeAddMediaModal"></button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="addMedia" class="form-container">
                <div class="mb-3">
                  <label class="form-label">Tên Media</label>
                  <input v-model="addMediaForm.tenMedia" type="text" class="form-control modern-input" required placeholder="Nhập tên media..." />
                </div>
                <div class="mb-3">
                  <label class="form-label">Mô Tả</label>
                  <textarea v-model="addMediaForm.moTa" class="form-control modern-input" rows="2" placeholder="Nhập mô tả..."></textarea>
                </div>
                <div class="mb-3">
                  <label class="form-label">Chọn File</label>
                  <input
                    type="file"
                    class="form-control modern-input"
                    accept="image/*"
                    @change="handleAddFileChange"
                    required
                  />
                </div>
                <!-- Preview Image -->
                <div v-if="addPreviewImage" class="mb-3">
                  <label class="form-label">Xem trước ảnh</label>
                  <div class="preview-container">
                    <img :src="addPreviewImage" alt="Preview" class="preview-image" />
                    <button type="button" class="btn btn-sm btn-outline-danger remove-preview" @click="removeAddPreview">
                      <i class="fas fa-times"></i>
                    </button>
                  </div>
                </div>
                <div class="d-flex justify-content-end gap-2">
                  <button type="button" class="btn btn-secondary modern-btn" @click="closeAddMediaModal">
                    <i class="fas fa-times me-2"></i>Hủy
                  </button>
                  <button type="submit" class="btn btn-primary modern-btn" :disabled="isProcessing">
                    <i class="fas fa-save me-2"></i>{{ isProcessing ? 'Đang thêm...' : 'Thêm' }}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Cập nhật Media -->
      <div v-if="showUpdateMediaModal" class="modal fade show d-block" tabindex="-1" @click.self="closeUpdateMediaModal">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-lg">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" style="background-color: #b5bc26; padding: 1rem;">
              <h5 class="modal-title" style="color: white;">
                <i class="fas fa-edit me-2"></i> Cập nhật Media
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeUpdateMediaModal"></button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="updateMedia" class="form-container">
                <div class="mb-3">
                  <label class="form-label">Tên Media</label>
                  <input v-model="updateMediaForm.tenMedia" type="text" class="form-control modern-input" required />
                </div>
                <div class="mb-3">
                  <label class="form-label">Chọn File Mới</label>
                  <input
                    type="file"
                    class="form-control modern-input"
                    accept="image/*"
                    @change="handleFileChange"
                  />
                </div>
                <!-- Current Image Display -->
                <div v-if="!previewImage && updateMediaForm.duongDan" class="mb-3">
                  <label class="form-label">Ảnh hiện tại</label>
                  <div class="current-image-container">
                    <img
                      :src="getImageUrl(updateMediaForm.maMedia, updateMediaForm.duongDan)"
                      :alt="updateMediaForm.tenMedia"
                      class="current-image"
                    />
                  </div>
                </div>
                <!-- Preview Image -->
                <div v-if="previewImage" class="mb-3">
                  <label class="form-label">Xem trước ảnh mới</label>
                  <div class="preview-container">
                    <img :src="previewImage" alt="Preview" class="preview-image" />
                    <button type="button" class="btn btn-sm btn-outline-danger remove-preview" @click="removePreview">
                      <i class="fas fa-times"></i>
                    </button>
                  </div>
                </div>
                <div class="d-flex justify-content-end gap-2">
                  <button type="button" class="btn btn-secondary modern-btn" @click="closeUpdateMediaModal">
                    <i class="fas fa-times me-2"></i>Hủy
                  </button>
                  <button type="submit" class="btn btn-primary modern-btn" :disabled="isProcessing">
                    <i class="fas fa-save me-2"></i>{{ isProcessing ? 'Đang cập nhật...' : 'Cập nhật' }}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Xác nhận Xóa Media -->
      <div v-if="showDeleteMediaModal" class="modal fade show d-block" tabindex="-1" @click.self="closeDeleteMediaModal">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-md">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" style="background-color: #dc2626; padding: 1rem;">
              <h5 class="modal-title" style="color: white;">
                <i class="fas fa-exclamation-triangle me-2"></i> Xác Nhận Xóa Media
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeDeleteMediaModal"></button>
            </div>
            <div class="modal-body">
              <div class="warning-icon mb-3">
                <i class="fas fa-trash-alt text-danger"></i>
              </div>
              <p class="mb-0">Bạn có chắc muốn xóa media với mã: <strong>{{ deleteMediaId }}</strong>?</p>
              <small class="text-muted">Hành động này không thể hoàn tác.</small>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary modern-btn" @click="closeDeleteMediaModal">
                <i class="fas fa-times me-2"></i>Hủy
              </button>
              <button type="button" class="btn btn-danger modern-btn" @click="confirmDeleteMedia" :disabled="isProcessing">
                <i class="fas fa-trash me-2"></i>{{ isProcessing ? 'Đang xóa...' : 'Xác Nhận Xóa' }}
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Toast Notifications -->
      <div class="toast-container position-fixed bottom-0 end-0 p-3">
        <div v-if="showToast" :class="`toast show bg-${toastType} text-white`" role="alert">
          <div class="toast-header">
            <i :class="`fas ${toastType === 'success' ? 'fa-check-circle' : toastType === 'error' ? 'fa-exclamation-circle' : 'fa-info-circle'} me-2`"></i>
            <strong class="me-auto">{{ toastTitle }}</strong>
            <button type="button" class="btn-close btn-close-white" @click="hideToast"></button>
          </div>
          <div class="toast-body">
            {{ toastMessage }}
          </div>
        </div>
      </div>
    </div>

    <div v-if="showImagePreview" class="image-preview-overlay" @click.self="closeImagePreview">
      <div class="image-preview-container">
        <img :src="previewImageUrl" alt="Preview" />
        <button type="button" class="btn-close btn-close-white preview-close-btn" @click="closeImagePreview"></button>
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
      nhomMediaList: [],
      filteredNhomList: [],
      mediaList: [],
      filteredMediaList: [],
      filterNhomText: '',
      filterMediaText: '',
      showEditNhomModal: false,
      showAddMediaModal: false,
      showUpdateMediaModal: false,
      showDeleteMediaModal: false,
      editNhomForm: { maNhomMedia: '', tenNhom: '', moTa: '' },
      addMediaForm: { maSanPham: '', tenMedia: '', moTa: '' },
      updateMediaForm: { maMedia: '', tenMedia: '', moTa: '', duongDan: '' },
      selectedFile: null,
      previewImage: null,
      addSelectedFile: null,
      addPreviewImage: null,
      selectedNhomMa: '',
      deleteMediaId: null,
      isProcessing: false,
      isLoadingMedia: false,
      imageRefreshKey: 0,
      showToast: false,
      toastType: 'success',
      toastTitle: '',
      toastMessage: '',
      previewImageUrl: '',
      showImagePreview: false,
    };
  },
  mounted() {
    this.fetchNhomMediaList();
  },
  methods: {
    async fetchNhomMediaList() {
      try {
        const data = await api.get('admin/nhom-media-san-pham');
        this.nhomMediaList = Array.isArray(data) ? data : [];
        this.filteredNhomList = [...this.nhomMediaList];
      } catch (error) {
        console.error('Lỗi khi tải danh sách nhóm media:', error);
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách nhóm media');
      }
    },
    async fetchMediaList(maNhomMedia) {
      this.isLoadingMedia = true;
      try {
        const data = await api.get(`admin/media-san-pham/nhom/${maNhomMedia}`);
        this.mediaList = Array.isArray(data) ? data.map(media => ({
          ...media,
          duongDan: media.duongDan && media.duongDan.trim() !== '' ? media.duongDan : null
        })) : [];
        this.filteredMediaList = [...this.mediaList];
        this.refreshImages();
      } catch (error) {
        console.error('Lỗi khi tải danh sách media:', error);
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách media');
      } finally {
        this.isLoadingMedia = false;
      }
    },
    filterNhomMedia() {
      this.filteredNhomList = this.nhomMediaList.filter(nhom =>
        nhom.tenNhom.toLowerCase().includes(this.filterNhomText.toLowerCase())
      );
    },
    filterMedia() {
      this.filteredMediaList = this.mediaList.filter(media =>
        media.tenMedia.toLowerCase().includes(this.filterMediaText.toLowerCase())
      );
    },
    editNhomMedia(nhom) {
      this.editNhomForm = { ...nhom };
      this.showEditNhomModal = true;
    },
    closeEditNhomModal() {
      this.showEditNhomModal = false;
      this.editNhomForm = { maNhomMedia: '', tenNhom: '', moTa: '' };
    },
    openAddMediaModal() {
      const selectedNhom = this.nhomMediaList.find(nhom => nhom.maNhomMedia === this.selectedNhomMa);
      this.addMediaForm = { 
        maSanPham: selectedNhom ? selectedNhom.maSanPham || '' : '', 
        tenMedia: '', 
        moTa: '' 
      };
      this.addSelectedFile = null;
      this.addPreviewImage = null;
      this.showAddMediaModal = true;
    },
    closeAddMediaModal() {
      this.showAddMediaModal = false;
      this.addMediaForm = { maSanPham: '', tenMedia: '', moTa: '' };
      this.addSelectedFile = null;
      this.addPreviewImage = null;
      const fileInput = document.querySelector('input[type="file"]');
      if (fileInput) fileInput.value = '';
    },
    openUpdateMediaModal(media) {
      this.updateMediaForm = { ...media };
      this.showUpdateMediaModal = true;
      this.previewImage = null;
      this.selectedFile = null;
    },
    closeUpdateMediaModal() {
      this.showUpdateMediaModal = false;
      this.updateMediaForm = { maMedia: '', tenMedia: '', moTa: '', duongDan: '' };
      this.previewImage = null;
      this.selectedFile = null;
    },
    openDeleteMediaModal(maMedia) {
      this.deleteMediaId = maMedia;
      this.showDeleteMediaModal = true;
    },
    closeDeleteMediaModal() {
      this.showDeleteMediaModal = false;
      this.deleteMediaId = null;
    },
    openImagePreview(url) {
      this.previewImageUrl = url;
      this.showImagePreview = true;
    },
    closeImagePreview() {
      this.showImagePreview = false;
      this.previewImageUrl = '';
    },
    async saveNhomMedia() {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        await api.put(`admin/nhom-media-san-pham/${this.editNhomForm.maNhomMedia}`, {
          tenNhom: this.editNhomForm.tenNhom,
          moTa: this.editNhomForm.moTa
        });
        this.closeEditNhomModal();
        this.showNotification('success', 'Thành công', 'Cập nhật nhóm media thành công');
        setTimeout(async () => {
          await this.fetchNhomMediaList();
        }, 1000);
      } catch (error) {
        console.error('Lỗi khi cập nhật nhóm media:', error);
        this.showNotification('error', 'Lỗi', 'Không thể cập nhật nhóm media');
      } finally {
        this.isProcessing = false;
      }
    },
    async addMedia() {
      if (this.isProcessing) return;
      if (!this.addMediaForm.maSanPham) {
        this.showNotification('error', 'Lỗi', 'Mã sản phẩm không hợp lệ hoặc không tồn tại');
        return;
      }
      if (!this.addMediaForm.tenMedia) {
        this.showNotification('error', 'Lỗi', 'Vui lòng nhập tên media');
        return;
      }
      if (!this.addSelectedFile) {
        this.showNotification('error', 'Lỗi', 'Vui lòng chọn file ảnh');
        return;
      }
      this.isProcessing = true;
      try {
        const formData = new FormData();
        formData.append('maSanPham', this.addMediaForm.maSanPham);
        formData.append('tenMedia', this.addMediaForm.tenMedia);
        formData.append('moTa', this.addMediaForm.moTa || '');
        formData.append('file', this.addSelectedFile);
        await api.post(`admin/media-san-pham/upload`, formData, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });
        this.closeAddMediaModal();
        this.showNotification('success', 'Thành công', 'Thêm media thành công');
        setTimeout(async () => {
          await this.fetchMediaList(this.selectedNhomMa);
          await this.fetchNhomMediaList(); // Cập nhật số media trong nhóm
        }, 1000);
      } catch (error) {
        console.error('Lỗi khi thêm media:', error);
        this.showNotification('error', 'Lỗi', error.response?.data?.message || 'Không thể thêm media');
      } finally {
        this.isProcessing = false;
      }
    },
    async updateMedia() {
      if (this.isProcessing) return;
      if (!this.updateMediaForm.tenMedia) {
        this.showNotification('error', 'Lỗi', 'Vui lòng nhập tên media');
        return;
      }
      this.isProcessing = true;
      try {
        const formData = new FormData();
        const mediaData = {
          maMedia: this.updateMediaForm.maMedia,
          tenMedia: this.updateMediaForm.tenMedia,
          moTa: this.updateMediaForm.moTa || '',
          laChinh: this.updateMediaForm.laChinh || false
        };
        formData.append('media', new Blob([JSON.stringify(mediaData)], { type: 'application/json' }));
        if (this.selectedFile) {
          formData.append('file', this.selectedFile);
        }
        await api.put(`admin/media-san-pham/${this.updateMediaForm.maMedia}`, formData, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });
        this.closeUpdateMediaModal();
        this.showNotification('success', 'Thành công', 'Cập nhật media thành công');
        setTimeout(async () => {
          await this.fetchMediaList(this.selectedNhomMa);
        }, 1000);
      } catch (error) {
        console.error('Lỗi khi cập nhật media:', error);
        this.showNotification('error', 'Lỗi', 'Không thể cập nhật media');
      } finally {
        this.isProcessing = false;
      }
    },
    async confirmDeleteMedia() {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        await api.delete(`admin/media-san-pham/${this.deleteMediaId}`);
        this.closeDeleteMediaModal();
        await this.fetchMediaList(this.selectedNhomMa);
        this.showNotification('success', 'Thành công', 'Xóa media thành công');
        await this.fetchNhomMediaList(); // Cập nhật số media trong nhóm
      } catch (error) {
        console.error('Lỗi khi xóa media:', error);
        this.showNotification('error', 'Lỗi', 'Không thể xóa media');
      } finally {
        this.isProcessing = false;
      }
    },
    async activateMedia(maMedia) {
      try {
        await api.put(`admin/media-san-pham/activate/${maMedia}`);
        await this.fetchMediaList(this.selectedNhomMa);
        this.showNotification('success', 'Thành công', 'Kích hoạt media thành công');
        await this.fetchNhomMediaList(); // Cập nhật số media trong nhóm
      } catch (error) {
        console.error('Lỗi khi kích hoạt media:', error);
        this.showNotification('error', 'Lỗi', error.response?.data?.message || 'Không thể kích hoạt media');
      }
    },
    async toggleLaChinh(media) {
      try {
        await api.put(`admin/media-san-pham/set-la-chinh/${media.maMedia}`, {
          laChinh: !media.laChinh
        });
        this.showNotification('success', 'Thành công', `Cập nhật trạng thái "Là chính" thành công`);
        await this.fetchMediaList(this.selectedNhomMa);
      } catch (error) {
        console.error('Lỗi khi cập nhật laChinh:', error);
        this.showNotification('error', 'Lỗi', 'Không thể cập nhật trạng thái "Là chính"');
      }
    },
    viewMedia(maNhomMedia) {
      this.selectedNhomMa = maNhomMedia;
      this.fetchMediaList(maNhomMedia);
      const mediaTab = document.querySelector('#media-tab');
      if (mediaTab) {
        const tab = new bootstrap.Tab(mediaTab);
        tab.show();
      }
    },
    handleFileChange(event) {
      const file = event.target.files[0];
      this.selectedFile = file;
      if (file) {
        if (!file.type.startsWith('image/')) {
          this.showNotification('error', 'Lỗi', 'Vui lòng chọn file ảnh hợp lệ');
          return;
        }
        if (file.size > 5 * 1024 * 1024) {
          this.showNotification('error', 'Lỗi', 'Kích thước file không được vượt quá 5MB');
          return;
        }
        const reader = new FileReader();
        reader.onload = (e) => {
          this.previewImage = e.target.result;
        };
        reader.readAsDataURL(file);
      } else {
        this.previewImage = null;
      }
    },
    handleAddFileChange(event) {
      const file = event.target.files[0];
      this.addSelectedFile = file;
      if (file) {
        if (!file.type.startsWith('image/')) {
          this.showNotification('error', 'Lỗi', 'Vui lòng chọn file ảnh hợp lệ');
          this.addSelectedFile = null;
          return;
        }
        if (file.size > 5 * 1024 * 1024) {
          this.showNotification('error', 'Lỗi', 'Kích thước file không được vượt quá 5MB');
          this.addSelectedFile = null;
          return;
        }
        const reader = new FileReader();
        reader.onload = (e) => {
          this.addPreviewImage = e.target.result;
        };
        reader.readAsDataURL(file);
      } else {
        this.addPreviewImage = null;
      }
    },
    removePreview() {
      this.previewImage = null;
      this.selectedFile = null;
      const fileInput = document.querySelector('input[type="file"]');
      if (fileInput) fileInput.value = '';
    },
    removeAddPreview() {
      this.addPreviewImage = null;
      this.addSelectedFile = null;
      const fileInput = document.querySelector('input[type="file"]');
      if (fileInput) fileInput.value = '';
    },
    getImageUrl(maMedia, duongDan) {
      if (!duongDan) {
        return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
      }
      const isLink = duongDan.startsWith("http") || duongDan.startsWith("//");
      if (isLink) {
        return duongDan;
      }
      return `${API_BASE}/${duongDan}`;
    },
    refreshImages() {
      this.imageRefreshKey = Date.now();
    },
    onImageLoad(event) {
      console.log('Ảnh đã tải thành công:', event.target.src);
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
.media-management {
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
  display: flex;
  align-items: center;
  justify-content: space-between;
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

.current-image,
.preview-image {
  max-width: 350px;
  max-height: 250px;
  object-fit: cover;
  border-radius: 10px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.preview-container {
  position: relative;
  display: inline-block;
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

.btn-info {
  background: #3b82f6;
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

/* Empty State */
.empty-state {
  text-align: center;
  padding: 2rem;
}

.empty-state-icon {
  font-size: 3.5rem;
  color: #cbd5e0;
  margin-bottom: 1.5rem;
}

.empty-state-title {
  font-family: 'Roboto', sans-serif;
  font-size: 1.5rem;
  font-weight: 600;
  color: #4a5568;
}

.empty-state-text {
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  color: #718096;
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

/* Spinner */
.spinner-border {
  width: 2.5rem;
  height: 2.5rem;
}

/* Responsive */
@media (max-width: 768px) {
  .media-management {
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

  .current-image,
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

.image-preview-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1100;
}

.image-preview-container {
  position: relative;
  max-width: 30%;
  max-height: 100%;
}

.image-preview-container img {
  width: 100%;
  height: auto;
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0,0,0,0.3);
}

.preview-close-btn {
  position: absolute;
  top: 10px;
  right: 10px;
}
</style>