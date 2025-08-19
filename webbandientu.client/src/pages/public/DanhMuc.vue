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
          {{ selectedCategory ? selectedCategory.tenDanhMuc : "Danh mục" }}
        </li>
      </ol>
    </nav>

    <!-- Banner -->
    <section
      v-if="showBanner"
      class="ss-banner mb-4 container-fluid"
      style="position: relative"
    >
      <button class="close-btn" @click="showBanner = false">
        <i class="fa-solid fa-circle-xmark"></i>
      </button>

      <div class="my-prev custom-btn mx-2">
        <i class="fas fa-chevron-left"></i>
      </div>
      <Swiper
        :modules="[Navigation, Autoplay]"
        :slides-per-view="2"
        :space-between="12"
        :loop="true"
        :autoplay="{ delay: 3000, disableOnInteraction: false }"
        :navigation="{ nextEl: '.my-next', prevEl: '.my-prev' }"
        :breakpoints="{ 0: { slidesPerView: 1 }, 768: { slidesPerView: 2 } }"
        class="banner-swiper"
        @swiper="onSwiperReady"
      >
        <SwiperSlide v-for="(img, index) in bannerImages" :key="index">
          <a :href="img.link || '#'" aria-label="banner" rel="nofollow">
            <div
              class="mt-2 rounded-3 overflow-hidden"
              style="height: auto; max-height: 200px"
            >
              <img
                :src="img.src"
                :alt="img.alt"
                class="w-100 h-100"
                style="object-fit: cover"
              />
            </div>
          </a>
        </SwiperSlide>
      </Swiper>
      <div class="my-next custom-btn mx-2">
        <i class="fas fa-chevron-right"></i>
      </div>
    </section>

    <div class="row">
      <!-- Sidebar bộ lọc -->
      <div class="col-lg-3 mb-4">
        <section class="filter-sidebar p-3 bg-light rounded shadow-sm">
          <h5 class="fw-bold mb-3">
            <i class="fas fa-filter me-2 text-primary"></i> Bộ lọc
          </h5>

          <!-- Danh mục -->
          <div class="mb-3">
            <h6
              class="fw-semibold d-flex justify-content-between align-items-center"
              @click="toggleSection('category')"
              style="cursor: pointer"
            >
              <span
                ><i class="fas fa-list me-2 text-primary"></i> Danh mục</span
              >
              <i
                :class="
                  showCategory ? 'fas fa-chevron-up' : 'fas fa-chevron-down'
                "
              ></i>
            </h6>
            <div v-show="showCategory" class="filter-content">
              <ul class="list-unstyled ms-2">
                <li>
                  <RouterLink to="/tat-ca" class="filter-link rounded-top-3 p-1"
                    >Tất cả sản phẩm</RouterLink
                  >
                </li>
                <li
                  v-for="(cat, index) in displayedCategories"
                  :key="cat.maDanhMuc"
                >
                  <RouterLink
                    :to="`/danh-muc?maDanhMuc=${cat.maDanhMuc}`"
                    class="filter-link rounded-top-3 p-1 d-flex align-items-center"
                  >
                    {{ cat.tenDanhMuc }}
                    <span
                      v-if="cat.icon"
                      v-html="cat.icon"
                      class="ms-auto d-flex align-items-center justify-content-center"
                      style="width: 20px; height: 20px; color: #007bff"
                    ></span>
                  </RouterLink>
                </li>
              </ul>
              <div v-if="categories.length > maxCategories" class="text-start">
                <button @click="toggleShowAll" class="btn-toggle-category">
                  {{ showAllCategories ? "Thu gọn" : "Xem thêm" }}
                  <i
                    :class="
                      showAllCategories
                        ? 'fas fa-chevron-up ms-1'
                        : 'fas fa-chevron-down ms-1'
                    "
                  ></i>
                </button>
              </div>
            </div>
          </div>

          <!-- Khoảng giá -->
          <div class="mb-3">
            <h6
              class="fw-semibold d-flex justify-content-between align-items-center"
              @click="toggleSection('price')"
              style="cursor: pointer"
            >
              <span
                ><i class="fas fa-tags me-2 text-success"></i> Khoảng giá</span
              >
              <i
                :class="showPrice ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"
              ></i>
            </h6>
            <div v-show="showPrice" class="filter-content">
              <!-- Nút chọn nhanh -->
              <div class="price-quick-select mb-3">
                <button
                  v-for="(range, idx) in quickPriceRanges"
                  :key="idx"
                  class="price-btn"
                  :class="{ active: selectedQuickPrice === idx }"
                  @click="selectQuickPrice(idx, range.min, range.max)"
                >
                  {{ range.label }}
                </button>
              </div>

              <!-- Range slider -->
              <div class="price-range-container">
                <div
                  class="d-flex justify-content-between align-items-center mb-3"
                >
                  <span class="price-label">{{
                    formatVND(minPrice * 1_000_000)
                  }}</span>
                  <span class="price-label">{{
                    formatVND(priceRange * 1_000_000)
                  }}</span>
                </div>

                <input
                  type="range"
                  min="0"
                  :max="maxPriceMil"
                  step="1"
                  v-model.number="priceRange"
                  class="price-range w-100"
                  @input="handleSliderInput"
                />

                <div class="text-center mt-3">
                  <small class="text-muted">Kéo để điều chỉnh giá</small>
                </div>
              </div>
            </div>
          </div>

          <!-- Thương hiệu -->
          <div>
            <h6
              class="fw-semibold d-flex justify-content-between align-items-center"
              @click="toggleSection('brand')"
              style="cursor: pointer"
            >
              <span
                ><i class="fas fa-trademark me-2 text-warning"></i> Thương
                hiệu</span
              >
              <i
                :class="showBrand ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"
              ></i>
            </h6>
            <div v-show="showBrand" class="filter-content">
              <div v-if="availableBrands.length">
                
                  <div
                  class="form-check d-flex align-items-center justify-content-between"
                  v-for="b in availableBrands"
                  :key="b.key"
                >
                  <div>
                    <input
                      class="form-check-input me-2"
                      type="checkbox"
                      :id="'brand-'+slugify(b.id ?? b.name)"
                      v-model="selectedBrands"
                      :value="toKey(b.id ?? b.name)" 
                    />
                    <label class="form-check-label" :for="'brand-'+slugify(b.id ?? b.name)">
                      {{ b.name }}
                    </label>
                  </div>
                  <small class="text-muted">({{ b.count }})</small>
                </div>

              </div>
              <div v-else class="text-muted">Không có thương hiệu trong danh mục này</div>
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
          <div
            v-if="filteredProducts.length"
            class="row row-cols-2 row-cols-sm-2 row-cols-md-3 row-cols-lg-3 g-3 mb-4"
          >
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
          <p v-else class="text-muted mt-4 mb-4">
            Không có sản phẩm nào phù hợp
          </p>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>


