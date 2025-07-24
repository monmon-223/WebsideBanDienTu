<template>
  <section id="categories" class="py-5 bg-white position-relative">
    <div class="container">
      <div class="text-center mb-4">
        <h2 class="fw-bold text-dark mb-3">Danh mục sản phẩm</h2>
        <p class="text-muted fs-5">Tìm kiếm sản phẩm công nghệ phù hợp với nhu cầu của bạn</p>
      </div>

      <!-- Nút điều hướng -->
      <button class="scroll-btn left rounded-circle " @click="scrollLeft">
        <i class="fas fa-chevron-left"></i>
      </button>
      <button class="scroll-btn right rounded-circle " @click="scrollRight">
        <i class="fas fa-chevron-right"></i>
      </button>

      <!-- Danh sách danh mục scroll ngang -->
       
       <div class="scroll-wrapper position-relative">
            <div
                ref="scrollContainer"
                class="category-scroll d-flex gap-3 overflow-auto px-2 pb-2"
                v-dragscroll.horizontal
            >

                <RouterLink
                    v-for="(danhMuc, index) in categories"
                    :key="danhMuc.maDanhMuc"
                    :to="`/danh-muc?maDanhMuc=${danhMuc.maDanhMuc}`"
                    class="category-item flex-shrink-0 text-center p-4 rounded-4 bg-light hover-shadow transition cursor-pointer text-decoration-none"
                    :class="'card-hover-' + danhMuc.colorName"
                    style="width: 280px; height: 190px;"
                >
                    <div
                        class="rounded-circle d-flex align-items-center justify-content-center mx-auto mb-3"
                        :style="`width:64px; height:64px; background-color: ${danhMuc.bg}`"
                    >
                        <i :class="`${getIconClass(danhMuc.icon)} fs-4`" :style="`color: ${danhMuc.color}`"></i>
                    </div>
                    <h5 class="fw-semibold text-dark mb-1">{{ danhMuc.tenDanhMuc }}</h5>
                    <p class="text-muted small mo-ta-clamp">{{ danhMuc.moTa }}</p>

                </RouterLink>
            </div>
       </div>
      
    </div>
  </section>
</template>


<script setup>
import { ref, onMounted } from "vue";
import { api } from "@/services/api";
import Dragscroll from 'vue3-dragscroll';



const categories = ref([]);
const scrollContainer = ref(null);

const getIconClass = (iconHtml) => {
  const match = iconHtml?.match(/class=["']([^"']+)["']/);
  return match ? match[1] : "fa-solid fa-question";
};

const colorOptions = [
  { bg: "#e0f2fe", color: "#2563eb", colorName: "blue" },
  { bg: "#ccfbf1", color: "#059669", colorName: "green" },
  { bg: "#f3e8ff", color: "#9333ea", colorName: "purple" },
  { bg: "#fffbeb", color: "#f59e0b", colorName: "orange" },
];

const applyRandomColor = (items) => {
  return items.map(item => {
    const random = colorOptions[Math.floor(Math.random() * colorOptions.length)];
    return {
      ...item,
      bg: item.bg || random.bg,
      color: item.color || random.color,
      colorName: item.colorName || random.colorName
    };
  });
};

const scrollLeft = () => {
  scrollContainer.value.scrollBy({ left: -250, behavior: 'smooth' });
};

const scrollRight = () => {
  scrollContainer.value.scrollBy({ left: 250, behavior: 'smooth' });
};

onMounted(async () => {

  try {
    const response = await api.get("/public/danh-muc");
    const rawData = response || [];
    categories.value = applyRandomColor(rawData);
  } catch (err) {
    console.error("❌ Lỗi khi tải danh mục:", err);
  }
});

</script>


<style scoped>
.category-scroll {

  cursor: grabbing;

  user-select: none;
}
.category-scroll.active-drag {
  cursor: grabbing;
  scroll-behavior: auto !important; /* tắt cuộn mượt khi kéo tay */
}



.transition {
  transition: all 0.3s ease;
}

.cursor-pointer {
  cursor: pointer;
}

.card-hover-blue:hover {
  background-color: #e0f2fe !important;
}
.card-hover-green:hover {
  background-color: #ccfbf1 !important;
}
.card-hover-purple:hover {
  background-color: #f3e8ff !important;
}
.card-hover-orange:hover {
  background-color: #fffbeb !important;
}

.category-scroll {
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none;
  overflow-x: auto !important;
  overflow-y: visible !important;
  padding-top: 12px; /* ✅ Đệm phía trên */

}

.category-scroll::-webkit-scrollbar {
  display: none; /* Chrome, Safari */
}

.scroll-btn {
  width: 40px;
  height: 40px;
  position: absolute;
  top: 61%;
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
  transition: all 0.25s ease; /* ✅ Thêm hiệu ứng mượt */
}

.scroll-btn:hover {
  background-color: rgba(0, 102, 255, 0.15); /* ✅ Màu xanh nhạt khi hover */

  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15); /* ✅ Bóng mờ sâu hơn */
}


.scroll-btn.left {
  left: -5px;
}
.scroll-btn.right {
  right: -5px;
}
.card-hover-blue {
  transition: background-color 0.3s ease;
}
.card-hover-blue:hover {
  background-color: #f0f9ff !important; /* mờ hơn #e0f2fe */
}

.card-hover-green {
  transition: background-color 0.3s ease;
}
.card-hover-green:hover {
  background-color: #e6fdf8 !important; /* mờ hơn #ccfbf1 */
}

.card-hover-purple {
  transition: background-color 0.3s ease;
}
.card-hover-purple:hover {
  background-color: #faf5ff !important; /* mờ hơn #f3e8ff */
}

.card-hover-orange {
  transition: background-color 0.3s ease;
}
.card-hover-orange:hover {
  background-color: #fffdec !important; /* mờ hơn #fffbeb */
}

.mo-ta-clamp{
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
}

.scroll-wrapper {
  position: relative;

  overflow: visible; /* ✅ Cho phép phần tử con vượt ra ngoài */
}

.scroll-wrapper::before,
.scroll-wrapper::after {
  content: "";
  position: absolute;
  top: 0;
  width: 40px;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}

.scroll-wrapper::before {
  left: 0;
  background: linear-gradient(to right, white, rgba(255, 255, 255, 0));
}

.scroll-wrapper::after {
  right: 0;
  background: linear-gradient(to left, white, rgba(255, 255, 255, 0));
}

.category-item {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
   margin-bottom: 12px;
  
}

.category-item:hover {
  transform: translateY(-6px); /* Nổi lên nhẹ */
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.12); /* Bóng đổ lớn hơn */

}


</style>
