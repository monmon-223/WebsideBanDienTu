<template>
  <section class="py-5 bg-light">
    <div class="container">
      <div class="text-center mb-5">
        <h2 class="fw-bold text-dark mb-3">Khách hàng nói gì về chúng tôi</h2>
        <p class="text-muted fs-5">Hơn 50.000 khách hàng tin tưởng và hài lòng</p>
      </div>

      <div class="row g-4">
        <div class="col-md-4" v-for="(testimonial, index) in testimonials" :key="index">
          <div class="bg-white p-4 rounded-4 shadow-sm h-100">
            <div class="d-flex align-items-center mb-3">
              <div
                class="rounded-circle d-flex align-items-center justify-content-center text-white fw-bold me-3"
                :class="`bg-${testimonial.bg}`"
                style="width: 48px; height: 48px;"
              >
                {{ testimonial.initial }}
              </div>
              <div>
                <h5 class="fw-semibold text-dark mb-1">{{ testimonial.name }}</h5>
                <div class="text-warning">
                  <i class="fas fa-star" v-for="n in 5" :key="n"></i>
                </div>
              </div>
            </div>
            <p class="text-muted">"{{ testimonial.comment }}"</p>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script>
export default {
  name: "TestimonialSection",
  data() {
    return {
      testimonials: [
        {
          initial: "A",
          name: "Anh Minh",
          bg: "primary", // Bootstrap color: bg-primary
          comment:
            "Sản phẩm chất lượng, giao hàng nhanh. Tôi đã mua iPhone 15 Pro và rất hài lòng với dịch vụ của TechStore.",
        },
        {
          initial: "L",
          name: "Chị Linh",
          bg: "danger", // bg-pink chuyển thành bg-danger
          comment:
            "Giá cả hợp lý, nhân viên tư vấn nhiệt tình. MacBook Air M2 hoạt động rất mượt mà, đúng như mong đợi.",
        },
        {
          initial: "T",
          name: "Anh Tuấn",
          bg: "success", // bg-green
          comment:
            "Chính sách bảo hành tốt, hỗ trợ kỹ thuật chuyên nghiệp. Sẽ tiếp tục ủng hộ TechStore trong tương lai.",
        },
      ],
    };
  },
};
</script>

<style scoped>
.bg-pink {
  background-color: #ec4899 !important;
}
.rounded-4 {
  border-radius: 1rem !important;
}
</style>
