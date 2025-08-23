<template>

    <h1 class="text-center mb-4">Quản Lý Khuyến Mãi</h1>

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
            <h5 class="card-title">{{ editingItem ? 'Sửa Khuyến Mãi' : 'Thêm Khuyến Mãi' }}</h5>
            <form @submit.prevent="saveKhuyenMai" enctype="multipart/form-data">
              <div class="mb-3">
                <label class="form-label">Tên Khuyến Mãi</label>
                <input v-model="formData.tenKhuyenMai" type="text" class="form-control" required />
              </div>
              <div class="mb-3">
                <label class="form-label">Mã Giảm Giá</label>
                <input v-model="formData.maGiamGia" type="text" class="form-control" required />
              </div>
              <div class="row">
                <div class="col-md-6">
                  <label class="form-label">Giảm theo phần trăm (%)</label>
                  <input
                    v-model.number="formData.phanTramGiam"
                    type="number"
                    class="form-control"
                    :disabled="formData.soTienGiam > 0"
                    min="0"
                    max="100"
                  />
                </div>
                <div class="col-md-6">
                  <label class="form-label">Giảm theo số tiền (VND)</label>
                  <input
                    v-model.number="formData.soTienGiam"
                    type="number"
                    class="form-control"
                    :disabled="formData.phanTramGiam > 0"
                    min="0"
                  />
                </div>
              </div>
              <div class="mb-3">
                <label class="form-label">Ngày Bắt Đầu</label>
                <input v-model="formData.ngayBatDau" type="date" class="form-control" required />
              </div>
              <div class="mb-3">
                <label class="form-label">Ngày Kết Thúc</label>
                <input v-model="formData.ngayKetThuc" type="date" class="form-control" required />
              </div>
              <div class="form-check form-switch mb-3">
                <input class="form-check-input" type="checkbox" id="formActive" v-model="formData.laHoatDong">
                <label class="form-check-label" for="formActive">Đang hoạt động</label>
              </div>
              <div class="mb-3">
                <label class="form-label">Giới Hạn Sử Dụng (lần)</label>
                <input v-model.number="formData.gioiHanSuDung" type="number" class="form-control" />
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
          <input v-model="filterText" type="text" class="form-control" placeholder="Nhập tên khuyến mãi..." @input="filterKhuyenMai" />
        </div>
        <table class="table table-striped">
          <thead>
            <tr>
              <!-- <th style="width: 10px;">Mã Khuyến Mãi</th> -->
              <th>Tên Khuyến Mãi</th>
              <th>Mã Giảm Giá</th>
              <th>Phần Trăm Giảm (%)</th>
              <th>Số Tiền Giảm (VNĐ)</th>
              <th>Ngày Bắt Đầu</th>
              <th>Ngày Kết Thúc</th>
              <th>Trạng Thái</th>
              <th>Giới Hạn Sử Dụng</th>
              <th>Hành Động</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filteredList" :key="item.maKhuyenMai">
              <!-- <td>{{ item.maKhuyenMai }}</td> -->
              <td>{{ item.tenKhuyenMai }}</td>
              <td>{{ item.maGiamGia }}</td>
              <td>{{ item.phanTramGiam ? item.phanTramGiam.toLocaleString() + ' %' : '—' }}</td>
              <td>{{ item.soTienGiam ? item.soTienGiam.toLocaleString() + ' ₫' : '—' }}</td>
              <td>{{ formatDate(item.ngayBatDau) }}</td>
              <td>{{ formatDate(item.ngayKetThuc) }}</td>
              <td>
               

                <div class="form-check form-switch mt-2">
                  <input
                    class="form-check-input"
                    type="checkbox"
                    :id="'active-'+item.maKhuyenMai"
                    :checked="item.laHoatDong"
                    :disabled="item.daXoa"       
                    @change="onToggleActive(item)"
                  />
                  <label class="form-check-label" :for="'active-'+item.maKhuyenMai"></label>
                </div>
              </td>

              <td>{{ item.gioiHanSuDung || 'N/A' }}</td>
              <td>
                <div v-if="!item.daXoa">
                  <button @click="editKhuyenMai(item)" class="btn btn-warning btn-sm me-2">Sửa</button>
                  <button @click="openDeleteModal(item.maKhuyenMai)" class="btn btn-danger btn-sm">Xóa</button>
                </div>
                <div v-else>
                  <button @click="activateKhuyenMai(item.maKhuyenMai)" class="btn btn-success btn-sm">Kích hoạt lại</button>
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

    <!-- Modal xác nhận xóa -->
    <div v-if="showDeleteModal" class="modal" tabindex="-1" style="display: block;" @click.self="showDeleteModal = false">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Xác Nhận Xóa Khuyến Mãi</h5>
            <button type="button" class="btn-close" @click="showDeleteModal = false"></button>
          </div>
          <div class="modal-body">
            <p>Bạn có chắc muốn xóa khuyến mãi sau?</p>
            <ul class="list-group">
              <li class="list-group-item"><strong>Mã Khuyến Mãi:</strong> {{ deleteItem.maKhuyenMai }}</li>
              <li class="list-group-item"><strong>Tên Khuyến Mãi:</strong> {{ deleteItem.tenKhuyenMai }}</li>
              <li class="list-group-item"><strong>Mã Giảm Giá:</strong> {{ deleteItem.maGiamGia }}</li>
              <li class="list-group-item"><strong>Số Tiền Giảm:</strong> {{ deleteItem.soTienGiam ? deleteItem.soTienGiam.toLocaleString() + ' ₫' : '—' }}</li>
              <li class="list-group-item"><strong>Phần Trăm Giảm:</strong> {{ deleteItem.phanTramGiam }}%</li>
              <li class="list-group-item"><strong>Ngày Bắt Đầu:</strong> {{ formatDate(deleteItem.ngayBatDau) }}</li>
              <li class="list-group-item"><strong>Ngày Kết Thúc:</strong> {{ formatDate(deleteItem.ngayKetThuc) }}</li>
              <li class="list-group-item"><strong>Giới Hạn Sử Dụng:</strong> {{ deleteItem.gioiHanSuDung || 'N/A' }} lần</li>
            </ul>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="showDeleteModal = false">Hủy</button>
            <button type="button" class="btn btn-danger" @click="confirmDelete">Xác Nhận Xóa</button>
          </div>
        </div>
      </div>
    </div>

