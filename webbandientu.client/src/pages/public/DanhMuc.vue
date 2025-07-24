<template>

  <div class="container mx-auto px-4 py-6 mt-2">

    <nav aria-label="breadcrumb" class="breadcrumb-nav">
      <ol class="breadcrumb">
        <li class="breadcrumb-item">
          <RouterLink to="/">
            <i class="fas fa-home"></i>
            Trang chủ
          </RouterLink>
        </li>
        <li class="breadcrumb-item active" aria-current="page">
          {{ selectedCategory ? selectedCategory.tenDanhMuc : 'Danh mục' }}
        </li>
      </ol>
    </nav>

    <!-- Banner -->
    <section v-if="showBanner" class="ss-banner mb-4 container-fluid" style="position: relative;">
      <button class="close-btn" @click="showBanner = false">
        <i class="fa-solid fa-circle-xmark"></i>
      </button>

      <div class="my-prev custom-btn mx-2"><i class="fas fa-chevron-left"></i></div>
      <Swiper :modules="[Navigation, Autoplay]" :slides-per-view="2" :space-between="12" :loop="true"
        :autoplay="{ delay: 3000, disableOnInteraction: false }"
        :navigation="{ nextEl: '.my-next', prevEl: '.my-prev' }"
        :breakpoints="{ 0: { slidesPerView: 1 }, 768: { slidesPerView: 2 } }" class="banner-swiper"
        @swiper="onSwiperReady">
        <SwiperSlide v-for="(img, index) in bannerImages" :key="index">
          <a :href="img.link || '#'" aria-label="banner" rel="nofollow">
            <div class="mt-2 rounded-3 overflow-hidden" style="height: auto; max-height: 200px;">
              <img :src="img.src" :alt="img.alt" class="w-100 h-100" style="object-fit: cover;" />
            </div>
          </a>
        </SwiperSlide>
      </Swiper>
      <div class="my-next custom-btn mx-2"><i class="fas fa-chevron-right"></i></div>
    </section>

    <div class="row">
      <!-- Sidebar bộ lọc -->
      <div class="col-lg-3 mb-4">
        <section class="filter-sidebar p-3 bg-light rounded shadow-sm">
          <h5 class="fw-bold mb-3">Bộ lọc</h5>

          <!-- Danh mục -->
          <div class="mb-3">
            <h6 class="fw-semibold d-flex justify-content-between align-items-center" @click="toggleSection('category')"
              style="cursor: pointer;">
              Danh mục
              <i :class="showCategory ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"></i>
            </h6>
            <div v-show="showCategory" class="filter-content">
              <ul class="list-unstyled ms-2">
                <li>
                  <RouterLink to="/tat-ca" class="filter-link rounded-top-3 p-1">Tất cả sản phẩm</RouterLink>
                </li>
                <li v-for="(cat, index) in displayedCategories" :key="cat.maDanhMuc">
                  <RouterLink :to="`/danh-muc?maDanhMuc=${cat.maDanhMuc}`" class="filter-link rounded-top-3 p-1">
                    {{ cat.tenDanhMuc }}
                  </RouterLink>
                </li>
              </ul>
              <div v-if="categories.length > maxCategories" class="text-start">
                <button @click="toggleShowAll" class="btn-toggle-category">
                  {{ showAllCategories ? 'Thu gọn' : 'Xem thêm' }}
                  <i :class="showAllCategories ? 'fas fa-chevron-up ms-1' : 'fas fa-chevron-down ms-1'"></i>
                </button>
              </div>
            </div>
          </div>


          <!-- Khoảng giá -->
          <div class="mb-3">
            <h6 class="fw-semibold d-flex justify-content-between align-items-center" @click="toggleSection('price')"
              style="cursor: pointer;">
              Khoảng giá
              <i :class="showPrice ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"></i>
            </h6>
            <div v-show="showPrice" class="filter-content">
              <div class="range-price d-flex align-items-center">
                <span class="me-2">₫0</span>
                <input type="range" min="0" max="50" step="1" v-model.number="priceRange" class="flex-fill" />
                <span class="ms-2">₫{{ priceRange }} triệu</span>
              </div>
            </div>
          </div>


          <!-- Thương hiệu -->
          <div>
            <h6 class="fw-semibold d-flex justify-content-between align-items-center" @click="toggleSection('brand')"
              style="cursor: pointer;">
              Thương hiệu
              <i :class="showBrand ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"></i>
            </h6>
            <div v-show="showBrand" class="filter-content">
              <div class="form-check">
                <input class="form-check-input" type="checkbox" id="apple" v-model="selectedBrands" value="Apple">
                <label class="form-check-label" for="apple">Apple</label>
              </div>
              <div class="form-check">
                <input class="form-check-input" type="checkbox" id="samsung" v-model="selectedBrands" value="Samsung">
                <label class="form-check-label" for="samsung">Samsung</label>
              </div>
              <div class="form-check">
                <input class="form-check-input" type="checkbox" id="xiaomi" v-model="selectedBrands" value="Xiaomi">
                <label class="form-check-label" for="xiaomi">Xiaomi</label>
              </div>
            </div>
          </div>

        </section>
      </div>

      <!-- Danh sách sản phẩm -->
      <div class="col-lg-9">
        <section class="sort-options d-flex gap-3 mb-3">
          <a href="#" class="sort-link active">Nổi bật</a>
          <a href="#" class="sort-link">Bán chạy</a>
          <a href="#" class="sort-link">Giảm giá</a>
          <a href="#" class="sort-link">Mới</a>
          <a href="#" class="sort-link">Giá</a>
        </section>

        <h3 v-if="selectedCategory" class="fw-bold mb-3 text-primary-emphasis">
          {{ selectedCategory.tenDanhMuc }}
        </h3>

        <section>
          <div v-if="filteredProducts.length" class="row row-cols-2 row-cols-sm-2 row-cols-md-3 row-cols-lg-3 g-3 mb-4">
            <div class="col" v-for="p in filteredProducts" :key="p.maSanPham">
              <SanPhamCard
                :sanPham="p"
                mauChuDao="#dc3545"
                :hienThiTraGop="true"
                :hienThiGiamGia="true"
                :hienThiThemVaoGio="true"
                :hienThiYeuThich="true"
                :hienThiDaBan="true"
              />
            </div>
          </div>
          <p v-else class="text-muted mt-4 mb-4">Không có sản phẩm nào phù hợp</p>
        </section>
      </div>
    </div>
  </div>

