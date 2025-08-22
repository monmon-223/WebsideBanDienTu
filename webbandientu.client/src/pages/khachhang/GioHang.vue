<template>
  <div class="container my-5">
    <div class="row">
      <!-- Giỏ hàng -->
      <div class="col-lg-8">
        <div class="cart-container p-4 bg-white rounded-3 shadow-sm">
          <div class="cart-header d-flex justify-content-between align-items-center mb-3">
            <h3 class="fw-bold">Giỏ hàng của bạn</h3>
            <span>{{ cartCount }} sản phẩm</span>
          </div>

          <div v-if="cart.length === 0" class="empty-cart-container">
            <h4>Giỏ hàng trống!</h4>
            <p>Hãy thêm sản phẩm để tiếp tục mua sắm nhé ♥</p>
          </div>

          <div v-else>
            <div class="d-flex align-items-center mb-3">
              <input type="checkbox" v-model="selectAll" @change="toggleSelectAll" />
              <label class="ms-2 mb-0">Chọn tất cả</label>
            </div>

            <div 
              v-for="item in cart.filter(i => !i.spDaXoa)" 
              :key="item.maChiTiet" 
              class="cart-item p-3 mb-3 rounded shadow-sm d-flex align-items-center"
            >
              <!-- Checkbox và ảnh -->
              <input
                type="checkbox"
                v-model="selectedItems"
                :value="item.maChiTiet"
                class="me-2"
                :disabled="item.soLuongConLai === 0"
              />

              <RouterLink :to="`/san-pham/${item.maSanPham}`" class="text-decoration-none">
                <img
                  :src="getImageSrc(item.anhChinh)"
                  class="cart-img me-3"
                  :alt="item.tenSanPham"
                />
              </RouterLink>

              <div class="flex-grow-1">
                <RouterLink :to="`/san-pham/${item.maSanPham}`" class="text-decoration-none text-black">
                  <h5 class="mb-1">{{ item.tenSanPham }}</h5>
                </RouterLink>
                <p class="text-muted mb-1">Danh mục: {{ item.tenDanhMuc }}</p>

                <p v-if="item.soLuongConLai === 0" class="text-danger small fw-semibold">
                  Sản phẩm hiện đã hết hàng
                </p>

                <div class="d-flex align-items-center gap-2 mb-2">
                  <span class="fw-bold text-primary" :style="{ fontSize: '1.2rem' }">
                    {{ (item.giaKhuyenMai || item.gia).toLocaleString() }} ₫
                  </span>
                  <span
                    v-if="item.giaKhuyenMai"
                    class="text-muted text-decoration-line-through mx-2" 
                    :style="{ fontSize: '1.1rem' }"
                  >
                    {{ item.gia.toLocaleString() }} ₫
                  </span>
                </div>

                <div class="d-flex align-items-center gap-2">
                  <button class="qty-btn" @click="updateQuantity(item.maSanPham, Math.max(1, item.soLuong - 1))">-</button>
                  <span class="fw-bold">{{ item.soLuong }}</span>
                  <button 
                    class="qty-btn" 
                    @click="updateQuantity(item.maSanPham, Math.min(item.soLuong + 1, item.soLuongConLai))"
                    :disabled="item.soLuong >= item.soLuongConLai"
                  >+</button>
                  <button class="btn ms-3" @click="removeFromCart(item.maSanPham)" style="font-size: 14px;">
                    Xóa
                  </button>
                </div>
              </div>

              <div class="text-end fw-bold" style="min-width: 80px; font-size: 1.2rem;">
                {{ (item.soLuong * (item.giaKhuyenMai || item.gia)).toLocaleString() }} ₫
              </div>
            </div>

            <div>
              <span class="me-3">{{ cartCount }} sản phẩm</span>
              <button v-if="cart.length > 0" class="btn btn-sm" @click="clearCart">
                <i class="fas fa-trash"></i> Xóa tất cả
              </button>
            </div>
          </div>


          
        </div>
      </div>

      <!-- Tổng kết -->
      <div class="col-lg-4">
        <div class="bg-white rounded-3 shadow-sm p-4 sticky-top" style="top: 100px; z-index: 999;">
          <!-- ... trong card Tóm tắt đơn hàng -->
          <h5 class="fw-bold mb-3 text-dark">Tóm tắt đơn hàng</h5>

          <div class="d-flex justify-content-between mb-2">
            <span class="text-muted">Tạm tính</span>
            <span class="fw-medium">{{ selectedTotal.toLocaleString() }} ₫</span>
          </div>
          <div class="d-flex justify-content-between mb-2">
            <span class="text-muted">Vận chuyển</span>
            <span class="fw-medium">Miễn phí</span>
          </div>
          <div class="d-flex justify-content-between mb-2" v-if="discountAmount > 0">
            <span class="text-success">Giảm giá</span>
            <span class="fw-medium text-success">-{{ discountAmount.toLocaleString() }} ₫</span>
          </div>
          <div class="d-flex justify-content-between mb-3">
            <span class="text-muted">Thuế</span>
            <span class="fw-medium">0 ₫</span>
          </div>

          <div class="border-top pt-3 d-flex justify-content-between">
            <span class="fw-semibold text-dark">Tổng cộng</span>
            <span class="fw-bold text-primary fs-5">{{ totalAfterDiscount.toLocaleString() }} ₫</span>
          </div>

          <!-- Mã giảm giá -->
          <div class="mb-3 mt-3">
            <label class="form-label text-muted">Mã giảm giá</label>
            <div class="input-group">
              <input
                type="text"
                class="form-control"
                placeholder="Nhập mã"
                v-model="discountCode"
                :disabled="selectedItems.length === 0"
              />
              <button
                class="btn btn-dark"
                type="button"
                @click="applyDiscount"
                :disabled="!discountCode?.trim() || selectedItems.length === 0"
              >
                Áp dụng
              </button>
              <button
                v-if="appliedDiscount"
                class="btn btn-outline-secondary"
                type="button"
                @click="clearDiscount"
              >
                Hủy
              </button>
            </div>

            <div v-if="appliedDiscount" class="text-success mt-2 fw-medium">
              Ưu đãi đã kích hoạt –
              <span v-if="isPercentDiscount">{{ appliedDiscount?.phanTramGiam }}%</span>
              <span v-else>{{ discountAmount.toLocaleString() }}₫</span>
            </div>
          </div>

          <!-- Nút thanh toán: dùng totalAfterDiscount -->
          <router-link
            :to="selectedItems.length > 0 ? '/thanh-toan' : '#'"
            class="btn btn-primary w-100 mb-2 d-flex align-items-center justify-content-center pulse"
            :class="{ disabled: selectedItems.length === 0 }"
            @click.prevent="selectedItems.length === 0 && showSelectWarning()"
          >
            <i class="fas fa-lock me-2"></i> Tiến hành thanh toán
          </router-link>




          <div class="d-flex align-items-center mt-2 small text-muted">
            <i class="fas fa-shield-alt me-1"></i>
            Thanh toán bảo mật. Thông tin của bạn được an toàn.
          </div>

          <div class="mt-4 pt-2 border-top">
            <h6 class="fw-semibold mb-2 text-muted">Chấp nhận:</h6>
            <div class="d-flex gap-2">
              <i class="fab fa-cc-visa fs-3 text-secondary"></i>
              <i class="fab fa-cc-mastercard fs-3 text-secondary"></i>
              <i class="fab fa-cc-amex fs-3 text-secondary"></i>
              <i class="fab fa-cc-paypal fs-3 text-secondary"></i>
              <i class="fab fa-apple-pay fs-3 text-secondary"></i>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
  <!-- HEADER STEP -->


