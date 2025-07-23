<template>
  <div class="container my-5">
    <!-- Header -->
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="fw-bold">Thanh toán</h1>
      <div class="d-none d-md-flex align-items-center text-muted">
        <span>Giỏ hàng</span>
        <i class="fas fa-chevron-right mx-2"></i>
        <span class="text-primary fw-medium">Thông tin</span>
        <i class="fas fa-chevron-right mx-2"></i>
        <span>Vận chuyển</span>
        <i class="fas fa-chevron-right mx-2"></i>
        <span>Thanh toán</span>
      </div>
    </div>

    <div class="row">
      <!-- Form -->
      <div class="col-lg-8 mb-4">
        <form @submit.prevent="submitOrder">
          <!-- Thông tin giao hàng -->
          <div class="card mb-4">
            <div class="card-body">
              <h5 class="card-title fw-bold">Thông tin giao hàng</h5>

              <div class="row">
                <div class="col-md-6 mb-3">
                  <label class="form-label">Họ và tên *</label>
                  <input type="text" class="form-control" v-model="form.fullName" required />
                </div>
                <div class="col-md-6 mb-3">
                  <label class="form-label">Số điện thoại *</label>
                  <input type="tel" class="form-control" v-model="form.phone" required pattern="(0|\\+84)[0-9]{9}"
                    placeholder="VD: 0912345678" />
                </div>
              </div>

              <div class="mb-3">
                <label class="form-label">Email</label>
                <input type="email" class="form-control" v-model="form.email" />
              </div>

              <!-- Phương thức nhập địa chỉ -->
              <div class="mb-3">
                <div class="d-flex justify-content-between align-items-center">
                  <label class="form-label fw-bold mb-0">Phương thức nhập địa chỉ</label>
                  <button type="button" class="btn btn-sm btn-outline-info" @click="goToAddressKit"
                    title="Mở công cụ chuẩn hóa địa chỉ">
                    Chuẩn hóa địa chỉ
                  </button>
                </div>

                <!-- Chọn phương thức nhập -->
                <div class="form-check mt-2">
                  <input class="form-check-input" type="radio" id="structured" value="structured"
                    v-model="addressInputMethod" />
                  <label class="form-check-label" for="structured">Nhập địa chỉ</label>
                </div>
                <div class="form-check">
                  <input class="form-check-input" type="radio" id="manual" value="manual"
                    v-model="addressInputMethod" />
                  <label class="form-check-label" for="manual">Nhập địa chỉ theo danh sách 34 tỉnh thành (VN)</label>
                </div>

                <!-- Hiển thị địa chỉ và nút sao chép (chỉ với structured) -->
                <div class="mt-3" v-if="addressInputMethod === 'structured'">
                  <label class="form-label">Địa chỉ hiện tại</label>
                  <div class="input-group">
                    <input type="text" class="form-control bg-light" :value="getFullAddress()" readonly />
                    <button class="btn btn-outline-secondary" type="button" @click="copyFullAddress">
                      Sao chép
                    </button>
                  </div>
                </div>
              </div>

              <!-- Nhập theo cấu trúc -->
              <div v-if="addressInputMethod === 'structured'">
                <div class="row mb-3">
                  <div class="col-md-4">
                    <label class="form-label">Tỉnh/Thành phố</label>
                    <v-select v-model="form.province" :options="provinces" label="name" :reduce="p => p.code"
                      :search="customSearch" placeholder="Chọn tỉnh/thành" clearable searchable class="v-select"
                      :class="{ 'is-invalid': submitAttempted && !form.province }">
                      <template #no-options><span>Không tìm thấy kết quả</span></template>
                      <template #no-results><span>Không tìm thấy kết quả</span></template>
                    </v-select>
                  </div>
                  <div class="col-md-4">
                    <label class="form-label">Quận/Huyện</label>
                    <v-select v-model="form.district" :options="districts" label="name" :reduce="d => d.code"
                      :search="customSearch" placeholder="Chọn quận/huyện" :disabled="!districts.length" clearable
                      searchable class="v-select" :class="{ 'is-invalid': submitAttempted && !form.district }">
                      <template #no-options><span>Không tìm thấy kết quả</span></template>
                      <template #no-results><span>Không tìm thấy kết quả</span></template>
                    </v-select>
                  </div>
                  <div class="col-md-4">
                    <label class="form-label">Phường/Xã</label>
                    <v-select v-model="form.ward" :options="wards" label="name" :reduce="w => w.code"
                      :search="customSearch" placeholder="Chọn phường/xã" :disabled="!wards.length" clearable searchable
                      class="v-select" :class="{ 'is-invalid': submitAttempted && !form.ward }">
                      <template #no-options><span>Không tìm thấy kết quả</span></template>
                      <template #no-results><span>Không tìm thấy kết quả</span></template>
                    </v-select>
                  </div>
                </div>

                <div class="mb-3">
                  <label class="form-label">Địa chỉ chi tiết *</label>
                  <input type="text" class="form-control" v-model="form.diaChiGiaoHang" placeholder="Số nhà, tên đường"
                    required />
                </div>
              </div>

              <!-- Nhập địa chỉ thủ công -->
              <div v-if="addressInputMethod === 'manual'" class="mb-3">
                <label class="form-label">Nhập địa chỉ đã coppy từ trang chuẩn hóa</label>
                <textarea class="form-control" v-model="form.diaChiThuCong" rows="3"
                  placeholder="Nhập toàn bộ địa chỉ..."></textarea>
              </div>

              <div class="mb-3">
                <label class="form-label">Ghi chú thêm</label>
                <textarea class="form-control" rows="2" v-model="form.note"></textarea>
              </div>

              <div class="form-check mb-0">
                <input class="form-check-input" type="checkbox" v-model="form.saveInfo" id="saveInfo" />
                <label class="form-check-label" for="saveInfo">Lưu thông tin cho lần sau</label>
              </div>
            </div>
          </div>

          <!-- Phương thức vận chuyển -->
          <div class="card mb-4">
            <div class="card-body">
              <h5 class="card-title fw-bold">Phương thức vận chuyển</h5>

              <div class="form-check">
                <input class="form-check-input" type="radio" value="standard" v-model="form.shippingMethod" checked
                  id="standard" />
                <label class="form-check-label" for="standard">Giao hàng tiêu chuẩn (3-5 ngày) - Miễn phí</label>
              </div>

              <div class="form-check">
                <input class="form-check-input" type="radio" value="express" v-model="form.shippingMethod"
                  id="express" />
                <label class="form-check-label" for="express">Giao hàng nhanh (1 ngày) - 50.000₫</label>
              </div>
            </div>
          </div>

          <!-- Phương thức thanh toán -->
          <div class="card mb-4">
            <div class="card-body">
              <h5 class="card-title fw-bold">Phương thức thanh toán</h5>

              <div class="form-check mb-2">
                <input class="form-check-input" type="radio" value="cod" v-model="form.phuongThucThanhToan" checked id="cod" />
                <label class="form-check-label" for="cod">Thanh toán khi nhận hàng (COD)</label>
              </div>

              <div class="form-check mb-2">
                <input class="form-check-input" type="radio" value="bank" v-model="form.phuongThucThanhToan" id="bank" />
                <label class="form-check-label" for="bank">Chuyển khoản ngân hàng</label>
              </div>

              <div class="form-check mb-2">
                <input class="form-check-input" type="radio" value="ewallet" v-model="form.phuongThucThanhToan" id="ewallet" />
                <label class="form-check-label" for="ewallet">Ví điện tử (Momo, ZaloPay,...)</label>
              </div>

              <div class="form-check">
                <input class="form-check-input" type="radio" value="card" v-model="form.phuongThucThanhToan" id="card" />
                <label class="form-check-label" for="card">Thẻ tín dụng/ghi nợ (Visa, MasterCard,...)</label>
              </div>
            </div>
          </div>

          <div class="d-flex gap-3">
            <button type="submit" class="btn btn-primary w-100">Đặt hàng</button>
            <button type="button" class="btn btn-outline-secondary w-100" @click="goBack">Quay lại giỏ hàng</button>
          </div>
        </form>
      </div>

      <!-- Tóm tắt -->
      <div class="col-lg-4">
        <div class="card sticky-top" style="top: 70px; z-index: auto;">
          <div class="card-body">
            <h5 class="card-title fw-bold">Tóm tắt đơn hàng</h5>
            <!-- Sản phẩm -->
            <div v-for="item in selectedItems" :key="item.maChiTiet" class="d-flex align-items-center mb-3">
              <img :src=getImageSrc(item.anhChinh) class="me-2 rounded" style="width: 60px; height: 60px; object-fit: cover;" />
              <div class="flex-grow-1">
                <p class="mb-0 fw-medium">{{ item.tenSanPham }}</p>
                <small class="text-muted">Số lượng: {{ item.soLuong }}</small>
              </div>
              <div class="text-end">
                <p class="mb-0">{{ (item.soLuong * (item.giaKhuyenMai || item.gia)).toLocaleString() }}₫</p>
              </div>
            </div>


            <hr />

            <div class="d-flex justify-content-between mb-2">
              <span>Tạm tính</span>
              <span>{{ subtotal.toLocaleString() }}₫</span>
            </div>
            <div class="d-flex justify-content-between mb-2">
              <span>Vận chuyển</span>
              <span v-if="form.shippingMethod === 'express'">50.000₫</span>
              <span v-else>Miễn phí</span>
            </div>
            <div v-if="discountAmount > 0" class="d-flex justify-content-between mb-2 text-success">
              <span>Giảm giá</span>
              <span>-{{ discountAmount.toLocaleString() }}₫</span>
            </div>


            <div class="mt-3 mb-3">
              <input type="text" class="form-control mb-2" placeholder="Mã giảm giá" v-model="discountCode" />
              <button type="button" class="btn btn-outline-primary w-100" @click="applyDiscount">Áp dụng</button>

              <div v-if="discountAmount > 0" class="text-success mt-2 fw-medium text-center">
                Ưu đãi được kích hoạt – Bạn được giảm 
                <span v-if="isPercentDiscount">{{ appliedDiscount?.phanTramGiam }}%</span>
                <span v-else>{{ discountAmount.toLocaleString() }}₫</span>!
              </div>

            </div>


            <hr />

            <div class="d-flex justify-content-between fw-bold">
              <span>Tổng cộng</span>
              <span>{{ total.toLocaleString() }}₫</span>
            </div>

            <p class="text-muted mt-2 small">
              <i class="fas fa-lock"></i> Thông tin của bạn được bảo mật và chỉ dùng để giao hàng.
            </p>

            <div class="bg-light rounded p-2 mt-3">
              <p class="mb-0 small">Cần hỗ trợ? Gọi <span class="fw-bold text-primary">1900 123 456</span></p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from "vue";