import { onMounted, ref, watch, computed } from "vue";
import { useRoute } from "vue-router";
import { api } from "../../services/api";
import SanPhamCard from "@/components/SanPhamCard.vue";
import { Swiper, SwiperSlide } from "swiper/vue";
import { Navigation, Autoplay } from "swiper/modules";
import "swiper/css";
import "swiper/css/navigation";
import "swiper/css/autoplay";


const categories = ref([]);          // Danh sách danh mục (sidebar)
const products = ref([]);            // Sản phẩm theo danh mục đang chọn
const selectedCategory = ref(null);  // Danh mục đang chọn (hiển thị heading)

const priceRange = ref(100);         // MAX đang lọc (đơn vị: triệu VND, hiển thị bằng slider)
const minPrice = ref(0);             // MIN đang lọc (đơn vị: triệu VND), thường đến từ preset
const selectedBrands = ref([]);      // Các brand được tích chọn trong UI

// UI toggles (sidebar)
const maxCategories = 10;
const showAllCategories = ref(false);
const showCategory = ref(true);
const showPrice = ref(true);
const showBrand = ref(true);

// Banner
const showBanner = ref(true);
const bannerImages = ref([
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/ff/fd/fffde95a5f706f94f72e26819d055e4f.png", alt: "Vivo" },
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/bd/eb/bdeb629096900f58b8d582b28dda2609.png", alt: "Realme" },
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/68/7f/687fb11f8909be8d9d4d3bd05513979b.png", alt: "Samsung" },
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/ad/8c/ad8c965d16940dd97c8b77da8d1ef11e.png", alt: "Apple" },
  { src: "https://cdnv2.tgdd.vn/mwg-static/tgdd/Banner/b3/2b/b32bb2d4e9ad509e7abe64bc7af7a59c.png", alt: "Xiaomi" },
]);


const vndFmt = new Intl.NumberFormat("vi-VN", {
  style: "currency",
  currency: "VND",
  maximumFractionDigits: 0,
});
const formatVND = (n) => vndFmt.format(n);


const route = useRoute();