</template>

<script setup>
import { ref, onMounted, computed, inject, watch } from "vue";
import { api } from "@/services/api";
import Swal from "sweetalert2";

const loadCartCount = inject("loadCartCount");
const cart = ref([]);
const selectedItems = ref([]);
const selectAll = ref(false);

const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || "http://localhost:8080";

const showSelectWarning = () => {
  Swal.fire({
    icon: "warning",
    title: "Chưa chọn sản phẩm",
    text: "Vui lòng chọn ít nhất một sản phẩm để thanh toán.",
  });
};


const getCart = async () => {
  try {
    const res = await api.get(`/gio-hang`);
    
    res.forEach(item => {
      if (item.soLuong > item.soLuongConLai && item.soLuongConLai > 0) {
        item.soLuong = item.soLuongConLai;
      }
    });
    cart.value = res || [];
    
    // Lấy danh sách lưu cũ
    const savedSelected = JSON.parse(localStorage.getItem("selectedItems")) || [];
    
    // Chỉ giữ những item còn tồn tại
    selectedItems.value = savedSelected.filter(id => res.find(item => item.maChiTiet === id));

    // Giữ item còn hàng & chưa xóa
    selectedItems.value = savedSelected.filter(id =>
      res.find(item => item.maChiTiet === id && item.soLuongConLai > 0 && !item.spDaXoa)
    );
    
    selectAll.value = selectedItems.value.length === res.length;
  } catch (error) {
    console.error("❌ Lỗi lấy giỏ hàng:", error);
    cart.value = [];
  }
};


