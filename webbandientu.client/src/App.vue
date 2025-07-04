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
<template>
  <div class="app-container">
    <component :is="currentLayout">
      <router-view />
    </component>
  </div>
</template>

<script>
import { computed } from 'vue';
import { useRouter } from 'vue-router';
import ManagerLayout from './layouts/managerlaout/ManagerLayout.vue';
import PublicLayout from './layouts/publiclayout/PublicLayout.vue';

export default {
  components: {
    ManagerLayout,
    PublicLayout
  },
  setup() {
    const router = useRouter();

    const currentLayout = computed(() => {
      const isAdminRoute = router.currentRoute.value.path.startsWith('/admin') || router.currentRoute.value.path.startsWith('/nhan-vien') || router.currentRoute.value.path.startsWith('/khach-hang');
      const isAuthenticated = !!localStorage.getItem('token');
      return isAdminRoute && isAuthenticated ? 'ManagerLayout' : 'PublicLayout';
    });

    return { currentLayout };
  }
};
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  overflow-x: hidden;
}
</style>

<!-- <script setup>
   import { ref, provide } from 'vue'
</script>

<template>
  <div class="bg-gray-50">
    <router-view />
  </div>
</template>

<script>
import { computed } from 'vue';
import { useRouter } from 'vue-router';
import ManagerLayout from './layouts/managerlaout/ManagerLayout.vue';
import PublicLayout from './layouts/publiclayout/PublicLayout.vue';

export default {
  components: {
    ManagerLayout,
    PublicLayout
  },
  setup() {
    const router = useRouter();

    const currentLayout = computed(() => {
      const isAdminRoute = router.currentRoute.value.path.startsWith('/admin') || router.currentRoute.value.path.startsWith('/nhan-vien') || router.currentRoute.value.path.startsWith('/khach-hang');
      const isAuthenticated = !!localStorage.getItem('token');
      return isAdminRoute && isAuthenticated ? 'ManagerLayout' : 'PublicLayout';
    });

    return { currentLayout };
  }
};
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


</style>

</style> -->
