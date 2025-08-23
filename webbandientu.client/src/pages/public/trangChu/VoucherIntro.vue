<!-- src/components/VoucherIntro.vue -->
<template>
  <section class="container my-5">
    <!-- Tiêu đề -->
    <div class="text-center mb-4">
      <h2 class="fw-bold text-primary">🎁 Voucher ưu đãi từ TechStore 🎁</h2>
      <p class="text-muted">
        Mua sắm thông minh – Tiết kiệm hơn với voucher giảm giá cực HOT!
      </p>
    </div>

    <!-- Nội dung chính -->
    <div class="row g-4">
      <!-- Box 1 -->
      <div class="col-md-4">
        <div class="card shadow h-100 border-0 rounded-4 text-center p-4">
          <h4 class="fw-bold text-success">Giảm đến 30%</h4>
          <p>Áp dụng cho Laptop, PC, Điện thoại và nhiều sản phẩm công nghệ.</p>
        </div>
      </div>

      <!-- Box 2 -->
      <div class="col-md-4">
        <div class="card shadow h-100 border-0 rounded-4 text-center p-4">
          <h4 class="fw-bold text-danger">Giảm trực tiếp 500.000đ</h4>
          <p>Dành cho đơn hàng có giá trị cao, nhập mã khi thanh toán.</p>
        </div>
      </div>

      <!-- Box 3 -->
      <div class="col-md-4">
        <div class="card shadow h-100 border-0 rounded-4 text-center p-4">
          <h4 class="fw-bold text-warning">Miễn phí vận chuyển</h4>
          <p>Áp dụng cho một số đơn hàng toàn quốc.</p>
        </div>
      </div>
    </div>

    <!-- Call to action -->
    <div class="text-center mt-5">
      <router-link to="/khuyen-mai" class="btn btn-lg btn-primary px-4 py-2 rounded-pill shadow">
        🔑 Nhận voucher ngay
      </router-link>
    </div>
  </section>
</template>

<script setup>
// Component này chỉ hiển thị nội dung tĩnh, không cần script phức tạp
</script>

<style scoped>
.card:hover {
  transform: translateY(-5px);
  transition: all 0.3s ease;
}
</style>
