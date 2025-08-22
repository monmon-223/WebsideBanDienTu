<template>
  <div class="container my-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="fw-bold text-dark">Đơn hàng của tôi</h1>
      <div class="position-relative">
        <input
          type="text"
          placeholder="Tìm đơn hàng..."
          class="form-control ps-5"
          v-model="searchText"
        />
        <i
          class="fas fa-search position-absolute top-50 start-0 translate-middle-y ms-3 text-muted"
        ></i>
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
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100',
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
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100',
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
          currentStatus.toString() ===
            [
              'Đang vận chuyển',
              'Chờ thanh toán',
              'Đã Thanh Toán - Đang vận chuyển',
            ].toString()
            ? 'active-filter bg-blue-600 text-white border border-blue-600 hover:bg-blue-700'
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100',
        ]"
        @click="
          filterByStatus([
            'Đang vận chuyển',
            'Chờ thanh toán',
            'Đã Thanh Toán - Đang vận chuyển',
          ])
        "
      >
        Đang vận chuyển
      </button>

      <!-- Đã giao -->
      <button
        :class="[
          'px-4 py-2 rounded-pill transition',
          currentStatus === 'Đã giao'
            ? 'active-filter bg-blue-600 text-white border border-blue-600 hover:bg-blue-700'
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100',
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
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100',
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
            : 'bg-white border border-gray-400 text-dark hover:bg-gray-100',
        ]"
        @click="filterByStatus('Past3Months')"
      >
        3 tháng gần đây
      </button>
    </div>

    <div class="row g-3">
      <div
        v-for="order in filteredOrders"
        :key="order.maDonHang"
        class="col-12 col-md-6 col-lg-6"
        @click="showOrder(order)"
        style="cursor: pointer"
      >
        <div class="card shadow hover-card border-0 hover-shadow rounded-4">
          <div class="card-body">
            <div
              class="d-flex justify-content-between align-items-stretch flex-nowrap"
            >
              <div
                class="flex-grow-1 d-flex flex-column justify-content-between"
              >
                <h5 class="card-title mb-2">
                  Đơn hàng #{{ order.maDonHang }}
                  <span
                    :class="[
                      'px-3 py-1 rounded-5 text-sm font-medium d-inline-block text-center align-middle overflow-hidden text-nowrap',
                      'status-badge',
                      getStatusClass(order.trangThai),
                    ]"
                    style="font-size: 0.85rem"
                  >
                    {{ getTrangThaiLabel(order.trangThai) }}
                  </span>
                </h5>
                <p class="text-muted mb-1">
                  Đặt ngày {{ formatDate(order.ngayTao) }}
                </p>
                <p class="text-muted">
                  {{ order.danhSachSanPham.length }} sản phẩm
                </p>
              </div>

              <div class="text-end d-flex flex-column justify-content-between">
                <p class="fw-bold fs-5 text-dark mt-auto">
                  {{ formatCurrency(order.tongTienSauGiam) }}
                </p>
              </div>
            </div>
          </div>
          <div
            class="card-footer d-flex justify-content-between align-items-center bg-light rounded-bottom-4"
          >
            <div class="d-flex overflow-auto">
              <img
                v-for="item in order.danhSachSanPham"
                :key="item.maSanPham"
                :src="getImageSrc(item.duongDanHinhAnh || defaultImg)"
                class="rounded me-2 border"
                style="width: 60px; height: 60px; object-fit: cover"
              />
            </div>
            <button class="btn btn-link text-primary">
              Xem chi tiết <i class="fas fa-chevron-right"></i>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Popup -->
    <div
      v-if="selectedOrder"
      class="position-fixed top-0 start-0 w-100 h-100 bg-dark bg-opacity-50 d-flex align-items-center justify-content-center"
      style="z-index: 1050"
      @click.self="selectedOrder = null"
    >
      <div
        class="bg-white rounded shadow p-4"
        style="
          width: 90%;
          max-width: 800px;
          max-height: 90vh;
          animation: fadeIn 0.3s;
          position: relative;
          display: flex;
          flex-direction: column;
        "
      >
        <!-- Đóng -->
        <button
          type="button"
          class="btn-close position-absolute top-0 end-0 m-3"
          @click="selectedOrder = null"
        ></button>

        <!-- Header -->
        <div class="d-flex justify-content-between align-items-center mb-3">
          <h4 class="fw-bold">Order #{{ selectedOrder.maDonHang }}</h4>
          <span
            :class="[
              'badge px-3 py-2 rounded-pill',
              getStatusClass(selectedOrder.trangThai),
            ]"
          >
            {{ getTrangThaiLabel(selectedOrder.trangThai) }}
          </span>
        </div>

        <p class="text-muted mb-4">
          Đặt ngày {{ formatDate(selectedOrder.ngayTao) }}
        </p>

        <!-- Danh sách sản phẩm -->
        <div class="flex-grow-1 overflow-y-auto" style="max-height: 300px">
          <div
            v-for="item in selectedOrder.danhSachSanPham"
            :key="item.maSanPham"
            class="d-flex align-items-center border-bottom py-3"
          >
            <img
              :src="getImageSrc(item.duongDanHinhAnh || defaultImg)"
              class="me-3 rounded"
              style="width: 60px; height: 60px; object-fit: cover"
            />
            <div class="flex-grow-1">
              <p class="fw-semibold mb-1">{{ item.tenSanPham }}</p>
              <small class="text-muted d-block"
                >Số lượng: {{ item.soLuong }}</small
              >
            </div>
            <div class="text-end fw-bold">
              {{ formatCurrency(item.giaBan * item.soLuong) }}
            </div>
          </div>
        </div>

        <!-- Giao hàng + Thanh toán -->
        <div class="row mt-4">
          <div class="col-md-8 border-end">
            <div class="d-flex justify-content-between align-items-start">
              <div>
                <h6 class="fw-bold text-muted mb-2">Địa Chỉ Giao Hàng</h6>
                <p class="mb-0">{{ selectedOrder.diaChiGiaoHang }}</p>
              </div>

              <!-- Chỉ hiện nút sửa khi Chờ xử lý -->
              <button
                v-if="selectedOrder.trangThai === 'ChoXuLy'"
                type="button"
                class="btn btn-sm btn-outline-primary ms-3"
                title="Chỉnh sửa địa chỉ"
                @click="openEditAddress(selectedOrder)"
              >
                <i class="fas fa-pen"></i>
              </button>
            </div>
          </div>

          <div class="col-md-4">
            <h6 class="fw-bold text-muted mb-2">Phương Thức Thanh Toán</h6>
            <div
              v-if="selectedOrder.phuongThucThanhToan === 'card'"
              class="d-flex align-items-center"
            >
              <img
                src="https://cdn-icons-png.flaticon.com/512/196/196578.png"
                style="width: 30px"
                class="me-2"
              />
              <div>
                <small>Visa ending in 1234</small><br />
                <small>Expires 03/25</small>
              </div>
            </div>
            <div v-else>
              <small>{{
                getPaymentText(selectedOrder.phuongThucThanhToan)
              }}</small>
            </div>
          </div>
        </div>

        <!-- Tổng cộng -->
        <div class="mt-4 border-top pt-3">
          <div class="d-flex justify-content-between align-items-center mb-2">
            <span>Tổng tiền trước giảm</span>
            <span class="fw-semibold">{{
              formatCurrency(selectedOrder.tongTienTruocGiam)
            }}</span>
          </div>
          <div
            class="d-flex justify-content-between align-items-center mb-2 text-danger"
          >
            <span>Giảm giá</span>
            <span>-{{ formatCurrency(selectedOrder.soTienGiam) }}</span>
          </div>
          <div
            class="d-flex justify-content-between align-items-center border-top pt-2"
          >
            <span class="fw-semibold">Tổng cộng</span>
            <span class="fw-bold text-primary fs-5">{{
              formatCurrency(selectedOrder.tongTienSauGiam)
            }}</span>
          </div>
        </div>

        <!-- Nút -->
        <button class="btn btn-primary w-100 mt-3">Theo dõi đơn hàng</button>

        <button
          v-if="
            selectedOrder.trangThai === 'ChoXuLy' ||
            selectedOrder.trangThai === 'ChoThanhToan'
          "
          class="btn btn-outline-danger w-100 mt-2"
          @click="huyDonHang(selectedOrder)"
        >
          Hủy đơn hàng
        </button>
      </div>
    </div>
    <!-- End Popup -->

    <!-- Popup sửa địa chỉ -->
    <div
      v-if="showAddressModal"
      class="position-fixed top-0 start-0 w-100 h-100 bg-dark bg-opacity-50 d-flex align-items-center justify-content-center"
      style="z-index: 1060"
      @click.self="closeAddressModal"
    >
      <div
        class="bg-white rounded shadow p-4"
        style="width: 95%; max-width: 900px; max-height: 92vh; overflow: auto"
      >
        <div class="d-flex justify-content-between align-items-start mb-3">
          <div>
            <h5 class="fw-bold mb-1">Chỉnh sửa địa chỉ giao hàng</h5>
            <small class="text-muted"
              >Đơn hàng #{{ addressForm.orderId }}</small
            >
          </div>
          <button
            type="button"
            class="btn-close"
            @click="closeAddressModal"
          ></button>
        </div>

        <!-- Địa chỉ cũ -->
        <div class="mb-3">
          <label class="form-label fw-semibold">Địa chỉ hiện tại</label>
          <div class="form-control bg-light" style="white-space: pre-wrap">
            {{ addressForm.oldFull }}
          </div>
        </div>

        <!-- Cách nhập -->
        <div class="mb-3">
          <label class="form-label fw-semibold">Phương thức nhập địa chỉ</label>
          <div class="form-check">
            <input
              class="form-check-input"
              type="radio"
              id="addr_structured"
              value="structured"
              v-model="addressInputMethod"
            />
            <label class="form-check-label" for="addr_structured"
              >Nhập theo cấu trúc (Tỉnh/Quận/Phường + Chi tiết)</label
            >
          </div>
          <div class="form-check">
            <input
              class="form-check-input"
              type="radio"
              id="addr_manual"
              value="manual"
              v-model="addressInputMethod"
            />
            <label class="form-check-label" for="addr_manual"
              >Nhập thủ công (dán toàn bộ địa chỉ)</label
            >
          </div>
        </div>

        <!-- Structured -->
        <div v-if="addressInputMethod === 'structured'">
          <div class="row g-3">
            <div class="col-md-4">
              <label class="form-label">Tỉnh/Thành</label>
              <v-select
                :options="provinces"
                label="name"
                :reduce="(p) => p.code"
                v-model="addressForm.province"
                placeholder="Chọn tỉnh/thành"
                clearable
                searchable
                class="v-select"
              />
            </div>
            <div class="col-md-4">
              <label class="form-label">Quận/Huyện</label>
              <v-select
                :options="districts"
                label="name"
                :reduce="(d) => d.code"
                v-model="addressForm.district"
                placeholder="Chọn quận/huyện"
                :disabled="!districts.length"
                clearable
                searchable
                class="v-select"
              />
            </div>
            <div class="col-md-4">
              <label class="form-label">Phường/Xã</label>
              <v-select
                :options="wards"
                label="name"
                :reduce="(w) => w.code"
                v-model="addressForm.ward"
                placeholder="Chọn phường/xã"
                :disabled="!wards.length"
                clearable
                searchable
                class="v-select"
              />
            </div>
          </div>

          <div class="mt-3">
            <label class="form-label">Địa chỉ chi tiết</label>
            <input
              type="text"
              class="form-control"
              v-model="addressForm.detail"
              placeholder="Số nhà, tên đường..."
            />
          </div>

          <div class="mt-3">
            <label class="form-label">Xem trước địa chỉ mới</label>
            <div class="input-group">
              <input
                type="text"
                class="form-control bg-light"
                :value="previewFullAddress"
                readonly
              />
              <button
                type="button"
                class="btn btn-outline-secondary"
                @click="copyPreview"
              >
                Sao chép
              </button>
            </div>
          </div>

          <div class="mt-2">
            <button
              type="button"
              class="btn btn-sm btn-outline-info"
              @click="goToAddressKit"
            >
              Chuẩn hóa địa chỉ
            </button>
          </div>
        </div>

        <!-- Manual -->
        <div v-else>
          <label class="form-label">Nhập toàn bộ địa chỉ mới</label>
          <textarea
            class="form-control"
            rows="3"
            v-model="addressForm.manual"
            placeholder="VD: 123 Lý Thường Kiệt, P.7, Q.10, TP.HCM"
          ></textarea>
        </div>

        <div class="d-flex gap-2 mt-4">
          <button class="btn btn-primary" @click="saveAddressUpdate">
            Lưu thay đổi
          </button>
          <button class="btn btn-outline-secondary" @click="closeAddressModal">
            Hủy
          </button>
        </div>
      </div>
    </div>
    <!-- End Popup sửa địa chỉ -->
  </div>
