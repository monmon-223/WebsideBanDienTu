<template>
  <div class="container py-5">
    <h2 class="mb-4 text-center">Thanh toán đơn hàng</h2>

    <div class="mb-3">
      <label class="form-label">Địa chỉ giao hàng</label>
      <input v-model="diaChi" type="text" class="form-control" placeholder="Nhập địa chỉ nhận hàng" />
    </div>

    <div class="mb-3">
      <label class="form-label">Phương thức thanh toán</label>
      <select v-model="phuongThuc" class="form-select">
        <option disabled value="">-- Chọn phương thức --</option>
        <option value="Vietcombank">Chuyển khoản Vietcombank</option>
        <option value="Momo">Ví Momo</option>
      </select>
    </div>

    <button class="btn btn-primary" :disabled="loading || qrInfo" @click="handleHienThiQR">
      {{ loading ? 'Đang xử lý...' : 'Tạo QR thanh toán' }}
    </button>

    <!-- QR -->
    <div
      v-if="qrInfo"
      class="mt-4 border rounded p-4 bg-light d-flex flex-column align-items-center text-center"
      style="max-width: 600px; margin: auto;"
    >
      <h5 class="mb-3">Thông tin chuyển khoản:</h5>
      <p><strong>Ngân hàng:</strong> {{ qrInfo.nganHang }}</p>
      <p><strong>Số tài khoản:</strong> {{ qrInfo.soTaiKhoan }}</p>
      <p><strong>Tên người nhận:</strong> {{ qrInfo.tenNguoiNhan }}</p>
      <p><strong>Nội dung:</strong> {{ qrInfo.noiDung }}</p>
      <p><strong>Số tiền:</strong> {{ qrInfo.tongTien?.toLocaleString() }} ₫</p>

      <img
        :src="qrInfo.qrImage"
        alt="QR code"
        class="img-thumbnail mt-3"
        style="max-width: 300px;"
      />

      <button class="btn btn-success mt-3" @click="xacNhanChuyenKhoan">
        Tôi đã chuyển khoản
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { api } from "@/services/api";
import Swal from "sweetalert2";

const diaChi = ref("");
const phuongThuc = ref("");
const loading = ref(false);
const qrInfo = ref(null);
const maDonHang = ref("");
const router = useRouter();

// Bước 1: Hiển thị QR + thông tin thanh toán
const handleHienThiQR = async () => {
  if (!diaChi.value || !phuongThuc.value) {
    return Swal.fire("Vui lòng nhập đầy đủ địa chỉ và chọn phương thức", "", "warning");
  }

  try {
    loading.value = true;

    // Gọi BE để lấy tổng tiền + nội dung tạm thời
    const res = await api.get("/don-hang/tong-tien");
    const { tongTien, noiDungChuyenKhoan } = res;

    let soTaiKhoan = "";
    let nganHang = "";
    let tenNguoiNhan = "";
    let bankCode = "";

    if (phuongThuc.value === "Vietcombank") {
      soTaiKhoan = "1039396069";
      nganHang = "VCB - VIETCOMBANK";
      tenNguoiNhan = "NGUYEN QUANG HAU";
      bankCode = "VCB";
    } else if (phuongThuc.value === "Momo") {
      soTaiKhoan = "99MM24165M55157419";
      nganHang = "BV Bank (MOMO)";
      tenNguoiNhan = "MOMO_NGUYEN QUANG HAU";
      bankCode = "VCCB";
    }

    qrInfo.value = {
      soTaiKhoan,
      nganHang,
      tenNguoiNhan,
      noiDung: noiDungChuyenKhoan,
      tongTien,
      qrImage: `https://img.vietqr.io/image/${bankCode}-${soTaiKhoan}-compact.png?amount=${tongTien}&addInfo=${encodeURIComponent(
        noiDungChuyenKhoan
      )}`,
    };
  } catch (error) {
    Swal.fire("Lỗi", error?.response?.data?.message || "Không thể lấy thông tin thanh toán", "error");
  } finally {
    loading.value = false;
  }
};

// Bước 2: Khi xác nhận chuyển khoản, lưu đơn hàng vào DB
const xacNhanChuyenKhoan = async () => {
  try {
    loading.value = true;

    // 1. Gọi API tạo đơn hàng (lưu DB)
    const res = await api.post("/don-hang/thanh-toan", {
      diaChiGiaoHang: diaChi.value,
      phuongThucThanhToan: phuongThuc.value,
    });

    const data = res;
    maDonHang.value = data.maDonHang;

    // 2. Gọi API xóa giỏ hàng
    await api.post(`/don-hang/xac-nhan-da-chuyen-khoan?maDonHang=${maDonHang.value}`);

    // 3. Cập nhật QR chính xác sau khi đơn được tạo
    qrInfo.value.noiDung = data.noiDungChuyenKhoan;
    qrInfo.value.tongTien = data.tongTien;
    qrInfo.value.qrImage = `https://img.vietqr.io/image/${
      phuongThuc.value === "Vietcombank" ? "VCB" : "VCCB"
    }-${qrInfo.value.soTaiKhoan}-compact.png?amount=${data.tongTien}&addInfo=${encodeURIComponent(
      data.noiDungChuyenKhoan
    )}`;

    // 4. Hiện thông báo và reload
    await Swal.fire({
      icon: "success",
      title: "Xác nhận thành công!",
      text: "Sau khi chuyển khoản theo thông tin bên dưới, đơn hàng sẽ được admin xác nhận. Nếu muốn giao hàng nhanh vui lòng liên hệ admin để xử lý trong thời gian sớm nhất.",
      confirmButtonText: "Đóng",
    });

    window.location.href = "/";
  } catch (error) {
    Swal.fire("Lỗi", error?.response?.data?.message || "Không thể xác nhận chuyển khoản", "error");
  } finally {
    loading.value = false;
  }
};

</script>
