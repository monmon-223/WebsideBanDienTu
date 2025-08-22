<template>
  <div class="d-flex flex-column min-vh-100">
    <Navbar />

    <main class="flex-grow-1 bg-gray-50">
      <div class=" p-1 ">
        <slot />
      </div>
      
      
    </main>

    <!-- <Footer /> -->
    <Footer />
    <div v-if="role == 'QuanTri' || role == 'NhanVien'">
      
    </div>
    <div v-else>
      <TawkWidget /> 
    </div>
    
  </div>
</template>

<script setup>
import Navbar from './NavBar.vue';
import Footer from './Footer.vue';
import TawkWidget from '@/components/TawkWidget.vue'
import { useAuth } from '@/context/useAuth'

const { role, user, logout } = useAuth()

import './layout.css';
</script>

<style scoped>
@media (max-width: 767px) {
  main {
    padding-top: 70px; /* Hoặc đúng chiều cao của .mobile-nav */
  }
}

</style>
