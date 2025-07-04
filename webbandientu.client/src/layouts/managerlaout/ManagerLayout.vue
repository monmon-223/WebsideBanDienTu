<template>
  <div class="app-container">
    <ManagerSideBar @toggle-sidebar="toggleSidebar" />
    <div class="main-content" :class="{ 'sidebar-collapsed': isSidebarCollapsed }">
      <ManagerHeader @toggle-sidebar="toggleSidebar" :is-sidebar-collapsed="isSidebarCollapsed" />
      <div class="content-wrapper">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script>
import ManagerHeader from './ManagerHeader.vue';
import ManagerSideBar from './ManagerSideBar.vue'; // Đảm bảo tên file khớp

export default {
  components: { ManagerHeader, ManagerSideBar },
  data() {
    return {
      isSidebarCollapsed: localStorage.getItem('sidebarCollapsed') === 'true'
    };
  },
  methods: {
    toggleSidebar() {
      this.isSidebarCollapsed = !this.isSidebarCollapsed;
      localStorage.setItem('sidebarCollapsed', this.isSidebarCollapsed);
    }
  }
};

</script>

<style scoped>
.app-container {
  display: flex;
  min-height: 100vh;
  width: 100%;
  overflow: hidden;
}

.main-content {
  display: flex;
  flex-direction: column;
  flex-grow: 1;
  transition: margin-left 0.3s ease;
}

.main-content.sidebar-collapsed {
  margin-left: 70px;
}

.main-content:not(.sidebar-collapsed) {
  margin-left: 250px;
}

.content-wrapper {
    margin-top: 65px;
  padding: 1rem;
  background: #f7fafc;
  min-height: calc(100vh - 60px);
  width: 100%;
  flex-grow: 1;
  overflow: auto;
}

@media (max-width: 768px) {
  .main-content {
    margin-left: 70px;
  }

  .main-content.sidebar-collapsed {
    margin-left: 70px;
  }

  .content-wrapper {
    padding: 0.5rem;
  }
}
</style>