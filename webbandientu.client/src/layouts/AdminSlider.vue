<template>
  <div class="d-flex">
    <!-- Sidebar -->
    <div :class="['sidebar bg-primary text-white flex-column flex-shrink-0 p-3', { collapsed: isCollapsed }]">
      <!-- Logo -->
      <div class="d-flex align-items-center mb-3 border-bottom border-opacity pb-2">
        <i class="fas fa-crown text-warning fs-4 me-2"></i>
        <span v-if="!isCollapsed" class="fw-bold fs-5">ADMIN PANEL</span>
      </div>

      <!-- User -->
      <div class="d-flex align-items-center border-bottom border-opacity pb-2 mb-3">
        <div class="rounded-circle bg-light d-flex justify-content-center align-items-center" style="width: 40px; height: 40px;">
          <i class="fas fa-user text-primary"></i>
        </div>
        <div v-if="!isCollapsed" class="ms-2">
          <div class="fw-medium">{{ user.username || 'Quản trị viên' }}</div>
          <small>{{ formatRole(user.role) || 'Super Admin' }}</small>
        </div>
      </div>

      <!-- Menu -->
      <ul class="nav nav-pills flex-column mb-auto">
        <li>
          <a :href="`/admin`" :class="['nav-link', isActive('/admin') ? 'bg-white bg-opacity-10 text-white' : 'text-white']">
            <i class="fas fa-tachometer-alt me-2"></i>
            <span v-if="!isCollapsed">Bảng điều khiển</span>
          </a>
        </li>

        <li v-if="!isCollapsed" class="text-uppercase small text-white-50 mt-3 mb-1 ps-2">Quản lý sản phẩm</li>
        
        <li>
          <a :href="`/admin/san-pham`" :class="['nav-link', isActive('/admin/san-pham') ? 'bg-white bg-opacity-10 text-white' : 'text-white']">
            <i class="fas fa-box me-2"></i>
            <span v-if="!isCollapsed">Sản phẩm</span>
          </a>
        </li>

        <li>
          <a :href="`/admin/danh-muc`" :class="['nav-link', isActive('/admin/danh-muc') ? 'bg-white bg-opacity-10 text-white' : 'text-white']">
            <i class="fas fa-list me-2"></i>
            <span v-if="!isCollapsed">Danh mục sản phẩm</span>
          </a>
        </li>

        <li>
          <a :href="`/admin/thuong-hieu`" :class="['nav-link', isActive('/admin/thuong-hieu') ? 'bg-white bg-opacity-10 text-white' : 'text-white']">
            <i class="fas fa-tags me-2"></i>
            <span v-if="!isCollapsed">Thương hiệu</span>
          </a>
        </li>

        <li>
          <a :href="`/admin/thong-tin-san-pham`" :class="['nav-link', isActive('/admin/thong-tin-san-pham') ? 'bg-white bg-opacity-10text-white' : 'text-white']">
            <i class="fas fa-info-circle me-2"></i>
            <span v-if="!isCollapsed">Thông tin</span>
          </a>
        </li>

        <li>
          <a :href="`/admin/media-san-pham`" :class="['nav-link', isActive('/admin/media-san-pham') ? 'bg-white bg-opacity-10 text-white' : 'text-white']">
            <i class="fas fa-images me-2"></i>
            <span v-if="!isCollapsed">Media</span>
          </a>
        </li>

        <li v-if="!isCollapsed" class="text-uppercase small text-white-50 mt-3 mb-1 ps-2">Thông số kỹ thuật</li>

        <li>
          <a :href="`/admin/danh-muc-thong-so`" :class="['nav-link', isActive('/admin/danh-muc-thong-so') ? 'bg-white bg-opacity-10 text-white' : 'text-white']">
            <i class="fas fa-layer-group me-2"></i>
            <span v-if="!isCollapsed">Danh mục thông số</span>
          </a>
        </li>

        <li>
          <a :href="`/admin/thong-so-san-pham`" :class="['nav-link', isActive('/admin/thong-so-san-pham') ? 'bg-white bg-opacity-10 text-white' : 'text-white']">
            <i class="fas fa-cogs me-2"></i>
            <span v-if="!isCollapsed">Thông số</span>
          </a>
        </li>

        <li v-if="!isCollapsed" class="text-uppercase small text-white-50 mt-3 mb-1 ps-2">Đơn hàng</li>

        <li>
          <a :href="`/admin/don-hang`" :class="['nav-link', isActive('/admin/don-hang') ? 'bg-white bg-opacity-10 text-white' : 'text-white']">
            <i class="fas fa-shopping-cart me-2"></i>
            <span v-if="!isCollapsed">Đơn hàng</span>
          </a>
        </li>
      </ul>

      <!-- Collapse button -->
      <div class="border-top border-opacity pt-2 text-end">
        <button class="btn btn-sm text-white" @click="toggleSidebar">
          <i :class="isCollapsed ? 'fas fa-chevron-right' : 'fas fa-chevron-left'"></i>
        </button>
      </div>
    </div>

    <!-- Content -->
    <div :class="['flex-grow-1', { 'content-expanded': isCollapsed }]">
      <!-- Navbar -->
      <nav class="navbar navbar-light bg-light shadow-sm px-3">
        <button class="btn btn-outline-secondary d-md-none" @click="toggleSidebar">
          <i class="fas fa-bars"></i>
        </button>
        <span class="navbar-brand mb-0 h1">Bảng điều khiển</span>
        <div class="d-flex align-items-center">
          <button class="btn position-relative me-3">
            <i class="fas fa-bell"></i>
            <span class="position-absolute top-0 start-100 translate-middle p-1 bg-danger border border-light rounded-circle"></span>
          </button>
          <button class="btn position-relative me-3">
            <i class="fas fa-envelope"></i>
            <span class="position-absolute top-0 start-100 translate-middle p-1 bg-primary border border-light rounded-circle"></span>
          </button>
          <div class="rounded-circle bg-primary bg-opacity-25 d-flex justify-content-center align-items-center" style="width: 40px; height: 40px;">
            <i class="fas fa-user text-primary"></i>
          </div>
        </div>
      </nav>

      <!-- Nội dung -->
      <main class="content-scroll p-4 flex-grow-1">
        <slot />
      </main>
      
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute } from 'vue-router'

