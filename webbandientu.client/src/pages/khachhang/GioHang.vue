<template>
    <Layout>
        <div class="container mt-5">
    <router-link to="/don-hang/my-orders" class="btn btn-primary w-100 py-2 fw-bold shadow-sm">
      <i class="fa-solid fa-box-open me-2"></i> Xem đơn hàng của tôi
    </router-link>

    <div v-if="cart.length === 0" class="empty-cart-container mt-4">
      <h3>Giỏ hàng trống!</h3>
      <p>Thêm sản phẩm vào giỏ và quay lại trang này để thanh toán nha bạn &lt;3</p>
    </div>

    <div v-else>
      <h2 class="fw-bold text-center mb-4 mt-4">🛒 Giỏ hàng của bạn ({{ cartCount }} sản phẩm)</h2>

      <div class="row">
        <div class="col-md-8">
          <div v-for="item in cart" :key="item.maChiTiet" class="card cart-card mb-3 p-3 shadow-sm">
            <div class="row align-items-center">
              <div class="col-md-3">
                <img
                  :src="item.sanPham.anhChinh ? `${item.sanPham.anhChinh}` : '/images/no-image.png'"
                  class="img-fluid rounded"
                  style="max-height: 100px;"
                  :alt="item.sanPham.tenSanPham"
                />
              </div>
              <div class="col-md-5">
                <h5 class="fw-bold">{{ item.sanPham.tenSanPham }}</h5>
                <p class="text-muted mb-1">{{ item.sanPham.danhMuc?.tenDanhMuc }}</p>
                <p class="text-success fw-bold mb-1">{{ item.sanPham.soLuong > 0 ? '✔ Còn hàng' : 'Hết hàng' }}</p>
              </div>
              <div class="col-md-2 text-center">
                <button class="btn btn-outline-secondary" @click="updateQuantity(item.sanPham.maSanPham, item.soLuong - 1)">-</button>
                <span class="mx-2 fw-bold">{{ item.soLuong }}</span>
                <button class="btn btn-outline-secondary" @click="updateQuantity(item.sanPham.maSanPham, item.soLuong + 1)">+</button>
              </div>
              <div class="col-md-2 text-end">
                <p v-if="item.sanPham.giaKhuyenMai" class="price-discount">{{ item.sanPham.giaKhuyenMai.toLocaleString() }} ₫</p>
                <p class="price-original" :class="{ 'text-decoration-none': !item.sanPham.giaKhuyenMai }">{{ item.sanPham.gia.toLocaleString() }} ₫</p>
                <button class="btn btn-danger" @click="removeFromCart(item.sanPham.maSanPham)">
                  <i class="fas fa-trash"></i>
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="col-md-4">
          <div class="cart-total-card shadow-sm">
            <h5 class="fw-bold mb-3">Thông tin thanh toán</h5>
            <p class="fw-bold fs-5">
              Tổng tiền: <span class="text-danger">{{ cartTotal.toLocaleString() }} ₫</span>
            </p>
            <button class="btn btn-success w-100 mb-2" @click="checkout">Thanh toán ngay</button>
            <button class="btn btn-danger w-100" @click="checkout">Thanh toán bằng ví điện tử</button>
          </div>
        </div>
      </div>

      <button class="btn btn-outline-danger w-20 mt-2 mb-4" @click="clearCart">
        <i class="fas fa-trash-alt me-2"></i> Xóa tất cả sản phẩm
      </button>
    </div>
  </div>

    </Layout>


  
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import { api } from "@/services/api";
import Layout from "../../layouts/Layout.vue";


const cart = ref([]);
const maTaiKhoan = localStorage.getItem("maTaiKhoan") || "default";
// try {
//     const res = await api.get("/public/danh-muc");
//     if (res.status === 200) {
//       categories.value = res.data;
//     } else {
//       console.warn("⚠ Không tìm thấy danh mục:", res.message);
//       categories.value = [];
//     }
//   } catch (err) {
//     console.error("❌ Lỗi lấy danh mục:", err.data?.message || err.message);
// }


const getCart = async () => {
    try {
        // Gọi API để lấy giỏ hàng của người dùng
    if (!maTaiKhoan) {
        console.warn("⚠ Không tìm thấy mã tài khoản, giỏ hàng sẽ không được tải.");
        cart.value = [];
        return;
    }
        const res = await api.get(`/gio-hang/${maTaiKhoan}`);
    console.log("✅ Giỏ hàng đã được tải:", res.data);
    
    // Dữ liệu trả về nằm trong res.data.data
    cart.value = res.data || [];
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
    await api.put(`/gio-hang/update`, {
      maTaiKhoan,
      maSanPham,
      soLuong
    });
    await getCart();
  } catch (error) {
    console.error("❌ Lỗi cập nhật số lượng:", error);
  }
};

const removeFromCart = async (maSanPham) => {
  try {
    await api.delete(`/gio-hang/remove`, {
      data: { maTaiKhoan, maSanPham }
    });
    await getCart();
  } catch (error) {
    console.error("❌ Lỗi xóa sản phẩm:", error);
  }
};

const clearCart = async () => {
  try {
    await api.delete(`/gio-hang/clear`, {
      data: { maTaiKhoan }
    });
    await getCart();
  } catch (error) {
    console.error("❌ Lỗi xóa toàn bộ giỏ:", error);
  }
};

const checkout = () => {
  alert("Chức năng thanh toán đang được phát triển");
};

onMounted(() => {
  getCart();
});

// const cartCount = computed(() => cart.value.reduce((sum, item) => sum + item.soLuong, 0));
// const cartTotal = computed(() => cart.value.reduce((sum, item) => sum + item.soLuong * (item.sanPham.giaKhuyenMai || item.sanPham.gia), 0));
</script>

<style scoped>
.cart-card {
  border-radius: 10px;
  transition: transform 0.2s ease-in-out;
}
.cart-card:hover {
  transform: scale(1.02);
}
.cart-total-card {
  background-color: #f8f9fa;
  border-radius: 10px;
  padding: 20px;
}
.price-discount {
  font-weight: bold;
  color: #dc3545;
}
.price-original {
  color: #6c757d;
  text-decoration: line-through;
}
.empty-cart-container {
  text-align: center;
  padding: 40px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  margin: 0 auto;
  width: 60%;
}
</style>
