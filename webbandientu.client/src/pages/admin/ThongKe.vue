<template>
  <div class="container py-4">
    <!-- Tiêu đề -->
    <div class="mb-4 text-center">
      <h2 class="fw-bold">Trang thống kê quản trị</h2>
      <p class="text-muted">Theo dõi hiệu suất kinh doanh của cửa hàng</p>
    </div>

    <!-- Thẻ KPI -->
    <div class="row g-4 mb-4">
      <div class="col-md-3" v-for="(kpi, index) in kpis" :key="index">
        <div class="card shadow-sm">
          <div class="card-body d-flex justify-content-between align-items-center">
            <div>
              <p class="text-muted mb-1">{{ kpi.label }}</p>
              <h4 class="fw-bold">{{ kpi.value }}</h4>
              <small :class="kpi.trend > 0 ? 'text-success' : 'text-danger'">
                <i :class="kpi.trend > 0 ? 'fas fa-arrow-up' : 'fas fa-arrow-down'"></i>
                {{ Math.abs(kpi.trend) }}% so với tháng trước
              </small>
            </div>
            <div>
              <i :class="kpi.icon" class="fs-3 text-primary"></i>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Biểu đồ -->
    <div class="row g-4">
      <div class="col-lg-6">
        <div class="card">
          <div class="card-header fw-semibold">Doanh thu theo tháng</div>
          <div class="card-body">
            <canvas id="revenueChart"></canvas>
          </div>
        </div>
      </div>
      <div class="col-lg-6">
        <div class="card">
          <div class="card-header fw-semibold">Trạng thái đơn hàng</div>
          <div class="card-body">
            <canvas id="orderStatusChart"></canvas>
          </div>
        </div>
      </div>
      <div class="col-lg-6">
        <div class="card">
          <div class="card-header fw-semibold">Số lượng đăng ký tài khoản</div>
          <div class="card-body">
            <canvas id="userChart"></canvas>
          </div>
        </div>
      </div>
      <div class="col-lg-6">
        <div class="card">
          <div class="card-header fw-semibold">Doanh thu theo phương thức thanh toán</div>
          <div class="card-body">
            <canvas id="paymentChart"></canvas>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import Chart from 'chart.js/auto';

export default {
  name: 'ThongKeDashboard',
  data() {
    return {
      kpis: [
        { label: 'Doanh thu', value: '24.780.000₫', trend: 12.5, icon: 'fas fa-dollar-sign' },
        { label: 'Đơn hàng', value: '1.248', trend: 8.3, icon: 'fas fa-shopping-cart' },
        { label: 'Khách hàng mới', value: '324', trend: -3.2, icon: 'fas fa-users' },
        { label: 'Tỷ lệ chuyển đổi', value: '3.42%', trend: 1.1, icon: 'fas fa-chart-line' }
      ]
    }
  },
  mounted() {
    this.renderCharts();
  },
  methods: {
    renderCharts() {
      new Chart(document.getElementById('revenueChart'), {
        type: 'bar',
        data: {
          labels: ['T1', 'T2', 'T3', 'T4', 'T5', 'T6'],
          datasets: [{
            label: 'Doanh thu (triệu ₫)',
            data: [45, 52, 48, 61, 72, 68],
            backgroundColor: '#0d6efd'
          }]
        }
      });

      new Chart(document.getElementById('orderStatusChart'), {
        type: 'doughnut',
        data: {
          labels: ['ChoXuLy', 'Đang giao', 'DaGiao', 'Hủy'],
          datasets: [{
            data: [45, 32, 68, 15],
            backgroundColor: ['#ffc107', '#0dcaf0', '#198754', '#dc3545']
          }]
        }
      });

      new Chart(document.getElementById('userChart'), {
        type: 'line',
        data: {
          labels: ['T1', 'T2', 'T3', 'T4', 'T5', 'T6'],
          datasets: [{
            label: 'Tài khoản mới',
            data: [80, 90, 100, 110, 130, 150],
            fill: true,
            borderColor: '#6610f2',
            backgroundColor: 'rgba(102,16,242,0.1)'
          }]
        }
      });

      new Chart(document.getElementById('paymentChart'), {
        type: 'pie',
        data: {
          labels: ['COD', 'Chuyển khoản', 'Momo', 'ZaloPay'],
          datasets: [{
            data: [100, 85, 60, 30],
            backgroundColor: ['#198754', '#0dcaf0', '#e83e8c', '#6610f2']
          }]
        }
      });
    }
  }
}
</script>

<style scoped>
canvas {
  max-height: 300px;
}
</style>
