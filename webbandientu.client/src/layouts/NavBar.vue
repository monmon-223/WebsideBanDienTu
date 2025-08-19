<template>
  <header class="shop-navbar shadow-sm">
    
    <!-- Top bar -->
    <div class="top-bar  py-1 d-none d-md-block">
      <div class="container d-flex justify-content-between small text-muted">
        <a href="#"><i class="fas fa-shield-alt me-1"></i> Bảo vệ máy tính của bạn</a>
        <div>
          <a href="#" class="me-3"><i class="fas fa-book"></i> Hướng dẫn mua hàng</a>
          <a href="#" class="me-3"><i class="fas fa-gift"></i> Ưu đãi khách hàng</a>
          <a href="#"><i class="fas fa-phone"></i> Thông tin liên hệ</a>
        </div>
      </div>
    </div>

    <!-- Main nav -->

    <nav :class="['navbar navbar-expand-lg   py-2 d-none d-md-flex', { sticky: isSticky }]">
      <div class="container d-flex align-items-center">
        <!-- Logo -->
        <RouterLink to="/" class="navbar-brand fw-bold text-primary fs-4">TechStore</RouterLink>

        <div class="dropdown">
          <button
            class="btn btn-outline-secondary d-flex align-items-center dropdown-toggle"
            type="button"
            data-bs-toggle="dropdown"
            aria-expanded="false"
          >
            <i class="fas fa-bars me-2"></i>Danh mục sản phẩm
          </button>
          <ul class="dropdown-menu border-0 shadow-lg">
            <li v-for="category in categories" :key="category.maDanhMuc">
              <RouterLink class="dropdown-item d-flex align-items-center" :to="`/danh-muc?maDanhMuc=${category.maDanhMuc}`">
                <span v-html="category.icon" class="me-2 flex-shrink-0" style="width: 20px; text-align: center;"></span>
                <span class="flex-grow-1">{{ category.tenDanhMuc }}</span>
              </RouterLink>
            </li>
          </ul>
        </div>

        <!-- Search bar -->
        <!-- Search bar neumorphism -->
        <form
          class="neumorphism-search d-flex align-items-center mx-4 position-relative"
          style="max-width: 350px; width: 100%;"
          @submit.prevent="handleSearch"
        >
          <input
            type="text"
            v-model="searchText"
            class="form-control neumorphism-input pe-5"
            placeholder="Bạn tìm gì..."
            aria-label="Tìm kiếm"
          >
          <i class="fas fa-search neumorphism-icon-right position-absolute" style="cursor: pointer;" @click="handleSearch"></i>
        </form>




        <!-- User & Cart -->
        <div class="d-flex align-items-center">
          <!-- User -->
          <div v-if="user" class="dropdown me-3">
            <button
              type="button"
              id="userMenu"
              data-bs-toggle="dropdown"
              aria-expanded="false"
              class="d-flex align-items-center border-0 bg-transparent p-1"
              style="cursor: pointer;"
            >
              <div
                class="rounded-circle d-flex justify-content-center align-items-center border-1"
                style="width: 40px; height: 40px; overflow: hidden;"
              >
                <img 
                  :src="getImageSrc(user.anhDaiDien || 'uploads/img/avatar/avata-mac-dinh.png')"
                  alt="" 
                  class="rounded-circle"
                  style="width: 95%; height: 95%; object-fit: cover; margin: auto;"
                >
              </div>

              <span class="fw-bold ms-2">{{ user.username }}</span>
            </button>
            <ul class="dropdown-menu dropdown-menu-end border-0 shadow-lg">
              <li><RouterLink class="dropdown-item" to="/tai-khoan"><i class="fas fa-user-cog me-2"></i>Quản lý tài khoản</RouterLink></li>
              <li><RouterLink class="dropdown-item" to="/khach-hang/don-hang"><i class="fas fa-history me-2"></i>Lịch sử đơn hàng</RouterLink></li>
              <li v-if="user.role === 'QuanTri' || user.role === 'NhanVien'"><RouterLink class="dropdown-item" to="/admin"><i class="fas fa-user-shield me-2"></i>Trang quản trị</RouterLink></li>
              <li><hr class="dropdown-divider" /></li>
              <li><a @click="handleLogout" class="dropdown-item text-danger" style="cursor: pointer;"><i class="fas fa-sign-out-alt me-2"></i>Đăng xuất</a></li>
            </ul>
          </div>
          <div v-else class="d-flex align-items-center me-3">
            <button
              type="button"
              id="userMenu"
              data-bs-toggle="dropdown"
              aria-expanded="false"
              class="d-flex align-items-center border-0 bg-transparent p-1"
              style="cursor: pointer;"
              @click="router.push({ path: '/auth', query: { tab: 'login' } })"
            >
              <div
                class="rounded-circle d-flex justify-content-center align-items-center border"
                style="width: 40px; height: 40px;"
              >
                <i class="fas fa-user"></i>
              </div>
              
            </button>
            <RouterLink :to="{ path: '/auth', query: { tab: 'login' } }" class="me-1">Đăng nhập</RouterLink>
            <span>/</span>
            <RouterLink :to="{ path: '/auth', query: { tab: 'register' } }" class="ms-1">Đăng ký</RouterLink>
          </div>

          <!-- Cart -->
         
          <RouterLink
            to="/gio-hang"
            class="btn btn-outline-primary position-relative"
            data-cart-target="desktop"
            :class="{ 'cart-bump': cartJustAdded }"
          >
            <i class="fas fa-shopping-cart" :class="{ 'cart-shake': cartJustAdded }"></i>
            <span class="ms-1">Giỏ hàng</span>
            <span
              v-if="cartCount > 0"
              class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger"
              :class="{ 'badge-pop': cartJustAdded }"
            >{{ cartCount }}</span>
          </RouterLink>

        </div>
      </div>
    </nav>

    <!-- Category & Links -->
    
  </header>

  <!-- Mobile Nav -->
  <div class="mobile-nav d-md-none py-2 px-3" s>
    <div class="d-flex justify-content-between align-items-center mb-2">
      <!-- Logo hoặc icon -->
      <RouterLink to="/" class="d-flex align-items-center text-white fw-bold">
        
        <span>TechStore</span>
      </RouterLink>

      <div v-if="user" class="d-flex align-items-center">
        
        <div
          class="btn btn-sm btn-mobile rounded-5 d-flex align-items-center justify-content-center"
          style="width: auto; height: 32px;"
        >

          <i class="fa-regular fa-user m-2"></i>
          <span class="fw-medium medium  me-2">{{ user.username }}</span>

        </div>
        
      </div>
      <button
        v-else
        @click="router.push({ path: '/auth', query: { tab: 'login' } })"
        class="btn btn-sm rounded-5 btn-mobile d-flex align-items-center justify-content-center"
        style="width: auto; height: 32px;"
      >
        <i class="fa-regular fa-user m-2"></i>
        <span class="fw-medium medium  me-2">Đăng nhập</span>
      </button>

      
    </div>

    <!-- Search bar -->
    <div class="d-flex align-items-center bg-white rounded-pill px-2 py-1 shadow-sm">
      <i class="fas fa-search text-muted me-2"></i>
      <input
        type="text"
        class="form-control border-0 p-0"
        placeholder="Bạn tìm gì..."
        style="font-size: 14px;"
      />
      <!-- Giỏ hàng -->
      <RouterLink to="/gio-hang" class="position-relative ms-2 text-dark">
        <i class="fas fa-shopping-cart fs-5"></i>
        <span v-if="cartCount > 0" class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">{{ cartCount }}</span>
      </RouterLink>
    </div>
  </div>
