<template>
  <div class="container py-4">
    <!-- Tiêu đề -->
    <div class="mb-4 text-center">
      <h2 class="fw-bold">Trang thống kê quản trị</h2>
      <p class="text-muted">Theo dõi hiệu suất kinh doanh của cửa hàng</p>
    </div>

    <!-- Thẻ KPI -->
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2 class="fw-bold text-dark">Thống kê doanh thu</h2>

      <!-- Dropdown chọn tháng và năm -->
      <div class="d-flex align-items-center">
        <select v-model="selectedMonth" class="form-select me-3" @change="fetchKPI" style="width: auto;">
          <option v-for="month in months" :key="month" :value="month">
            Tháng {{ month }}
          </option>
        </select>

        <select v-model="selectedYear" class="form-select" @change="fetchKPI">
          <option v-for="year in years" :key="year" :value="year">
            {{ year }}
          </option>
        </select>
      </div>
    </div>

    <div class="row g-4 mb-4">
      <div class="col-md-3" v-for="(kpi, index) in kpis" :key="index">
        <div class="card shadow-sm">
          <div class="card-body d-flex justify-content-between align-items-center">
            <div>
              <p class="text-muted mb-1">{{ kpi.label }}</p>
              <h4 class="fw-bold">{{ kpi.value }}</h4>
              <small :class="kpi.trend >= 0 ? 'text-success' : 'text-danger'">
                <i :class="kpi.trend >= 0 ? 'fas fa-arrow-up' : 'fas fa-arrow-down'"></i>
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
          <div class="card-header fw-semibold d-flex justify-content-between align-items-center">     
              Doanh thu theo tháng <span>{{ selectedYear }}</span>
          </div>
         
          <div class="card-body">
            <canvas id="revenueChart"></canvas>
          </div>
        </div>
      </div>
      <!-- Biểu đồ trạng thái đơn hàng -->
      <div class="col-lg-6">
        <div class="card">
          <div class="card-header fw-semibold d-flex justify-content-between align-items-center">     
              Phân tích trạng thái đơn hàng <span>Tháng {{ selectedMonth }}/{{ selectedYear }}</span>
          </div>
          <div class="card-body">
            <canvas  id="statusChart"></canvas>
          </div>
        </div>
      </div>

      <!-- Có thể bổ sung các biểu đồ khác tại đây -->
    </div>
  </div>
</template>


<script>
import Chart from 'chart.js/auto';
import { api } from '@/services/api';

