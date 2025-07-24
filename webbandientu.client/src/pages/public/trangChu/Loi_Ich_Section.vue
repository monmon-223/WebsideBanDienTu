<template>
  <section class="py-5 bg-light mt-5">
    <div class="container">
      <!-- Tiêu đề -->
      <div class="text-center mb-5">
        <h2 class="fw-bold text-dark mb-3">Tại sao chọn TechStore?</h2>
        <p class="text-muted fs-5">Cam kết mang đến trải nghiệm mua sắm tốt nhất</p>
      </div>

      <!-- Danh sách lợi ích -->
      <div class="row g-4">
        <div
          class="col-md-6 col-lg-3 text-center"
          v-for="(loiIch, index) in loiIchList"
          :key="index"
        >
          <!-- Icon -->
          <div
            class="rounded-circle d-flex align-items-center justify-content-center mx-auto mb-3"
            :style="`width:64px; height:64px; background-color: ${loiIch.bg}`"
          >
            <i :class="`${loiIch.icon} fs-4`" :style="`color: ${loiIch.color}`"></i>
          </div>

          <!-- Tiêu đề và mô tả -->
          <h5 class="fw-semibold text-dark mb-2">{{ loiIch.tieuDe }}</h5>
          <p class="text-muted">{{ loiIch.moTa }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script>
export default {
  name: "BenefitsSection",
  data() {
    return {
      loiIchList: [
        {
          icon: "fas fa-shipping-fast",
          tieuDe: "Miễn phí vận chuyển",
          moTa: "Giao hàng miễn phí toàn quốc cho đơn hàng từ 500.000đ",
          bg: "#d1fae5", // màu nền xanh nhạt
          color: "#16a34a", // màu biểu tượng xanh lá
        },
        {
          icon: "fas fa-undo",
          tieuDe: "Đổi trả 7 ngày",
          moTa: "Đổi trả miễn phí trong 7 ngày nếu không hài lòng",
          bg: "#dbeafe", // nền xanh dương nhạt
          color: "#2563eb", // biểu tượng xanh dương
        },
        {
          icon: "fas fa-shield-alt",
          tieuDe: "Bảo hành chính hãng",
          moTa: "Bảo hành 12 tháng chính hãng tại các trung tâm ủy quyền",
          bg: "#ede9fe", // nền tím nhạt
          color: "#7c3aed", // biểu tượng tím
        },
        {
          icon: "fas fa-headset",
          tieuDe: "Hỗ trợ 24/7",
          moTa: "Đội ngũ tư vấn chuyên nghiệp hỗ trợ 24/7",
          bg: "#fef9c3", // nền vàng nhạt
          color: "#ca8a04", // biểu tượng vàng
        },
      ],
    };
  },
};
</script>
