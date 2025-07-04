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
  <div>

      <router-view />
  </div>
</template>

<style scoped>

</style> -->
