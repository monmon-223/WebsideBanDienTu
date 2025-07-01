<script setup>
   import { ref, provide } from 'vue'
</script>

<template>
  <div class="contain">

      <router-view />
  </div>
</template>

<style>
.contain {
  background: #f1f1f18d;
}

.custom-toast-no-bg {
  background: transparent !important;
  box-shadow: none !important;
  padding: 0 !important;
}

.custom-toast-body-no-bg {
  background: transparent !important;
  padding: 0 !important;
}
</style>

