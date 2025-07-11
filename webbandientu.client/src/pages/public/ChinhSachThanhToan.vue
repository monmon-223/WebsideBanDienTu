<template>
  <div class="policy-container">
    <h1>💳 Chính Sách Thanh Toán</h1>

    <section>
      <h4 class="section-title text-primary">Các hình thức thanh toán được hỗ trợ</h4>
      <ul>
        <li><strong>Thanh toán khi nhận hàng (COD):</strong> Áp dụng toàn quốc, khách hàng thanh toán trực tiếp cho nhân viên giao hàng.</li>
        <li><strong>Chuyển khoản ngân hàng:</strong> Thông tin tài khoản sẽ được gửi sau khi đặt hàng thành công.</li>
        <li><strong>Thanh toán online:</strong> Hỗ trợ qua các ví điện tử như Momo, ZaloPay, ShopeePay hoặc cổng thanh toán VNPay.</li>
      </ul>
    </section>

    <section>
      <h4 class="section-title text-success">Bảo mật và an toàn giao dịch</h4>
      <ul>
        <li>Thông tin thanh toán của quý khách được mã hóa và bảo mật tuyệt đối.</li>
        <li>Các giao dịch được xác minh qua hệ thống bảo mật chuẩn PCI DSS.</li>
        <li>Chúng tôi không lưu trữ thông tin thẻ của khách hàng trên hệ thống.</li>
      </ul>
    </section>

    <section>
      <h4 class="section-title text-info">Thời gian xử lý thanh toán</h4>
      <ul>
        <li>Thanh toán COD: xác nhận ngay khi đơn hàng được giao thành công.</li>
        <li>Chuyển khoản: xác nhận trong vòng 1–2 giờ làm việc sau khi nhận được tiền.</li>
        <li>Ví điện tử: xác nhận tự động sau vài phút.</li>
      </ul>
    </section>

    <section>
      <h4 class="section-title text-danger">Hỗ trợ khi gặp sự cố</h4>
      <ul>
        <li>Giao dịch thất bại nhưng đã trừ tiền? Vui lòng liên hệ bộ phận CSKH trong vòng 24h.</li>
        <li><strong>Hotline:</strong> 1900 xxx xxx</li>
        <li><strong>Email:</strong> thanhtoan@cuahangdientu.vn</li>
        <li><strong>Thời gian hỗ trợ:</strong> 8h00 – 17h00 (Thứ 2 – Thứ 7)</li>
      </ul>
    </section>
  </div>
</template>

<style scoped>
.policy-container {
  max-width: 800px;
  margin: auto;
  padding: 30px;
  line-height: 1.7;
  font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif;
  background-color: #fefefe;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.policy-container h1 {
  text-align: center;
  color: #0d6efd;
  margin-bottom: 30px;
}

.section-title {
  margin-top: 24px;
  margin-bottom: 12px;
  font-size: 1.2rem;
}

ul {
  padding-left: 20px;
}

ul li {
  margin-bottom: 8px;
}
</style>
