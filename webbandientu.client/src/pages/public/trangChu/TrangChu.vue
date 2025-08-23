
<template>
 
    <div class="container mx-auto px-4 py-6">
      <!-- Banner -->
      <Banner />

      <SanPhamKhuyenMai/>

      <SanPhamBanChay/>

      <DanhMuc_Sections/>

      <SanPhamMoi/>

      <!-- Sản phẩm nổi bật -->
      <section class="mb-12">
        <h2 class="section-title">🔥 Sản phẩm nổi bật</h2>
        <p class="section-subtitle">Danh sách sản phẩm theo xu hướng không nên bỏ lỡ</p>

        <div v-if="productsHot.length" class="row row-cols-2 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 g-3">
          <div
            class="col mb-3"
            v-for="p in productsHot.slice(0, visibleCount)"
            :key="p.maSanPham"
          >
            <SanPhamCard
              :sanPham="p"
              mauChuDao="#007bff"
              nhanNoiBat="NỔI BẬT"
              :hienThiTraGop="true"
              :hienThiGiamGia="true"
              :hienThiThemVaoGio="true"
              :hienThiYeuThich="true"
              :hienThiDaBan="false"
            />
          </div>

        </div>
        <!-- Nút hiện thêm -->
        <div class="text-center mt-4" v-if="visibleCount < productsHot.length">
          <button class="btn btn-outline-primary px-4 py-2" @click="visibleCount += 16">
            Hiện thêm
          </button>
        </div>


      </section>



    </div>


    <Loi_Ich_Section />

    <!-- <test /> -->

</template>




<script setup>
import { ref, onMounted } from "vue";
import Layout from '../../../layouts//Layout.vue';
import Banner from "./Banner.vue";
import { api } from "../../../services/api";
import SanPhamCard from "@/components/SanPhamCard.vue";
import test from "./test.vue";
import Loi_Ich_Section from "./Loi_Ich_Section.vue";
import DanhMuc_Sections from "./DanhMuc_Section.vue";
import SanPhamBanChay from "./SanPhamBanChay.vue";
import SanPhamMoi from "./SanPhamMoi.vue";
import SanPhamKhuyenMai from "./SanPhamKhuyenMai.vue";
import VoucherIntro from "./VoucherIntro.vue";


const productsHot = ref([]);
const productsByCategory = ref({});
const categories = ref([]);


const visibleCount = ref(8);


const formatPrice = (price) => {
  return new Intl.NumberFormat("vi-VN").format(price);
};

onMounted(async () => {
  try {
    // Lấy sản phẩm nổi bật
    const resHot = await api.get("/public/san-pham/moi-nhat?limit=100");
    productsHot.value = resHot || [];

    // Lấy danh mục
    const resCat = await api.get("/public/danh-muc");
    categories.value = resCat || [];

    // Lấy sản phẩm theo danh mục
    const productsMap = {};
    for (const cat of categories.value) {
      const resProds = await api.get(`/public/san-pham/theo-danh-muc/${cat.maDanhMuc}`);
      productsMap[cat.tenDanhMuc] = resProds || [];
    }
    productsByCategory.value = productsMap;
  } catch (error) {
    console.error("❌ Lỗi lấy dữ liệu:", error.data?.message || error.message);
  }
});
</script>


<style scoped>
.section-title {
  font-size: 1.5rem;
  font-weight: 700;
  margin-bottom: 8px;
  border-bottom: 2px solid #ddd;
  padding-bottom: 4px;
}
.section-subtitle {
  font-size: 1rem;
  color: #666;
  margin-bottom: 20px;
}

/* Card hover */
.product-card {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}
.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.25);
}


/* Ảnh nhỏ hơn */
.product-img-small {
  width: 100%;
  height: 170px; /* nhỏ hơn ảnh cũ */
  object-fit: contain;
  padding: 10px;
}

/* Badge giảm giá */
.product__price--percent {
  background-color: #d70018;
  color: #fff;
  padding: 2px 10px;
  border-radius: 4px;
  font-size: 0.8rem;
  font-weight: 600;
}

/* Badge trả góp */
.installment-badge {
  background-color: #fff;
  color: #007bff;
  padding: 2px 10px;
  border: 1px solid #007bff;
  border-radius: 10px;
  font-size: 0.8rem;
  font-weight: 600;
}

/* Thông tin thêm */

.info-box {
  font-size: 0.85rem;
  display: -webkit-box;
  -webkit-line-clamp: 2; /* Giới hạn 2 dòng */
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}
.product-grid-card {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  
}
.product-grid-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
}

.min-h-\[48px\] {
  min-height: 48px;
}


</style>
