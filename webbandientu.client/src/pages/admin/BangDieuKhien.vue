<template>
  <div>
    <h2 class="mb-4 fw-bold">Bảng điều khiển Admin</h2>

    <!-- Cards thống kê -->
    <div class="row g-4 mb-5">
      <div class="col-md-3" v-for="(item, idx) in cards" :key="idx">
        <div class="card shadow-sm text-center p-3 stat-card hover-card border-0">
          <div :class="item.iconContainer" style="width: 50px; height: 50px;">
            <i :class="item.icon"></i>
          </div>
          <h6 class="text-muted mb-1">{{ item.title }}</h6>
          <h4 class="fw-bold">{{ item.value }}</h4>
          <div :class="item.growthClass + ' small mt-1'">
            <i :class="item.growthIcon"></i> {{ item.growthText }}
          </div>
        </div>
      </div>
    </div>

    <!-- Đơn hàng gần đây -->
    <div class="mb-5">
        <h4 class="fw-bold mb-3">Đơn hàng gần đây</h4>
        <div class="table-responsive rounded-4 shadow-sm overflow-hidden card-style">
            <table class="table align-middle modern-table mb-0">
            <thead>
                <tr>
                <th>Mã đơn</th>
                <th>Khách hàng</th>
                <th>Ngày đặt</th>
                <th>Tổng tiền</th>
                <th>Trạng thái</th>
                <th>Hành động</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="order in recentOrders" :key="order.id">
                <td class="fw-semibold text-primary">{{ order.code }}</td>
                <td class="text-muted">{{ order.customer }}</td>
                <td>{{ order.date }}</td>
                <td>{{ formatCurrency(order.total) }}</td>
                <td>
                    <span :class="statusClass(order.status)" class="badge rounded-pill px-3 py-2 fw-semibold small-text">
                    {{ order.status }}
                    </span>
                </td>
                <td><a href="#" class="text-primary fw-semibold"main>Xem</a></td>
                </tr>
            </tbody>
            </table>
            <div class="px-3 py-2 text-end">
            <a href="#" class="text-primary fw-semibold">Xem tất cả đơn hàng →</a>
            </div>
        </div>
    </div>

    <!-- Sản phẩm bán chạy & Hoạt động -->
    <div class="row g-4">  
        <div class="col-lg-6">
            <div class="card shadow-sm p-3 rounded-4 no-border-item">
                <h5 class="fw-bold mb-3">Sản phẩm bán chạy</h5>
                <ul class="list-group list-group-flush">
                <li v-for="(product, idx) in topProducts" :key="idx" class="list-group-item d-flex align-items-center ">
                    <img
                    :src="product.image || '/images/no-image.png'"
                    alt="Ảnh sản phẩm"
                    class="me-3 rounded-3"
                    style="width: 40px; height: 40px; object-fit: cover;"
                    />
                    <div class="flex-grow-1">
                    <div class="fw-semibold">{{ product.name }}</div>
                    <small class="text-muted">Đã bán: {{ product.sold }}</small>
                    </div>
                    <span class="fw-bold text-primary">{{ formatCurrency(product.price) }}</span>
                </li>
                </ul>
            </div>
        </div>

        <div class="col-lg-6">
            <div class="card shadow-sm p-3 rounded-4 no-border-item" >
                <h5 class="fw-bold mb-3">Hoạt động gần đây</h5>
                <ul class="list-group list-group-flush">
                <li v-for="(activity, index) in recentActivities" :key="index" class="list-group-item d-flex align-items-center">
                    <div
                    class="rounded-circle d-flex justify-content-center align-items-center me-3"
                    :style="`width: 36px; height: 36px; background-color: ${activity.color}; color: white;`"
                    >
                    <i :class="activity.icon"></i>
                    </div>
                    <div>
                    <div class="fw-medium">{{ activity.title }}</div>
                    <small class="text-muted">{{ activity.time }}</small>
                    </div>
                </li>
                </ul>
            </div>
        </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const formatCurrency = (value) => {
  return value.toLocaleString('vi-VN', { style: 'currency', currency: 'VND' })
}

const stats = ref({
  totalProducts: 1248,
  newOrders: 56,
  revenue: 245800000,
  newCustomers: 89,
})

