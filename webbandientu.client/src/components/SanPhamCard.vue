<template>
  <RouterLink :to="`/san-pham/${sanPham.maSanPham}`" class="text-decoration-none">
    <div ref="cardRef" class="card h-100 border-0 rounded-4 position-relative hover-effect product-card">
      <!-- Góc giảm giá & trả góp -->
      <div class="d-flex justify-content-between">
        <div class="px-0">
          <div
            v-if="hienThiGiamGia && sanPham.giaKhuyenMai && sanPham.gia > sanPham.giaKhuyenMai"
            class="product__price--percent"
          >
            Giảm {{ Math.round((1 - sanPham.giaKhuyenMai / sanPham.gia) * 100) }}%
          </div>
        </div>
        <div class="px-1 pt-0">
          <div v-if="hienThiTraGop" class="installment-badge">Trả góp 0%</div>
        </div>
      </div>

      <!-- Nổi bật / Bán chạy -->
      <div
        v-if="nhanNoiBat"
        class="ribbon-sale hover-shake position-absolute rounded-4 text-white text-center fw-bold px-3 py-1"
        :style="{ backgroundColor: mauChuDao }"
        style="width: 100px;"
      >
        {{ nhanNoiBat }}
      </div>

      <!-- Ảnh -->
      <img
        ref="imgRef"
        :src="layAnh(sanPham.anhChinh)"
        class="card-img-top rounded-top-4 product-img-small"
        :alt="sanPham.tenSanPham"
      />

      <div class="card-body d-flex flex-column">
        <h5 class="card-title text-dark fw-semibold tensp" style="min-height: 48px;">
          {{ sanPham.tenSanPham }}
        </h5>
        <p class="card-text text-danger fw-bold mb-3">
          <span class="gia-khuyen-mai">
            {{ dinhDangGia(sanPham.giaKhuyenMai || sanPham.gia) }}₫
          </span>
          <span
            v-if="sanPham.giaKhuyenMai && sanPham.gia > sanPham.giaKhuyenMai"
            class="text-muted text-decoration-line-through ms-2"
          >
            {{ dinhDangGia(sanPham.gia) }}₫
          </span>
        </p>

        <p
          v-if="hienThiDaBan && sanPham.daBan > 0"
          class="text-muted small mb-1 d-flex align-items-center gap-1"
        >
          <i class="fas fa-fire text-danger"></i> Đã bán: {{ sanPham.daBan.toLocaleString('vi-VN') }}
        </p>

        <div class="info-box bg-light p-1 rounded mb-2 small text-muted">
          Không phí chuyển đổi khi trả góp 0% qua thẻ tín dụng kỳ hạn 3–6 tháng
        </div>

        <div class="d-flex justify-content-between align-items-center mt-auto">
          <button
            v-if="hienThiThemVaoGio"
            class="btn add-to-cart-btn d-flex align-items-center justify-content-center gap-1 rounded-3"
            @click.stop.prevent="xuLyThemVaoGio"
            :style="{ backgroundColor: mauChuDao, borderColor: mauChuDao }"
          >
            <i class="fas fa-cart-plus"></i> <span>Thêm vào giỏ</span>
          </button>

          <span
            v-if="hienThiYeuThich"
            class="text-secondary small heart-container d-flex align-items-center gap-1"
          >
            Yêu thích
            <i
              :class="['heart-icon', laHover ? 'fa-solid' : 'fa-regular', 'fa-heart']"
              @mouseenter="laHover = true"
              @mouseleave="laHover = false"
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
import Swal from "sweetalert2";
import { useAuth } from '@/context/useAuth';

const router = useRouter();
const thongBao = useToast();
const laHover = ref(false);
const taiLaiSoLuongGio = inject("loadCartCount");
const { user, logout } = useAuth();

const API_ANH = import.meta.env.VITE_IMAGE_BASE_URL || "http://localhost:8080";

const props = defineProps({
  sanPham: { type: Object, required: true },

  // Tuỳ chỉnh
  mauChuDao: { type: String, default: "#007bff" },
  nhanNoiBat: { type: String, default: "" },

  // Các tính năng hiển thị
  hienThiTraGop: { type: Boolean, default: true },
  hienThiGiamGia: { type: Boolean, default: true },
  hienThiThemVaoGio: { type: Boolean, default: true },
  hienThiYeuThich: { type: Boolean, default: true },
  hienThiDaBan: { type: Boolean, default: true },
});

