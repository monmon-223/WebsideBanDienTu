<template>
  <section id="products" class="py-5 bg-light rounded-4 shadow-sm position-relative">
    <div class="container position-relative">
      <!-- Tiêu đề -->
      <div class="mb-4 border-bottom pb-3">
        <h3 class="fw-bold text-dark mb-2">🔥 Sản phẩm bán chạy</h3>
        <p class="text-muted fs-5 mb-0">Những sản phẩm được khách hàng yêu thích nhất</p>
      </div>

      <!-- Lớp mờ hai bên -->
      <div class="fade-left" v-show="showLeft"></div>
      <div class="fade-right" v-show="showRight"></div>

      <!-- Nút cuộn -->
      <button v-show="showLeft" class="scroll-btn left rounded-circle" @click="scrollLeft">
        <i class="fas fa-chevron-left"></i>
      </button>
      <button v-show="showRight" class="scroll-btn right rounded-circle" @click="scrollRight">
        <i class="fas fa-chevron-right"></i>
      </button>

      <!-- Danh sách sản phẩm cuộn ngang -->
      <div class="scroll-wrapper">
        <div
          ref="scrollContainer"
          class="product-scroll d-flex gap-3 overflow-auto px-2"
          v-dragscroll.horizontal
        >
          <div
            v-for="(sp, index) in topProducts"
            :key="sp.maSanPham"
            class="flex-shrink-0"
            style="width: 270px"
          >
            <SanPhamCard
              :sanPham="sp"
              :nhanNoiBat="`Bán chạy #${index + 1}`"
              mauChuDao="#dc3545"
              :hienThiTraGop="true"
              :hienThiGiamGia="true"
              :hienThiThemVaoGio="true"
              :hienThiYeuThich="true"
              :hienThiDaBan="true"
            />
          </div>
        </div>
      </div>
    </div>
  </section>
</template>


<script setup>
import { ref, onMounted, nextTick  } from "vue";
import SanPhamCard from "@/components/SanPhamCard.vue";
import { api } from "@/services/api";

const topProducts = ref([]);
const scrollContainer = ref(null);

const scrollLeft = () => {
  scrollContainer.value?.scrollBy({ left: -300, behavior: "smooth" });
};
const scrollRight = () => {
  scrollContainer.value?.scrollBy({ left: 300, behavior: "smooth" });
};

const showLeft = ref(false);
const showRight = ref(false);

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
    const res = await api.get("/public/san-pham/ban-chay?limit=10");
    topProducts.value = (Array.isArray(res) ? res : []).map((sp) => ({
      maSanPham: sp.maSanPham,
      tenSanPham: sp.tenSanPham,
      gia: sp.gia,
      giaKhuyenMai: sp.giaKhuyenMai,
      anhChinh: sp.anhChinh,
      daBan: sp.daBan,

      
    }));
    // Đợi DOM render xong rồi mới cập nhật trạng thái nút
    await nextTick();
    updateScrollButtons();
  } catch (err) {
    console.error("Không thể tải sản phẩm bán chạy:", err);
  }
});
</script>

<style scoped>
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
  padding-bottom: 19px;
}
.product-scroll::-webkit-scrollbar {
  display: none;
}

.scroll-btn {
  width: 40px;
  height: 40px;
  position: absolute;
  top: 55%;
  transform: translateY(-50%);
  z-index: 10;
  background: rgba(255, 255, 255, 0.85);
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
  background-color: rgba(0, 102, 255, 0.15);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
.scroll-btn.left {
  left: -5px;
}
.scroll-btn.right {
  right: -5px;
}
</style>
