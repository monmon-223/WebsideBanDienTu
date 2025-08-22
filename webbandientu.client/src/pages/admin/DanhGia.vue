<template>

  <div class="row justify-content-center">
    <div class="col-12 col-xl-11">
      <div class="main-card">
        <div class="card-header text-center">
          <h1 class="title mb-2">
            <i class="fas fa-box-open me-2"></i> Quản Lý Đánh giá Sản Phẩm
          </h1>
          <p class="header-subtitle">Hệ thống quản lý thông tin Đánh giá</p>
        </div>

        <!-- Tabs -->
        <div class="nav-container">
          <ul class="nav nav-pills nav-justified mb-3" id="myTab" role="tablist">
            <li class="nav-item" role="presentation">
              <button class="nav-link active" id="list-tab" data-bs-toggle="tab" data-bs-target="#list" type="button"
                role="tab" aria-controls="list" aria-selected="false">
                <i class="fas fa-list me-2"></i> Danh Sách
              </button>
            </li>
          </ul>
        </div>

        <!-- Tab Content -->
        <div class="tab-content" id="myTabContent">
          <!-- List Tab -->
          <!-- Sửa dòng này để tab nội dung hiển thị -->
          <div class="tab-pane fade show active" id="list" role="tabpanel" aria-labelledby="list-tab">
            <div class="content-section">
              <div class="section-header d-flex justify-content-between align-items-center">
                <h5 class="section-title">
                  <i class="fas fa-list me-2"></i> Danh Sách Đánh giá
                </h5>
              </div>
              <div class="table-container">
                <div class="table-responsive">
                  <table class="table table-hover modern-table align-middle text-center">
                    <thead>
                      <tr>
                        <th><i class="fas fa-box me-1"></i> Sản phẩm</th>
                        <th><i class="fas fa-user me-1"></i> Người dùng</th>
                        <th><i class="fas fa-star me-1 text-warning"></i> Điểm</th>
                        <th><i class="fas fa-comment-dots me-1"></i> Nội dung</th>
                        <th><i class="fas fa-toggle-on me-1"></i> Trạng thái</th>
                        <th><i class="fas fa-reply me-1"></i> Phản hồi</th>
                        <th><i class="fas fa-tools me-1"></i> Hành động</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="item in danhGiaList" :key="item.maDanhGia">
                        <td>{{ item.tenSanPham || 'N/A' }}</td>

                        <td class="text-muted">
                          <strong>{{ item.tenNguoiTao || 'N/A' }}</strong>
                          <br />
                          <small v-if="item.emailNguoiTao" class="text-secondary d-inline-flex align-items-center">
                            <i class="fas fa-envelope me-1"></i>{{ item.emailNguoiTao }}
                          </small>
                        </td>

                        <td>
                          <span class="badge bg-warning text-dark">
                            <i class="fas fa-star me-1"></i> {{ item.diemDanhGia }}
                          </span>
                        </td>

                        <td class="text-start">
                          <div class="truncate-3-lines">
                            {{ item.noiDung }}
                          </div>
                        </td>

                        <td>
                          <span :class="{ 'badge bg-success': !item.daXoa, 'badge bg-danger': item.daXoa }">
                            <i :class="item.daXoa ? 'fas fa-times-circle me-1' : 'fas fa-check-circle me-1'"></i>
                            {{ item.daXoa ? 'Đã xóa' : 'Hoạt động' }}
                          </span>
                        </td>

                        <td>
                          <div v-if="item.reply" class="truncate-3-lines">
                            <i class="fas fa-check-circle text-success me-1"></i>
                            <small>{{ item.reply }}</small>
                          </div>
                          <div v-else class="text-muted truncate-3-lines">
                            <i class="fas fa-minus-circle"></i>
                          </div>
                        </td>

                        <td>
                          <button
                            :class="['btn btn-sm modern-btn me-2', item.reply ? 'btn-warning' : 'btn-primary']"
                            @click="openReplyModal(item, !!item.reply)"
                          >
                            <i :class="item.reply ? 'fas fa-edit me-1' : 'fas fa-reply me-1'"></i>
                            {{ item.reply ? '' : 'Phản hồi' }}
                          </button>

                          <button
                            v-if="!item.daXoa"
                            @click="openDeleteModal(item.maDanhGia)"
                            class="btn btn-danger btn-sm modern-btn"
                          >
                            <i class="fas fa-trash me-1"></i>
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

      <!-- Modal thông báo -->
      <div v-if="showModal" class="modal fade show d-block" tabindex="-1" @click.self="showModal = false">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" style="background-color: #154592; padding: 1rem;">
              <h5 class="modal-title" style="color: white;">
                {{ modalTitle }}
              </h5>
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

      <div v-if="showDeleteModal" class="modal fade show d-block" tabindex="-1" @click.self="showDeleteModal = false">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" style="background-color: #dc2626; padding: 1rem;">
              <h5 class="modal-title" style="color: white;">
                <i class="fas fa-exclamation-triangle me-2"></i> Xác Nhận Xóa Đánh giá
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="showDeleteModal = false"></button>
            </div>
            <div class="modal-body text-center">
              <p>Bạn có chắc muốn xóa đánh giá sau?</p>
              <ul class="list-group">
                <li class="list-group-item"><strong>Mã Đánh giá:</strong> {{ deleteItem.maDanhGia }}</li>
                <li class="list-group-item"><strong>Sản phẩm:</strong> {{ deleteItem.sanPham?.tenSanPham || 'N/A' }}
                </li>
                <li class="list-group-item"><strong>Người dùng:</strong> {{ deleteItem.taiKhoan?.hoTen || 'N/A' }}</li>
                <li class="list-group-item"><strong>Điểm đánh giá:</strong> {{ deleteItem.diemDanhGia }}</li>
                <li class="list-group-item"><strong>Nội dung:</strong> {{ deleteItem.noiDung }}</li>
              </ul>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary modern-btn" @click="showDeleteModal = false">Hủy</button>
              <button type="button" class="btn btn-danger modern-btn" @click="confirmDelete">Xác Nhận Xóa</button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="showReplyModal" class="modal fade show d-block" tabindex="-1" @click.self="closeReplyModal">
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content modern-modal" style="z-index: 1051;">
            <div class="modal-header" style="background-color: #154592; padding: 1rem;">
              <h5 class="modal-title" style="color: white;">
                <i class="fas fa-reply me-2"></i>
                {{ replyItem?.reply ? 'Chỉnh Sửa Phản Hồi' : 'Phản Hồi Đánh Giá' }}
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="closeReplyModal"></button>
            </div>
            <div class="modal-body">
              <p><strong>Mã đánh giá:</strong> {{ replyItem.maDanhGia }}</p>
              <p>
                <strong>Người đánh giá: </strong> {{ replyItem.tenNguoiTao || 'N/A'}} 
                          <span v-if="replyItem.emailNguoiTao">({{ replyItem.emailNguoiTao }})</span>
              </p>
              <p><strong>Nội dung đánh giá:</strong> {{ replyItem.noiDung }}</p>

              <div class="form-group mt-3">
                <label for="reply">Nội dung phản hồi</label>
                <textarea id="reply" class="form-control" rows="4" v-model="replyContent"></textarea>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary modern-btn" @click="closeReplyModal">Hủy</button>
              <button type="button" class="btn btn-primary modern-btn" @click="submitReply">Gửi phản hồi</button>
            </div>
          </div>
        </div>
      </div>


      <div class="toast-container position-fixed bottom-0 end-0 p-3">
        <div v-if="showToast" :class="`toast show bg-${toastType} text-white`" role="alert">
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
import { api } from '../../services/api';

