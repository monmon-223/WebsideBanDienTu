```vue
<template>
  <header class="admin-header" :class="{ 'sidebar-collapsed': isSidebarCollapsed }">
    <div class="header-content flex items-center justify-between w-full h-full px-4">
      <!-- Left Section: Title and System Info -->
      <div class="header-left flex items-center space-x-4">
        <div class="system-icon">
          <i class="fas fa-cog text-white text-xl"></i>
        </div>
        <h1 class="page-title text-xl font-bold text-white">{{ currentPageTitle }}</h1>
      </div>

      <!-- Right Section: User Info and Actions -->
      <div class="header-right flex items-center space-x-4">
        <div class="user-info relative" @click="toggleUserMenu">
          <div class="flex items-center space-x-2 cursor-pointer">
            <img :src="userAvatar" alt="Avatar" class="user-avatar w-10 h-10 rounded-full object-cover border-2 border-white/20" />
            <span class="user-name text-white font-medium hidden md:inline">{{ userName }}</span>
            <i class="fas fa-chevron-down text-white text-sm"></i>
          </div>
          <div class="user-menu absolute top-16 right-4 mt-2 bg-gray-800 text-white rounded-md shadow-lg py-2 w-48" v-if="showUserMenu">
            <button class="user-menu-item w-full text-left px-4 py-2 hover:bg-gray-700 flex items-center" @click="logout">
              <i class="fas fa-sign-out-alt mr-2"></i>Đăng Xuất
            </button>
            <button class="user-menu-item w-full text-left px-4 py-2 hover:bg-gray-700 flex items-center" @click="profile">
              <i class="fas fa-user mr-2"></i>Thông Tin
            </button>
          </div>
        </div>
      </div>
    </div>
  </header>
</template>

<script>
import axios from 'axios';

export default {
  name: 'Quanlyheader',
  props: {
    isSidebarCollapsed: Boolean
  },
  data() {
    return {
      userName: 'Admin',
      userAvatar: 'https://via.placeholder.com/40',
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
        const token = localStorage.getItem('token');
        if (token) {
          const response = await axios.get(`${this.apiUrl}/taikhoan/me`, {
            headers: { Authorization: `Bearer ${token}` }
          });
          this.userName = response.data.hoTen || 'Admin';
          this.userAvatar = response.data.avatarUrl
            ? `${this.baseUrl}${response.data.avatarUrl}`
            : 'https://via.placeholder.com/40';
        }
      } catch (error) {
        console.error('Lỗi khi tải thông tin người dùng:', error);
        this.userName = 'Admin';
        this.userAvatar = 'https://via.placeholder.com/40';
      }
    },
    toggleUserMenu() {
      this.showUserMenu = !this.showUserMenu;
    },
    logout() {
      localStorage.removeItem('token');
      localStorage.removeItem('sidebarCollapsed');
      this.$router.push('/dang-nhap');
      this.showUserMenu = false;
    },
    profile() {
      this.$router.push('/admin/thong-tin-ca-nhan');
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
  height: 70px;
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  color: white;
  display: block;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  z-index: 900;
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
  margin: 0;
  white-space: nowrap;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  padding: 0.5rem;
  border-radius: 8px;
  transition: background 0.3s ease;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.15);
}

.user-avatar {
  border: 2px solid rgba(255, 255, 255, 0.2);
}

.user-menu {
  top: 70px;
  right: 1rem;
  background: #2d3748;
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.4);
  padding: 0.5rem 0;
  z-index: 1000;
}

.user-menu-item {
  font-size: 0.95rem;
  padding: 0.5rem 1rem;
  text-align: left;
  background: none;
  border: none;
  color: white;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.3s ease;
}

.user-menu-item:hover {
  background: rgba(255, 255, 255, 0.2);
}

@media (max-width: 768px) {
  .admin-header {
    left: 70px;
  }

  .header-left {
    padding-left: 0.5rem;
  }

  .system-icon {
    width: 30px;
    height: 30px;
  }

  .page-title {
    font-size: 1.2rem;
  }

  .user-name {
    display: none;
  }

  .user-info {
    padding: 0.3rem;
  }

  .user-avatar {
    width: 8px;
    height: 8px;
  }
}
</style>
```