<template>
  <div class="container-fluid mt-4">
    <div class="row justify-content-center">
      <div class="col-12 col-xl-11">
        <div class="main-card">
          <div class="card-header text-center">
            <h1 class="title mb-2">
              <i class="fas fa-photo-video me-3"></i>
              Quản Lý Media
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
                  <i class="fas fa-layer-group me-2"></i>
                  Nhóm Media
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
                  <i class="fas fa-images me-2"></i>
                  Chi Tiết Media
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
                    <i class="fas fa-list me-2"></i>
                    Danh Sách Nhóm Media
                  </h5>
                </div>
                
                <!-- Search Bar -->
                <div class="search-container mb-4">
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
                    <i class="fas fa-images me-2"></i>
                    Danh Sách Media
                    <span v-if="selectedNhomMa" class="text-primary">- Nhóm {{ selectedNhomMa }}</span>
                  </h5>
                </div>

                <div v-if="selectedNhomMa">
                  <!-- Search Bar -->
                  <div class="search-container mb-4">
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
                  <div v-if="isLoadingMedia" class="text-center py-4">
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
                                  v-if="media.duongDan" 
                                  :src="getImageUrl(media.maMedia, media.duongDan)" 
                                  :alt="media.tenMedia"
                                  :key="`img-${media.maMedia}-${imageRefreshKey}`"
                                  class="media-thumbnail"
                                  @error="onImageError"
                                  @load="onImageLoad"
                                />
                                <div v-else class="no-image">
                                  <i class="fas fa-image"></i>
                                  <span>N/A</span>
                                </div>
                              </div>
                            </td>
                            <td>
                              <span :class="media.laChinh ? 'badge bg-success' : 'badge bg-secondary'">
                                <i :class="media.laChinh ? 'fas fa-check' : 'fas fa-times'" class="me-1"></i>
                                {{ media.laChinh ? 'Có' : 'Không' }}
                              </span>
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
                                  <i class="fas fa-undo me-1"></i>
                                  Kích hoạt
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
        </div>
      </div>
    </div>

    <!-- Modal Chỉnh sửa Nhóm Media -->
    <div v-if="showEditNhomModal" class="modal fade show d-block" tabindex="-1" @click.self="closeEditNhomModal">
      <div class="modal-overlay"></div>
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content modern-modal">
          <div class="modal-header" :class="{'bg-primary': mode === 'create', 'bg-warning': mode === 'edit'}">
            <h5 class="modal-title text-white">
              <i class="fas fa-edit me-2"></i>
              Chỉnh sửa Nhóm Media
            </h5>
            <button type="button" class="btn-close btn-close-white" @click="closeEditNhomModal"></button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="saveNhomMedia">
              <div class="mb-4">
                <label class="form-label">
                  <i class="fas fa-tag me-2"></i>Tên Nhóm
                </label>
                <input v-model="editNhomForm.tenNhom" type="text" class="form-control modern-input" required />
              </div>
              <div class="mb-4">
                <label class="form-label">
                  <i class="fas fa-info-circle me-2"></i>Mô Tả
                </label>
                <textarea v-model="editNhomForm.moTa" class="form-control modern-input" rows="3" placeholder="Nhập mô tả..."></textarea>
              </div>
              <div class="d-flex justify-content-end gap-3">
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

    <!-- Modal Cập nhật Media -->
    <div v-if="showUpdateMediaModal" class="modal fade show d-block" tabindex="-1" @click.self="closeUpdateMediaModal">
      <div class="modal-overlay"></div>
      <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content modern-modal">
          <div class="modal-header" :class="{'bg-primary': mode === 'create', 'bg-warning': mode === 'edit'}">
            <h5 class="modal-title text-white">
              <i class="fas fa-edit me-2"></i>
              Cập nhật Media
            </h5>
            <button type="button" class="btn-close btn-close-white" @click="closeUpdateMediaModal"></button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="updateMedia">
              <div class="mb-4">
                <label class="form-label">
                  <i class="fas fa-tag me-2"></i>Tên Media
                </label>
                <input v-model="updateMediaForm.tenMedia" type="text" class="form-control modern-input" required />
              </div>
              <div class="mb-4">
                <label class="form-label">
                  <i class="fas fa-upload me-2"></i>Chọn File Mới
                </label>
                <input 
                  type="file" 
                  class="form-control modern-input" 
                  accept="image/*"
                  @change="handleFileChange" 
                />
              </div>
              
              <!-- Current Image Display -->
              <div v-if="!previewImage && updateMediaForm.duongDan" class="mb-4">
                <label class="form-label">
                  <i class="fas fa-image me-2"></i>Ảnh hiện tại
                </label>
                <div class="current-image-container">
                  <img 
                    :src="getImageUrl(updateMediaForm.maMedia, updateMediaForm.duongDan)" 
                    :alt="updateMediaForm.tenMedia"
                    class="current-image"
                  />
                </div>
              </div>
              
              <!-- Preview Image -->
              <div v-if="previewImage" class="mb-4">
                <label class="form-label">
                  <i class="fas fa-eye me-2"></i>Xem trước ảnh mới
                </label>
                <div class="preview-container">
                  <img :src="previewImage" alt="Preview" class="preview-image" />
                  <button type="button" class="btn btn-sm btn-outline-danger remove-preview" @click="removePreview">
                    <i class="fas fa-times"></i>
                  </button>
                </div>
              </div>
              
              <div class="d-flex justify-content-end gap-3">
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
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content modern-modal">
          <div class="modal-header bg-danger text-white">
            <h5 class="modal-title">
              <i class="fas fa-exclamation-triangle me-2"></i>Xác Nhận Xóa Media
            </h5>
            <button type="button" class="btn-close btn-close-white" @click="closeDeleteMediaModal"></button>
          </div>
          <div class="modal-body text-center">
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

    <!-- Success/Error Toast -->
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
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      // Data lists
      nhomMediaList: [],
      filteredNhomList: [],
      mediaList: [],
      filteredMediaList: [],
      
      // Filter texts
      filterNhomText: '',
      filterMediaText: '',
      
      // Modal states
      showEditNhomModal: false,
      showUpdateMediaModal: false,
      showDeleteMediaModal: false,
      
      // Form data
      editNhomForm: { maNhomMedia: '', tenNhom: '', moTa: '' },
      updateMediaForm: { maMedia: '', tenMedia: '', moTa: '', duongDan: '' },
      
      // File handling
      selectedFile: null,
      previewImage: null,
      
      // State management
      selectedNhomMa: '',
      deleteMediaId: null,
      isProcessing: false,
      isLoadingMedia: false,
      
      // Image refresh mechanism
      imageRefreshKey: 0,
      
      // Toast notification
      showToast: false,
      toastType: 'success',
      toastTitle: '',
      toastMessage: '',
      
      // API configuration
      apiUrl: 'http://localhost:8080/api/admin'
    };
  },
  
  mounted() {
    this.fetchNhomMediaList();
  },
  
  methods: {
    // Fetch data methods
    async fetchNhomMediaList() {
      try {
        const response = await axios.get(`${this.apiUrl}/nhom-media-san-pham`);
        this.nhomMediaList = Array.isArray(response.data) ? response.data : [];
        this.filteredNhomList = [...this.nhomMediaList];
      } catch (error) {
        console.error('Lỗi khi tải danh sách nhóm media:', error);
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách nhóm media');
      }
    },
    
    async fetchMediaList(maNhomMedia) {
      this.isLoadingMedia = true;
      try {
        const response = await axios.get(`${this.apiUrl}/media-san-pham/nhom/${maNhomMedia}`);
        this.mediaList = Array.isArray(response.data) ? response.data.map(media => ({
          ...media,
          duongDan: media.duongDan || ''
        })) : [];
        this.filteredMediaList = [...this.mediaList];
        
        // Force image refresh
        this.refreshImages();
        
        console.log('Danh sách media đã được tải:', this.mediaList);
      } catch (error) {
        console.error('Lỗi khi tải danh sách media:', error);
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách media');
      } finally {
        this.isLoadingMedia = false;
      }
    },
    
    // Filter methods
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
    
    // Modal control methods
    editNhomMedia(nhom) {
      this.editNhomForm = { ...nhom };
      this.showEditNhomModal = true;
    },
    
    closeEditNhomModal() {
      this.showEditNhomModal = false;
      this.editNhomForm = { maNhomMedia: '', tenNhom: '', moTa: '' };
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
    
    // CRUD operations
    async saveNhomMedia() {
      if (this.isProcessing) return;
      this.isProcessing = true;
      
      try {
        await axios.put(`${this.apiUrl}/nhom-media-san-pham/${this.editNhomForm.maNhomMedia}`, {
          tenNhom: this.editNhomForm.tenNhom,
          moTa: this.editNhomForm.moTa
        }, {
          headers: { 'Content-Type': 'application/json' }
        });
        
        this.closeEditNhomModal();
        await this.fetchNhomMediaList();
        this.showNotification('success', 'Thành công', 'Cập nhật nhóm media thành công');
      } catch (error) {
        console.error('Lỗi khi cập nhật nhóm media:', error);
        this.showNotification('error', 'Lỗi', 'Không thể cập nhật nhóm media');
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
        
        await axios.put(`${this.apiUrl}/media-san-pham/${this.updateMediaForm.maMedia}`, formData, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });
        
        this.closeUpdateMediaModal();
        
        // Wait a bit for server to process the image
        setTimeout(async () => {
          await this.fetchMediaList(this.selectedNhomMa);
          this.showNotification('success', 'Thành công', 'Cập nhật media thành công');
        }, 500);
        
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
        await axios.delete(`${this.apiUrl}/media-san-pham/${this.deleteMediaId}`);
        this.closeDeleteMediaModal();
        await this.fetchMediaList(this.selectedNhomMa);
        this.showNotification('success', 'Thành công', 'Xóa media thành công');
      } catch (error) {
        console.error('Lỗi khi xóa media:', error);
        this.showNotification('error', 'Lỗi', 'Không thể xóa media');
      } finally {
        this.isProcessing = false;
      }
    },
    
    async activateMedia(maMedia) {
      try {
        const response = await axios.put(`${this.apiUrl}/media-san-pham/activate/${maMedia}`);
        if (response.status === 200) {
          await this.fetchMediaList(this.selectedNhomMa);
          this.showNotification('success', 'Thành công', 'Kích hoạt media thành công');
        }
      } catch (error) {
        console.error('Lỗi khi kích hoạt media:', error);
        this.showNotification('error', 'Lỗi', error.response?.data?.message || 'Không thể kích hoạt media');
      }
    },
    
    // Navigation and view methods
    viewMedia(maNhomMedia) {
      this.selectedNhomMa = maNhomMedia;
      this.fetchMediaList(maNhomMedia);
      
      // Switch to media tab
      const mediaTab = document.querySelector('#media-tab');
      if (mediaTab) {
        const tab = new bootstrap.Tab(mediaTab);
        tab.show();
      }
    },
    
    // File handling methods
    handleFileChange(event) {
      const file = event.target.files[0];
      this.selectedFile = file;
      
      if (file) {
        // Validate file type
        if (!file.type.startsWith('image/')) {
          this.showNotification('error', 'Lỗi', 'Vui lòng chọn file ảnh hợp lệ');
          return;
        }
        
        // Validate file size (max 5MB)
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
    
    removePreview() {
      this.previewImage = null;
      this.selectedFile = null;
      // Reset file input
      const fileInput = document.querySelector('input[type="file"]');
      if (fileInput) {
        fileInput.value = '';
      }
    },
    
    // Image handling methods
    getImageUrl(maMedia, duongDan) {
      if (!duongDan) return '';
      const baseUrl = duongDan.startsWith('http') ? duongDan : `http://localhost:8080${duongDan}`;
      return `${baseUrl}?refresh=${this.imageRefreshKey}&t=${Date.now()}`;
    },
    
    refreshImages() {
      this.imageRefreshKey = Date.now();
    },
    
    onImageError(event) {
      console.error('Lỗi tải ảnh:', event.target.src);
      event.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjAiIGhlaWdodD0iNjAiIHZpZXdCb3g9IjAgMCA2MCA2MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGggPSA2MCBoZWlnaHQgPSA2MCBmaWxsPSIjRjNGNEY2Ii8+CjxwYXRoIGQ9Ik0yMCAyMEg0MFY0MEgyMFYyMFoiIGZpbGw9IiNEMUQ1REIiLz4KPHN2Zz4K';
    },
    
    onImageLoad(event) {
      console.log('Ảnh đã tải thành công:', event.target.src);
    },
    
    // Notification methods
    showNotification(type, title, message) {
      this.toastType = type;
      this.toastTitle = title;
      this.toastMessage = message;
      this.showToast = true;
      
      // Auto hide after 5 seconds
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
  font-size: 1.2rem;
  margin: 0;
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

/* Image handling */
.image-container {
  display: flex;
  align-items: center;
  justify-content: center;
}

.media-thumbnail {
  width: 60px;
  height: 60px;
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
  width: 60px;
  height: 60px;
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
.current-image-container,
.preview-container {
  position: relative;
  display: inline-block;
}

.current-image,
.preview-image {
  max-width: 300px;
  max-height: 300px;
  object-fit: cover;
  border: 3px solid #e2e8f0;
  border-radius: 16px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.remove-preview {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.8rem;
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

/* Loading spinner */
.spinner-border {
  width: 3rem;
  height: 3rem;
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
    width: 50px;
    height: 50px;
  }

  .action-btn {
    padding: 0.4rem 0.7rem;
    font-size: 0.85rem;
  }

  .modal-dialog {
    margin: 0.5rem;
  }

  .current-image,
  .preview-image {
    max-width: 100%;
    max-height: 200px;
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