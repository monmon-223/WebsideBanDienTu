<template>
  <div class="public-layout">
    <router-view />
  </div>
</template>

<script>
export default {
  name: 'PublicLayout'
};
</script>

<style scoped>
.public-layout {
  min-height: 100vh;
  background: #f0f4f8;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>