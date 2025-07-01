<template>
  <header class="shop-navbar">
    
    <!-- Top bar desktop -->
    <div class="top-bar d-none d-md-block">
      <div class="container d-flex justify-content-between sanphamnav p-2">
        <div>
          <a href="#"><i class="fas fa-shield-alt"></i> Bảo vệ máy tính của bạn</a>
        </div>
        <div>
          <a href="#" class="mx-2"><i class="fas fa-book"></i> Hướng dẫn mua hàng</a>
          <a href="#" class="mx-2"><i class="fas fa-gift"></i> Ưu đãi khách hàng</a>
          <a href="#" class="mx-2"><i class="fas fa-phone"></i> Thông tin liên hệ</a>
        </div>
      </div>
    </div>

    <!-- Main nav -->
    <nav class="navbar navbar-expand-lg">
      <div class="container d-flex justify-content-between sanphamnav p-2">
        <RouterLink to="/" class="navbar-brand">
          <!-- <img src="/images/logo.svg" alt="Divine Shop"> -->
          <span class="fw-bold">Tech Store</span>
        </RouterLink>

        <form class="search-bar mx-auto d-flex">
          <input type="text" class="form-control" placeholder="Tìm kiếm sản phẩm..." required>
          <button type="submit"><i class="fas fa-search"></i></button>
        </form>

        <div class="user-options d-flex align-items-center">
          <div v-if="user" class="dropdown">
          
            <button
              type="button"
              id="userMenu"
              data-bs-toggle="dropdown"
              aria-expanded="false"
              style="background: none; border: none; padding-right: 50px; display: flex; align-items: center;"
            >
              <div
                style="
                  width: 35px;
                  height: 35px;
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  border-radius: 50%;
                  border: 2px solid #ccc; /* hoặc border màu bạn muốn */
                "
              >
                <i class="fa-solid fa-user-large" style="font-size: 15px;"></i>
              </div>
              <span class="fw-bold ms-2">{{ user.username }}</span>
            </button>

            <ul class="dropdown-menu dropdown-menu-end text-dark sanphamnav">
                <li>
                    <RouterLink class="dropdown-item text-dark" to="/tai-khoan">
                    <i class="fas fa-user-cog text-dark"></i> <span>Quản lý tài khoản</span>
                    </RouterLink>
                </li>
                <li>
                    <RouterLink class="dropdown-item text-dark" to="/don-hang/my-orders">
                    <i class="fas fa-history text-dark"></i> <span>Lịch sử đơn hàng</span>
                    </RouterLink>
                </li>
                <li v-if="user.role === 'QuanTri' || user.role === 'NhanVien'">
                    <RouterLink class="dropdown-item text-dark" to="/admin">
                    <i class="fas fa-user-shield text-dark"></i> <span>Trang quản trị</span>
                    </RouterLink>
                </li>
                <li><hr class="dropdown-divider" /></li>
                <li>
                    <a @click="logout" class="dropdown-item text-danger cursor-pointer" style="cursor: pointer;">
                        <i class="fas fa-sign-out-alt text-danger"></i>
                        <span class="text-danger">Đăng xuất</span>
                    </a>
                </li>

            </ul>

          </div>
          
          

          <div v-else class="d-flex align-items-center mx-2">
            <button type="button" class="btn btn-light d-flex align-items-center">
              <i class="fa-solid fa-user-large"></i>
            </button>
            <RouterLink :to="{ path: '/auth', query: { tab: 'login' } }">Đăng nhập</RouterLink>

            <span class="mx-1">/</span>
            
            <RouterLink :to="{ path: '/auth', query: { tab: 'register' } }">Đăng ký</RouterLink>
            
          </div>



          <RouterLink to="/gio-hang" class="cart-btn text-decoration-none">
            <i class="fas fa-shopping-cart"></i>
            <span class="fw-bold">Giỏ hàng</span>
            <transition name="bounce">
              <div class="cart-badge" v-if="cartCount > 0">{{ cartCount }}</div>
            </transition>
          </RouterLink>
        </div>
      </div>
    </nav>

    <!-- Link bar -->
    <div class="container d-flex justify-content-between shorter-spacing sanphamnav">
      <a href="#"><i class="fas fa-eye"></i> Sản phẩm bạn vừa xem</a>
      <a href="#"><i class="fas fa-fire"></i> Sản phẩm mua nhiều</a>
      <a href="#"><i class="fas fa-percent"></i> Sản phẩm khuyến mại</a>
      <a href="#"><i class="fas fa-briefcase"></i> Tuyển dụng</a>
      <a href="#"><i class="fas fa-credit-card"></i> Hình thức thanh toán</a>
    </div>

    

    <!-- Danh mục -->
    <div class="d-flex category-section">
      <div class="container d-flex align-items-center justify-content-between w-100">
        <div class="dropdown">
          <button class="category-btn" type="button" id="dropdownMenuButton">
            <i class="fas fa-bars"></i>
            <span>Danh mục sản phẩm</span>
          </button>
          <ul class="dropdown-menu">
            <li v-for="category in categories" :key="category.maDanhMuc">
              <RouterLink class="dropdown-item" :to="`/danh-muc/${category.maDanhMuc}`">
                <span v-html="category.icon" class="me-2"></span>
                <span>{{ category.tenDanhMuc }}</span>
              </RouterLink>
            </li>

          </ul>
        </div>

        <div class="category-links d-flex">
          <a href="https://divineshop.vn/tin-tuc" target="_blank">
            <img src="https://cdn.divineshop.vn/image/catalog/Anh/Icon svg/Nap-thesvg-30724.svg" alt="">
            <span>Thủ thuật & Tin Tức</span>
          </a>
          <a href="https://help.divineshop.vn/huong-dan-mua-hang/huong-dan-tao-tai-khoan" target="_blank">
            <img src="https://cdn.divineshop.vn/image/catalog/Anh/Icon svg/Gioi-thieu-ban-be-87652.svg" alt="">
            <span>Hướng dẫn mua hàng</span>
          </a>
          <a href="https://docs.google.com/forms/u/1/d/e/1FAIpQLSdsN84o3rQhofXqLY9MxTkyeWGq7-7PRDldNu5w59LGCgnndg/viewform" target="_blank">
            <img src="https://cdn.divineshop.vn/image/catalog/Anh/Icon svg/Lien-he-hop-tac-33199.svg" alt="">
            <span>Liên hệ hợp tác</span>
          </a>
          <a href="https://t.me/divineshopsale" target="_blank">
            <img src="https://cdn.divineshop.vn/image/catalog/Anh/14.03.2022/sale-80749.svg" alt="">
            <span>GA - Sale Divine</span>
          </a>
        </div>
      </div>
    </div>

    <!-- Chỉ hiển thị trên mobile -->
    <div class="mobile-header d-flex d-md-none flex-column p-2">
      <div class="d-flex justify-content-between align-items-center mb-2">
        <button class="btn btn-light px-2 py-1">
          <i class="fas fa-bars"></i> MENU
        </button>
        
        <RouterLink to="/auth?tab=login" class="btn btn-light px-2 py-1">Đăng nhập</RouterLink>
      </div>

      <div class="d-flex align-items-center">
        <input type="text" class="form-control flex-grow-1 me-2" placeholder="Bạn tìm gì..." />
        <RouterLink to="/giohang" class="btn btn-light px-2 py-1">
          <i class="fas fa-shopping-cart"></i>
        </RouterLink>
      </div>
    </div>

  </header>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useAuth } from '@/context/useAuth';
