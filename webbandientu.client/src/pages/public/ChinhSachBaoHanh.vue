<template>
  <div class="container py-5">
    <!-- Header -->
    <div class="text-center text-white py-5 mb-4 rounded" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
      <h1 class="display-4 fw-bold">Chính Sách Bảo Hành</h1>
      <p class="lead">Cam kết chất lượng và dịch vụ hậu mãi tốt nhất cho khách hàng</p>
    </div>

    <!-- Content Grid -->
    <div class="row g-4">
      <!-- Điều kiện bảo hành -->
      <div class="col-md-6">
        <div class="card h-100 rounded-4">
          <div class="card-body">
            <div class="text-center mb-3">
              <div class="fs-1">✅</div>
              <h5 class="card-title fw-bold text-success">Điều Kiện Áp Dụng Bảo Hành</h5>
              <hr class="border-success" style="width: 60px; margin: auto">
            </div>
            <ul class="list-unstyled mt-3">
              <li class="mb-2">• Có hóa đơn mua hàng hoặc phiếu bảo hành hợp lệ</li>
              <li class="mb-2">• Sản phẩm còn trong thời hạn bảo hành</li>
              <li class="mb-2">• Tem bảo hành và serial number còn nguyên vẹn</li>
              <li class="mb-2">• Sản phẩm chưa được sửa chữa bởi bên thứ ba</li>
              <li class="mb-2">• Lỗi do nhà sản xuất, không phải do người sử dụng</li>
              <li class="mb-2">• Sản phẩm được sử dụng đúng mục đích và hướng dẫn</li>
            </ul>
          </div>
        </div>
      </div>

      <!-- Không bảo hành -->
      <div class="col-md-6">
        <div class="card h-100 rounded-4">
          <div class="card-body">
            <div class="text-center mb-3">
              <div class="fs-1">❌</div>
              <h5 class="card-title fw-bold text-danger">Các Trường Hợp Không Được Bảo Hành</h5>
              <hr class="border-danger" style="width: 60px; margin: auto">
            </div>
            <ul class="list-unstyled mt-3">
              <li class="mb-2">• Sản phẩm hết hạn bảo hành</li>
              <li class="mb-2">• Rơi vỡ, va đập, biến dạng do tác động bên ngoài</li>
              <li class="mb-2">• Cháy nổ, chập điện, ngập nước</li>
              <li class="mb-2">• Tem bảo hành bị rách, mờ hoặc tẩy xóa</li>
              <li class="mb-2">• Đã được sửa chữa bởi cơ sở không ủy quyền</li>
              <li class="mb-2">• Sử dụng sai mục đích hoặc trong môi trường không phù hợp</li>
            </ul>
          </div>
        </div>
      </div>

      <!-- Hình thức bảo hành -->
      <div class="col-md-6">
        <div class="card h-100 rounded-4">
          <div class="card-body">
            <div class="text-center mb-3">
              <div class="fs-1">🔁</div>
              <h5 class="card-title fw-bold text-primary">Hình Thức Bảo Hành</h5>
              <hr class="border-primary" style="width: 60px; margin: auto">
            </div>
            <div class="mt-3">
              <p><strong>🔄 Đổi mới sản phẩm:</strong> Trong 7 ngày đầu nếu lỗi do nhà sản xuất</p>
              <p><strong>🔧 Sửa chữa miễn phí:</strong> Thay linh kiện chính hãng, bảo hành 3 tháng</p>
              <p><strong>💰 Hoàn tiền:</strong> Nếu không sửa được sau 3 lần, hoàn 80% giá trị</p>
              <p><strong>⏱️ Thời gian xử lý:</strong> Tối đa 7–15 ngày làm việc tùy mức độ</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Liên hệ bảo hành -->
      <div class="col-md-6">
        <div class="card h-100 rounded-4">
          <div class="card-body">
            <div class="text-center mb-3">
              <div class="fs-1">📞</div>
              <h5 class="card-title fw-bold text-info">Liên Hệ Bảo Hành</h5>
              <hr class="border-info" style="width: 60px; margin: auto">
            </div>
            <ul class="list-unstyled">
              <li class="mb-3"><strong>📱 Hotline:</strong> <span class="text-primary sdt">1900 1234</span></li>
              <li class="mb-3"><strong>✉️ Email:</strong> <span class="text-primary">warranty@techstore.vn</span></li>
              <li class="mb-3"><strong>🏢 Địa chỉ:</strong> 123 Nguyễn Văn Cừ, Q.1, TP.HCM</li>
              <li class="mb-3"><strong>⏰ Giờ làm việc:</strong> T2-T6: 8:00–17:30 | T7: 8:00–12:00</li>
            </ul>
            <div class="alert alert-warning mt-4">
              💡 <strong>Lưu ý:</strong> Mang theo hóa đơn và đăng ký lịch hẹn trước qua hotline để tiết kiệm thời gian.
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- CTA -->
    <div class="text-center mt-5">
      <div class="card p-4 rounded-4">
        <h5 class="fw-bold mb-3">Cần Hỗ Trợ Bảo Hành?</h5>
        <p class="text-muted">Đội ngũ chuyên viên của chúng tôi luôn sẵn sàng hỗ trợ bạn</p>
        <div class="d-flex flex-column flex-sm-row justify-content-center gap-3">
          <a href="tel:19001234" class="btn btn-primary px-4">📞 Gọi Ngay</a>
          <a href="mailto:warranty@techstore.vn" class="btn btn-outline-secondary px-4">✉️ Gửi Email</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "WarrantyPolicy"
};
</script>

<style scoped>
.card {
  border: none;
  background-color: #fff;
}
.card {
  transform: translateY(-4px);
  box-shadow: 0 10px 20px rgba(0,0,0,0.08);
}
.sdt{
  font-size: large;
  font-weight: 700;
}
</style>