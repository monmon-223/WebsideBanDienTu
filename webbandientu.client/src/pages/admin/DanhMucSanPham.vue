<template>
  <div class="container mt-5">
    <h1 class="text-center mb-4">Quản Lý Danh Mục Sản Phẩm</h1>

    <!-- Tabs -->
    <ul class="nav nav-tabs mb-4" id="myTab" role="tablist">
      <li class="nav-item" role="presentation">
        <button class="nav-link active" id="form-tab" data-bs-toggle="tab" data-bs-target="#form" type="button" role="tab" aria-controls="form" aria-selected="true">Form</button>
      </li>
      <li class="nav-item" role="presentation">
        <button class="nav-link" id="list-tab" data-bs-toggle="tab" data-bs-target="#list" type="button" role="tab" aria-controls="list" aria-selected="false">Danh Sách</button>
      </li>
    </ul>

    <!-- Tab Content -->
    <div class="tab-content" id="myTabContent">
      <!-- Form Tab -->
      <div class="tab-pane fade show active" id="form" role="tabpanel" aria-labelledby="form-tab">
        <div class="card">
          <div class="card-body">
            <h5 class="card-title">{{ editingItem ? 'Sửa Danh Mục' : 'Thêm Danh Mục' }}</h5>
            <form @submit.prevent="saveDanhMuc" enctype="multipart/form-data">
              <div class="mb-3">
                <label class="form-label">Tên Danh Mục</label>
                <input v-model="formData.tenDanhMuc" type="text" class="form-control" required />
              </div>
              <div class="mb-3">
                <label class="form-label">Mô Tả</label>
                <textarea v-model="formData.moTa" class="form-control" rows="3"></textarea>
              </div>
              <div class="mb-3">
                <label class="form-label">Icon</label>
                <input type="file" @change="handleFileUpload" class="form-control" />
                <img v-if="previewImage" :src="previewImage" alt="Preview" style="max-width: 200px; margin-top: 10px;" />
              </div>
              <button type="submit" class="btn btn-primary">{{ editingItem ? 'Cập nhật' : 'Lưu' }}</button>
              <button type="button" class="btn btn-secondary ms-2" @click="resetForm">Hủy</button>
            </form>
          </div>
        </div>
      </div>

      <!-- List Tab -->
      <div class="tab-pane fade" id="list" role="tabpanel" aria-labelledby="list-tab">
        <div class="mb-3">
          <label class="form-label">Lọc theo tên:</label>
          <input v-model="filterText" type="text" class="form-control" placeholder="Nhập tên danh mục..." @input="filterDanhMuc" />
        </div>
        <table class="table table-striped">
          <thead>
            <tr>
              <th>Mã Danh Mục</th>
              <th>Tên Danh Mục</th>
              <th>Mô Tả</th>
              <th>Icon</th>
              <th>Trạng thái</th>
              <th>Hành Động</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filteredList" :key="item.maDanhMuc">
              <td>{{ item.maDanhMuc }}</td>
              <td>{{ item.tenDanhMuc }}</td>
              <td>{{ item.moTa }}</td>
              <td><img v-if="item.icon" :src="`/uploads/icons/${item.icon.split('/uploads/icons/')[1]}`" alt="Icon" style="max-width: 50px; max-height: 50px;" @error="onImageError" /></td>
              <td>{{ item.daXoa ? 'Đã xóa' : 'Hoạt động' }}</td>
              <td>
                <div v-if="!item.daXoa">
                  <button @click="editDanhMuc(item)" class="btn btn-warning btn-sm me-2">Sửa</button>
                  <button @click="deleteDanhMuc(item.maDanhMuc)" class="btn btn-danger btn-sm">Xóa</button>
                </div>
                <div v-else>
                  <button @click="activateDanhMuc(item.maDanhMuc)" class="btn btn-success btn-sm">Kích hoạt lại</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Modal thông báo -->
    <div v-if="showModal" class="modal" tabindex="-1" style="display: block;" @click.self="showModal = false">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">{{ modalTitle }}</h5>
            <button type="button" class="btn-close" @click="showModal = false"></button>
          </div>
          <div class="modal-body">
            {{ modalMessage }}
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="showModal = false">Đóng</button>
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
      danhMucList: [],
      filteredList: [],
      formData: {
        tenDanhMuc: '',
        moTa: '',
        icon: ''
      },
      file: null,
      previewImage: null,
      editingItem: null,
      filterText: '',
      showModal: false,
      modalTitle: '',
      modalMessage: '',
      apiUrl: 'http://localhost:8080/api/admin/danh-muc'
    };
  },
  mounted() {
    this.fetchDanhMucList();
  },
  methods: {
    async fetchDanhMucList() {
      try {
        const response = await axios.get(this.apiUrl);
        this.danhMucList = response.data;
        this.filteredList = [...this.danhMucList];
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể tải danh sách danh mục.');
        console.error('Lỗi khi tải danh sách:', error);
      }
    },
    handleFileUpload(event) {
      this.file = event.target.files[0];
      this.previewImage = URL.createObjectURL(this.file); // Hiển thị preview
    },
    filterDanhMuc() {
      this.filteredList = this.danhMucList.filter(item =>
        item.tenDanhMuc.toLowerCase().includes(this.filterText.toLowerCase())
      );
    },
    async saveDanhMuc() {
      const formDataToSend = new FormData();
      formDataToSend.append('danhMuc', new Blob([JSON.stringify({
        tenDanhMuc: this.formData.tenDanhMuc,
        moTa: this.formData.moTa
      })], { type: 'application/json' }));
      if (this.file) {
        formDataToSend.append('iconFile', this.file);
      }

      try {
        if (this.editingItem) {
          await axios.put(`${this.apiUrl}/${this.editingItem.maDanhMuc}`, formDataToSend, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
          this.showNotification('Thành công', 'Cập nhật danh mục thành công.');
        } else {
          await axios.post(this.apiUrl, formDataToSend, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
          this.showNotification('Thành công', 'Thêm danh mục thành công.');
        }
        this.fetchDanhMucList();
        this.resetForm();
      } catch (error) {
        this.showNotification('Lỗi', `Không thể lưu danh mục: ${error.message}`);
        console.error('Lỗi khi lưu danh mục:', error);
      }
    },
    editDanhMuc(item) {
      this.editingItem = { ...item };
      this.formData = { ...item };
      this.previewImage = item.icon ? `/uploads/icons/${item.icon.split('/uploads/icons/')[1]}` : null;
      const tab = new bootstrap.Tab(document.querySelector('#form-tab'));
      tab.show();
    },
    async deleteDanhMuc(maDanhMuc) {
      if (confirm('Bạn có chắc muốn xóa danh mục này?')) {
        try {
          await axios.delete(`${this.apiUrl}/${maDanhMuc}`);
          this.fetchDanhMucList();
          this.showNotification('Thành công', 'Xóa danh mục thành công.');
        } catch (error) {
          this.showNotification('Lỗi', 'Không thể xóa danh mục.');
          console.error('Lỗi khi xóa danh mục:', error);
        }
      }
    },
    async activateDanhMuc(maDanhMuc) {
      try {
        await axios.put(`${this.apiUrl}/activate/${maDanhMuc}`);
        this.fetchDanhMucList();
        this.showNotification('Thành công', 'Kích hoạt lại danh mục thành công.');
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể kích hoạt lại danh mục.');
        console.error('Lỗi khi kích hoạt lại:', error);
      }
    },
    resetForm() {
      this.formData = { tenDanhMuc: '', moTa: '', icon: '' };
      this.file = null;
      this.previewImage = null;
      this.editingItem = null;
    },
    showNotification(title, message) {
      this.modalTitle = title;
      this.modalMessage = message;
      this.showModal = true;
    },
    onImageError(event) {
      console.error('Lỗi tải ảnh:', event.target.src);
      event.target.src = ''; // Ẩn ảnh lỗi
    }
  }
};
</script>

<style scoped>
.card {
  margin-bottom: 20px;
}
.modal {
  background-color: rgba(0, 0, 0, 0.5);
}
</style>