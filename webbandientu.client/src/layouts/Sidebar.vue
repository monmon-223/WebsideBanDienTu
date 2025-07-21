<template>
  <div class="sidebar" :class="{ 'sidebar-collapsed': isCollapsed }">
    <!-- Logo -->
    <div class="sidebar-logo">
      <img src="/src/assets/vue.svg" alt="Logo" class="logo-img" v-if="!isCollapsed" />
      <i class="fas fa-bars toggle-btn" @click="toggleSidebar"></i>
    </div>

    <!-- Menu Items -->
    <ul class="menu-list">
      <!-- Nhóm Quản Lý Đơn Hàng -->
      <li class="menu-group" v-if="!isCollapsed">
        <span class="menu-group-title">Đơn Hàng</span>
      </li>
      <li v-for="item in donHangItems" :key="item.path" class="menu-item"
        :class="{ 'active': $route.path === item.path }">
        <router-link :to="item.path" class="menu-link">
          <i :class="item.icon"></i>
          <span class="menu-text" v-if="!isCollapsed">{{ item.name }}</span>
        </router-link>
      </li>

      <!-- Nhóm Quản Lý Sản Phẩm -->
      <li class="menu-group" v-if="!isCollapsed">
        <span class="menu-group-title">Sản Phẩm</span>
      </li>
      <li v-for="item in sanPhamItems" :key="item.path" class="menu-item"
        :class="{ 'active': $route.path === item.path }">
        <router-link :to="item.path" class="menu-link">
          <i :class="item.icon"></i>
          <span class="menu-text" v-if="!isCollapsed">{{ item.name }}</span>
        </router-link>
      </li>

      <!-- Nhóm Quản Lý Danh Mục -->
      <li class="menu-group" v-if="!isCollapsed">
        <span class="menu-group-title">Danh Mục</span>
      </li>
      <li v-for="item in danhMucItems" :key="item.path" class="menu-item"
        :class="{ 'active': $route.path === item.path }">
        <router-link :to="item.path" class="menu-link">
          <i :class="item.icon"></i>
          <span class="menu-text" v-if="!isCollapsed">{{ item.name }}</span>
        </router-link>
      </li>

      <!-- Nhóm Quản Lý Thương Hiệu -->
      <li class="menu-group" v-if="!isCollapsed">
        <span class="menu-group-title">Thương Hiệu</span>
      </li>
      <li v-for="item in thuongHieuItems" :key="item.path" class="menu-item"
        :class="{ 'active': $route.path === item.path }">
        <router-link :to="item.path" class="menu-link">
          <i :class="item.icon"></i>
          <span class="menu-text" v-if="!isCollapsed">{{ item.name }}</span>
        </router-link>
      </li>

      <!-- Nhóm Quản Lý Giao Diện -->
      <li class="menu-group" v-if="!isCollapsed">
        <span class="menu-group-title">Giao Diện</span>
      </li>
      <li v-for="item in giaoDienItems" :key="item.path" class="menu-item"
        :class="{ 'active': $route.path === item.path }">
        <router-link :to="item.path" class="menu-link">
          <i :class="item.icon"></i>
          <span class="menu-text" v-if="!isCollapsed">{{ item.name }}</span>
        </router-link>
      </li>

      <li class="menu-group" v-if="!isCollapsed">
        <span class="menu-group-title">Đánh giá</span>
      </li>
      <li v-for="item in danhGiaItems" :key="item.path" class="menu-item"
        :class="{ 'active': $route.path === item.path }">
        <router-link :to="item.path" class="menu-link">
          <i :class="item.icon"></i>
          <span class="menu-text" v-if="!isCollapsed">{{ item.name }}</span>
        </router-link>
      </li>
      <li class="menu-group" v-if="!isCollapsed">
        <span class="menu-group-title">Khuyến mãi</span>
      </li>
      <li v-for="item in khuyenMaiItems" :key="item.path" class="menu-item"
        :class="{ 'active': $route.path === item.path }">
        <router-link :to="item.path" class="menu-link">
          <i :class="item.icon"></i>
          <span class="menu-text" v-if="!isCollapsed">{{ item.name }}</span>
        </router-link>
      </li>
    </ul>

    <!-- Đăng Xuất -->
    <div class="sidebar-footer" v-if="!isCollapsed">
      <button class="btn btn-danger modern-btn w-100" @click="logout">
        <i class="fas fa-sign-out-alt me-2"></i>Đăng Xuất
      </button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AdminSidebar',
  data() {
    return {
      isCollapsed: false,
      donHangItems: [
        { name: 'Quản Lý Đơn Hàng', icon: 'fas fa-shopping-cart', path: '/admin/don-hang' }
      ],
      sanPhamItems: [
        { name: 'Quản Lý Sản Phẩm', icon: 'fas fa-box', path: '/admin/san-pham' },
        { name: 'Thông Số Sản Phẩm', icon: 'fas fa-cogs', path: '/admin/thong-so-san-pham' },
        { name: 'Thông Tin Sản Phẩm', icon: 'fas fa-info-circle', path: '/admin/thong-tin-san-pham' },
        { name: 'Media Sản Phẩm', icon: 'fas fa-image', path: '/admin/media-san-pham' }
      ],
      danhMucItems: [
        { name: 'Quản Lý Danh Mục', icon: 'fas fa-list', path: '/admin/danh-muc' },
        { name: 'Danh Mục Thông Số', icon: 'fas fa-tags', path: '/admin/danh-muc-thong-so' }
      ],
      thuongHieuItems: [
        { name: 'Quản Lý Thương Hiệu', icon: 'fas fa-shield-alt', path: '/admin/thuong-hieu' }
      ],
      giaoDienItems: [
        { name: 'Quản Lý Banner', icon: 'fas fa-ad', path: '/admin/banner' }
      ],
      danhGiaItems: [
        { name: 'Quản Lý Đánh giá', icon: 'fas fa-ad', path: '/admin/danh-gia' }
      ],
      khuyenMaiItems: [
        { name: 'Quản Lý Khuyến mãi', icon: 'fas fa-ad', path: '/admin/khuyen-mai' }
      ]
    };
  },
  methods: {
    toggleSidebar() {
      this.isCollapsed = !this.isCollapsed;
    },
    logout() {
      localStorage.removeItem('token');
      this.$router.push('/login');
    }
  }
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css');