</template>

<script>
import { api } from "../../services/api";

export default {
  data() {
    return {
      khuyenMaiList: [],
      filteredList: [],
      formData: {
        tenKhuyenMai: '',
        maGiamGia: '',
        phanTramGiam: null,
        soTienGiam: null, 
        ngayBatDau: '',
        ngayKetThuc: '',
        gioiHanSuDung: null
      },
      editingItem: null,
      filterText: '',
      showModal: false,
      modalTitle: '',
      modalMessage: '',
      showDeleteModal: false,
      deleteItem: null,
      laHoatDong: true,
    };
  },
  mounted() {
    this.fetchKhuyenMaiList();
  },
  methods: {
    formatDate(date) {
      if (!date) return 'N/A';
      const d = new Date(date);
      return d.toISOString().split('T')[0];
    },
    async fetchKhuyenMaiList() {
      try {
        const data = await api.get("admin/khuyen-mai");
        this.khuyenMaiList = data;
        this.filteredList = [...this.khuyenMaiList];
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể tải danh sách khuyến mãi.');
        console.error('Lỗi khi tải danh sách:', error);
      }
    },
    filterKhuyenMai() {
      this.filteredList = this.khuyenMaiList.filter(item =>
        item.tenKhuyenMai.toLowerCase().includes(this.filterText.toLowerCase())
      );
    },
    async saveKhuyenMai() {
      const dataToSend = {
        tenKhuyenMai: this.formData.tenKhuyenMai,
        maGiamGia: this.formData.maGiamGia,
        phanTramGiam: this.formData.phanTramGiam,
        soTienGiam: this.formData.soTienGiam,
        ngayBatDau: this.formData.ngayBatDau ? new Date(this.formData.ngayBatDau + 'T00:00:00') : null,
        ngayKetThuc: this.formData.ngayKetThuc ? new Date(this.formData.ngayKetThuc + 'T23:59:59') : null,
        gioiHanSuDung: this.formData.gioiHanSuDung,
        laHoatDong: this.formData.laHoatDong,
      };

      try {
        if (this.editingItem) {
          await api.put(`admin/khuyen-mai/${this.editingItem.maKhuyenMai}`, dataToSend);
          this.showNotification('Thành công', 'Cập nhật khuyến mãi thành công.');
        } else {
          await api.post("admin/khuyen-mai", dataToSend);
          this.showNotification('Thành công', 'Thêm khuyến mãi thành công.');
        }
        this.fetchKhuyenMaiList();
        this.resetForm();
      } catch (error) {
        this.showNotification('Lỗi', `Không thể lưu khuyến mãi: ${error.message}`);
        console.error('Lỗi khi lưu khuyến mãi:', error);
      }
    },
    editKhuyenMai(item) {
      this.editingItem = { ...item };
      this.formData = {
        tenKhuyenMai: item.tenKhuyenMai,
        maGiamGia: item.maGiamGia,
        phanTramGiam: item.phanTramGiam || null,
        soTienGiam: item.soTienGiam || null,
        ngayBatDau: this.formatDate(item.ngayBatDau),
        ngayKetThuc: this.formatDate(item.ngayKetThuc),
        gioiHanSuDung: item.gioiHanSuDung || null,
        laHoatDong: item.laHoatDong ?? true, // ✅
      };
      const tab = new bootstrap.Tab(document.querySelector('#form-tab'));
      tab.show();
    },

    openDeleteModal(maKhuyenMai) {
      const item = this.khuyenMaiList.find(km => km.maKhuyenMai === maKhuyenMai);
      this.deleteItem = { ...item };
      this.showDeleteModal = true;
    },
    async confirmDelete() {
      try {
        await api.delete(`admin/khuyen-mai/${this.deleteItem.maKhuyenMai}`);
        this.fetchKhuyenMaiList();
        this.showNotification('Thành công', 'Xóa khuyến mãi thành công.');
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể xóa khuyến mãi.');
        console.error('Lỗi khi xóa khuyến mãi:', error);
      } finally {
        this.showDeleteModal = false;
      }
    },
    async activateKhuyenMai(maKhuyenMai) {
      try {
        await api.put(`admin/khuyen-mai/activate/${maKhuyenMai}`);
        this.fetchKhuyenMaiList();
        this.showNotification('Thành công', 'Kích hoạt lại khuyến mãi thành công.');
      } catch (error) {
        this.showNotification('Lỗi', 'Không thể kích hoạt lại khuyến mãi.');
        console.error('Lỗi khi kích hoạt lại:', error);
      }
    },
    async onToggleActive(item) {
      const old = item.laHoatDong;
      const nextState = !old;

      // Optimistic update
      item.laHoatDong = nextState;

      try {
        await api.put(`admin/khuyen-mai/${item.maKhuyenMai}/status?active=${nextState}`);
        this.showNotification('Thành công', nextState ? 'Đã bật hoạt động.' : 'Đã tắt hoạt động.');
      } catch (error) {
        // Revert khi lỗi
        item.laHoatDong = old;
        this.showNotification('Lỗi', 'Không thể cập nhật trạng thái.');
        console.error('Toggle active error:', error);
      }
    },

    resetForm() {
      this.formData = {
        tenKhuyenMai: '',
        maGiamGia: '',
        phanTramGiam: null,
        soTienGiam: null,
        ngayBatDau: '',
        ngayKetThuc: '',
        gioiHanSuDung: null,
        laHoatDong: true, // ✅ mặc định bật
      };
      this.editingItem = null;
    },

    showNotification(title, message) {
      this.modalTitle = title;
      this.modalMessage = message;
      this.showModal = true;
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
.list-group-item {
  border: none;
  padding: 5px 0;
}
</style>