export default {
  name: 'ThongKeDashboard',
  data() {
    return {
      selectedMonth: new Date().getMonth() + 1,
      selectedYear: new Date().getFullYear(),
      months: [...Array(12).keys()].map(i => `${i + 1}`),
      years: [],
      kpis: [],
      revenueChartInstance: null, // 🆕
      statusChartInstance: null,
      statusDataRaw: [], // lưu từ API
      visibleStatus: {
        ChoXuLy: true,
        ChoThanhToan: true,
        DangVanChuyen: true,
        DaGiao: true,
        DaHuy: true
      }

    };
  },

  mounted() {
    this.fetchYears(); // Tải danh sách năm
    this.fetchDashboardData(); // Tải thống kê khi trang được tải
  },
  methods: {
    async fetchDashboardData() {
      try {
        // Lấy dữ liệu KPI doanh thu cho tháng/năm đã chọn
        const [donHangRes, doanhThuRes] = await Promise.all([
          api.get("/admin/thong-ke/don-hang-2-thang", {
            params: { nam: this.selectedYear, thang: this.selectedMonth }
          }),
          api.get("/admin/thong-ke/doanh-thu-2-thang", {
            params: { nam: this.selectedYear, thang: this.selectedMonth }
          })
        ]);

        // Tính trend doanh thu
        const doanhThuTrend = doanhThuRes.thangTruoc === 0 ? 100 :
          ((doanhThuRes.thangNay - doanhThuRes.thangTruoc) / doanhThuRes.thangTruoc) * 100;

        // Tính trend đơn hàng
        const donHangTrend = donHangRes.thangTruoc === 0 ? 100 :
          ((donHangRes.thangNay - donHangRes.thangTruoc) / donHangRes.thangTruoc) * 100;


        const formatTrend = val => Math.round(val * 10) / 10;

        this.kpis = [
          {
            label: `Doanh thu (Tháng ${this.selectedMonth})`,
            value: this.formatCurrency(doanhThuRes.thangNay),
            trend: formatTrend(doanhThuTrend),
            icon: 'fas fa-dollar-sign'
          },
          {
            label: `Đơn Hàng (Tháng ${this.selectedMonth})`,
            value: donHangRes.thangNay.toLocaleString('en-US'),
            trend: formatTrend(donHangTrend),
            icon: 'fas fa-shopping-cart'
          }
        ];



        // Lấy dữ liệu doanh thu theo tháng
        const revenueData = await api.get("/admin/thong-ke/doanh-thu-theo-thang", {
          params: {
            nam: this.selectedYear
          }
        });

        // Render biểu đồ doanh thu
        this.renderRevenueChart(revenueData);

        const trangThaiRes = await api.get("/admin/thong-ke/don-hang/trang-thai-theo-thang", {
          params: {
            nam: this.selectedYear,
            thang: this.selectedMonth
          }
        });
        console.log("dowenhangf", trangThaiRes)
        this.statusDataRaw = trangThaiRes;
        this.renderStatusChart(); // Vẽ biểu đồ trạng thái

      } catch (err) {
        console.error("❌ Lỗi lấy dữ liệu thống kê:", err);
      }
    },

    formatCurrency(value) {
      return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
      }).format(value || 0);
    },

    renderRevenueChart(data) {
      const filtered = data
        .filter(d => d.nam === this.selectedYear)
        .sort((a, b) => a.thang - b.thang);

      const labels = filtered.map(d => `T${d.thang}`);
      const values = filtered.map(d => Math.round((d.tongDoanhThu || 0) / 1000000));

      if (this.revenueChartInstance) {
        this.revenueChartInstance.destroy();
      }

      const ctx = document.getElementById('revenueChart').getContext('2d');
      this.revenueChartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
          labels,
          datasets: [{
            label: 'Doanh thu (triệu ₫)',
            data: values,
            backgroundColor: '#0d6efd'
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false
        }
      });


    },

    renderStatusChart() {
      const filtered = this.statusDataRaw.filter(d => this.visibleStatus[d.trangThai]);

      const labels = filtered.map(d => this.convertStatus(d.trangThai));
      const values = filtered.map(d => d.soLuong);
      const colors = filtered.map(d => this.getColorForStatus(d.trangThai));

      if (this.statusChartInstance) {
        this.statusChartInstance.destroy();
      }

      const ctx = document.getElementById('statusChart').getContext('2d');
      this.statusChartInstance = new Chart(ctx, {
        type: 'doughnut',
        data: {
          labels,
          datasets: [{
            data: values,
            backgroundColor: colors
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: 'right'
            }
          }
        }
      });
    },
    convertStatus(status) {
      switch (status) {
        case 'ChoXuLy': return 'Chờ xử lý';
        case 'ChoThanhToan': return 'Chờ thanh toán';
        case 'DangVanChuyen': return 'Đang vận chuyển';
        case 'DaGiao': return 'Đã giao';
        case 'DaHuy': return 'Đã huỷ';
        default: return status;
      }
    },
    getColorForStatus(status) {
      switch (status) {
        case 'ChoXuLy': return '#f0ad4e'; // vàng
        case 'ChoThanhToan': return '#0d6efd'; // xanh dương
        case 'DangVanChuyen': return '#20c997'; // xanh lục
        case 'DaGiao': return '#198754'; // xanh lá đậm
        case 'DaHuy': return '#dc3545'; // đỏ
        default: return '#6c757d';
      }
    },
    watch: {
  visibleStatus: {
    handler() {
      this.renderStatusChart();
    },
    deep: true
  }
},





    fetchYears() {
      // Tạo danh sách các năm để chọn
      const currentYear = new Date().getFullYear();
      this.years = [];
      for (let i = currentYear - 5; i <= currentYear; i++) {
        this.years.push(i);
      }
    },
    fetchKPI() {
      this.fetchDashboardData();  // Gọi lại hàm fetch khi có thay đổi trong tháng/năm
    }
  }
};

</script>


<style scoped>
canvas {
  min-height: 250px;
  max-height: 300px;
  width: 100% !important;
}

.bieu-do{
  min-height: 250px;
  max-height: 500px;
  width: 100% !important;
  
}
</style>