.sidebar {
  width: 250px;
  height: 100vh;
  background: linear-gradient(180deg, #2d3748 0%, #1a202c 100%);
  color: white;
  position: fixed;
  top: 0;
  left: 0;
  transition: width 0.3s ease;
  display: flex;
  flex-direction: column;
  z-index: 1000;
}

.sidebar-collapsed {
  width: 70px;
}

.sidebar-logo {
  padding: 1.5rem 1rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-img {
  width: 40px;
  height: 40px;
  object-fit: contain;
}

.toggle-btn {
  cursor: pointer;
  font-size: 1.2rem;
  color: #a0aec0;
}

.toggle-btn:hover {
  color: #ffffff;
}

.menu-list {
  list-style: none;
  padding: 0;
  margin: 0;
  flex-grow: 1;
}

.menu-group {
  padding: 0.5rem 1.5rem;
  margin: 0.5rem 0;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.menu-group-title {
  font-size: 0.85rem;
  font-weight: 600;
  color: #a0aec0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.menu-item {
  margin: 0.2rem 0;
}

.menu-link {
  display: flex;
  align-items: center;
  padding: 0.75rem 1.5rem;
  color: #a0aec0;
  text-decoration: none;
  transition: all 0.3s ease;
}

.menu-link:hover,
.menu-item.active .menu-link {
  background: rgba(90, 103, 216, 0.2);
  color: #ffffff;
}

.menu-link i {
  font-size: 1.2rem;
  width: 30px;
  text-align: center;
}

.menu-text {
  margin-left: 1rem;
  font-weight: 500;
}

.sidebar-footer {
  padding: 1rem;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.modern-btn {
  padding: 0.6rem 1rem;
  border-radius: 8px;
  font-weight: 600;
  border: none;
  transition: all 0.3s ease;
}

.modern-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

@media (max-width: 768px) {
  .sidebar {
    width: 70px;
  }

  .sidebar-logo {
    justify-content: center;
  }

  .logo-img,
  .menu-text,
  .sidebar-footer,
  .menu-group-title {
    display: none;
  }

  .sidebar-collapsed {
    width: 70px;
  }

  .menu-link {
    justify-content: center;
  }

  .menu-link i {
    margin: 0;
  }
}
</style>