import { api } from "@/services/api";
import vSelect from "vue3-select";
import "vue3-select/dist/vue3-select.css";
import removeAccents from "remove-accents";
import Swal from "sweetalert2";

// --- Form giao hàng ---
const form = ref({
  fullName: "",
  phone: "",
  email: "",
  note: "",
  saveInfo: false,
  phuongThucThanhToan: "cod",
  shippingMethod: "standard",
  province: "",
  district: "",
  ward: "",
  diaChiGiaoHang: "",
  tongTien: null,
  diachiThuCong: ""
});

const provinces = ref([]);
const districts = ref([]);
const wards = ref([]);

const selectedItems = ref([]);
const subtotal = ref(0);
const discountCode = ref("");
const discountAmount = ref(0);
const submitAttempted = ref(false);
const appliedDiscount = ref(null);

const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || "http://localhost:8080";

const copyFullAddress = () => {
  const address = getFullAddress();
  navigator.clipboard.writeText(address).then(() => {
    Swal.fire({
      icon: "success",
      title: "Đã sao chép",
      text: "Địa chỉ đã được sao chép vào clipboard!",
      timer: 1500,
      showConfirmButton: false
    });
  }).catch(() => {
    Swal.fire("Lỗi", "Không thể sao chép địa chỉ!", "error");
  });
};