/** Toggle mở/đóng từng section filter */
function toggleSection(section) {
  if (section === "category") showCategory.value = !showCategory.value;
  if (section === "price") showPrice.value = !showPrice.value;
  if (section === "brand") showBrand.value = !showBrand.value;
}

/** Danh mục hiển thị (giới hạn theo maxCategories) */
const displayedCategories = computed(() => (
  showAllCategories.value ? categories.value : categories.value.slice(0, maxCategories)
));
function toggleShowAll() {
  showAllCategories.value = !showAllCategories.value;
}

/** Swiper fix: init navigation sau khi mount */
function onSwiperReady(swiper) {
  setTimeout(() => {
    swiper.navigation.init();
    swiper.navigation.update();
  }, 0);
}

/** Gọi API lấy sản phẩm theo danh mục */
const loadProductsByCategory = async (maDanhMuc) => {
  try {
    const cat = categories.value.find((c) => c.maDanhMuc === maDanhMuc);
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

/** Khi trang mount: lấy danh mục, nếu có query maDanhMuc thì load luôn */
onMounted(async () => {
  try {
    const resCat = await api.get("/public/danh-muc");
    categories.value = resCat || [];

    const maDanhMuc = route.query.maDanhMuc;
    if (maDanhMuc) await loadProductsByCategory(maDanhMuc);
  } catch (error) {
    console.error("❌ Lỗi lấy danh mục:", error.data?.message || error.message);
  }
});

/** Khi query maDanhMuc đổi → load lại */
watch(
  () => route.query.maDanhMuc,
  async (newVal) => {
    if (newVal) await loadProductsByCategory(newVal);
    else {
      selectedCategory.value = null;
      products.value = [];
    }
  }
);


//  TÍNH GIÁ LỚN NHẤT TRONG DANH MỤC (đơn vị VND) + ĐỔI SANG "triệu"

const maxPriceRaw = computed(() => {
  if (!products.value?.length) return 0;
  let max = 0;
  for (const p of products.value) {
    const price = p?.giaKhuyenMai ?? p?.gia ?? 0;
    if (price > max) max = price;
  }
  return max;
});
const maxPriceMil = computed(() => Math.ceil(maxPriceRaw.value / 1_000_000) || 0);


  // PRESET KHOẢNG GIÁ (tự sinh theo trần max của danh mục)
  // - 0–10, 10–20, >20 (nếu không đủ trần thì tự co lại)

const selectedQuickPrice = ref(null); // index preset đang chọn; null = không dùng preset
const quickPriceRanges = computed(() => {
  const cap = maxPriceMil.value || 0;
  if (!cap) return [];
  const ranges = [];

  if (cap >= 10) ranges.push({ label: "0 - 10tr", min: 0, max: Math.min(10, cap) });
  if (cap > 10)  ranges.push({ label: "10 - 20tr", min: 10, max: Math.min(20, cap) });
  if (cap > 20)  ranges.push({ label: "Trên 20tr", min: 20, max: cap });

  return ranges;
});

/** Chọn preset: clamp vào trần max thực tế của danh mục */
function selectQuickPrice(index, min, max) {
  const cap = maxPriceMil.value || 0;
  selectedQuickPrice.value = index;
  minPrice.value = Math.min(min, cap);
  priceRange.value = Math.min(max, cap);
}


//  * ĐỒNG BỘ SLIDER KHI DANH MỤC ĐỔI
//  * - Nếu có sản phẩm: mặc định 0 → max
//  * - Nếu đang dùng preset và preset > max mới → reset về giới hạn hợp lệ
//  * - Nếu không có sản phẩm: 0 → 0

watch(products, () => {
  const cap = maxPriceMil.value;

  if (!cap) {
    // Không có SP trong danh mục
    minPrice.value = 0;
    priceRange.value = 0;
    selectedQuickPrice.value = null;
    return;
  }

  if (selectedQuickPrice.value !== null) {
    // Đang dùng preset → không cho vượt trần mới
    if (minPrice.value > cap) minPrice.value = 0;
    if (priceRange.value > cap) priceRange.value = cap;
  } else {
    // Không dùng preset → mặc định 0 → cap
    minPrice.value = 0;
    priceRange.value = cap;
  }
}, { immediate: true });


//   SLIDER: CLAMP & RESET PRESET KHI KÉO THỦ CÔNG
//   - Nếu đang dùng preset: không cho kéo thấp hơn min của preset
//  - Nếu kéo thủ công: hủy preset và set min = 0

watch(priceRange, (val) => {
  if (selectedQuickPrice.value !== null && val < minPrice.value) {
    priceRange.value = minPrice.value;  // clamp lên min
  }
});

// Khi user kéo slider → hủy preset, về lọc 0 → priceRange
function handleSliderInput() {
  if (selectedQuickPrice.value !== null) {
    selectedQuickPrice.value = null;
    minPrice.value = 0;
  }
}


//  FILTER SẢN PHẨM (theo giá + theo brand)
//  - Lưu ý: đổi key thương hiệu cho đúng schema backend (vd: p.brand, p.nhaSanXuat...)

const filteredProducts = computed(() => {
  const minVnd = minPrice.value * 1_000_000;
  const maxVnd = priceRange.value * 1_000_000;
  const brands = selectedBrands.value.map(toKey); // key đã chuẩn hoá

  return products.value.filter((p) => {
    const price = p?.giaKhuyenMai ?? p?.gia ?? 0;
    const okPrice = price >= minVnd && price <= maxVnd;

    // Lấy id & name từ sản phẩm để so
    const brandId = p?.maThuongHieu ?? p?.thuongHieuId ?? null;
    const brandName = p?.tenThuongHieu ?? p?.thuongHieu ?? p?.brand ?? p?.nhaSanXuat ?? null;

    const keyId = toKey(brandId);
const keyName = toKey(brandName);

    const okBrand = !brands.length || brands.includes(keyId) || brands.includes(keyName);
    return okPrice && okBrand;
  });
});

// Utils chuẩn hoá key & id an toàn cho checkbox
const toKey = (v) => (v === null || v === undefined) ? null : String(v).trim().toLowerCase();
const slugify = (v) => String(v ?? '')
  .normalize('NFD').replace(/[\u0300-\u036f]/g, '') // bỏ dấu
  .replace(/[^a-zA-Z0-9-_ ]/g, '')                 // loại ký tự lạ
  .trim().replace(/\s+/g, '-');                    // space -> '-'


// 🏷️ Rút gọn danh sách thương hiệu có trong danh mục hiện tại
const availableBrands = computed(() => {
  const map = new Map();
  for (const p of products.value || []) {
    const idRaw   = p?.maThuongHieu ?? p?.thuongHieuId ?? null;
    const nameRaw = p?.tenThuongHieu ?? p?.thuongHieu ?? p?.brand ?? p?.nhaSanXuat ?? 'Khác';

    // key ưu tiên ID; nếu không có ID thì dùng name
    const keyId   = toKey(idRaw);
    const keyName = toKey(nameRaw);
    const key     = keyId ?? keyName ?? 'khac';

    if (!map.has(key)) {
      map.set(key, {
        id: idRaw,                 // giữ giá trị gốc để hiển thị/so sánh
        name: String(nameRaw),
        count: 0,
        key                         // lưu key đã chuẩn hóa
      });
    }
    map.get(key).count++;
  }
  // sort: nhiều sản phẩm → tên a-z
  return Array.from(map.values())
    .sort((a, b) => (b.count - a.count) || a.name.localeCompare(b.name));
});


// Khi đổi danh mục, nếu brand đã chọn không còn trong danh mục → loại khỏi selected
watch(availableBrands, () => {
  const validKeys = new Set(availableBrands.value.map(b => b.key)); // dùng key đã chuẩn hoá
  const pruned = selectedBrands.value
    .map((k) => toKey(k))
    .filter((k) => validKeys.has(k));

  // Chỉ gán lại khi thực sự thay đổi để tránh loop
  const sameLength = pruned.length === selectedBrands.value.length;
  const sameItems = sameLength && pruned.every((v, i) => v === toKey(selectedBrands.value[i]));
  if (!sameItems) selectedBrands.value = pruned;
});


watch(() => route.query.maDanhMuc, () => { selectedBrands.value = []; });






</script>

<style scoped>
.filter-content {
  transition: all 0.3s ease;
}

h6.fw-semibold {
  cursor: pointer;
  user-select: none;
}

.currency {
  padding-left: 2px;
  color: #3d3d3d;
}

.price-quick-select {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.price-btn {
  background: #f5f5f5;
  border: 1px solid #ddd;
  padding: 6px 14px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
  transition: all 0.3s;
}

.price-btn:hover {
  background: #e9ecef;
}

.price-btn.active {
  background: #007bff;
  color: #fff;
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

.form-check-input:checked + .form-check-label {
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
  z-index: 100;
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
  z-index: 110;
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