const cardRef = ref(null);
const imgRef  = ref(null);

const dinhDangGia = (gia) => new Intl.NumberFormat("vi-VN").format(gia);

const flyToCart = () => {
  const imgEl  = imgRef.value;
  if (!imgEl) return;

  // Ưu tiên desktop, fallback mobile
  const cartEl =
    document.querySelector('[data-cart-target="desktop"]') ||
    document.querySelector('[data-cart-target="mobile"]');

  if (!cartEl) return;

  const imgRect  = imgEl.getBoundingClientRect();
  const cartRect = cartEl.getBoundingClientRect();

  const clone = imgEl.cloneNode(true);
  clone.className = "fly-clone";
  clone.style.position = "fixed";
  clone.style.top = `${imgRect.top}px`;
  clone.style.left = `${imgRect.left}px`;
  clone.style.width = `${imgRect.width}px`;
  clone.style.height = `${imgRect.height}px`;
  clone.style.zIndex = "99999";
  clone.style.borderRadius = "8px";
  clone.style.pointerEvents = "none";
  clone.style.transition = "transform 0.7s cubic-bezier(.34,1.56,.64,1), opacity 0.7s ease";

  document.body.appendChild(clone);

  const toX = cartRect.left + cartRect.width / 2 - (imgRect.left + imgRect.width / 2);
  const toY = cartRect.top + cartRect.height / 2 - (imgRect.top + imgRect.height / 2);

  requestAnimationFrame(() => {
    clone.style.transform = `translate(${toX}px, ${toY}px) scale(0.2) rotate(10deg)`;
    clone.style.opacity = "0";
  });

  clone.addEventListener("transitionend", () => {
    clone.remove();

    // Ripple ở icon giỏ
    const ring = document.createElement("span");
    ring.className = "cart-ring";
    if (!cartEl.style.position) cartEl.style.position = "relative";
    cartEl.appendChild(ring);
    setTimeout(() => ring.remove(), 650);
  }, { once: true });
};

const xuLyThemVaoGio = async () => {
  try {
    const token = localStorage.getItem("token");
    if (!token) {
      const ketQua = await Swal.fire({
        title: "🔒 Bạn chưa đăng nhập",
        html: `
          <div style="font-size: 15px; color: #555;">
            Vui lòng <b>đăng nhập</b> để thêm sản phẩm vào giỏ hàng.<br/>
            Bạn muốn tiếp tục đến trang đăng nhập?
          </div>
        `,
        icon: "warning",
        showCancelButton: true,
        confirmButtonText: '<i class="fas fa-sign-in-alt me-2"></i> Đăng nhập ngay',
        cancelButtonText: '🡐 Ở lại trang',
        reverseButtons: true,
        customClass: {
          confirmButton: 'btn btn-primary px-4 py-2 rounded-pill',
          cancelButton: 'btn btn-outline-secondary px-4 py-2 rounded-pill me-2'
        },
        buttonsStyling: false,
        focusConfirm: false,
        backdrop: true,
        allowOutsideClick: true,
        allowEscapeKey: true
      });

      if (ketQua.isConfirmed) router.push("/auth");
      return;
    }

    await api.post(
      "/gio-hang/add",
      { maSanPham: props.sanPham.maSanPham, soLuong: 1 },
      { headers: { Authorization: `Bearer ${token}` } }
    );

    await taiLaiSoLuongGio?.();

    const res = await api.get(`/gio-hang`);
    const daThem = res.find((item) => item.maSanPham === props.sanPham.maSanPham);

    if (daThem) {
      let danhSachChon = JSON.parse(localStorage.getItem("selectedItems")) || [];
      if (!danhSachChon.includes(daThem.maChiTiet)) {
        danhSachChon.push(daThem.maChiTiet);
        localStorage.setItem("selectedItems", JSON.stringify(danhSachChon));
      }
    }

    // Toast
    thongBao.success({ component: AddedToCartToast, props: { router } });

    // 🔔 bắn event cho Navbar (bump/pop)
    window.dispatchEvent(new CustomEvent('cart:add', {
      detail: { qty: 1, productId: props.sanPham.maSanPham }
    }));

    // ✈️ ảnh bay về giỏ + ripple
    flyToCart();

  } catch (err) {
    const ketQua = await Swal.fire({
      title: "🔒 Phiên đăng nhập đã hết hạn",
      html: `
        <div style="font-size: 15px; color: #555;">
          Bạn cần đăng nhập lại để tiếp tục thêm sản phẩm vào giỏ hàng.
        </div>
      `,
      icon: "warning",
      confirmButtonText: '<i class="fas fa-sign-in-alt me-2"></i> Đăng nhập ngay',
      showCancelButton: false,
      customClass: { confirmButton: 'btn btn-primary px-4 py-2 rounded-pill' },
      buttonsStyling: false,
      focusConfirm: true,
      backdrop: true,
      allowOutsideClick: false,
      allowEscapeKey: true
    });
    logout();
    if (ketQua.isConfirmed) router.push("/auth");
    console.error("❌ Token không hợp lệ hoặc đã hết hạn:", err);
  }
};

