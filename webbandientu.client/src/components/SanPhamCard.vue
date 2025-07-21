<template>
  <RouterLink :to="`/san-pham/${product.maSanPham}`" class="text-decoration-none">
    <div class="card h-100 border-0 rounded-4 position-relative hover-effect product-card">
      <!-- Badge giảm giá & trả góp -->
      <div class="d-flex justify-content-between">
        <div class="px-0">
          <div
            v-if="product.giaKhuyenMai && product.gia > product.giaKhuyenMai"
            class="product__price--percent"
          >
            Giảm {{ Math.round((1 - product.giaKhuyenMai / product.gia) * 100) }}%
          </div>
        </div>
        <div class="px-1 pt-0">
          <div class="installment-badge">Trả góp 0%</div>
        </div>
        

      </div>
      <div class="ribbon-sale position-absolute text-white text-center fw-bold px-3 py-1">
          BÁN CHẠY
      </div>

      <!-- Ảnh -->
      <img
        :src="getImageSrc(product.anhChinh)"
        class="card-img-top rounded-top-4 product-img-small"
        :alt="product.tenSanPham"
      />

      <div class="card-body d-flex flex-column">
        <h5 class="card-title text-dark fw-semibold tensp" style="min-height: 48px;" >
          {{ product.tenSanPham }}
        </h5>
        <p class="card-text text-danger fw-bold mb-3">
          <span class="gia-khuyen-mai">
            {{ formatPrice(product.giaKhuyenMai || product.gia) }}₫
          </span>
          <span
            v-if="product.giaKhuyenMai && product.gia > product.giaKhuyenMai"
            class="text-muted text-decoration-line-through ms-2"
          >
            {{ formatPrice(product.gia) }}₫
          </span>
        </p>
        <div class="info-box bg-light p-1 rounded mb-2 small text-muted">
          Không phí chuyển đổi khi trả góp 0% qua thẻ tín dụng kỳ hạn 3–6 tháng
        </div>
        <div class="d-flex justify-content-between align-items-center mt-auto">
          <button
            class="btn add-to-cart-btn d-flex align-items-center justify-content-center gap-1 rounded-3"
            @click.stop.prevent="handleAddToCart"
          >
            <i class="fas fa-cart-plus"></i> <span>Thêm vào giỏ</span>
          </button>

          <span class="text-secondary small heart-container d-flex align-items-center gap-1">
            Yêu thích
            <i
              :class="['heart-icon', isHover ? 'fa-solid' : 'fa-regular', 'fa-heart']"
              @mouseenter="isHover = true"
              @mouseleave="isHover = false"
            ></i>
          </span>
        </div>
      </div>
    </div>
  </RouterLink>
</template>

<script setup>
import { ref, inject } from "vue";
import { api } from "@/services/api";
import { useToast } from "vue-toastification";
import AddedToCartToast from "./AddedToCartToast.vue";
import { useRouter } from "vue-router";
const router = useRouter();

const loadCartCount = inject("loadCartCount");

const toast = useToast();
const isHover = ref(false);
const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080';

const props = defineProps({
  product: {
    type: Object,
    required: true,
  },
});

const formatPrice = (price) => {
  return new Intl.NumberFormat("vi-VN").format(price);
};

