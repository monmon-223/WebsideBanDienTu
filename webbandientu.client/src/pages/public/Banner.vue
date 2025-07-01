<template>
  <div class="container mt-4">
    <div class="row flex-column flex-md-row">
      <!-- Danh mục sản phẩm -->
      <div class="col-12 col-md-3 mb-3 mb-md-0">
        <div class="category-menu-banner">
          <RouterLink
            v-for="cat in categories"
            :key="cat.maDanhMuc"
            :to="`/danh-muc?maDanhMuc=${cat.maDanhMuc}`"

            class="category-item d-flex align-items-center gap-2 mb-1"
          >
            <span v-html="cat.icon"></span>
            <span>{{ cat.tenDanhMuc }}</span>
          </RouterLink>
        </div>
      </div>

      <!-- Slideshow chính -->
      <div class="col-12 col-md-6 mb-3 mb-md-0 banner-section">
        <div id="mainCarousel" class="carousel slide" data-bs-ride="carousel">
          <div class="carousel-indicators custom-indicators">
            <button
              v-for="(cat, index) in categories"
              :key="index"
              type="button"
              data-bs-target="#mainCarousel"
              :data-bs-slide-to="index"
              :class="{ active: index === 0 }"
            ></button>
          </div>

          <div class="carousel-inner">
            <div
              v-for="(cat, index) in categories"
              :key="cat.maDanhMuc"
              class="carousel-item"
              :class="{ active: index === 0 }"
            >
              <RouterLink :to="`/danh-muc/${cat.maDanhMuc}`">
                <img
                  :src="cat.hinhAnh || 'https://img.freepik.com/free-psd/smartphone-camera-control-social-media-banner-design-template_47987-25416.jpg'"
                  class="d-block w-100"
                  :alt="cat.tenDanhMuc"
                />
              </RouterLink>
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
          <img
            src="https://cdn.divineshop.vn/image/catalog/VPN-74386.png?hash=1735886525"
            alt="Fake IP VPN"
            class="img-fluid"
          />
          <img
            src="https://cdn.divineshop.vn/image/catalog/AI-96758.png?hash=1735886534"
            alt="AI Chatbot"
            class="img-fluid"
          />
        </div>
      </div>
    </div>

    <!-- Banner lưới dưới -->
    <div class="row grid-banners mt-3">
      <div class="col-6 col-md-3 mb-3" v-for="img in gridImages" :key="img.alt">
        <img :src="img.src" :alt="img.alt" class="img-fluid rounded shadow-sm" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { api } from "@/services/api";

const categories = ref([]);
const gridImages = ref([]);

const mockGridImages = [
  {
    src: "https://img.freepik.com/free-psd/smartphone-camera-control-social-media-banner-design-template_47987-25416.jpg",
    alt: "Promo 1",
  },
  {
    src: "https://img.freepik.com/free-psd/smartphone-camera-control-social-media-banner-design-template_47987-25416.jpg",
    alt: "Promo 2",
  },
  {
    src: "https://img.freepik.com/free-psd/smartphone-camera-control-social-media-banner-design-template_47987-25416.jpg",
    alt: "Promo 3",
  },
  {
    src: "https://img.freepik.com/free-psd/smartphone-camera-control-social-media-banner-design-template_47987-25416.jpg",
    alt: "Promo 4",
  },
];

onMounted(async () => {
  gridImages.value = mockGridImages;

  try {
    const res = await api.get("/public/danh-muc");
    if (res.status === 200) {
      categories.value = res.data;
    } else {
      console.warn("⚠ Không tìm thấy danh mục:", res.message);
      categories.value = [];
    }
  } catch (err) {
    console.error("❌ Lỗi lấy danh mục:", err.data?.message || err.message);
  }
});
</script>

<style scoped>
.category-menu-banner {
  background: #ffffff;
  padding: 5px;
  border-radius: 10px;
  max-height: 320px; /* Đồng bộ với banner-section hoặc chỉnh tùy ý */
  max-width: 300px;
  overflow-y: auto;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease-in-out;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: #333;
  padding: 6px;
  border-radius: 6px;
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
  border-radius: 4px;
}

.category-menu-banner::-webkit-scrollbar-thumb:hover {
  background-color: rgba(0, 0, 0, 0.3);
}

.banner-section {
  max-height: 400px;
  overflow: hidden;
}

.carousel-inner img {
  max-height: 400px;
  object-fit: cover;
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
    border-radius: 8px;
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
    border-radius: 2px;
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

</style>