const updateQuantity = async (maSanPham, soLuong) => {
  if (soLuong <= 0) {
    await removeFromCart(maSanPham);
    return;
  }
  try {
    await api.put(`/gio-hang/update`, { maSanPham, soLuong });
    await getCart();
    await loadCartCount();
  } catch (error) {
    console.error("❌ Lỗi cập nhật số lượng:", error);
  }
};

const removeFromCart = async (maSanPham) => {
  const result = await Swal.fire({
    title: "Bạn chắc chắn muốn xóa sản phẩm này?",
    icon: "warning",
    showCancelButton: true,
    confirmButtonText: "Xóa",
    cancelButtonText: "Không xóa",
    confirmButtonColor: "#d33",
    cancelButtonColor: "#e0e0e0",
  });

  if (result.isConfirmed) {
    try {
      await api.delete(`/gio-hang/remove`, { data: { maSanPham } });
      await getCart();
      await loadCartCount();
      Swal.fire("Đã xóa!", "", "success");
    } catch (error) {
      console.error("❌ Lỗi xóa sản phẩm:", error);
    }
  }
};

const clearCart = async () => {
  const result = await Swal.fire({
    title: "Bạn chắc chắn muốn xóa tất cả sản phẩm?",
    icon: "warning",
    showCancelButton: true,
    confirmButtonText: "Xóa tất cả",
    cancelButtonText: "Không xóa",
    confirmButtonColor: "#d33",
    cancelButtonColor: "#e0e0e0",
  });

  if (result.isConfirmed) {
    try {
      const promises = cart.value.map(item => api.delete(`/gio-hang/remove`, { data: { maSanPham: item.maSanPham } }));
      await Promise.all(promises);
      await getCart();
      await loadCartCount();
      Swal.fire("Đã xóa tất cả!", "", "success");
    } catch (error) {
      console.error("❌ Lỗi xóa tất cả:", error);
    }
  }
};

const toggleSelectAll = () => {
  if (selectAll.value) {
    // Chỉ chọn các sản phẩm còn hàng
    selectedItems.value = cart.value
      .filter(item => item.soLuongConLai > 0 && !item.spDaXoa)
      .map(item => item.maChiTiet);
  } else {
    selectedItems.value = [];
  }
};




watch(selectedItems, (newVal) => {
  // Đếm số item có thể chọn
  const availableItems = cart.value.filter(item => item.soLuongConLai > 0 && !item.spDaXoa);
  if (newVal.length === availableItems.length) {
    selectAll.value = true;
  } else {
    selectAll.value = false;
  }

  // Lưu vào localStorage
  localStorage.setItem("selectedItems", JSON.stringify(newVal));
});



const cartCount = computed(() => cart.value.reduce((sum, item) => sum + item.soLuong, 0));
const cartTotal = computed(() => cart.value.reduce((sum, item) => sum + item.soLuong * (item.giaKhuyenMai || item.gia), 0));

const selectedTotal = computed(() => {
  return cart.value
    .filter(item => selectedItems.value.includes(item.maChiTiet))
    .reduce((sum, item) => sum + item.soLuong * (item.giaKhuyenMai || item.gia), 0);
});

const getImageSrc = (anhChinh) => {
  if (!anhChinh) return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
  const isLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
  return isLink ? anhChinh : `${API_BASE}/${anhChinh}`;
};

onMounted(() => {
  resetDiscount();  
  getCart();
  
  const savedSelected = JSON.parse(localStorage.getItem("selectedItems"));
  if (savedSelected && Array.isArray(savedSelected)) {
    selectedItems.value = savedSelected;
  }
});

