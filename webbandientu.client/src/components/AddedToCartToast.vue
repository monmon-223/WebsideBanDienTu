<template>
  <div class="d-flex align-items-center">
    <div class="added-toast d-flex flex-column align-items-center justify-content-center p-3 shadow-sm">
      <p class="mb-1  text-success mb-2">Đã thêm vào giỏ hàng</p>
      <button class="btn w-100" @click="goToCart">Xem giỏ hàng</button>

    </div>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";

const router = useRouter();



const props = defineProps({
  router: Object
});

const goToCart = () => {
  props.router.push("/gio-hang");
};

</script>

<style scoped>
.added-toast {
  background-color: #fff;
  border-radius: 10px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  padding: 8px;
  width: 80%;
  flex-direction: column;
   border: 1px solid #ddd; 
}

.added-toast p {
  font-size: 1rem;
  margin-bottom: 8px;
  color: #020202; /* màu xanh thành công */
}

.added-toast button {
  width: 100%; /* Gần full chiều ngang */
  font-size: 0.95rem;
  padding: 6px 0;
  border-radius: 6px;
  background-color: rgba(95, 196, 255, 0.164);
  color: rgb(5, 112, 205);
  font-weight: 700;
}



</style>