const goToAddressKit = () => {
  Swal.fire({
    title: 'Bạn có chắc muốn mở trang chuẩn hóa địa chỉ?',
    text: 'Bạn sẽ được chuyển hướng đến website addresskit.cas.so.',
    icon: 'info',
    showCancelButton: true,
    confirmButtonText: 'Mở trang',
    cancelButtonText: 'Hủy'
  }).then((result) => {
    if (result.isConfirmed) {
      window.open('https://addresskit.cas.so/demo-convert', '_blank');
    }
  });
};

const addressInputMethod = ref('structured'); // 'structured' hoặc 'manual'
form.value.diaChiThuCong = ''; // Địa chỉ khi nhập thủ công

// --- Custom search không dấu ---
const customSearch = (options, search) => {
  if (!search) return options;
  const normalizedSearch = removeAccents(search).toLowerCase();
  return options.filter(option => {
    const normalizedLabel = removeAccents(option.name).toLowerCase();
    return normalizedLabel.includes(normalizedSearch);
  });
};

const getImageSrc = (anhChinh) => {
  if (!anhChinh) {
    return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
  }
  const isLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
  return isLink ? anhChinh : `${API_BASE}/${anhChinh}`;
};

// --- Tải thông tin người dùng và sản phẩm đã chọn ---
onMounted(async () => {
  const user = JSON.parse(localStorage.getItem("user"));
  if (user) {
    form.value.fullName = user.username || "";
    form.value.email = user.email || "";
    form.value.phone = user.soDienThoai || "";
  }

  const resProvinces = await api.get("/public/dia-chi");
  provinces.value = resProvinces;

  const savedSelected = JSON.parse(localStorage.getItem("selectedItems") || "[]");

  if (!savedSelected.length) {
    await Swal.fire({
      icon: "warning",
      title: "Chưa chọn sản phẩm nào",
      text: "Vui lòng chọn ít nhất một sản phẩm trước khi thanh toán!",
      confirmButtonText: "Quay lại giỏ hàng"
    });
    window.location.href = "/gio-hang";
    return;
  }

  const res = await api.get(`/gio-hang`);
  const selected = res.filter(item => savedSelected.includes(item.maChiTiet) && item.soLuongConLai > 0 && !item.spDaXoa);

  if (!selected.length) {
    await Swal.fire({
      icon: "warning",
      title: "Sản phẩm không còn trong giỏ hàng",
      text: "Có thể sản phẩm đã hết hàng hoặc bị xóa!",
      confirmButtonText: "Quay lại giỏ hàng"
    });
    window.location.href = "/gio-hang";
    return;
  }

  selectedItems.value = selected;

  subtotal.value = selected.reduce(
    (sum, item) => sum + item.soLuong * (item.giaKhuyenMai || item.gia),
    0
  );
});


