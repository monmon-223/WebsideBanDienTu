<template>
  <div class="d-flex flex-column min-vh-100">
    <Navbar />

    <main class="flex-grow-1">
      <slot />
    </main>

    <!-- <Footer /> -->
    <Footer />

  </div>
</template>

<script setup>
import Navbar from './NavBar.vue';
import Footer from './Footer.vue';

import './layout.css';
</script>
