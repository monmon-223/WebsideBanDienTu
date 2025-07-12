<template>
  <div class="gopy-container">
    <h1>Góp ý sản phẩm</h1>
    <p>Chúng tôi luôn lắng nghe ý kiến từ khách hàng để cải thiện chất lượng dịch vụ.</p>
    <p>Vui lòng nhấn nút bên dưới để mở biểu mẫu Google Form và gửi góp ý của bạn.</p>
    <a :href="googleFormLink" target="_blank">
      <button>Góp ý qua Google Form</button>
    </a>
  </div>
</template>

<script>
export default {
  data() {
    return {
      googleFormLink: 'https://docs.google.com/forms/d/e/1FAIpQLSejrSdpH5FPL7ECMssuxKO5NS5jsdFo6OK4V6aQJss0I-Jjug/viewform?usp=preview' // ← Thay bằng link thật
    };
  }
}
</script>

<style scoped>
.gopy-container {
  max-width: 700px;
  margin: auto;
  text-align: center;
  padding: 40px 20px;
}
button {
  padding: 12px 24px;
  font-size: 16px;
  background-color: #1a73e8;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
button:hover {
  background-color: #0f5cc2;
}
</style>
