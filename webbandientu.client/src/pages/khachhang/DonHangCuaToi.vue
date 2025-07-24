<template>
  <div class="container my-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="fw-bold text-dark">Đơn hàng của tôi</h1>
      <div class="position-relative">
        <input type="text" placeholder="Tìm đơn hàng..." class="form-control ps-5" v-model="searchText" />
        <i class="fas fa-search position-absolute top-50 start-0 translate-middle-y ms-3 text-muted"></i>
      </div>
    </div>

    <!-- Filter options -->
    <div class="d-flex flex-wrap gap-2 mb-4">
      <!-- Tất cả -->
      <button
        :class="[
          'px-4 py-2 rounded-pill transition',
          Array.isArray(currentStatus) && currentStatus.length === 0
            ? 'active-filter bg-blue-600 text-white border border-blue-600 hover:bg-blue-700'
            : currentStatus === ''
            ? 'active-filter bg-blue-600 text-white border border-blue-600 hover:bg-blue-700'
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100'
        ]"
        @click="filterByStatus('')"
      >
        Tất cả
      </button>

      <!-- Chờ xử lý -->
      <button
        :class="[
          'px-4 py-2 rounded-pill transition',
          currentStatus === 'Chờ xử lý'
            ? 'active-filter bg-blue-600 text-white border border-blue-600 hover:bg-blue-700'
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100'
        ]"
        @click="filterByStatus('Chờ xử lý')"
      >
        Chờ xử lý
      </button>

      <!-- Đang vận chuyển + Chờ thanh toán -->
      <button
        :class="[
          'px-4 py-2 rounded-pill transition',
          Array.isArray(currentStatus) &&
          currentStatus.toString() === ['Đang vận chuyển', 'Chờ thanh toán' , 'Đã Thanh Toán - Đang vận chuyển'].toString()
            ? 'active-filter bg-blue-600 text-white border border-blue-600 hover:bg-blue-700'
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100'
        ]"
        @click="filterByStatus(['Đang vận chuyển', 'Chờ thanh toán', 'Đã Thanh Toán - Đang vận chuyển'])"
      >
        Đang vận chuyển
      </button>

      <!-- Đã giao -->
      <button
        :class="[
          'px-4 py-2 rounded-pill transition',
          currentStatus === 'Đã giao'
            ? 'active-filter bg-blue-600 text-white border border-blue-600 hover:bg-blue-700'
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100'
        ]"
        @click="filterByStatus('Đã giao')"
      >
        Đã giao
      </button>

      <!-- Đã hủy -->
      <button
        :class="[
          'px-4 py-2 rounded-pill transition',
          currentStatus === 'Đã hủy'
            ? 'active-filter bg-blue-600 text-white border border-blue-600 hover:bg-blue-700'
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100'
        ]"
        @click="filterByStatus('Đã hủy')"
      >
        Đã hủy
      </button>

      <!-- 3 tháng gần đây -->
      <button
        :class="[
          'px-4 py-2 rounded-pill transition',
          currentStatus === 'Past3Months'
            ? 'active-filter bg-blue-600 text-white border border-blue-600 hover:bg-blue-700'
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100'
        ]"
        @click="filterByStatus('Past3Months')"
      >
        3 tháng gần đây
      </button>
    </div>




    <div class="row g-3">
      <div v-for="order in filteredOrders" :key="order.maDonHang" class="col-12 col-md-6 col-lg-6"
        @click="showOrder(order)" style="cursor: pointer;">
        <div class="card shadow hover-card border-0 hover-shadow rounded-4">
          <div class="card-body ">
            <div class="d-flex justify-content-between align-items-stretch flex-nowrap">
              <div class="flex-grow-1 d-flex flex-column justify-content-between">
                <h5 class="card-title mb-2">
                  Đơn hàng #{{ order.maDonHang }}
                  <span :class="[
                    'px-3 py-1 rounded-5 text-sm font-medium d-inline-block text-center align-middle overflow-hidden text-nowrap',
                    'status-badge',
                    getStatusClass(order.trangThai)
                  ]" style="font-size: 0.85rem;">
                    {{ getTrangThaiLabel(order.trangThai) }}
                  </span>
                </h5>
                <p class="text-muted mb-1">Đặt ngày {{ formatDate(order.ngayTao) }}</p>
                <p class="text-muted">{{ order.danhSachSanPham.length }} sản phẩm</p>
              </div>

              <div class="text-end d-flex flex-column justify-content-between">
                <p class="fw-bold fs-5 text-dark mt-auto">{{ formatCurrency(order.tongTienSauGiam) }}</p>
              </div>
            </div>

          </div>
          <div class="card-footer d-flex justify-content-between align-items-center bg-light rounded-bottom-4">
            <div class="d-flex overflow-auto">
              <img v-for="item in order.danhSachSanPham" :key="item.maSanPham"
                :src="getImageSrc(item.duongDanHinhAnh || defaultImg)" class="rounded me-2 border"
                style="width: 60px; height: 60px; object-fit: cover;" />
            </div>
            <button class="btn btn-link text-primary">Xem chi tiết <i class="fas fa-chevron-right"></i></button>
          </div>
        </div>
      </div>
    </div>

    <!-- Popup -->
    <div v-if="selectedOrder"
      class="position-fixed top-0 start-0 w-100 h-100 bg-dark bg-opacity-50 d-flex align-items-center justify-content-center"
      style="z-index: 1050;"
      @click.self="selectedOrder = null"
    >
      <div class="bg-white rounded shadow p-4"
           style="width: 90%; max-width: 800px; max-height: 90vh; animation: fadeIn 0.3s; position: relative; display: flex; flex-direction: column;">
        
        <!-- Đóng -->
        <button type="button" class="btn-close position-absolute top-0 end-0 m-3" @click="selectedOrder = null"></button>

        <!-- Header -->
        <div class="d-flex justify-content-between align-items-center mb-3">
          <h4 class="fw-bold">Order #{{ selectedOrder.maDonHang }}</h4>
          <span :class="['badge px-3 py-2 rounded-pill', getStatusClass(selectedOrder.trangThai)]">
            {{ getTrangThaiLabel(selectedOrder.trangThai) }}
          </span>
        </div>

        <p class="text-muted mb-4">Đặt ngày {{ formatDate(selectedOrder.ngayTao) }}</p>

        <!-- Danh sách sản phẩm -->
        <div class="flex-grow-1 overflow-y-auto" style="max-height: 300px;">
          <div v-for="item in selectedOrder.danhSachSanPham" :key="item.maSanPham"
            class="d-flex align-items-center border-bottom py-3">
            <img :src="getImageSrc(item.duongDanHinhAnh || defaultImg)" class="me-3 rounded"
              style="width: 60px; height: 60px; object-fit: cover;" />
            <div class="flex-grow-1">
              <p class="fw-semibold mb-1">{{ item.tenSanPham }}</p>
              <small class="text-muted d-block">Số lượng: {{ item.soLuong }}</small>
            </div>
            <div class="text-end fw-bold">{{ formatCurrency(item.giaBan * item.soLuong) }}</div>
          </div>
        </div>

        <!-- Giao hàng + Thanh toán -->
        <div class="row mt-4">
          <div class="col-md-8 border-end">
            <h6 class="fw-bold text-muted mb-2">Địa Chỉ Giao Hàng</h6>
            <p class="mb-0">{{ selectedOrder.diaChiGiaoHang }}</p>
          </div>
          <div class="col-md-4 ">
            <h6 class="fw-bold text-muted mb-2">Phương Thức Thanh Toán</h6>
            <div v-if="selectedOrder.phuongThucThanhToan === 'card'" class="d-flex align-items-center">
              <img src="https://cdn-icons-png.flaticon.com/512/196/196578.png" style="width: 30px;" class="me-2" />
              <div>
                <small>Visa ending in 1234</small><br />
                <small>Expires 03/25</small>
              </div>
            </div>
            <div v-else>
              <small>{{ getPaymentText(selectedOrder.phuongThucThanhToan) }}</small>
            </div>
          </div>
        </div>

        <!-- Tổng cộng -->
        <div class="mt-4 border-top pt-3">
          <div class="d-flex justify-content-between align-items-center mb-2">
            <span>Tổng tiền trước giảm</span>
            <span class="fw-semibold">{{ formatCurrency(selectedOrder.tongTienTruocGiam) }}</span>
          </div>
          <div class="d-flex justify-content-between align-items-center mb-2 text-danger">
            <span>Giảm giá</span>
            <span>-{{ formatCurrency(selectedOrder.soTienGiam) }}</span>
          </div>
          <div class="d-flex justify-content-between align-items-center border-top pt-2">
            <span class="fw-semibold">Tổng cộng</span>
            <span class="fw-bold text-primary fs-5">{{ formatCurrency(selectedOrder.tongTienSauGiam) }}</span>
          </div>
        </div>


        <!-- Nút -->
        <button class="btn btn-primary w-100 mt-3">Theo dõi đơn hàng</button>

        <button v-if="selectedOrder.trangThai === 'ChoXuLy' || selectedOrder.trangThai === 'ChoThanhToan'"
          class="btn btn-outline-danger w-100 mt-2" @click="huyDonHang(selectedOrder)">
          Hủy đơn hàng
        </button>
      </div>
    </div>
    <!-- End Popup -->

  </div>
