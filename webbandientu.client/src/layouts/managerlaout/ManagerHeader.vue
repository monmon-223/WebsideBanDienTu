<template>
  <header class="admin-header" :class="{ 'sidebar-collapsed': isSidebarCollapsed }">
    <div class="header-content flex items-center justify-between w-full h-full px-4">

      <!-- 🔧 Left: Title -->
      <div class="header-left flex items-center space-x-4">
        <div class="system-icon">
          <i class="fas fa-cog text-white text-xl"></i>
        </div>
        <h1 class="page-title text-xl font-bold text-white">{{ currentPageTitle }}</h1>
      </div>

      <!-- 👤 Right: User Dropdown -->
      <div class="header-right flex items-center space-x-4">
        <div class="user-dropdown-wrapper position-relative me-3">
          <div class="d-flex align-items-center p-1 dropdown-trigger" style="cursor: pointer;">
            <div class="rounded-circle d-flex justify-content-center align-items-center border-1"
                style="width: 40px; height: 40px; overflow: hidden;">
              <img
                :src="getImageSrc(user.anhDaiDien || 'uploads/img/avatar/avata-mac-dinh.png')"
                alt="avatar"
                class="rounded-circle"
                style="width: 95%; height: 95%; object-fit: cover;"
              />
            </div>
            <span class="fw-bold ms-2 text-white">{{ user.username }}</span>
          </div>

          <!-- Dropdown menu -->
          <ul class="dropdown-menu dropdown-menu-end shadow-lg show-on-hover">
            <li>
              <RouterLink class="dropdown-item" to="/tai-khoan">
                <i class="fas fa-user-cog me-2"></i>Quản lý tài khoản
              </RouterLink>
            </li>
            <li v-if="user.role === 'QuanTri' || user.role === 'NhanVien'">
              <RouterLink class="dropdown-item" to="/">
                <i class="fas fa-user-shield me-2"></i>Trang Client
              </RouterLink>
            </li>
            <li><hr class="dropdown-divider" /></li>
            <li>
              <a @click="handleLogout" class="dropdown-item text-danger" style="cursor: pointer;">
                <i class="fas fa-sign-out-alt me-2"></i>Đăng xuất
              </a>
            </li>
          </ul>
        </div>
      </div>


    </div>
  </header>
</template>

<script setup>
import { useAuth } from '@/context/useAuth';
import { useRoute, useRouter } from 'vue-router';
import { api } from '@/services/api';
import { computed } from 'vue';
// import { defineProps } from 'vue';

const props = defineProps({
  isSidebarCollapsed: Boolean
});

const route = useRoute();
const router = useRouter();

const { user, logout } = useAuth();

const currentPageTitle = computed(() =>
  route.meta.title || route.name || 'Trang Quản Trị'
);

const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080';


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


function handleLogout() {
  logout();
  router.push('/auth?tab=login');
}

</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css');

.admin-header {
  position: fixed;
  top: 0;
  left: 250px;
  right: 0;
  height: 70px;
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  color: white;
  z-index: 900;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  transition: left 0.3s ease;
}

.admin-header.sidebar-collapsed {
  left: 70px;
}

.header-content {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 1rem;
}

.header-left {
  display: flex;
  align-items: center;
}

.system-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  margin-right: 1rem;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 700;
  white-space: nowrap;
}

.header-right {
  display: flex;
  align-items: center;
}

@media (max-width: 768px) {
  .admin-header {
    left: 70px;
  }

  .system-icon {
    width: 30px;
    height: 30px;
  }

  .page-title {
    font-size: 1.2rem;
  }
}

.user-dropdown-wrapper {
  position: relative;
}
.show-on-hover {
  display: none;
  position: absolute;
  top: 100%; /* 🧠 Sát ngay bên dưới avatar */
  right: 0;
  min-width: 200px;
  background-color: white;
  border-radius: 0.25rem;
  z-index: 1000;
  padding: 0.5rem 0;
  transition: all 0.2s ease;
  opacity: 0;
  transform: translateY(5px); /* nhẹ hơn để không nhảy quá xa */
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.user-dropdown-wrapper:hover .show-on-hover {
  display: block !important;
  opacity: 1;
  transform: translateY(0);
}



</style>