// --- Watch tỉnh ---
watch(() => form.value.province, async (newVal) => {
  if (newVal) {
    const data = await api.get(`/public/dia-chi/${newVal}`);
    districts.value = data.districts;
    wards.value = [];
    form.value.district = "";
    form.value.ward = "";
  }
});

// --- Watch quận ---
watch(() => form.value.district, async (newVal) => {
  if (newVal) {
    const data = await api.get(`/public/dia-chi/district/${newVal}`);
    wards.value = data.wards;
    form.value.ward = "";
  }
});

// --- Tổng tiền ---
const total = computed(() => {
  const shippingFee = form.value.shippingMethod === "express" ? 50000 : 0;
  return subtotal.value + shippingFee - discountAmount.value;
});

// --- Áp mã giảm giá ---
const isPercentDiscount = ref(false);

const applyDiscount = async () => {
  if (!discountCode.value.trim()) {
    Swal.fire("Lỗi", "Vui lòng nhập mã giảm giá!", "warning");
    return;
  }

  try {
    const res = await api.get("/don-hang/khuyen-mai/apply", {
      params: { maGiamGia: discountCode.value.trim() }
    });

    const response = res?.data ?? res; // dùng .data nếu có, fallback sang res

    const km = response;
    appliedDiscount.value = km;

    let discount = 0;

    if (km.phanTramGiam && km.phanTramGiam > 0) {
      discount = Math.round(subtotal.value * km.phanTramGiam / 100);
      isPercentDiscount.value = true;
    } else if (km.soTienGiam && km.soTienGiam > 0) {
      discount = km.soTienGiam;
      isPercentDiscount.value = false;
    }


    if (discount <= 0) {
      discountAmount.value = 0;
      Swal.fire("Lưu ý", "Mã giảm giá không có giá trị.", "info");
      return;
    }

    discountAmount.value = discount;

    Swal.fire(
      "Thành công",
      `Đã áp dụng mã "${km.maGiamGia}" giảm ${
        km.phanTramGiam && km.phanTramGiam > 0
          ? km.phanTramGiam + "%"
          : km.soTienGiam.toLocaleString() + "₫"
      }`,
      "success"
    );

  } catch (error) {
    discountAmount.value = 0;

    const msg =
      error?.response?.data?.message ||
      error?.message ||
      "Không thể áp dụng mã giảm giá!";

    Swal.fire("Lỗi", msg, "error");
  }
};



