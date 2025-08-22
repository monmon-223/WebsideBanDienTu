<template>
  <div class="container my-5">
    <!-- Header -->
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="fw-bold">Thanh toán</h1>
      <div class="d-none d-md-flex align-items-center text-muted">
        <router-link to="/gio-hang" class="text-decoration-none text-muted">
          <i class="fas fa-shopping-cart me-1"></i><span>Giỏ hàng</span>
        </router-link>
        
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
        <form @submit.prevent="submitOrder" class="position-relative">
          <div v-if="isSubmitting"
              class="position-absolute top-0 start-0 w-100 h-100 d-flex align-items-center justify-content-center bg-white bg-opacity-75"
              style="z-index: 10;">
            <div class="text-center">
              <div class="spinner-border mb-2" role="status" aria-hidden="true"></div>
              <div class="fw-semibold">Đang xử lý đơn hàng...</div>
            </div>
          </div>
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
                <label class="form-check-label" for="bank">Chuyển khoản ngân hàng (PayOS)</label>
              </div>

              <!-- <div class="form-check mb-2">
                <input class="form-check-input" type="radio" value="ewallet" v-model="form.phuongThucThanhToan" id="ewallet" />
                <label class="form-check-label" for="ewallet">Ví điện tử VnPay</label>
              </div> -->
            </div>
          </div>

          <fieldset :disabled="isSubmitting">
            <!-- (toàn bộ các card/inputs hiện có của bạn đặt nguyên như cũ trong fieldset) -->
            <!-- ... Thông tin giao hàng / Vận chuyển / Thanh toán ... -->

            <div class="d-flex gap-3">
              <button type="submit" class="btn btn-primary w-100" :disabled="isSubmitting" :aria-busy="isSubmitting">
                <span v-if="isSubmitting" class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
                {{ isSubmitting ? 'Đang xử lý...' : 'Đặt hàng' }}
              </button>
              <button type="button" class="btn btn-outline-secondary w-100"
                      @click="goBack" :disabled="isSubmitting">
                Quay lại giỏ hàng
              </button>
            </div>
          </fieldset>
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
              <button type="button" class="btn btn-outline-primary w-100"
                      @click="applyDiscount" :disabled="isSubmitting">
                Áp dụng
              </button>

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
  diaChiThuCong: ""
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
const isPercentDiscount = ref(false);
const isSubmitting = ref(false);

const addressInputMethod = ref("structured");

const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || "http://localhost:8080";




// --- Lấy ảnh ---
const getImageSrc = (anhChinh) => {
  if (!anhChinh) {
    return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
  }
  const isLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
  return isLink ? anhChinh : `${API_BASE}/${anhChinh}`;
};

// --- Tính tổng ---
const total = computed(() => {
  const shippingFee = form.value.shippingMethod === "express" ? 50000 : 0;
  return subtotal.value + shippingFee - discountAmount.value;
});

// --- Áp dụng giảm giá ---
const applyDiscount = async () => {
  if (!discountCode.value.trim()) {
    Swal.fire("Lỗi", "Vui lòng nhập mã giảm giá!", "warning");
    return;
  }

  try {
    const res = await api.get("/don-hang/khuyen-mai/apply", {
      params: { maGiamGia: discountCode.value.trim() }
    });

    const km = res?.data ?? res;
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
    Swal.fire("Thành công", "Áp dụng mã giảm giá thành công!", "success");
  } catch (error) {
    discountAmount.value = 0;
    Swal.fire("Lỗi", error?.response?.data?.message || "Không thể áp dụng mã!", "error");
  }
};

// --- Lấy địa chỉ ---
const getFullAddress = () => {
  if (addressInputMethod.value === "manual") {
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
  ].filter(Boolean).join(", ");
};