</template>

<script setup>
import { ref, inject, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuth } from '@/context/useAuth'
import { api } from '@/services/api'

const isSticky = ref(false)
const searchText = ref("")

const handleSearch = () => {
  if (!searchText.value.trim()) return
  router.push({ path: '/tim-kiem', query: { query: searchText.value.trim() } })
}


const handleScroll = () => {
  isSticky.value = window.scrollY > 0
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', handleScroll)
})

const categories = ref([])
const { user, logout } = useAuth()
const router = useRouter()
const route = useRoute()
const cartCount = inject('cartCount')
const loadCartCount = inject('loadCartCount')
const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080';

const handleLogout = () => {
  logout();
  
  window.location.href = '/auth?tab=login'; // Reload luôn và đi tới trang login

};

const cartJustAdded = ref(false)
let cartTimer

const onCartAdded = () => {
  cartJustAdded.value = false
  // force reflow để có thể lặp animation khi add liên tục
  void document.body.offsetWidth
  cartJustAdded.value = true
  clearTimeout(cartTimer)
  cartTimer = setTimeout(() => (cartJustAdded.value = false), 700)
}

onMounted(() => {
  window.addEventListener('cart:add', onCartAdded)
  window.addEventListener('cart:add-fail', () => {
    // có thể làm hiệu ứng khác nếu fail (tuỳ bạn)
  })
})
onBeforeUnmount(() => {
  window.removeEventListener('cart:add', onCartAdded)
})




const loadCategories = async () => {
  try {
    const res = await api.get('/public/danh-muc')
    categories.value = res || []
  } catch (err) {
    console.error("❌ Lỗi lấy danh mục:", err.data?.message || err.message);
    categories.value = []
  }
}
// Kiểm tra xem chuỗi ảnh có bắt đầu bằng "http", "https" hoặc "//" không
const getImageSrc = (anhChinh) => {
  if (!anhChinh) {
    return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
  }
  const isLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
  if (isLink) {
    return anhChinh;
  }

  // Nếu không phải link, lấy ảnh từ thư mục uploads/spimg
  return `${API_BASE}/${anhChinh}`;
};

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>

