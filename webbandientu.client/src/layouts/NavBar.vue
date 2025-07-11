<template>
  <header class="shop-navbar shadow-sm">
    
    <!-- Top bar -->
    <div class="top-bar bg-light py-1 d-none d-md-block">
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

    <nav :class="['navbar navbar-expand-lg bg-white  py-2 d-none d-md-flex', { sticky: isSticky }]">
      <div class="container d-flex align-items-center">
        <!-- Logo -->
        <RouterLink to="/" class="navbar-brand fw-bold text-primary fs-4">Tech Store</RouterLink>

        <div class="dropdown">
          <button
            class="btn btn-outline-secondary d-flex align-items-center dropdown-toggle"
            type="button"
            data-bs-toggle="dropdown"
            aria-expanded="false"
          >
            <i class="fas fa-bars me-2"></i>Danh mục sản phẩm
          </button>
          <ul class="dropdown-menu">
            <li v-for="category in categories" :key="category.maDanhMuc">
              <RouterLink class="dropdown-item" :to="`/danh-muc?maDanhMuc=${category.maDanhMuc}`">
                <span v-html="category.icon" class="me-2"></span>{{ category.tenDanhMuc }}
              </RouterLink>
            </li>
          </ul>
        </div>

        <!-- Search bar -->
        <form class="search-bar mx-4 d-flex align-items-center position-relative" style="max-width: 350px; width: 100%;">
          <input
            type="text"
            class="form-control rounded-pill ps-5 py-2"
            placeholder="Bạn tìm gì..."
            aria-label="Tìm kiếm"
          >
          <i class="fas fa-search position-absolute" style="left: 15px; color: #999;"></i>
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
                class="rounded-circle d-flex justify-content-center align-items-center border"
                style="width: 40px; height: 40px; overflow: hidden;"
              >
                <img 
                  :src="getImageSrc(user.anhDaiDien)" 
                  alt="" 
                  class="rounded-circle"
                  style="width: 95%; height: 95%; object-fit: cover; margin: auto;"
                >
              </div>

              <span class="fw-bold ms-2">{{ user.username }}</span>
            </button>
            <ul class="dropdown-menu dropdown-menu-end">
              <li><RouterLink class="dropdown-item" to="/tai-khoan"><i class="fas fa-user-cog me-2"></i>Quản lý tài khoản</RouterLink></li>
              <li><RouterLink class="dropdown-item" to="/khach-hang/don-hang"><i class="fas fa-history me-2"></i>Lịch sử đơn hàng</RouterLink></li>
              <li v-if="user.role === 'QuanTri' || user.role === 'NhanVien'"><RouterLink class="dropdown-item" to="/admin"><i class="fas fa-user-shield me-2"></i>Trang quản trị</RouterLink></li>
              <li><hr class="dropdown-divider" /></li>
              <li><a @click="logout" class="dropdown-item text-danger" style="cursor: pointer;"><i class="fas fa-sign-out-alt me-2"></i>Đăng xuất</a></li>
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
          <RouterLink to="/gio-hang" class="btn btn-outline-primary position-relative">
            <i class="fas fa-shopping-cart"></i>
            <span class="ms-1">Giỏ hàng</span>
            <span v-if="cartCount > 0" class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">{{ cartCount }}</span>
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
        
        <span>Tech Store</span>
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
    return "https://via.placeholder.com/300x200?text=No+Image";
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
  z-index: 1000;
  background: #ffffff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

nav {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}



.mobile-nav {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 1000;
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
.search-bar input::placeholder {
  color: #6c757d;
  font-size: 14px;
}

/* Input tìm kiếm */
.search-bar input.form-control {
  background-color: #fff;
  border: none;
  border-radius: 50px;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
  transition: all 0.3s ease;
}

.search-bar input.form-control:focus {
  outline: none;
  box-shadow: 0 0 8px rgba(0,0,0,0.2);
}

/* Icon search */
.search-bar i.fas.fa-search {
  pointer-events: none;
  transition: color 0.3s;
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


</style>