const isCollapsed = ref(false)
const toggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
}

// Lấy route hiện tại
const route = useRoute()

const isActive = (path) => {
  return route.path === path
}

// Lấy user từ localStorage
const userData = localStorage.getItem('user')
const user = ref({
  username: '',
  role: '',
  maTaiKhoan: ''
})
if (userData) {
  try {
    user.value = JSON.parse(userData)
  } catch (e) {
    console.error('❌ Lỗi parse user localStorage:', e)
  }
}

const formatRole = (role) => {
  if (role === 'QuanTri') return 'Quản trị'
  if (role === 'NhanVien') return 'Nhân viên'
  return role
}
</script>

<style scoped>
.sidebar {
  width: 250px;
  transition: all 0.3s ease;
}
.sidebar.collapsed {
  width: 80px;
}
.content-expanded {
  margin-left: 80px;
}
.navbar .btn {
  color: #6c757d;
}
.border-opacity {
  border-color: rgba(255, 255, 255, 0.2) !important;
}
.sidebar {
  width: 250px;
  transition: all 0.3s ease;
}
.sidebar.collapsed {
  width: 80px;
}
.content-expanded {
  margin-left: 80px;
}
.content-scroll {
  overflow-y: auto;
  height: calc(100vh - 56px); /* 56px = chiều cao navbar Bootstrap mặc định, điều chỉnh nếu khác */
}
.navbar .btn {
  color: #6c757d;
}
.border-opacity {
  border-color: rgba(255, 255, 255, 0.2) !important;
}
</style>
