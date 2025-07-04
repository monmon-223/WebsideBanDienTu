```vue
<template>
  <header class="admin-header">
    <div class="header-left">
      <i class="fas fa-bars toggle-btn" @click="toggleSidebar"></i>
      <h1 class="page-title">{{ currentPageTitle }}</h1>
    </div>
    <div class="header-right">
      <div class="user-info" @click="toggleUserMenu">
        <img :src="userAvatar" alt="Avatar" class="user-avatar" />
        <span class="user-name" v-if="!isMobile">{{ userName }}</span>
        <i class="fas fa-chevron-down ms-2" v-if="!isMobile"></i>
      </div>
      <div class="user-menu" v-if="showUserMenu">
        <button class="user-menu-item" @click="logout">
          <i class="fas fa-sign-out-alt me-2"></i>Đăng Xuất
        </button>
      </div>
    </div>
  </header>
</template>

<script>
import axios from 'axios';

export default {
  name: 'AdminHeader',
  data() {
    return {
      userName: 'Admin',
      userAvatar: 'https://via.placeholder.com/32',
      baseUrl: 'http://localhost:8080',
      apiUrl: 'http://localhost:8080/api/admin',
      showUserMenu: false,
      isMobile: window.innerWidth <= 768
    };
  },
  computed: {
    currentPageTitle() {
      return this.$route.meta.title || this.$route.name || 'Trang Quản Trị';
    }
  },
  mounted() {
    this.fetchUserInfo();
    window.addEventListener('resize', this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize);
  },
  methods: {
    async fetchUserInfo() {
      try {
        const response = await axios.get(`${this.apiUrl}/taikhoan/me`, {
          headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
        });
        this.userName = response.data.hoTen || 'Admin';
        this.userAvatar = response.data.avatarUrl
          ? `${this.baseUrl}${response.data.avatarUrl}`
          : 'https://via.placeholder.com/32';
      } catch (error) {
        console.error('Lỗi khi tải thông tin người dùng:', error);
        this.userName = 'Admin';
        this.userAvatar = 'https://via.placeholder.com/32';
      }
    },
    toggleSidebar() {
      this.$emit('toggle-sidebar');
    },
    toggleUserMenu() {
      this.showUserMenu = !this.showUserMenu;
    },
    logout() {
      localStorage.removeItem('token');
      localStorage.removeItem('sidebarCollapsed');
      this.$router.push('/login');
      this.showUserMenu = false;
    },
    handleResize() {
      this.isMobile = window.innerWidth <= 768;
    }
  }
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css');

.admin-header {
  position: fixed;
  top: 0;
  left: 250px;
  right: 0;
  height: 50px;
  background: linear-gradient(180deg, #2d3748 0%, #1a202c 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 1rem;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
  z-index: 900;
  transition: left 0.3s ease;
}

.admin-header.sidebar-collapsed {
  left: 70px;
}

.header-left {
  display: flex;
  align-items: center;
}

.toggle-btn {
  cursor: pointer;
  font-size: 1.1rem;
  padding: 0.5rem;
  border-radius: 4px;

}

.toggle-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

.page-title {
  font-size: 1.2rem;
  font-weight: 600;
  margin: 0 1rem;
  white-space: nowrap;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0.3rem 0.5rem;
  border-radius: 4px;

}

.user-info:hover {
  background: rgba(255, 255, 255, 0.1);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 0.5rem;
}

.user-name {
  font-weight: 500;
  font-size: 0.95rem;
}

.user-menu {
  position: absolute;
  top: 50px;
  right: 1rem;
  background: #2d3748;
  color: white;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  padding: 0.5rem 0;
  z-index: 1000;
}

.user-menu-item {
  display: block;
  width: 100%;
  padding: 0.5rem 1rem;
  text-align: left;
  background: none;
  border: none;
  color: white;
  font-weight: 500;
  cursor: pointer;
}

.user-menu-item:hover {
  background: rgba(255, 255, 255, 0.15);
}

@media (max-width: 768px) {
  .admin-header {
    left: 70px;
  }

  .page-title {
    font-size: 1rem;
    margin-left: 0.5rem;
  }

  .user-name {
    display: none;
  }

  .user-info {
    padding: 0.2rem 0.3rem;
  }

  .user-avatar {
    margin-right: 0.3rem;
  }
}
</style>
```