const handleAddToCart = async () => {
  try {
    const token = localStorage.getItem("token");
    if (!token) {
      toast.error("Vui lòng đăng nhập để thêm vào giỏ hàng!");
      return;
    }

    await api.post("/gio-hang/add", {
      maSanPham: props.product.maSanPham,
      soLuong: 1,
    }, {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    await loadCartCount();

    // ✅ Lấy lại giỏ hàng mới
    const res = await api.get(`/gio-hang`);
    const addedItem = res.find(item => item.maSanPham === props.product.maSanPham);

    if (addedItem) {
      // Lấy danh sách đã chọn cũ
      let selected = JSON.parse(localStorage.getItem("selectedItems")) || [];

      // Nếu chưa có thì thêm
      if (!selected.includes(addedItem.maChiTiet)) {
        selected.push(addedItem.maChiTiet);
        localStorage.setItem("selectedItems", JSON.stringify(selected));
      }
    }

    toast.success({
      component: AddedToCartToast,
      props: {
        router: router,
      },
    });

  } catch (error) {
    toast.error("Thêm giỏ hàng thất bại!");
    console.error("Lỗi thêm giỏ hàng:", error);
  }
};


// Kiểm tra xem chuỗi ảnh có bắt đầu bằng "http", "https" hoặc "//" không
const getImageSrc = (anhChinh) => {
  if (!anhChinh) {
    return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
  }
  const isLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
  if (isLink) {
    return anhChinh;
  }
  return `${API_BASE}/${anhChinh}`;
};
</script>
<style scoped>

.tensp:hover {
  color: #007bff !important;

}

.product-card {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  overflow: hidden; /* ✅ Giới hạn hiển thị bên trong */
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.25);
}
.product-img-small {
  width: 100%;
  height: 170px;
  object-fit: contain;
  padding: 10px;
}
.product__price--percent {
  background-color: #d70018;
  color: #fff;
  padding: 2px 10px;
  border-radius: 4px;
  font-size: 0.8rem;
  font-weight: 600;
}
.installment-badge {
  background-color: #fff;
  color: #007bff;
  padding: 2px 10px;
  border: 1px solid #007bff;
  border-radius: 10px;
  font-size: 0.8rem;
  font-weight: 600;
}
.info-box {
  font-size: 0.85rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}
.heart-container {
  font-size: 0.9rem;
}
.heart-icon {
  transition: transform 0.3s ease, color 0.3s ease;
  color: #6c757d;
  font-size: 1.2rem;
}
.product-card:hover .heart-icon {
  animation: heartbeatColor 2s infinite;
}
@keyframes heartbeatColor {
  0%, 40%, 80%, 100% {
    transform: scale(1);
    color: #ffffff00;
  }
  20%, 60% {
    transform: scale(1.3);
    color: #ff0000;
  }
}
.add-to-cart-btn {
  transition: all 0.2s ease;
}
.add-to-cart-btn:hover {
  background-color: #007bff;
  color: white;
}

.add-to-cart-btn {
  background-color: #007bff;
  color: #fff;
  border: none;
  padding: 6px 14px;
  font-weight: 500;
  border: 1px solid #007bff;

  font-size: 0.9rem;
  transition: background-color 0.2s ease, transform 0.2s ease;
}

.add-to-cart-btn:hover {
  background-color: #0056b3;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.add-to-cart-btn i {
  font-size: 0.95rem;
}

.add-to-cart-btn span {
  display: inline;
}

.product-card:hover .gia-khuyen-mai::after {
  width: 100%;
  opacity: 1;
}
.gia-khuyen-mai {
  position: relative;
  display: inline-block;
  cursor: pointer;
}

.gia-khuyen-mai::after {
  content: "";
  position: absolute;
  width: 120%;
  left: 50%;
  bottom: -2px;
  width: 0;
  height: 1.9px; /* ⬅ Giảm từ 3px xuống 1.5px hoặc 1px */
  background: linear-gradient(to right, transparent, rgb(204, 1, 1) 50%, transparent);
  transform: translateX(-50%);
  transition: width 0.4s ease, opacity 0.7s ease;
  opacity: 10;
}

.product-card:hover .gia-khuyen-mai::after {
  width: 100%;
  opacity: 1;
}


@keyframes heartbeatPulse {
  0%, 100% {
    transform: scale(1);
    background-color: #0056b3;
  }
  25% {
    transform: scale(1.1);
    background-color: #007bffc6;
  }
  50% {
    transform: scale(1);
    background-color: #0056b3;
  }
  75% {
    transform: scale(1.1);
    background-color: #007bffc6;
  }
}

.add-to-cart-btn:hover {
  background-color: #0056b3;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  animation: heartbeatPulse 3s infinite;
}

.ribbon-sale {
  top: 0.5rem;
  right: -1rem;
  background-color: #dc3545; /* tương đương bg-red-500 */
  font-size: 0.75rem; /* text-xs */
  transform: rotate(45deg) translateX(0.5rem);
  opacity: 0;
  z-index: 0;
  transition: opacity 0.3s ease;
}

.product-card:hover .ribbon-sale {
  opacity: 1;
}

</style>
