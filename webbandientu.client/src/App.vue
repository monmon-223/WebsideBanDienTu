<script setup>
import { ref, provide, onMounted } from 'vue'
import { api } from '@/services/api'

const cartCount = ref(0)

const loadCartCount = async () => {
  try {
    const res = await api.get(`/gio-hang/count`);
    cartCount.value = res || 0; // ✅ Lấy đúng field "data"
    console.log("🧮 Cart count (API):", cartCount.value);
  } catch (error) {
    console.error("❌ Lỗi lấy cart count:", error.data?.message || error.message);
    cartCount.value = 0;
  }
}

provide('cartCount', cartCount)
provide('loadCartCount', loadCartCount)

onMounted(() => {
  loadCartCount()
})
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