// --- Gọi API đặt hàng ---
const submitOrder = async () => {
  if (isSubmitting.value) return;              // ⛔ chặn click khi đang xử lý
  submitAttempted.value = true;

  if (!form.value.province || !form.value.district || !form.value.ward) {
    Swal.fire("Lỗi", "Vui lòng chọn đầy đủ Tỉnh/Thành, Quận/Huyện và Phường/Xã!", "warning");
    return;
  }

  try {
    isSubmitting.value = true;                 // 🔒 khóa form + nút
    const checkData = selectedItems.value.map(item => ({
      maSanPham: item.maSanPham,
      soLuong: item.soLuong
    }));

    await api.post("/don-hang/kiemtratonkho", checkData);

    const fullAddress = `${form.value.phone}, ${getFullAddress()}${form.value.note ? `, Ghi chú: ${form.value.note}` : ""}`;

    const requestPayload = {
      userInfo: { ...form.value, diaChiGiaoHang: fullAddress },
      items: checkData,
      tongTienTruocGiam: subtotal.value,
      soTienGiam: discountAmount.value,
      tongTienSauGiam: total.value,
      phuongThucThanhToan: form.value.phuongThucThanhToan,
      maGiamGia: (discountCode.value || "").trim() || null 
    };

    if (form.value.phuongThucThanhToan === "cod") {
      await api.post("/don-hang/tao-don-hang-cod", requestPayload);
      await Swal.fire("Thành công!", "Đặt hàng thành công với COD!", "success");
      localStorage.removeItem("selectedItems");
      window.location.href = "/khach-hang/don-hang";
    } else {
      let endpoint = "/don-hang/tao-don-hang-payos";
      if (form.value.phuongThucThanhToan === "ewallet") endpoint = "/don-hang/tao-don-hang-vnpay";

      const res = await api.post(endpoint, requestPayload);
      if (res && res.paymentUrl) {
        localStorage.removeItem("selectedItems");
        window.location.href = res.paymentUrl;
      } else {
        Swal.fire("Lỗi", "Không tạo được link thanh toán!", "error");
      }
    }
  } catch (error) {
    Swal.fire("Lỗi", error?.response?.data?.message || "Không thể đặt hàng!", "error");
  } finally {
    // Nếu đã redirect thì đoạn này không chạy nữa; nếu lỗi thì mở khóa để user thử lại
    isSubmitting.value = false;                // 🔓 mở khóa
  }
};


// --- Address kit ---
const goToAddressKit = () => {
  Swal.fire({
    title: 'Bạn có chắc muốn mở trang chuẩn hóa địa chỉ?',
    text: 'Bạn sẽ được chuyển hướng đến website tracuusapnhap.vn',
    icon: 'info',
    showCancelButton: true,
    confirmButtonText: 'Mở trang',
    cancelButtonText: 'Hủy'
  }).then((result) => {
    if (result.isConfirmed) {
      window.open('https://tracuusapnhap.vn/chuyen-doi-dia-chi/#tab_chuyen-doi-hang-loat', '_blank');
    }
  });
};

const copyFullAddress = () => {
  const address = getFullAddress();
  navigator.clipboard.writeText(address).then(() => {
    Swal.fire("Đã sao chép", "Địa chỉ đã sao chép vào clipboard", "success");
  }).catch(() => {
    Swal.fire("Lỗi", "Không thể sao chép địa chỉ", "error");
  });
};

const goBack = () => window.history.back();

// --- Load dữ liệu ---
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

// --- Watch địa chỉ ---
watch(() => form.value.province, async (newVal) => {
  if (newVal) {
    const data = await api.get(`/public/dia-chi/${newVal}`);
    districts.value = data.districts;
    wards.value = [];
    form.value.district = "";
    form.value.ward = "";
  }
});

watch(() => form.value.district, async (newVal) => {
  if (newVal) {
    const data = await api.get(`/public/dia-chi/district/${newVal}`);
    wards.value = data.wards;
    form.value.ward = "";
  }
});

onMounted(() => {
  const savedKM = JSON.parse(localStorage.getItem("appliedDiscount") || "null");
  if (savedKM) {
    appliedDiscount.value = savedKM;
    discountCode.value = localStorage.getItem("discountCode") || "";

    // Nếu discountAmount là ref (không phải computed), tính lại ở đây:
    const raw = savedKM.phanTramGiam && savedKM.phanTramGiam > 0
      ? Math.round(subtotal.value * savedKM.phanTramGiam / 100)
      : (savedKM.soTienGiam || 0);

    discountAmount.value = Math.min(raw, subtotal.value);
  }
});

// (tuỳ chọn) tự cập nhật khi subtotal đổi
watch(subtotal, (v) => {
  if (!appliedDiscount.value) return;
  const km = appliedDiscount.value;
  const raw = km.phanTramGiam && km.phanTramGiam > 0
    ? Math.round(v * km.phanTramGiam / 100)
    : (km.soTienGiam || 0);
  discountAmount.value = Math.min(raw, v);
});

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