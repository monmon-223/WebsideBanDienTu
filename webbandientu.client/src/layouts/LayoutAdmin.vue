

<template>
  <div class="d-flex flex-column min-vh-100">
    <!-- Navbar -->
    <AdminSlider>
        <router-view />
    </AdminSlider>

    <!-- Nội dung chính -->
    <!-- <main class="flex-grow-1 p-4">
      <router-view />
    </main> -->
  </div>
</template>

<script setup>
import AdminSlider from './AdminSlider.vue'
</script>

<style scoped>
/* Đảm bảo chiều cao toàn trang */
.d-flex {
  min-height: 100vh;
}
</style>