</template>

<script>
import { RouterLink } from "vue-router";
import { ref } from "vue";
import { api } from "../../services/api"; // chỉnh path nếu khác
import Swal from "sweetalert2";
import vSelect from "vue3-select";
import "vue3-select/dist/vue3-select.css";

export default {
  components: { vSelect },
  data() {
    return {
      orders: [],
      selectedOrder: null,
      searchText: "",
      defaultImg: "https://via.placeholder.com/120x120?text=No+Image",
      API_BASE: import.meta.env.VITE_IMAGE_BASE_URL || "http://localhost:8080",
      currentStatus: "",
      newAddress: "", // địa chỉ mới
      showAddressModal: false,
      addressInputMethod: "structured", // 'structured' | 'manual'
      addressForm: {
        orderId: "",
        oldFull: "",
        province: "",
        district: "",
        ward: "",
        detail: "",
        manual: "",
      },
      provinces: [],
      districts: [],
      wards: [],
    };
  },
  computed: {
    filteredOrders() {
      return this.orders.filter((order) =>
        order.maDonHang.toLowerCase().includes(this.searchText.toLowerCase())
      );
    },
  },

  computed: {
    filteredOrders() {
      return this.orders.filter((order) =>
        order.maDonHang.toLowerCase().includes(this.searchText.toLowerCase())
      );
    },
    previewFullAddress() {
      const p = this.provinces.find(
        (x) => x.code === this.addressForm.province
      );
      const d = this.districts.find(
        (x) => x.code === this.addressForm.district
      );
      const w = this.wards.find((x) => x.code === this.addressForm.ward);
      return [this.addressForm.detail, w?.name, d?.name, p?.name]
        .filter(Boolean)
        .join(", ");
    },
  },

  methods: {
    showOrder(order) {
      this.selectedOrder = order;
    },

    getTrangThaiLabel(status) {
      const map = {
        ChoXuLy: "Chờ xử lý",
        ChoThanhToan: "Chờ thanh toán",
        DangVanChuyen: "Đang vận chuyển",
        DaGiao: "Đã giao",
        DaHuy: "Đã hủy",
        "Đã Thanh Toán - Đang vận chuyển": "Đã Thanh Toán - Đang vận chuyển", // nếu cần giữ nguyên
      };
      return map[status] || status;
    },

    async openEditAddress(order) {
      this.addressForm = {
        orderId: order.maDonHang,
        oldFull: order.diaChiGiaoHang || "",
        province: "",
        district: "",
        ward: "",
        detail: "",
        manual: "",
      };
      this.addressInputMethod = "structured";
      this.showAddressModal = true;

      // load provinces nếu chưa có
      if (!this.provinces.length) {
        try {
          const resProvinces = await api.get("/public/dia-chi");
          this.provinces = resProvinces; // theo API wrapper của bạn
        } catch (e) {
          console.error("Lỗi lấy tỉnh/thành:", e);
        }
      }
    },

    closeAddressModal() {
      this.showAddressModal = false;
    },

    copyPreview() {
      if (!this.previewFullAddress) return;
      navigator.clipboard
        .writeText(this.previewFullAddress)
        .then(() => Swal.fire("Đã sao chép", "Địa chỉ đã sao chép", "success"))
        .catch(() => Swal.fire("Lỗi", "Không thể sao chép", "error"));
    },

    goToAddressKit() {
      Swal.fire({
        title: "Mở công cụ chuẩn hóa địa chỉ?",
        icon: "info",
        showCancelButton: true,
        confirmButtonText: "Mở trang",
        cancelButtonText: "Hủy",
      }).then((r) => {
        if (r.isConfirmed) {
          window.open(
            "https://tracuusapnhap.vn/chuyen-doi-dia-chi/#tab_chuyen-doi-hang-loat",
            "_blank"
          );
        }
      });
    },

    async saveAddressUpdate() {
      let newFull = "";

      if (this.addressInputMethod === "structured") {
        newFull = this.previewFullAddress.trim();
        if (!newFull) {
          return Swal.fire(
            "Lỗi",
            "Vui lòng nhập đủ tỉnh/quận/phường và địa chỉ chi tiết",
            "warning"
          );
        }
      } else {
        newFull = (this.addressForm.manual || "").trim();
        if (!newFull) {
          return Swal.fire("Lỗi", "Vui lòng nhập địa chỉ mới", "warning");
        }
      }

      if (newFull === (this.addressForm.oldFull || "").trim()) {
        return Swal.fire("Lưu ý", "Địa chỉ mới trùng địa chỉ cũ", "info");
      }

      try {
        await api.put(`/don-hang/${this.addressForm.orderId}/dia-chi`, {
          diaChiGiaoHang: newFull,
        });

        // cập nhật vào UI
        if (
          this.selectedOrder &&
          this.selectedOrder.maDonHang === this.addressForm.orderId
        ) {
          this.selectedOrder.diaChiGiaoHang = newFull;
        }
        const idx = this.orders.findIndex(
          (o) => o.maDonHang === this.addressForm.orderId
        );
        if (idx !== -1) this.orders[idx].diaChiGiaoHang = newFull;

        this.showAddressModal = false;
        Swal.fire("Thành công", "Đã cập nhật địa chỉ giao hàng.", "success");
      } catch (err) {
        console.error("🔥 Lỗi cập nhật địa chỉ:", err);
        Swal.fire("Lỗi", "Không thể cập nhật địa chỉ giao hàng.", "error");
      }
    },

    getStatusClass(status) {
      switch (status) {
        case "DaGiao":
          return "bg-success text-white";
        case "DaHuy":
          return "bg-danger text-white";
        case "ChoXuLy":
          return "bg-warning text-dark";
        case "ChoThanhToan":
          return "bg-info text-white";
        case "DangVanChuyen":
          return "bg-primary text-white";
        case "Đã Thanh Toán - Đang vận chuyển":
          return "bg-primary text-white";
        default:
          return "bg-secondary text-white";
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
        case "cod":
          return "Thanh toán khi nhận hàng";
        case "bank":
          return "Chuyển khoản ngân hàng";
        case "ewallet":
          return "Ví điện tử";
        case "card":
          return "Thẻ tín dụng/ghi nợ";
        default:
          return code;
      }
    },

    async fetchOrders() {
      try {
        let res = await api.get("/don-hang/khach-hang/tat-ca");

        // Lọc theo 3 tháng gần đây
        if (this.currentStatus === "Past3Months") {
          const now = new Date();
          const threeMonthsAgo = new Date();
          threeMonthsAgo.setMonth(now.getMonth() - 3);
          res = res.filter(
            (order) => new Date(order.ngayTao) >= threeMonthsAgo
          );
        }
        // Lọc theo danh sách trạng thái (tổ hợp)
        else if (Array.isArray(this.currentStatus)) {
          res = res.filter((order) =>
            this.currentStatus.includes(order.trangThai)
          );
        }
        // Lọc theo 1 trạng thái cụ thể
        else if (this.currentStatus && typeof this.currentStatus === "string") {
          res = res.filter((order) => order.trangThai === this.currentStatus);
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
        cancelButtonText: "Không",
      });

      if (confirm.isConfirmed) {
        try {
          // Chỉ gửi trường cần thiết
          await api.put(`/don-hang/${donHang.maDonHang}/trang-thai`, {
            trangThai: "DaHuy",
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
            await Swal.fire(
              "Đã hủy!",
              "Đơn hàng đã được hủy (có cảnh báo từ hệ thống).",
              "warning"
            );
            this.fetchOrders();
          } else {
            // Lỗi thật sự
            Swal.fire("Lỗi", "Không thể hủy đơn hàng.", "error");
          }
        }
      }
    },
  },
  mounted() {
    this.fetchOrders();
  },
  watch: {
    async "addressForm.province"(val) {
      if (!val) {
        this.districts = [];
        this.wards = [];
        this.addressForm.district = "";
        this.addressForm.ward = "";
        return;
      }
      try {
        const data = await api.get(`/public/dia-chi/${val}`);
        this.districts = data.districts || [];
        this.wards = [];
        this.addressForm.district = "";
        this.addressForm.ward = "";
      } catch (e) {
        console.error("Lỗi lấy quận/huyện:", e);
      }
    },
    async "addressForm.district"(val) {
      if (!val) {
        this.wards = [];
        this.addressForm.ward = "";
        return;
      }
      try {
        const data = await api.get(`/public/dia-chi/district/${val}`);
        this.wards = data.wards || [];
        this.addressForm.ward = "";
      } catch (e) {
        console.error("Lỗi lấy phường/xã:", e);
      }
    },
  },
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