export default {
  data() {
    return {
      danhGiaList: [],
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
      showReplyModal: false,
      replyItem: null,
      replyContent: '',
      deleteItem: null,
      isProcessing: false,
      showToast: false,
      toastType: 'success',
      toastTitle: '',
      toastMessage: ''
    };
  },
  mounted() {
    this.fetchDanhGiaList();
  },
  methods: {
    async fetchDanhGiaList() {
      try {
        const res = await api.get('admin/danh-gia');
        const danhSach = await Promise.all(
          res.map(async item => {
            const taiKhoan = await this.fetchTaiKhoanInfo(item.maTaiKhoan);
            return {
              ...item,
              tenNguoiTao: taiKhoan.hoTen,
              emailNguoiTao: taiKhoan.email
            };
          })
        );
        this.danhGiaList = danhSach;
      } catch (error) {
        console.log(error)
        this.showNotification('error', 'Lỗi', 'Không thể tải danh sách đánh giá.');
      }
    },

    async fetchTaiKhoanInfo(maTaiKhoan) {
      try {
        const thongTin = await api.get(`/admin/taikhoan/${maTaiKhoan}/thongtin`);
        const taiKhoan = await api.get(`/admin/taikhoan/${maTaiKhoan}`);
        return {
          hoTen: thongTin?.hoTen || 'Chưa có tên',
          email: taiKhoan?.email || ''
        };
      } catch (error) {
        console.error('Lỗi lấy thông tin tài khoản:', error);
        return { hoTen: 'Chưa có tên', email: '' };
      }
    },

    openDeleteModal(maDanhGia) {
      const item = this.danhGiaList.find(dg => dg.maDanhGia === maDanhGia);
      this.deleteItem = { ...item };
      this.showDeleteModal = true;
    },

    async confirmDelete() {
      if (this.isProcessing) return;
      this.isProcessing = true;
      try {
        await api.delete(`admin/danh-gia/${this.deleteItem.maDanhGia}`);
        this.showNotification('success', 'Thành công', 'Xóa đánh giá thành công.');
        await this.fetchDanhGiaList();
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể xóa đánh giá.');
      } finally {
        this.showDeleteModal = false;
        this.isProcessing = false;
      }
    },
    showNotification(type, title, message) {
      this.toastType = type;
      this.toastTitle = title;
      this.toastMessage = message;
      this.showToast = true;
      setTimeout(() => {
        this.hideToast();
      }, 4000);
    },
    hideToast() {
      this.showToast = false;
    },
    openReplyModal(item, isEditing = false) {
      this.replyItem = { ...item };
      this.replyContent = isEditing ? item.reply : '';
      this.showReplyModal = true;
    }
    ,

    closeReplyModal() {
      this.showReplyModal = false;
      this.replyItem = null;
      this.replyContent = '';
    },

    async submitReply() {
      if (!this.replyContent.trim()) {
        this.showNotification('error', 'Lỗi', 'Vui lòng nhập nội dung phản hồi.');
        return;
      }
      try {
        await api.put(`admin/danh-gia/${this.replyItem.maDanhGia}/reply`, {
          reply: this.replyContent
        });
        this.showNotification('success', 'Thành công', 'Đã phản hồi đánh giá.');
        this.closeReplyModal();
        this.fetchDanhGiaList();
      } catch (error) {
        this.showNotification('error', 'Lỗi', 'Không thể gửi phản hồi.');
      }
    }
  }
};
</script>