nav.sticky {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 999999;
  background: #ffffff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

nav {
  background-color: #dbe5f1;
  box-shadow: 0 4px 12px #dbe5f1;
   z-index: 999999;
}

.top-bar {
  background-color: #dbe5f1;
  
}




.mobile-nav {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 9999;
  background: #2e81f5;
  box-shadow: 0 2px 10px #2a96f5;
  transition: all 0.3s ease;
}

.btn-mobile{
  background-color: rgba(255, 255, 255, 0.34);
  color: #f1f1f1; /* xám sáng */

}
.btn-mobile:hover {
  background-color: rgba(255, 255, 255, 0.5);
  color: #f1f1f1; 
}


/* Placeholder thanh tìm kiếm */
/* Neumorphism style cho search bar */
/* .neumorphism-search {
  background: #dbe5f1;
  border-radius: 50px;
  box-shadow: 9px 9px 16px #b1b9c6,
              -9px -9px 16px #ffffff;
  padding: 5px 15px;
  transition: all 0.3s ease;
} */

.neumorphism-input {
  border: none;
  background: transparent;
  box-shadow: inset 4px 4px 6px #b1b9c6,
              inset -4px -4px 6px #ffffff;
  border-radius: 50px;
  padding: 10px 20px;
  flex: 1;
  outline: none;
  transition: all 0.3s ease;
  
}

/* Icon nằm trong input */
/* Icon nằm trong input bên phải */
.neumorphism-icon-right {
  right: 20px;
  color: #888;
  pointer-events: none;
}

/* Điều chỉnh padding bên phải của input để không bị đè */
.neumorphism-input {
  padding-right: 40px !important;
}



.neumorphism-btn {
  background: #dbe5f1;
  box-shadow: 5px 5px 10px #b1b9c6,
              -5px -5px 10px #ffffff;
  border-radius: 50%;
  padding: 10px;
}

.neumorphism-btn i {
  color: #555;
}

.neumorphism-btn:active {
  box-shadow: inset 5px 5px 10px #b1b9c6,
              inset -5px -5px 10px #ffffff;
}




/* Hover link dropdown */
.dropdown-item:hover {
  background-color: #f8f9fa;
  color: #0d6efd;
}

/* Nút giỏ hàng hover */
.btn-outline-primary:hover,
.btn-outline-primary:focus {
  background-color: #0d6efd;
  color: #fff;
  border-color: #0d6efd;
}

/* Danh mục sản phẩm dropdown */
.dropdown-toggle::after {
  margin-left: 0.5rem;
}

.dropdown-menu {
  border-radius: 8px;
  box-shadow: 0 4px 10px rgba(0,0,0,0.08);
}

/* Link dưới thanh danh mục */
a.text-dark.text-decoration-none.fw-medium {
  transition: color 0.3s, transform 0.3s;
}

a.text-dark.text-decoration-none.fw-medium:hover {
  color: #0d6efd;
  transform: translateY(-2px);
}

/* Avatar user */
button#userMenu div {
  border: 2px solid #0d6efd;
  transition: all 0.3s;
}

button#userMenu:hover div {
  background-color: #0d6efd;
  color: #fff;
}

button#userMenu:hover div i {
  color: #fff;
}

/* Responsive search trên mobile (nếu có) */
@media (max-width: 767px) {
  .search-bar {
    flex-direction: column;
  }
  .search-bar input {
    margin-bottom: 5px;
  }
}

/* Dropdown hover show */
.dropdown:hover .dropdown-menu {
  display: block;
  margin-top: 0;
}
a{
  text-decoration: none !important;
  transition: color 0.3s, transform 0.3s;
}

a.text-dark.text-decoration-none.fw-medium:hover {
  color: #0d6efd;
  transform: translateY(-2px);
  text-decoration: none !important;
}

.mobile-nav input:focus {
  box-shadow: none;
  outline: none;
}
.mobile-nav .badge {
  font-size: 10px;
}


/* Nút giỏ nhún nhẹ + glow */
.cart-bump {

  animation: cart-bump 0.6s cubic-bezier(.34,1.56,.64,1);
}
@keyframes cart-bump {
  0%   { transform: translateY(0) scale(1); box-shadow: 0 0 0 0 rgba(13,110,253,.35); }
  35%  { transform: translateY(-2px) scale(1.05); box-shadow: 0 0 0 6px rgba(13,110,253,0); }
  100% { transform: translateY(0) scale(1); box-shadow: none; }
}

/* Badge nảy */
.badge-pop {
  animation: badge-pop 0.6s cubic-bezier(.34,1.56,.64,1);
}
@keyframes badge-pop {
  0% { transform: scale(1); }
  30% { transform: scale(1.25); }
  100% { transform: scale(1); }
}

/* Icon cart lắc nhẹ */
.cart-shake {
  animation: cart-shake .5s ease;
}
@keyframes cart-shake {
  0% { transform: rotate(0); }
  25% { transform: rotate(-10deg); }
  50% { transform: rotate(8deg); }
  75% { transform: rotate(-5deg); }
  100% { transform: rotate(0); }
}


</style>