const cards = ref([
  {
    title: 'Tổng sản phẩm',
    value: stats.value.totalProducts,
    icon: 'fas fa-box text-primary',
    iconContainer: 'rounded-circle bg-primary bg-opacity-10 d-flex align-items-center justify-content-center mx-auto mb-2',
    growthText: '12% so với tháng trước',
    growthClass: 'text-success',
    growthIcon: 'fas fa-arrow-up'
  },
  {
    title: 'Đơn hàng mới',
    value: stats.value.newOrders,
    icon: 'fas fa-shopping-cart text-success',
    iconContainer: 'rounded-circle bg-success bg-opacity-10 d-flex align-items-center justify-content-center mx-auto mb-2',
    growthText: '5% so với tuần trước',
    growthClass: 'text-success',
    growthIcon: 'fas fa-arrow-up'
  },
  {
    title: 'Doanh thu',
    value: formatCurrency(stats.value.revenue),
    icon: 'fas fa-dollar-sign text-warning',
    iconContainer: 'rounded-circle bg-warning bg-opacity-10 d-flex align-items-center justify-content-center mx-auto mb-2',
    growthText: '2% so với tháng trước',
    growthClass: 'text-danger',
    growthIcon: 'fas fa-arrow-down'
  },
  {
    title: 'Khách hàng mới',
    value: stats.value.newCustomers,
    icon: 'fas fa-users text-info',
    iconContainer: 'rounded-circle bg-info bg-opacity-10 d-flex align-items-center justify-content-center mx-auto mb-2',
    growthText: '8% so với tuần trước',
    growthClass: 'text-success',
    growthIcon: 'fas fa-arrow-up'
  }
])

const recentOrders = ref([
  { id: 1, code: '#ORD-2023-001', customer: 'Nguyễn Văn A', date: '15/06/2023', total: 5250000, status: 'Đã giao' },
  { id: 2, code: '#ORD-2023-002', customer: 'Trần Thị B', date: '14/06/2023', total: 3120000, status: 'Đang xử lý' },
  { id: 3, code: '#ORD-2023-003', customer: 'Lê Văn C', date: '13/06/2023', total: 7800000, status: 'Đang giao' },
])

const topProducts = ref([
  { name: 'iPhone 13 Pro Max', sold: 245, price: 25990000, image: '/images/iphone.jpg' },
  { name: 'Samsung Galaxy S22 Ultra', sold: 189, price: 23990000, image: '/images/samsung.jpg' },
  { name: 'MacBook Air M1', sold: 156, price: 21990000, image: '/images/macbook.jpg' },
])


const recentActivities = ref([
  {
    title: 'Đơn hàng #ORD-2023-004 đã được giao',
    time: '2 giờ trước',
    icon: 'fas fa-check',
    color: '#d1fae5' // Xanh nhạt
  },
  {
    title: 'Thêm 5 sản phẩm mới',
    time: '5 giờ trước',
    icon: 'fas fa-plus',
    color: '#e0f2fe' // Xanh dương nhạt
  },
  {
    title: '3 khách hàng mới đăng ký',
    time: '1 ngày trước',
    icon: 'fas fa-user',
    color: '#ede9fe' // Tím nhạt
  },
])


const statusClass = (status) => {
  if (status === 'Đã giao') return 'bg-success text-white'
  if (status === 'Đang xử lý') return 'bg-warning text-dark'
  if (status === 'Đang giao') return 'bg-info text-white'
  return 'bg-secondary text-white'
}

onMounted(() => {
  // Có thể fetch API ở đây nếu muốn
})
</script>

<style scoped>
a {
  text-decoration: none !important;
}
.hover-card {
  transition: all 0.3s ease;
  border-radius: 12px;
}
.hover-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
}

.stat-card {
  border-radius: 16px;
  background: linear-gradient(135deg, #ffffff, #f9fafe);
}

.modern-table thead {
  background: linear-gradient(135deg, #f7fafc 0%, #edf2f7 100%);
  border: none;
}

.modern-table thead th {
  border: none;
  padding: 1rem;
  font-weight: 600;
  color: #2d3748;
}

.modern-table tbody td {
  border: none;
  padding: 0.9rem 1rem;
}

.modern-table tbody tr {
  transition: all 0.2s ease;
  border-bottom: 1px solid #e9ecef; /* ✅ kẻ mờ giữa các hàng */
}

.modern-table tbody tr:hover {
  background: #f8f9fa;
}

.modern-table tbody tr:last-child {
  border-bottom: none; /* Bỏ viền dưới cho hàng cuối */
}
.list-group-item {
  border: none !important;
  border-bottom: 1px solid #cccccd7e !important;
}

.list-group-item:last-child {
  border-bottom: none !important;
}

.no-border-item {
  border: none !important;
}

</style>