<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css');

.truncate-3-lines {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5rem;
  max-height: 4.5rem;
}


.container-fluid {
  background: linear-gradient(135deg, #f0f4f8 0%, #d9e2ec 100%);
  min-height: 100vh;
  padding: 2rem 1rem;
}

.main-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.card-header {
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  color: white;
  padding: 1.5rem;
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
  text-align: center;
}

.table-row:hover {
  background: rgba(45, 55, 72, 0.05);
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

.btn-primary.modern-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  border: none;
  color: white;
}

.btn-secondary.modern-btn {
  background: #9ca3af;
  border: none;
  color: white;
}

.btn-success.modern-btn {
  background: #10b981;
  border: none;
  color: white;
}

.btn-warning.modern-btn {
  background: #f59e0b;
  border: none;
  color: white;
}

.btn-danger.modern-btn {
  background: #ef4444;
  border: none;
  color: white;
}

.btn-info.modern-btn {
  background: #3b82f6;
  border: none;
  color: white;
}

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

.modal-footer {
  padding: 1rem;
  border-top: 2px solid #e2e8f0;
  background-color: #f9fafb;
}

.badge {
  font-family: 'Roboto', sans-serif;
  font-size: 0.9rem;
  padding: 0.5rem 1rem;
  border-radius: 10px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.toast-container {
  z-index: 1050;
}

.toast {
  font-family: 'Roboto', sans-serif;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  animation: fadeIn 0.3s ease-out;
}

.toast-header {
  background: transparent;
  border: none;
  padding: 0.75rem 1rem;
  color: white;
}

.toast-body {
  padding: 0.75rem 1rem;
  color: white;
}

.bg-success {
  background: #10b981 !important;
}

.bg-error {
  background: #ef4444 !important;
}

@media (max-width: 768px) {
  .container-fluid {
    padding: 1rem 0.5rem;
  }

  .title {
    font-size: 1.5rem;
  }

  .card-header {
    padding: 1rem;
  }

  .content-section {
    padding: 1rem;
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

  .modern-btn {
    padding: 0.5rem 1rem;
    font-size: 0.9rem;
  }

  .btn-group {
    flex-direction: column;
    gap: 0.5rem;
  }

  .btn-group .modern-btn {
    width: 100%;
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

  .modern-table th,
  .modern-table td {
    font-size: 0.8rem;
    padding: 0.5rem;
  }

  .modal-dialog {
    margin: 0.25rem;
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
