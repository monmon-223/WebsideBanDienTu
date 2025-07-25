<template>
  <div class="container py-5 text-center">
    <div v-if="status === 'PAID'" class="alert alert-success">
      <i class="fas fa-check-circle fa-3x mb-3"></i>
      <h2>Thanh toán thành công!</h2>
      <p>Đơn hàng <strong>#{{ orderCode }}</strong> của bạn đã được thanh toán.</p>
      <router-link to="/khach-hang/don-hang" class="btn btn-success mt-3">Xem đơn hàng</router-link>
    </div>

    <div v-else-if="status === 'CANCELLED'" class="alert alert-danger">
      <i class="fas fa-times-circle fa-3x mb-3"></i>
      <h2>Thanh toán thất bại hoặc bị hủy!</h2>
      <p>Đơn hàng <strong>#{{ orderCode }}</strong> chưa được thanh toán.</p>
      <router-link to="/gio-hang" class="btn btn-danger mt-3">Quay lại giỏ hàng</router-link>
    </div>

    <div v-else class="alert alert-warning">
      <i class="fas fa-exclamation-triangle fa-3x mb-3"></i>
      <h2>Không rõ trạng thái thanh toán!</h2>
      <p>Vui lòng kiểm tra lại thông tin đơn hàng.</p>
      <router-link to="/" class="btn btn-outline-warning mt-3">Quay về trang chủ</router-link>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { api } from "@/services/api";

const route = useRoute();
const orderCode = ref(null);
const status = ref(null);

onMounted(async () => {
  orderCode.value = route.query.orderCode;
  status.value = route.query.status;

  // ❗Chỉ gọi API cập nhật trạng thái nếu chưa có callback webhook (tuỳ vào cấu hình backend)
  if (orderCode.value && status.value) {
    try {
      await api.get("/don-hang/return-url", {
        params: {
          orderCode: orderCode.value,
          status: status.value,
          cancel: status.value === "CANCELLED",
          code: status.value === "PAID" ? "00" : "01"
        }
      });

      // ✅ Chỉ xóa selectedItems sau khi thanh toán thành công
      if (status.value === "PAID") {
        localStorage.removeItem("selectedItems");
      }
    } catch (error) {
      console.error("Lỗi xử lý return-url:", error);
    }
  }
});
</script>

<style scoped>
.container {
  max-width: 600px;
}
</style>