const layAnh = (anhChinh) => {
  if (!anhChinh) return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
  const laLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
  return laLink ? anhChinh : `${API_ANH}/${anhChinh}`;
};
</script>

<style scoped>
.tensp:hover { color: #007bff !important; }

.product-card { transition: transform 0.3s ease, box-shadow 0.3s ease; box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2); overflow: hidden; }
.product-card:hover { transform: translateY(-5px); box-shadow: 0 12px 32px rgba(0, 0, 0, 0.25); }
.product-img-small { width: 100%; height: 170px; object-fit: contain; padding: 10px; }
.product__price--percent { background-color: #d70018; color: #fff; padding: 2px 10px; border-radius: 4px; font-size: 0.8rem; font-weight: 600; }
.installment-badge { background-color: #fff; color: #007bff; padding: 2px 10px; border: 1px solid #007bff; border-radius: 10px; font-size: 0.8rem; font-weight: 600; }
.info-box { font-size: 0.85rem; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; text-overflow: ellipsis; }
.heart-container { font-size: 0.9rem; }
.heart-icon { transition: transform 0.3s ease, color 0.3s ease; color: #6c757d; font-size: 1.2rem; }
.product-card:hover .heart-icon { animation: heartbeatColor 2s infinite; }
@keyframes heartbeatColor { 0%, 40%, 80%, 100% { transform: scale(1); color: #ffffff00; } 20%, 60% { transform: scale(1.3); color: #ff0000; } }

.add-to-cart-btn { background-color: #007bff; color: #fff; border: none; padding: 6px 14px; font-weight: 500; border: 1px solid #007bff; font-size: 0.9rem; transition: background-color 0.2s ease, transform 0.2s ease; }
.add-to-cart-btn:hover { background-color: #0056b3; box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1); animation: heartbeatPulse 3s infinite; }
.add-to-cart-btn i { font-size: 0.95rem; }
.add-to-cart-btn span { display: inline; }

.product-card:hover .gia-khuyen-mai::after { width: 100%; opacity: 1; }
.gia-khuyen-mai { position: relative; display: inline-block; cursor: pointer; }
.gia-khuyen-mai::after {
  content: ""; position: absolute; left: 50%; bottom: -2px; width: 0; height: 1.9px;
  background: linear-gradient(to right, transparent, rgb(204, 1, 1) 50%, transparent);
  transform: translateX(-50%); transition: width 0.4s ease, opacity 0.7s ease; opacity: 10;
}
@keyframes heartbeatPulse {
  0%, 100% { transform: scale(1); background-color: #0056b3; }
  25% { transform: scale(1.1); background-color: #007bffc6; }
  50% { transform: scale(1); background-color: #0056b3; }
  75% { transform: scale(1.1); background-color: #007bffc6; }
}

.ribbon-sale {
  top: 0.6rem; right: -1rem; background-color: #dc3545; font-size: 0.75rem;
  transform: rotate(45deg) translateX(0.5rem); opacity: 0; z-index: 0; transition: opacity 0.3s ease;
}
.product-card:hover .ribbon-sale { opacity: 1; }
</style>
