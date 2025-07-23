<template>
  <section id="promo-highlight" class="km-section rounded-4 border-top position-relative mb-5">
    <div class="container-xl position-relative">
      <!-- Tiêu đề -->
      <div class="text-center mb-4 border-bottom pb-3">
        <h2 class="fw-bold mb-2 d-flex justify-content-center align-items-center gap-2">
          <i class="fas fa-tags fs-3"></i>
          <span>Khuyến Mãi Nổi Bật</span>
        </h2>
        <p class="fs-5">Săn ngay những ưu đãi siêu hấp dẫn trong hôm nay</p>
      </div>

      

      

      <!-- Danh sách cuộn ngang -->
      <div class="scroll-wrapper">
        <!-- Mờ hai bên -->
        <div class="fade-left"></div>
        <div class="fade-right"></div>
        <!-- Nút cuộn -->
        <button v-show="showLeft" class="scroll-btn left rounded-circle" @click="scrollLeft">
            <i class="fas fa-chevron-left"></i>
        </button>
        <button v-show="showRight" class="scroll-btn right rounded-circle" @click="scrollRight">
            <i class="fas fa-chevron-right"></i>
        </button>

        <div
          ref="scrollContainer"
          class="product-scroll d-flex gap-3 overflow-auto px-2 pb-2"
          v-dragscroll.horizontal
        >
          <div
            v-for="(sp, index) in promoProducts"
            :key="sp.maSanPham"
            class="flex-shrink-0"
            style="width: 270px"
          >
            <SanPhamCard
              :sanPham="sp"
              nhanNoiBat="🔥SALE"
              mauChuDao="#dc3545"
              :hienThiGiamGia="true"
              :hienThiTraGop="true"
              :hienThiThemVaoGio="true"
              :hienThiYeuThich="true"
              :hienThiDaBan="true"
              class="hover-shake"
            />
          </div>
        </div>
      </div>


      
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted,nextTick  } from "vue";
import SanPhamCard from "@/components/SanPhamCard.vue";
import { api } from "@/services/api";

const promoProducts = ref([]);
const scrollContainer = ref(null);
const showLeft = ref(false);
const showRight = ref(false);

const scrollLeft = () => {
  scrollContainer.value?.scrollBy({ left: -300, behavior: "smooth" });
};
const scrollRight = () => {
  scrollContainer.value?.scrollBy({ left: 300, behavior: "smooth" });
};
const updateScrollButtons = () => {
  const el = scrollContainer.value;
  if (!el) return;
  showLeft.value = el.scrollLeft > 0;
  showRight.value = el.scrollLeft + el.clientWidth < el.scrollWidth - 10;
};

onMounted(() => {
  updateScrollButtons();
  scrollContainer.value?.addEventListener("scroll", updateScrollButtons);
});

onMounted(async () => {
  try {
    const res = await api.get("/public/san-pham/khuyen-mai?limit=10");
    promoProducts.value = Array.isArray(res) ? res.map((sp) => ({
      maSanPham: sp.maSanPham,
      tenSanPham: sp.tenSanPham,
      gia: sp.gia,
      giaKhuyenMai: sp.giaKhuyenMai,
      anhChinh: sp.anhChinh,
      daBan: sp.daBan,
    })) : [];

    // Đợi DOM render xong rồi mới cập nhật trạng thái nút
    await nextTick();
    updateScrollButtons();
  } catch (err) {
    console.error("Lỗi khi tải sản phẩm khuyến mãi:", err);
  }
});

</script>

<style scoped>
/* Gradient nền */
.km-section {
  background: linear-gradient(to right, #ef4444, #ec4899); /* red-500 to pink-600 */
  color: white;
  padding-top: 4rem;
  padding-bottom: 4rem;
  transition: background 0.5s ease-in-out;
}

/* Scroll ngang */
.scroll-wrapper {
  position: relative;
}
.product-scroll {
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;
  overflow-x: auto !important;
  overflow-y: visible !important;
  scrollbar-width: none;
  padding-top: 19px;
}
.product-scroll::-webkit-scrollbar {
  display: none;
}

/* Nút cuộn */
.scroll-btn {
  width: 40px;
  height: 40px;
  position: absolute;
  top: 55%;
  transform: translateY(-50%);
  z-index: 10;
  background: rgba(255, 255, 255, 0.9);
  border: none;
  padding: 0;
  font-size: 1.2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.25s ease;
}
.scroll-btn:hover {
  background-color: rgba(255, 255, 255, 1);
}
.scroll-btn.left {
  left: -5px;
}
.scroll-btn.right {
  right: -5px;
}

/* Hover rung SALE */
@keyframes shake {
  0% { transform: rotate(0deg); }
  20% { transform: rotate(-5deg); }
  40% { transform: rotate(5deg); }
  60% { transform: rotate(-4deg); }
  80% { transform: rotate(4deg); }
  100% { transform: rotate(0deg); }
}
.hover-shake:hover .badge-khuyen-mai {
  animation: shake 0.5s ease-in-out;
}



.fade-left,
.fade-right {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 60px;
  pointer-events: none;
  z-index: 5;
}

.fade-left {
  left: 0;
  background: linear-gradient(to right, rgba(239, 68, 68, 1), rgba(239, 68, 68, 0)) !important;
}

.fade-right {
  right: 0;
  background: linear-gradient(to left, rgba(236, 72, 153, 1), rgba(236, 72, 153, 0)) !important;
}


</style>