</template>

<script>
import { RouterLink } from "vue-router";
import { ref } from "vue";
import { api } from "../../services/api"; // chỉnh path nếu khác
import Swal from "sweetalert2";

export default {
  data() {
    return {
      orders: [],
      selectedOrder: null,
      searchText: "",
      defaultImg: "https://via.placeholder.com/120x120?text=No+Image",
      API_BASE: import.meta.env.VITE_IMAGE_BASE_URL || "http://localhost:8080",
      currentStatus: '',
    };
  },
  computed: {
    filteredOrders() {
      return this.orders.filter(order =>
        order.maDonHang.toLowerCase().includes(this.searchText.toLowerCase())
      );
    },
  },
  methods: {
    showOrder(order) {
      this.selectedOrder = order;
    },

    getTrangThaiLabel(status) {
      const map = {
        ChoXuLy: 'Chờ xử lý',
        ChoThanhToan: 'Chờ thanh toán',
        DangVanChuyen: 'Đang vận chuyển',
        DaGiao: 'Đã giao',
        DaHuy: 'Đã hủy',
        'Đã Thanh Toán - Đang vận chuyển': 'Đã Thanh Toán - Đang vận chuyển' // nếu cần giữ nguyên
      };
      return map[status] || status;
    },


    getStatusClass(status) {
      switch (status) {
        case 'DaGiao': return 'bg-success text-white';
        case 'DaHuy': return 'bg-danger text-white';
        case 'ChoXuLy': return 'bg-warning text-dark';
        case 'ChoThanhToan': return 'bg-info text-white';
        case 'DangVanChuyen': return 'bg-primary text-white';
        case 'Đã Thanh Toán - Đang vận chuyển': return 'bg-primary text-white';
        default: return 'bg-secondary text-white';
      }
    },

    formatCurrency(value) {
      if (!value) return "0₫";
      return new Intl.NumberFormat("vi-VN", {
        style: "currency",
        currency: "VND",
      }).format(value);
    },
    formatDate(dateStr) {
      return new Date(dateStr).toLocaleDateString("vi-VN");
    },
    getImageSrc(anhChinh) {
      if (!anhChinh)
        return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
      const isLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
      return isLink ? anhChinh : `${this.API_BASE}/${anhChinh}`;
    },
    getPaymentText(code) {
      switch (code) {
        case "cod": return "Thanh toán khi nhận hàng";
        case "bank": return "Chuyển khoản ngân hàng";
        case "ewallet": return "Ví điện tử";
        case "card": return "Thẻ tín dụng/ghi nợ";
        default: return code;
      }
    },

    async fetchOrders() {
      try {
        let res = await api.get("/don-hang/khach-hang/tat-ca");

        // Lọc theo 3 tháng gần đây
        if (this.currentStatus === 'Past3Months') {
          const now = new Date();
          const threeMonthsAgo = new Date();
          threeMonthsAgo.setMonth(now.getMonth() - 3);
          res = res.filter(order => new Date(order.ngayTao) >= threeMonthsAgo);
        }
        // Lọc theo danh sách trạng thái (tổ hợp)
        else if (Array.isArray(this.currentStatus)) {
          res = res.filter(order => this.currentStatus.includes(order.trangThai));
        }
        // Lọc theo 1 trạng thái cụ thể
        else if (this.currentStatus && typeof this.currentStatus === 'string') {
          res = res.filter(order => order.trangThai === this.currentStatus);
        }

        this.orders = res;
      } catch (error) {
        console.error("Lỗi lấy đơn hàng:", error);
      }
    },

    filterByStatus(status) {
      this.currentStatus = status;
      this.fetchOrders();
    },

    async huyDonHang(donHang) {
      const confirm = await Swal.fire({
        title: "Bạn có chắc muốn hủy đơn?",
        icon: "warning",
        showCancelButton: true,
        confirmButtonText: "Có, hủy đơn!",
        cancelButtonText: "Không"
      });

      if (confirm.isConfirmed) {
        try {
          // Chỉ gửi trường cần thiết
          await api.put(`/don-hang/${donHang.maDonHang}/trang-thai`, {
            trangThai: "DaHuy"
          });

          this.selectedOrder = null;
          await Swal.fire("Đã hủy!", "Đơn hàng đã được hủy.", "success");
          this.fetchOrders();
        } catch (err) {
          console.error("🔥 Lỗi từ BE:", err);

          // 💡 Nếu cập nhật thành công nhưng BE vẫn trả lỗi
          if (err.response && err.response.status === 500) {
            // Tạm xem là thành công
            this.selectedOrder = null;
            await Swal.fire("Đã hủy!", "Đơn hàng đã được hủy (có cảnh báo từ hệ thống).", "warning");
            this.fetchOrders();
          } else {
            // Lỗi thật sự
            Swal.fire("Lỗi", "Không thể hủy đơn hàng.", "error");
          }
        }
      }
    }

  },
  mounted() {
    this.fetchOrders();
  }
};
</script>


<style>
.hover-card {
  transition: transform 0.2s, box-shadow 0.2s;
}

.hover-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 0.5rem 1rem rgba(0, 0, 0, 0.15);
}

.animate-fade {
  animation: fadeIn 0.3s ease;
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

a,
.btn-link {
  text-decoration: none !important;
}

.active-filter {
  background-color: #2563eb !important;
  /* Xanh đậm */
  color: white !important;
  border-color: #2563eb !important;
}

.status-badge {
  white-space: nowrap;
  text-overflow: ellipsis;
  overflow: hidden;
}
</style>