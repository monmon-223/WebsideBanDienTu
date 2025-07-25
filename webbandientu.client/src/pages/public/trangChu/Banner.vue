<template>
  <div class="container mt-4">
    <div class="row flex-column flex-md-row">
      <!-- Danh mục sản phẩm -->
      <div class="col-12 col-md-3 mb-3 mb-md-0">
        <div class="category-menu-banner" v-dragscroll.horizontal>
          <RouterLink
            v-for="cat in categories"
            :key="cat.maDanhMuc"
            :to="`/danh-muc?maDanhMuc=${cat.maDanhMuc}`"
            class="category-item d-flex align-items-center gap-2 mb-1"
          >
            <span
              v-html="cat.icon"
              class="d-flex align-items-center justify-content-center"
              style="width: 20px; height: 20px;"
            ></span>
            <span>{{ cat.tenDanhMuc }}</span>
          </RouterLink>
        </div>
      </div>

      <!-- Slideshow chính -->
      <div class="col-12 col-md-6 mb-3 mb-md-0 banner-section">
        <div id="mainCarousel" class="carousel slide" data-bs-ride="carousel">
          <div class="carousel-indicators custom-indicators">
            <button
              v-for="(banner, index) in banners"
              :key="banner.maBanner"
              type="button"
              data-bs-target="#mainCarousel"
              :data-bs-slide-to="index"
              :class="{ active: index === 0 }"
            ></button>
          </div>

          <div class="carousel-inner">
            <div
              v-for="(banner, index) in banners"
              :key="banner.maBanner"
              class="carousel-item"
              :class="{ active: index === 0 }"
            >
              <component
                :is="isInternalLink(banner.lienKet) ? 'RouterLink' : 'a'"
                :to="isInternalLink(banner.lienKet) ? banner.lienKet : undefined"
                :href="!isInternalLink(banner.lienKet) ? banner.lienKet : undefined"
                rel="noopener noreferrer"
              >
                <img
                  :src="getImageSrc(banner.duongDanHinhAnh)"
                  class="d-block w-100 rounded-4 shadow-sm mx-auto"
                  :alt="banner.tenBanner"
                  style="width: 100% !important;"
                />
              </component>
            </div>
          </div>

          <button
            class="carousel-control-prev"
            type="button"
            data-bs-target="#mainCarousel"
            data-bs-slide="prev"
          >
            <span class="carousel-control-prev-icon" aria-hidden="true"></span>
          </button>
          <button
            class="carousel-control-next"
            type="button"
            data-bs-target="#mainCarousel"
            data-bs-slide="next"
          >
            <span class="carousel-control-next-icon" aria-hidden="true"></span>
          </button>
        </div>
      </div>


      <!-- Banner phụ bên phải -->
      <div class="col-12 col-md-3">
        <div class="grid-banners d-flex flex-column gap-3">
          <component
            v-for="b in sideBanners"
            :key="b.maBanner"
            :is="isInternalLink(b.lienKet) ? 'RouterLink' : 'a'"
            :to="isInternalLink(b.lienKet) ? b.lienKet : undefined"
            :href="!isInternalLink(b.lienKet) ? b.lienKet : undefined"
            rel="noopener noreferrer"
          >
            <img
              :src="getImageSrc(b.duongDanHinhAnh)"
              :alt="b.tenBanner"
              class="img-fluid rounded-3"
              style="max-height: 153px !important; width: auto !important;"
            />
          </component>
        </div>
      </div>
    </div>

     <!-- Banner lưới dưới -->
    <div class="row grid-banners mt-3">
      <div class="col-6 col-md-3 mb-3" v-for="b in gridBanners" :key="b.maBanner">
        <component
          :is="isInternalLink(b.lienKet) ? 'RouterLink' : 'a'"
          :to="isInternalLink(b.lienKet) ? b.lienKet : undefined"
          :href="!isInternalLink(b.lienKet) ? b.lienKet : undefined"
          rel="noopener noreferrer"
        >
          <img
            :src="getImageSrc(b.duongDanHinhAnh)"
            :alt="b.tenBanner"
            class="img-fluid rounded shadow-sm"
            style="max-height: 153px !important;"
          />
        </component>
      </div>
    </div>
    
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { api } from "@/services/api";

const categories = ref([]);
const banners = ref([]);

const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080';

const getImageSrc = (anhChinh) => {
  if (!anhChinh) {
    return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
  }
  const isLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
  return isLink ? anhChinh : `${API_BASE}/${anhChinh}`;
};

const isInternalLink = (link) => {
  // Xét là nội bộ nếu không bắt đầu bằng http:// hoặc https://
  return link && !/^https?:\/\//i.test(link);
};


// Tách banner theo vị trí hiển thị (sắp theo thuTu)
const sideBanners = computed(() => banners.value.slice(0, 2));
const gridBanners = computed(() => banners.value.slice(2, 6));
const mainBanners = computed(() => banners.value.slice(6));

onMounted(async () => {
  try {
    const [resCategories, resBanners] = await Promise.all([
      api.get("/public/danh-muc"),
      api.get("/public/banner/hien-thi"),
    ]);
    categories.value = resCategories || [];
    banners.value = (resBanners || []).sort((a, b) => a.thuTu - b.thuTu);
  } catch (err) {
    console.error("❌ Lỗi:", err);
  }
});
</script>




<style scoped>
.category-menu-banner {
  background: #ffffff;
  padding: 5px;

  max-height: 320px; /* Đồng bộ với banner-section hoặc chỉnh tùy ý */
  max-width: 300px;
  overflow-y: auto;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease-in-out;
  border-radius: 12px;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: #333;
  padding: 6px;
  font-weight: 500;
  transition: background 0.2s, color 0.2s;
}

.category-item:hover {
  background: #f0f2f5;
  color: #007aff;
}

.category-item span {
  white-space: nowrap;
}

/* Scrollbar custom (hiển thị đẹp trên desktop) */
.category-menu-banner::-webkit-scrollbar {
  width: 6px;
}

.category-menu-banner::-webkit-scrollbar-thumb {
  background-color: rgba(0, 0, 0, 0.2);

}

.category-menu-banner::-webkit-scrollbar-thumb:hover {
  background-color: rgba(0, 0, 0, 0.3);
}

.banner-section {
  max-height: 320px;
  overflow: hidden;
}

.carousel-inner img {
  max-height: 320px;
  object-fit: cover;
}
.carousel-inner img,
.grid-banners img,
.banner-section img {
  display: block;
  margin-left: auto;
  margin-right: auto;
}


@media (max-width: 768px) {
  .category-menu-banner {
    display: flex;
    overflow-x: auto;
    gap: 10px;
    padding: 8px;
    background: transparent;
    box-shadow: none;
  }

  .category-item {
    flex: 0 0 auto;
    white-space: nowrap;
    background: #ffffff;
    padding: 8px 12px;

    box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
    color: #333;
    font-weight: 500;
    transition: all 0.3s ease-in-out;
  }

  .category-item:hover {
    background: #f0f2f5;
    color: #007aff;
  }

  .category-item span {
    white-space: nowrap;
  }

  /* Scrollbar đẹp hơn trên mobile */
  .category-menu-banner::-webkit-scrollbar {
    height: 4px;
  }

  .category-menu-banner::-webkit-scrollbar-thumb {
    background-color: rgba(0, 0, 0, 0.2);

  }
  .grid-banners,
  .col-md-3:last-child {
    display: none !important;

  }
  .carousel-inner img {
    height: auto; /* Chiều cao tự động */
    object-fit: contain; /* Giữ nguyên tỷ lệ */
  }
}

img{
  width: auto !important;
}

</style>