</template>

<script setup>
import { onMounted, ref, watch, computed } from "vue";
import { useRoute } from "vue-router";
import Layout from '../../layouts/Layout.vue';
import { api } from "../../services/api";
import SanPhamCard from "@/components/SanPhamCard.vue";
import { Swiper, SwiperSlide } from 'swiper/vue';
import { Navigation, Autoplay } from 'swiper/modules';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/autoplay';

const categories = ref([]);
const products = ref([]);
const selectedCategory = ref(null);

const priceRange = ref(2000);
const selectedBrands = ref([]);

const maxCategories = 10;
const showAllCategories = ref(false);

const showCategory = ref(true);
const showPrice = ref(true);
const showBrand = ref(true);

function toggleSection(section) {
  if (section === 'category') showCategory.value = !showCategory.value;
  if (section === 'price') showPrice.value = !showPrice.value;
  if (section === 'brand') showBrand.value = !showBrand.value;
}

const displayedCategories = computed(() => {
  return showAllCategories.value ? categories.value : categories.value.slice(0, maxCategories);
});

function toggleShowAll() {
  showAllCategories.value = !showAllCategories.value;
}

const bannerImages = ref([
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/ff/fd/fffde95a5f706f94f72e26819d055e4f.png", alt: "Vivo" },
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/bd/eb/bdeb629096900f58b8d582b28dda2609.png", alt: "Realme" },
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/68/7f/687fb11f8909be8d9d4d3bd05513979b.png", alt: "Samsung" },
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/ad/8c/ad8c965d16940dd97c8b77da8d1ef11e.png", alt: "Apple" },
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/b3/2b/b32bb2d4e9ad509e7abe64bc7af7a59c.png", alt: "Xiaomi" },
]);

const route = useRoute();
const showBanner = ref(true);

