<template>
  <div class="container py-5">
    <h2 class="mb-4 text-center">Thanh toán đơn hàng</h2>

    <!-- Chọn kiểu nhập địa chỉ -->
    <div class="mb-3">
      <label class="form-label">Kiểu nhập địa chỉ</label>
      <select v-model="diaChiMode" class="form-select">
        <option value="chon">Nhập địa chỉ</option>
        <option value="nhap">Nhập địa chỉ theo danh sách chuẩn hóa mới VIỆT NAM</option>
      </select>
    </div>

    <!-- Link mở chuẩn hóa -->
    <div v-if="diaChiMode === 'chon'" class="mb-3">
      <button class="btn btn-outline-info" @click="moTrangChuanHoa">
        Mở trang chuẩn hóa địa chỉ
      </button>
    </div>

    <!-- Địa chỉ bằng select box -->
    <div v-if="diaChiMode === 'chon'" class="mb-3 row">
      <div class="col-md-4">
        <label class="form-label">Tỉnh / Thành phố</label>
        <select v-model="selectedTinh" @change="fetchHuyen" class="form-select">
          <option disabled value="">-- Chọn tỉnh --</option>
          <option v-for="t in dsTinh" :key="t.code" :value="t">{{ t.name }}</option>
        </select>
      </div>

      <div class="col-md-4">
        <label class="form-label">Quận / Huyện</label>
        <select v-model="selectedHuyen" @change="fetchXa" class="form-select" :disabled="!selectedTinh">
          <option disabled value="">-- Chọn huyện --</option>
          <option v-for="h in dsHuyen" :key="h.code" :value="h">{{ h.name }}</option>
        </select>
      </div>

      <div class="col-md-4">
        <label class="form-label">Phường / Xã</label>
        <select v-model="selectedXa" class="form-select" :disabled="!selectedHuyen">
          <option disabled value="">-- Chọn xã --</option>
          <option v-for="x in dsXa" :key="x.code" :value="x">{{ x.name }}</option>
        </select>
      </div>
    </div>

    <!-- Nhập tay địa chỉ -->
    <div class="mb-3" v-if="diaChiMode === 'nhap'">
      <label class="form-label">Coppy địa chỉ từ trang sau khi convert vào ô dưới đây</label>
      <input v-model="diaChi" type="text" class="form-control" placeholder="Ví dụ: 123 Nguyễn Văn Cừ, P. Bách Khoa, Hai Bà Trưng, Hà Nội" />
    </div>

    <!-- Số nhà tên đường -->
    <div class="mb-3" v-if="diaChiMode === 'chon'">
      <label class="form-label">Số nhà, tên đường</label>
      <input v-model="diaChiCuThe" type="text" class="form-control" placeholder="Ví dụ: 123 Nguyễn Văn Cừ" />
    </div>

    <!-- Địa chỉ hiển thị -->
    <div class="mb-3" v-if="diaChiMode === 'chon'">
      <label class="form-label">Địa chỉ giao hàng đầy đủ</label>
      <div class="input-group">
        <input type="text" class="form-control" :value="diaChiGop" readonly />
        <button class="btn btn-outline-secondary" @click="copyToClipboard(diaChiGop)">
          Sao chép
        </button>
      </div>
    </div>

    <!-- Phương thức thanh toán -->
    <div class="mb-3">
      <label class="form-label">Phương thức thanh toán</label>
      <select v-model="phuongThuc" class="form-select">
        <option disabled value="">-- Chọn phương thức --</option>
        <option value="Vietcombank">Chuyển khoản Vietcombank</option>
        <option value="Momo">Ví Momo</option>
      </select>
    </div>

    <!-- Nút tạo QR -->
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
      <p>
        <strong>Nội dung:</strong>
        <span @click="copyToClipboard(qrInfo.noiDung)" style="cursor: pointer; color: #0d6efd;" title="Click để sao chép">
          {{ qrInfo.noiDung }}
        </span>
      </p>
      <p><strong>Số tiền:</strong> {{ qrInfo.tongTien?.toLocaleString() }} ₫</p>

      <img :src="qrInfo.qrImage" alt="QR code" class="img-thumbnail mt-3" style="max-width: 300px;" />

      <button class="btn btn-success mt-3" @click="xacNhanChuyenKhoan">
        Tôi đã chuyển khoản
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from "vue";
import { api } from "@/services/api";
import Swal from "sweetalert2";

// Địa chỉ
const dsTinh = ref([]);
const dsHuyen = ref([]);
const dsXa = ref([]);
const selectedTinh = ref("");
const selectedHuyen = ref("");
const selectedXa = ref("");
const diaChiCuThe = ref("");
const diaChiMode = ref("chon");
const diaChi = ref(""); // dùng khi chọn "nhap"

