<template>

  <div class="bg-gray-50">
    <component :is="layouts[currentLayout]">
      <router-view />
    </component>
  </div>
</template>





<script setup>
import { ref, provide, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import ManagerLayout from './layouts/managerlaout/ManagerLayout.vue';
import PublicLayout from './layouts/Layout.vue';
import { api } from '@/services/api';

const layouts = {
  ManagerLayout,
  PublicLayout
}

const currentLayout = ref('PublicLayout');  // Mặc định layout Public

const cartCount = ref(0);

const loadCartCount = async () => {
  try {
    const res = await api.get(`/gio-hang/count`);
    cartCount.value = res || 0;
    console.log("🧮 Cart count (API):", cartCount.value);
  } catch (error) {
    console.error("❌ Lỗi lấy cart count:", error.data?.message || error.message);
    cartCount.value = 0;
  }
}

provide('cartCount', cartCount);
provide('loadCartCount', loadCartCount);

onMounted(() => {
  loadCartCount();
});

// Giả sử sau này bạn có logic để đổi layout:
const router = useRouter();
router.afterEach((to) => {
  if (to.meta.layout === 'Manager') {
    currentLayout.value = 'ManagerLayout';
  } else {
    currentLayout.value = 'PublicLayout';
  }
});
</script>







<style>



.custom-toast-no-bg {
  background: transparent !important;
  box-shadow: none !important;
  padding: 0 !important;
}

.custom-toast-body-no-bg {
  background: transparent !important;
  padding: 0 !important;
}

.app-container {
  min-height: 100vh;
  overflow-x: hidden;
}


/* Ảnh bay */
.fly-clone {
  box-shadow: 0 8px 24px rgba(0,0,0,.18);
  background: #fff;
}

/* Ripple ở icon giỏ */
.cart-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0; height: 0;
  border: 2px solid #0d6efd;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  animation: cartRipple .6s ease-out forwards;
  pointer-events: none;
}
@keyframes cartRipple {
  to { width: 42px; height: 42px; opacity: 0; }
}


</style>
