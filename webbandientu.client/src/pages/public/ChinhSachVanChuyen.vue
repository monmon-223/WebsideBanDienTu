<template>
  <div class="container py-5">
    <!-- Header -->
    <div class="text-center text-white py-5 mb-5 rounded gradient-bg">
      <div class="display-1 mb-3 shipping-icon">🚚</div>
      <h1 class="display-4 fw-bold">Chính Sách Vận Chuyển</h1>
      <p class="lead opacity-75">Giao hàng nhanh chóng, an toàn và uy tín trên toàn quốc</p>
    </div>

    <!-- Giới thiệu -->
    <div class="bg-white rounded-4 shadow p-5 mb-5 mx-auto" style="max-width: 960px">
      <div class="text-center">
        <h2 class="fw-bold text-dark mb-3">Cam Kết Vận Chuyển</h2>
        <div class="mx-auto mb-3" style="width: 60px; height: 4px; background-color: #6366f1; border-radius: 5px"></div>
        <p class="text-muted">
          Chúng tôi hỗ trợ giao hàng toàn quốc qua các đơn vị vận chuyển uy tín, đảm bảo sản phẩm đến tay khách hàng một cách nhanh chóng và an toàn nhất.
        </p>
      </div>
    </div>

    <!-- Thông tin vận chuyển -->
    <div class="row g-4 mb-5">
      <!-- Thời gian -->
      <div class="col-md-4">
        <div class="p-4 rounded-4 feature-card text-center">
          <div class="display-4 mb-3">⏰</div>
          <h4 class="fw-bold text-dark mb-3">Thời Gian Giao Hàng</h4>
          <p><strong>Nội thành TP.HCM & Hà Nội:</strong> 1-2 ngày</p>
          <p><strong>Các tỉnh thành khác:</strong> 3-5 ngày</p>
          <p><strong>Vùng sâu, vùng xa:</strong> 5-7 ngày</p>
        </div>
      </div>
      <!-- Phí -->
      <div class="col-md-4">
        <div class="p-4 rounded-4 feature-card text-center">
          <div class="display-4 mb-3">💰</div>
          <h4 class="fw-bold text-dark mb-3">Phí Vận Chuyển</h4>
          <p><strong>Miễn phí:</strong> Với đơn hàng từ 500.000 VNĐ</p>
          <p><strong>Dưới 500.000 VNĐ:</strong> 15.000 – 35.000 VNĐ</p>
          <p><strong>COD:</strong> Phí 20.000 VNĐ</p>
        </div>
      </div>
      <!-- Kiểm tra -->
      <div class="col-md-4">
        <div class="p-4 rounded-4 feature-card text-center">
          <div class="display-4 mb-3">📦</div>
          <h4 class="fw-bold text-dark mb-3">Kiểm Tra Hàng</h4>
          <p>✅ Được kiểm tra sản phẩm trước khi thanh toán</p>
          <p>✅ Từ chối nếu không đúng sản phẩm</p>
          <p>✅ Đổi trả miễn phí trong 7 ngày nếu có lỗi</p>
        </div>
      </div>
    </div>

    <!-- Đối tác -->
    <div class="bg-white rounded-4 shadow p-5 mb-5 mx-auto" style="max-width: 960px">
      <div class="text-center mb-4">
        <h3 class="fw-bold text-dark">Đối Tác Vận Chuyển</h3>
        <div class="mx-auto mb-3" style="width: 50px; height: 4px; background-color: #6366f1; border-radius: 5px"></div>
        <p class="text-muted">Hợp tác với các đơn vị uy tín hàng đầu</p>
      </div>
      <div class="row text-center g-4">
        <div class="col-6 col-md-3">
          <div class="py-4 rounded border bg-light card-hover">🚛 Giao Hàng Nhanh</div>
        </div>
        <div class="col-6 col-md-3">
          <div class="py-4 rounded border bg-light card-hover">📮 Bưu Điện VN</div>
        </div>
        <div class="col-6 col-md-3">
          <div class="py-4 rounded border bg-light card-hover">🚚 Viettel Post</div>
        </div>
        <div class="col-6 col-md-3">
          <div class="py-4 rounded border bg-light card-hover">📦 J&T Express</div>
        </div>
      </div>
    </div>

    <!-- Tra cứu
    <div class="rounded-4 p-5 text-white text-center" style="background: linear-gradient(to right, #6366f1, #7c3aed)">
      <div class="display-4 mb-3">📍</div>
      <h3 class="fw-bold mb-3">Theo Dõi Đơn Hàng</h3>
      <p class="opacity-75 mb-4">Nhập mã đơn hàng để kiểm tra tình trạng giao hàng</p>
      <div class="row justify-content-center">
        <div class="col-md-6">
          <div class="input-group">
            <input type="text" class="form-control form-control-lg" placeholder="Nhập mã đơn hàng...">
            <button class="btn btn-light px-4">Tra cứu</button>
          </div>
        </div>
      </div>
    </div> -->
  </div>
</template>

<script>
export default {
  name: "ShippingPolicy"
};
</script>

<style scoped>
.gradient-bg {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
}
.card-hover {
  transition: all 0.3s ease;
}
.card-hover:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}
.shipping-icon {
  animation: float 3s ease-in-out infinite;
}
@keyframes float {
  0%, 100% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-10px);
  }
}
.feature-card {
  background: linear-gradient(145deg, #ffffff 0%, #f8fafc 100%);
  border: 1px solid #e2e8f0;
}
</style>