// --- Lấy địa chỉ đầy đủ ---
const getFullAddress = () => {
  if (addressInputMethod.value === 'manual') {
    return form.value.diaChiThuCong;
  }
  const provinceObj = provinces.value.find(p => p.code === form.value.province);
  const districtObj = districts.value.find(d => d.code === form.value.district);
  const wardObj = wards.value.find(w => w.code === form.value.ward);

  return [
    form.value.diaChiGiaoHang,
    wardObj?.name || '',
    districtObj?.name || '',
    provinceObj?.name || ''
  ].filter(Boolean).join(', ');

};

// --- Đặt hàng ---
const submitOrder = async () => {
  submitAttempted.value = true;

  if (!form.value.province || !form.value.district || !form.value.ward) {
    Swal.fire("Lỗi", "Vui lòng chọn đầy đủ Tỉnh/Thành, Quận/Huyện và Phường/Xã!", "warning");
    return;
  }

  try {
    const checkData = selectedItems.value.map(item => ({
      maSanPham: item.maSanPham,
      soLuong: item.soLuong
    }));

    await api.post("/don-hang/kiemtratonkho", checkData);

    const fullAddress = `${form.value.phone}, ${getFullAddress()}${form.value.note ? `, Ghi chú: ${form.value.note}` : ""}`;

    const requestPayload = {
      userInfo: {
        ...form.value,
        diaChiGiaoHang: fullAddress
      },
      items: checkData,
      tongTienTruocGiam: subtotal.value,      // Trước khi áp mã giảm giá
      soTienGiam: discountAmount.value,       // Tiền giảm
      tongTienSauGiam: total.value,      
      phuongThucThanhToan: form.value.phuongThucThanhToan
    };

    if (form.value.phuongThucThanhToan === "cod") {
      await api.post("/don-hang/tao-don-hang-cod", requestPayload);
      await Swal.fire("Thành công!", "Đặt hàng thành công với COD!", "success");
      localStorage.removeItem("selectedItems");
      window.location.href = "/khach-hang/don-hang";
    } else {
      const res = await api.post("/don-hang/tao-don-hang-payment", requestPayload);

      if (res && res.paymentUrl) {
        localStorage.removeItem("selectedItems");
        window.location.href = res.paymentUrl; // 🌟 Redirect sang PayOS
      } else {
        Swal.fire("Lỗi", "Không tạo được link thanh toán!", "error");
      }
    }
  } catch (error) {
    Swal.fire("Lỗi", error?.data?.message || "Sản phẩm đã hết hoặc không đủ số lượng!", "error");
  }
};
// --- Lấy ảnh sản phẩm ---


// --- Quay lại ---
const goBack = () => {
  window.history.back();
};

</script>




<style scoped>
.card-title {
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}
/* Nếu bạn dùng scoped, thêm ::v-deep */
.v-select:hover {
  background-color: #f1f1f162; /* Màu nền khi hover */
  color: #333;              /* Màu chữ khi hover */
  cursor: pointer;
}
.v-select {
  cursor: pointer;
}




</style>
