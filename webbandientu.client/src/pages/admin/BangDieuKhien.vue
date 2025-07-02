<template>
  <div class="container my-5">
    <h2 class="mb-4 fw-bold">Bảng điều khiển Admin</h2>

    <div class="row g-4">
      <!-- Tổng số sản phẩm -->
      <div class="col-md-3">
        <div class="card shadow-sm text-center p-3">
          <i class="fas fa-box fa-2x mb-2 text-primary"></i>
          <h5>Tổng sản phẩm</h5>
          <p class="fs-4 fw-bold">{{ stats.totalProducts }}</p>
        </div>
      </div>

      <!-- Tổng đơn hàng -->
      <div class="col-md-3">
        <div class="card shadow-sm text-center p-3">
          <i class="fas fa-shopping-cart fa-2x mb-2 text-success"></i>
          <h5>Tổng đơn hàng</h5>
          <p class="fs-4 fw-bold">{{ stats.totalOrders }}</p>
        </div>
      </div>

      <!-- Doanh thu hôm nay -->
      <div class="col-md-3">
        <div class="card shadow-sm text-center p-3">
          <i class="fas fa-dollar-sign fa-2x mb-2 text-warning"></i>
          <h5>Doanh thu hôm nay</h5>
          <p class="fs-4 fw-bold">{{ formatCurrency(stats.todayRevenue) }}</p>
        </div>
      </div>

      <!-- Số khách hàng -->
      <div class="col-md-3">
        <div class="card shadow-sm text-center p-3">
          <i class="fas fa-users fa-2x mb-2 text-info"></i>
          <h5>Khách hàng</h5>
          <p class="fs-4 fw-bold">{{ stats.totalUsers }}</p>
        </div>
      </div>
    </div>

    <div class="mt-5">
      <h4 class="fw-bold mb-3">Hoạt động gần đây</h4>
      <ul class="list-group">
        <li v-for="(activity, index) in recentActivities" :key="index" class="list-group-item">
          {{ activity }}
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const stats = ref({
  totalProducts: 0,
  totalOrders: 0,
  todayRevenue: 0,
  totalUsers: 0,
})

const recentActivities = ref([])

const formatCurrency = (value) => {
  return value.toLocaleString('vi-VN', { style: 'currency', currency: 'VND' })
}

const loadStats = async () => {
  // 🔥 Ở đây bạn sẽ gọi API thật
  stats.value = {
    totalProducts: 120,
    totalOrders: 45,
    todayRevenue: 35000000,
    totalUsers: 230,
  }

  recentActivities.value = [
    "Khách hàng Nguyễn Văn A vừa đặt đơn #1023",
    "Sản phẩm iPhone 15 Pro vừa được thêm",
    "Đơn hàng #1022 đã được giao",
    "Khách hàng Trần Thị B vừa đăng ký tài khoản",
  ]
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.card {
  transition: transform 0.2s;
}
.card:hover {
  transform: translateY(-5px);
}
</style>
