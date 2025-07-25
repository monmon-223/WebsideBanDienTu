<template>
  <section id="new-arrivals" class="py-5 bg-white position-relative border-top">
    <div class="container-xl">
      <!-- Tiêu đề -->
      <div class="text-center mb-5">
        <h2 class="fw-bold text-dark mb-2 d-flex justify-content-center align-items-center gap-2">
          <i class="fas fa-box-open text-success fs-3"></i>
          <span>Hàng Mới Về</span>
        </h2>
        <p class="text-muted fs-5">Khám phá những sản phẩm công nghệ mới nhất được cập nhật liên tục</p>
      </div>

      <!-- Danh sách sản phẩm -->
      <div class="row g-4">
        <div
          v-for="(sp, index) in visibleProducts"
          :key="sp.maSanPham"
          class="col-12 col-sm-6 col-md-4 col-lg-3"
        >
          <SanPhamCard
            :sanPham="sp"
            nhanNoiBat="MỚI"
            mauChuDao="#198754"
            :hienThiGiamGia="true"
            :hienThiTraGop="true"
            :hienThiThemVaoGio="true"
            :hienThiYeuThich="true"
            :hienThiDaBan="false"
          />
        </div>

      </div>


      <!-- Nút Hiện thêm -->
      <div class="text-center mt-4">
        <button
          v-if="newProducts.length > 8"
          @click="showAll = !showAll"
          class="showmg btn border  px-4 py-2 rounded-pill fw-semibold"

        >
          {{ showAll ? 'Thu gọn' : 'Hiện thêm sản phẩm' }}
          <i :class="showAll ? 'fas fa-chevron-up ms-2' : 'fas fa-chevron-down ms-2'"></i>
        </button>
      </div>



    </div>
  </section>
</template>

<script setup>
import { ref, onMounted , computed} from "vue";
import SanPhamCard from "@/components/SanPhamCard.vue";
import { api } from "@/services/api";

const newProducts = ref([]);

const showAll = ref(false);
const visibleProducts = computed(() =>
  showAll.value ? newProducts.value : newProducts.value.slice(0, 4)
);

onMounted(async () => {
  try {
    const res = await api.get("/public/san-pham/moi-nhat?limit=10");
    newProducts.value = Array.isArray(res) ? res.map((sp) => ({
      maSanPham: sp.maSanPham,
      tenSanPham: sp.tenSanPham,
      gia: sp.gia,
      giaKhuyenMai: sp.giaKhuyenMai,
      anhChinh: sp.anhChinh,
      daBan: sp.daBan,
    })) : [];
  } catch (err) {
    console.error("Không thể tải danh sách sản phẩm mới:", err);
  }
});
</script>

<style>
.showmg{
  color: rgb(8, 156, 10) !important;
}
.showmg:hover{
  background-color:  rgba(8, 156, 10, 0.121) !important;
}

</style>
