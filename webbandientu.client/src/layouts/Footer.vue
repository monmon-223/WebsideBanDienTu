<template>
  <footer class="footer  pt-5 pb-3">
    <div class="container">
      <div class="row">

        <!-- Logo + Mô tả -->
        <div class="col-md-3 mb-4">
          <h5><i class="fas fa-shopping-cart text-primary"></i> <span class="text-dark fw-bold">ShopCart</span></h5>
          <p class="text-muted">Nơi mua sắm mọi thứ bạn cần. Sản phẩm chất lượng với giá cả phải chăng.</p>
          <div>
            <a href="#" class="footer-link social-icon me-3"><i class="fab fa-facebook-f"></i></a>
            <a href="#" class="footer-link social-icon me-3"><i class="fab fa-twitter"></i></a>
            <a href="#" class="footer-link social-icon me-3"><i class="fab fa-instagram"></i></a>
            <a href="#" class="footer-link social-icon"><i class="fab fa-pinterest-p"></i></a>
          </div>
        </div>

        <!-- Sản phẩm -->
        <div class="col-md-3 mb-4">
          <h5 class="text-dark">Sản phẩm</h5>
          <ul class="list-unstyled">
            <li><a href="#" class="footer-link">Tất cả sản phẩm</a></li>
            <li><a href="#" class="footer-link">Nổi bật</a></li>
            <li><a href="#" class="footer-link">Hàng mới về</a></li>
            <li><a href="#" class="footer-link">Khuyến mãi</a></li>
            <li><a href="#" class="footer-link">Thẻ quà tặng</a></li>
          </ul>
        </div>

        <!-- Hỗ trợ -->
        <div class="col-md-3 mb-4">
          <h5 class="text-dark">Hỗ trợ khách hàng</h5>
          <ul class="list-unstyled">
            <li><router-link to="/chinh-sach-bao-hanh" class="footer-link">Chính sách bảo hành</router-link></li>
            <li><router-link to="/chinh-sach-van-chuyen" class="footer-link">Chính sách vận chuyển</router-link></li>
            <li><router-link to="/chinh-sach-doi-tra" class="footer-link">Chính sách đổi trả</router-link></li>
            <li><router-link to="/chinh-sach-thanh-toan" class="footer-link">Chính sách thanh toán</router-link></li>
            <li><router-link to="/lien-he-trang" class="footer-link">Liên hệ</router-link></li>
            <li><router-link to="/gop-y" class="footer-link">Góp ý</router-link></li>
          </ul>
        </div>

        <!-- Newsletter -->
        <div class="col-md-3 mb-4">
          <h5 class="text-dark">Nhận tin</h5>
          <p class="text-muted">Đăng ký để nhận thông tin về sản phẩm mới và ưu đãi đặc biệt.</p>
          <form class="d-flex">
            <input type="email" class="form-control me-2" placeholder="Email của bạn">
            <button type="submit" class="btn btn-primary"><i class="fas fa-paper-plane"></i></button>
          </form>
        </div>
      </div>

      <hr class="text-muted">

      <div class="d-flex flex-column flex-md-row justify-content-between align-items-center text-muted">
        <p class="mb-2 mb-md-0">© 2025 TechStore. Tất cả các quyền được bảo lưu.</p>
        <div>
          <a href="#" class="footer-link me-3">Chính sách bảo mật</a>
          <a href="#" class="footer-link me-3">Điều khoản sử dụng</a>
          <a href="#" class="footer-link">Cookies</a>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup>
</script>

<style scoped>
.footer {
  margin-top: 10px;
  background-color: #569afa11;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.footer h5 {
  font-weight: 600;
}

.footer p {
  font-size: 0.9rem;
}

.footer a {
  font-size: 0.9rem;
  position: relative;
  display: inline-block;
  color: #6c757d;
  text-decoration: none;
  transition: color 0.3s ease;
}

.footer a::after {
  content: "";
  position: absolute;
  width: 0%;
  height: 1px;
  bottom: 0;
  left: 0;
  background-color: #007bff;
  transition: width 0.3s ease;
}

.footer a:hover {
  color: #007bff;
}

.footer a:hover::after {
  width: 100%;
}

.footer .text-muted {
  font-size: 0.85rem;
}

/* Icon mạng xã hội */
.social-icon i {
  font-size: 1.3rem; /* Tăng kích thước icon */
  transition: transform 0.3s, color 0.3s;
}

.social-icon:hover i {
  color: #007bff;
  transform: scale(1.2);
}
</style>