import { api } from '@/services/api'; // sửa path nếu khác

const cart = ref([]);
const categories = ref([]);
const isLoadingCategories = ref(false);

const router = useRouter();
const route = useRoute();
const { user, logout } = useAuth();

// ✅ Tổng số lượng sản phẩm trong giỏ
const cartCount = computed(() => cart.value.reduce((sum, item) => sum + item.soLuong, 0));

// 🔥 Lấy danh mục từ API
const loadCategories = async () => {
  isLoadingCategories.value = true;
  try {
    // File api.js mới đã tự động bóc data nên res chính là mảng categories
    const res = await api.get('/public/danh-muc');
    categories.value = res || [];
  } catch (err) {
    console.error("❌ Lỗi lấy danh mục:", err.data?.message || err.message);
    categories.value = [];
  } finally {
    isLoadingCategories.value = false;
  }
};

// ✅ Lấy giỏ hàng (nếu đã login)
const loadCart = async () => {
  if (!user || !user.id) return;
  try {
    const res = await api.get(`gio-hang/${user.id}`);
    cart.value = res || [];
  } catch (err) {
    console.error("❌ Lỗi lấy giỏ hàng:", err.data?.message || err.message);
    cart.value = [];
  }
};

onMounted(() => {
  loadCategories();
  loadCart();
});

// ✅ Hàm điều hướng về home
const goHome = () => {
  if (route.path === '/') {
    location.reload();
  } else {
    router.push('/');
  }
};

// ✅ Điều hướng sang đăng ký
const goRegister = () => {
  router.push({ path: '/auth', query: { tab: 'register' } });
};
</script>




<style scoped>

.containere {
		    max-width: 1250px; 
        margin: 0 auto;
		    
		}

@keyframes pop {
  0% {
    transform: scale(0.8);
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
  }
}

.bounce-enter-active, .bounce-leave-active {
  transition: transform 0.3s;
}
.bounce-enter-from, .bounce-leave-to {
  transform: scale(0.8);
}
  

</style>