function onSwiperReady(swiper) {
  setTimeout(() => {
    swiper.navigation.init();
    swiper.navigation.update();
  }, 0);
}

const loadProductsByCategory = async (maDanhMuc) => {
  try {
    const cat = categories.value.find(c => c.maDanhMuc === maDanhMuc);
    if (!cat) {
      selectedCategory.value = null;
      products.value = [];
      return;
    }
    selectedCategory.value = cat;
    const res = await api.get(`/public/san-pham/theo-danh-muc/${maDanhMuc}`);
    products.value = res || [];
  } catch (error) {
    console.error("❌ Lỗi lấy sản phẩm:", error.data?.message || error.message);
    products.value = [];
  }
};

onMounted(async () => {
  try {
    const resCat = await api.get("/public/danh-muc");
    categories.value = resCat || [];
    const maDanhMuc = route.query.maDanhMuc;
    if (maDanhMuc) {
      await loadProductsByCategory(maDanhMuc);
    }
  } catch (error) {
    console.error("❌ Lỗi lấy danh mục:", error.data?.message || error.message);
  }
});

watch(
  () => route.query.maDanhMuc,
  async (newVal) => {
    if (newVal) {
      await loadProductsByCategory(newVal);
    } else {
      selectedCategory.value = null;
      products.value = [];
    }
  }
);
const filteredProducts = computed(() => {
  return products.value.filter(p => {
    const price = p.giaKhuyenMai || p.gia;
    return price <= priceRange.value * 1_000_000;
  });
});

</script>


<style scoped>
.filter-content {
  transition: all 0.3s ease;
}

h6.fw-semibold {
  cursor: pointer;
  user-select: none;
}

.btn-toggle-category {
  border: none;
  background: transparent;
  color: #007bff;
  font-weight: 400;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 20px;
  transition: all 0.3s ease;
  margin-left: 0;
  font-size: 16px;
}

.btn-toggle-category {
  text-align: left;
  display: block;
  width: 100%;
  margin-top: 0px;
}



.btn-toggle-category:hover {
  box-shadow: 0 2px 8px rgba(0, 123, 255, 0.3);
}


.filter-sidebar {
  border: 1px solid #eee;
  background: #fff;
  transition: all 0.3s;
}

.filter-link {
  display: block;
  padding: 6px 0;
  color: #333;
  text-decoration: none;

  position: relative;
  overflow: hidden;
  transition: color 0.3s, background-color 0.3s;
}

.filter-link::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0%;
  height: 2px;
  background-color: #007bff;
  transition: width 0.3s;
}

.filter-link:hover {
  color: #007bff;
  background-color: rgba(0, 123, 255, 0.05);
}

.filter-link:hover::after {
  width: 100%;
}

.form-check-input {
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
}

.form-check-input:checked {
  background-color: #007bff;
  border-color: #007bff;
}

.form-check-label {
  cursor: pointer;
  transition: color 0.2s;
}

.form-check-input:checked+.form-check-label {
  color: #007bff;
}

.range-price input[type="range"] {
  accent-color: #007bff;
}

h6.fw-semibold {
  border-bottom: 1px solid #eee;
  padding-bottom: 4px;
  margin-bottom: 10px;
}


.sort-options {
  border-bottom: 1px solid #ddd;
  padding-bottom: 10px;
}

.sort-link {
  color: #333;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.2s;
}

.sort-link:hover,
.sort-link.active {
  color: #007bff;
  border-bottom: 2px solid #007bff;
}

.text-primary-emphasis {
  color: #0d6efd;
}

.custom-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  z-index: 1000;
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.429);
  border-radius: 50%;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #333;
  font-size: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.custom-btn:hover {
  background: rgba(0, 123, 255, 0.9);
  color: #fff;
}

.my-prev {
  left: 10px;
}

.my-next {
  right: 10px;
}

.close-btn {
  position: absolute;
  top: 10px;
  right: 15px;
  background-color: transparent;
  z-index: 1100;
  border: none;
  cursor: pointer;
}

.close-btn i {
  font-size: 1.2rem;
  color: #201f1fb6;
  background-color: #fff;
  border-radius: 100%;
}
</style>