// === Discount state ===
const discountCode = ref("");
const appliedDiscount = ref(null);

const resetDiscount = () => {
  appliedDiscount.value = null;
  discountCode.value = "";
  localStorage.removeItem("appliedDiscount");
  localStorage.removeItem("discountCode");
};


// Có phải giảm theo %
const isPercentDiscount = computed(() => {
  const km = appliedDiscount.value;
  return !!(km && km.phanTramGiam && km.phanTramGiam > 0);
});

// Số tiền giảm động theo selectedTotal
const discountAmount = computed(() => {
  const km = appliedDiscount.value;
  if (!km) return 0;
  let amount = 0;

  if (km.phanTramGiam && km.phanTramGiam > 0) {
    amount = Math.round((selectedTotal.value * km.phanTramGiam) / 100);
  } else if (km.soTienGiam && km.soTienGiam > 0) {
    amount = km.soTienGiam;
  }

  // Không vượt quá tạm tính
  amount = Math.min(amount, selectedTotal.value);
  return amount > 0 ? amount : 0;
});

// Tổng sau giảm
const totalAfterDiscount = computed(() => {
  return Math.max(0, selectedTotal.value - discountAmount.value);
});

// Áp dụng mã
const applyDiscount = async () => {
  const code = (discountCode.value || "").trim();
  if (!code) {
    return Swal.fire("Lỗi", "Vui lòng nhập mã giảm giá!", "warning");
  }
  if (selectedItems.value.length === 0) {
    return Swal.fire("Lỗi", "Vui lòng chọn sản phẩm trước khi áp mã!", "warning");
  }

  try {
    const res = await api.get("/don-hang/khuyen-mai/apply", { params: { maGiamGia: code } });
    const km = res?.data ?? res;

    if (!km || (!km.phanTramGiam && !km.soTienGiam)) {
      appliedDiscount.value = null;
      localStorage.removeItem("appliedDiscount");
      return Swal.fire("Lưu ý", "Mã giảm giá không có giá trị.", "info");
    }

    appliedDiscount.value = km;
    localStorage.setItem("discountCode", code);
    localStorage.setItem("appliedDiscount", JSON.stringify(km));

    Swal.fire("Thành công", "Áp dụng mã giảm giá thành công!", "success");


  } catch (err) {
    appliedDiscount.value = null;
    localStorage.removeItem("appliedDiscount");
    Swal.fire("Lỗi", err?.response?.data?.message || "Không thể áp dụng mã!", "error");
  }
};

// Hủy mã
const clearDiscount = () => {
  appliedDiscount.value = null;
  discountCode.value = "";
  localStorage.removeItem("appliedDiscount");
  localStorage.removeItem("discountCode");
};


// Khi thay đổi lựa chọn sản phẩm, tự cập nhật/huỷ giảm giá nếu không còn item
watch(selectedItems, (newVal) => {
  const availableItems = cart.value.filter(i => i.soLuongConLai > 0 && !i.spDaXoa);
  selectAll.value = newVal.length === availableItems.length;

  // Lưu selectedItems
  localStorage.setItem("selectedItems", JSON.stringify(newVal));

  // Không có gì để thanh toán thì hủy ưu đãi (tránh hiển thị sai)
  if (newVal.length === 0) clearDiscount();
});



</script>




<style scoped>
.cart-item {
  background: #fff;
  border: 1px solid #eee;
}

.cart-img {
  max-width: 110px;
  min-width: 110px;
  height: auto;
  object-fit: contain;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.qty-btn {
  background: #f1f1f1;
  border: none;
  padding: 4px 10px;
  border-radius: 5px;
  font-weight: bold;
  cursor: pointer;
  transition: background 0.2s;
}

.qty-btn:hover {
  background: #ddd;
}

.remove-btn {
  background: none;
  border: none;
  color: #dc3545;
  font-weight: 500;
  cursor: pointer;
}

.summary-card {
  background: #fff;
}

.empty-cart-container {
  text-align: center;
  padding: 40px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
  margin: 0 auto;
  max-width: 600px;
}
.disabled {
  pointer-events: none;
  opacity: 0.6;
  cursor: not-allowed;
}

</style>