const diaChiGop = computed(() => {
  if (diaChiMode.value === "chon") {
    if (diaChiCuThe.value && selectedXa.value && selectedHuyen.value && selectedTinh.value) {
      return `${diaChiCuThe.value}, ${selectedXa.value.name}, ${selectedHuyen.value.name}, ${selectedTinh.value.name}`;
    }
    return "";
  } else {
    return diaChi.value;
  }
});

const phuongThuc = ref("");
const loading = ref(false);
const qrInfo = ref(null);
const maDonHang = ref("");

// API địa chỉ
const fetchTinh = async () => {
  const res = await fetch("https://provinces.open-api.vn/api/?depth=1");
  dsTinh.value = await res.json();
};

const fetchHuyen = async () => {
  selectedHuyen.value = "";
  selectedXa.value = "";
  dsXa.value = [];
  const res = await fetch(`https://provinces.open-api.vn/api/p/${selectedTinh.value.code}?depth=2`);
  dsHuyen.value = (await res.json()).districts || [];
};

const fetchXa = async () => {
  selectedXa.value = "";
  const res = await fetch(`https://provinces.open-api.vn/api/d/${selectedHuyen.value.code}?depth=2`);
  dsXa.value = (await res.json()).wards || [];
};

// Mở trang chuẩn hóa
const moTrangChuanHoa = async () => {
  const confirm = await Swal.fire({
    title: "Xác nhận mở trang mới?",
    text: "Bạn sẽ được chuyển đến trang chuẩn hóa địa chỉ https://address-converter.io.vn",
    icon: "info",
    showCancelButton: true,
    confirmButtonText: "Mở trang",
    cancelButtonText: "Huỷ",
  });
  if (confirm.isConfirmed) {
    window.open("https://address-converter.io.vn", "_blank");
  }
};

// Sao chép
const copyToClipboard = (text) => {
  navigator.clipboard.writeText(text);
  Swal.fire({
    toast: true,
    position: "top-end",
    icon: "success",
    title: "Đã sao chép",
    showConfirmButton: false,
    timer: 1500,
  });
};

// QR
const handleHienThiQR = async () => {
  if (!diaChiGop.value || !phuongThuc.value) {
    return Swal.fire("Vui lòng nhập địa chỉ và chọn phương thức", "", "warning");
  }

  try {
    loading.value = true;
    const res = await api.get("/don-hang/tong-tien");
    const { tongTien, noiDungChuyenKhoan } = res;

    const noiDung = noiDungChuyenKhoan.replace("_tamthoi", "");

    const bank = {
      Vietcombank: {
        soTaiKhoan: "1039396069",
        nganHang: "VCB - VIETCOMBANK",
        tenNguoiNhan: "NGUYEN QUANG HAU",
        bankCode: "VCB",
      },
      Momo: {
        soTaiKhoan: "99MM24165M55157419",
        nganHang: "BV Bank (MOMO)",
        tenNguoiNhan: "MOMO_NGUYEN QUANG HAU",
        bankCode: "VCCB",
      },
    };

    const info = bank[phuongThuc.value];

    qrInfo.value = {
      ...info,
      noiDung,
      tongTien,
      qrImage: `https://img.vietqr.io/image/${info.bankCode}-${info.soTaiKhoan}-compact.png?amount=${tongTien}&addInfo=${encodeURIComponent(
        noiDung
      )}`,
    };
  } catch (e) {
    Swal.fire("Lỗi", "Không thể tạo QR", "error");
  } finally {
    loading.value = false;
  }
};

// Xác nhận
const xacNhanChuyenKhoan = async () => {
  const confirm = await Swal.fire({
    icon: "question",
    title: "Xác nhận đã chuyển khoản?",
    text: "Bạn chắc chắn đã thực hiện thanh toán đúng thông tin?",
    showCancelButton: true,
    confirmButtonText: "Đã chuyển",
    cancelButtonText: "Chưa",
  });

  if (!confirm.isConfirmed) return;

  try {
    loading.value = true;
    const res = await api.post("/don-hang/thanh-toan", {
      diaChiGiaoHang: diaChiGop.value,
      phuongThucThanhToan: phuongThuc.value,
    });
    maDonHang.value = res.maDonHang;

    await api.post(`/don-hang/xac-nhan-da-chuyen-khoan?maDonHang=${maDonHang.value}`);

    await Swal.fire("Thành công", "Đơn hàng đã được ghi nhận", "success");
    window.location.href = "/";
  } catch (e) {
    Swal.fire("Lỗi", e?.response?.data?.message || "Không thể xác nhận", "error");
  } finally {
    loading.value = false;
  }
};

fetchTinh();
</script>
