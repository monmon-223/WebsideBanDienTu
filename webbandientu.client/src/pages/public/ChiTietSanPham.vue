<template>
  <div class="container my-2">

    <nav aria-label="breadcrumb" class="breadcrumb-nav">
      <ol class="breadcrumb">
        <li class="breadcrumb-item">
          <RouterLink to="/">
            <i class="fas fa-home"></i>
            <span> Trang chủ</span>
          </RouterLink>
        </li>

        <li class="breadcrumb-item">
          <RouterLink :to="`/danh-muc?maDanhMuc=${product.maDanhMuc}`">
            {{ product.tenDanhMuc }}
          </RouterLink>
        </li>

        <li class="breadcrumb-item active" aria-current="page">
          {{ product ? product.tenSanPham : 'Tất cả sản phẩm' }}
        </li>
      </ol>
    </nav>

    <!-- 🌟 Sản phẩm chính -->
    <div class="row g-4 shadow mt-2 mb-3 rounded-4">

      <!-- 🖼️ Hình ảnh sản phẩm -->
      <div class="col-lg-6 mb-4">
        <div class="card border-0 rounded-4">

          <!-- 🎞️ Carousel chính -->
          <div id="mainCarousel" ref="carouselRef" class="carousel slide rounded-4 mb-3" data-bs-ride="carousel" style="background-color: #f8f9fa;">
            <!-- 🔘 Các nút chỉ số (indicator) -->
            <div class="carousel-indicators custom-indicators">
              <button v-for="(img, index) in images" :key="index" type="button" data-bs-target="#mainCarousel"
                :data-bs-slide-to="index" :class="{ active: index === 0 }"></button>
            </div>

            <!-- 📷 Ảnh chính trong carousel -->
            <div class="carousel-inner rounded-4 position-relative">
              <div v-for="(img, index) in images" :key="index" class="carousel-item rounded" :class="{ active: index === 0 }">
                <img :src="img" class="card-img-top rounded" :alt="product.tenSanPham" draggable="false" />
              </div>
              <!-- 🔖 Badge giảm giá -->
              <span v-if="discountPercent > 0" class="badge position-absolute rounded-4 top-0 end-0 m-2 bg-danger text-white p-2">
                -{{ discountPercent }}%
              </span>
            </div>

            <!-- ⬅️ Nút quay lại -->
            <button class="my-prev custom-btn border-0" type="button" data-bs-target="#mainCarousel"
              data-bs-slide="prev">
              <i class="fas fa-chevron-left"></i>
            </button>
            <!-- ➡️ Nút tiếp theo -->
            <button class="my-next custom-btn border-0" type="button" data-bs-target="#mainCarousel"
              data-bs-slide="next">
              <i class="fas fa-chevron-right"></i>
            </button>
          </div>

          <!-- Ảnh thu nhỏ bên dưới -->
          <div class="position-relative">
            <!-- Nút cuộn trái -->
            <button
              v-if="showThumbScroll"
              class="thumb-scroll-btn start"
              @click="scrollThumbs('left')"
            >
              <i class="fas fa-chevron-left"></i>
            </button>

            <!-- Danh sách ảnh -->
            <div class="thumb-container d-flex overflow-auto p-2" ref="thumbRef">
              <img
                v-for="(img, idx) in images"
                :key="idx"
                :src="img"
                class="img-thumbnail me-2 thumb"
                :class="{ 'border-primary': img === mainImage }"
                @click="goToSlide(idx)"
                draggable="false"
              />
            </div>

            <!-- Nút cuộn phải -->
            <button
              v-if="showThumbScroll"
              class="thumb-scroll-btn end"
              @click="scrollThumbs('right')"
            >
              <i class="fas fa-chevron-right"></i>
            </button>
          </div>


        </div>
      </div>

      <!-- 🧾 Thông tin sản phẩm -->
      <div class="col-lg-6">
        <div class="card border-0 p-4">
          <h1 class="h2 mb-3">{{ product.tenSanPham }}</h1>

          <!-- ⭐ Đánh giá -->
          <!-- ⭐️ Hiển thị sao theo điểm đánh giá -->
          <div class="d-flex align-items-center mb-2">
            <div class="text-warning me-2 fs-5">
              <i
                v-for="n in 5"
                :key="n"
                class="me-1"
                :class="getStarClass(n, product.diemDanhGiaTrungBinh)"
                style="color: #ffc107;"
              ></i>
            </div>
            <span class="text-muted">
              {{ product.diemDanhGiaTrungBinh?.toFixed(1) || '0.0' }} / 5
              ({{ product.tongSoDanhGia || 0 }} đánh giá)
            </span>
          </div>



          <!-- 💰 Giá và khuyến mãi -->
          <div class="mb-3">
            <h2 class="h4 text-danger mb-1">
              <span class="fw-bold me-3 price">
                 {{ product.giaKhuyenMai ? product.giaKhuyenMai.toLocaleString() + '₫' : product.gia?.toLocaleString() + '₫' }}
              </span>
              <small v-if="product.giaKhuyenMai" class="text-muted fw-small text-decoration-line-through">
                {{ product.gia?.toLocaleString() + '₫' }}
              </small>
            </h2>
            <p class="text-success fw-normal" style="font-size: 14px;">Giá đã bao gồm VAT</p>
            <span v-if="product.gia && product.giaKhuyenMai" class="promo-badge rounded-pill px-3 py-1">
              Tiết kiệm {{ (product.gia - product.giaKhuyenMai).toLocaleString() }}₫
            </span>
            
          </div>

          <!-- 📦 Tồn kho -->
          <p>
            Tình trạng:
            <span
              :class="['fw-medium', 'ms-1', product.soLuong > 0 ? 'text-success' : 'text-danger']"
              style="font-weight: 400;"
            >
              {{ product.soLuong > 0 ? 'Còn hàng' : 'Hết hàng' }}
            </span>
          </p>


          <!-- 🎁 Ưu đãi -->
          <h5>Khuyến mãi</h5>
          <ul class="list-unstyled">
            <li><i class="fas fa-check-circle text-success me-2"></i> Giảm thêm 1.000.000₫ khi thanh toán VNPAY</li>
            <li><i class="fas fa-check-circle text-success me-2"></i> Tặng bảo hiểm rơi vỡ 12 tháng</li>
            <li><i class="fas fa-check-circle text-success me-2"></i> Tặng phiếu mua hàng 500.000₫</li>
            <li><i class="fas fa-check-circle text-success me-2"></i> Trả góp 0% lãi suất</li>
          </ul>

          <!-- ➕ Thêm số lượng và nút hành động -->
          <div class="d-flex flex-column mb-3">
            <div class="input-group quantity-group rounded-3 align-items-center mb-2" style="width: fit-content;">
              <button class="btn btn-outline-secondary border-0" @click="decreaseQty"><i class="fa-regular fa-square-minus"></i></button>
              <input type="number" class="form-control text-center border-0 quantity-input" v-model.number="quantity"
                min="1" :max="product.soLuong" />
              <button class="btn btn-outline-secondary border-0" @click="increaseQty"><i class="fa-regular fa-square-plus"></i></button>
            </div>

            <!-- 🛒 Nút thêm vào giỏ & mua ngay -->
            <div class="d-flex w-100 mt-2">
              <button class="btn btn-primary flex-fill me-2 rounded-pill fw-semibold" @click.stop.prevent="handleAddToCart">
                <i class="fas fa-shopping-cart me-2"></i>Thêm vào giỏ
              </button>
              <button
                class="btn btn-danger bg-red-600 flex-fill rounded-pill fw-semibold"
                @click.stop.prevent="handleBuyNow"
                :disabled="product.soLuong <= 0"
                title="Hết hàng"
              >
                <i class="fas fa-bolt me-1"></i>Mua ngay
              </button>

            </div>
          </div>

        </div>
      </div>
    </div>

    <!-- Content tabs -->
    <div class="card  border-0 p-4 rounded-5 noidung-item mt-5">
      <ul class="nav nav-tabs border-0 custom-tabs">
        <li class="nav-item"><a class="nav-link" :class="{ active: activeTab === 'description' }"
            @click="activeTab = 'description'">Mô tả sản phẩm</a></li>
        <li class="nav-item"><a class="nav-link" :class="{ active: activeTab === 'specs' }"
            @click="activeTab = 'specs'">Thông số kỹ thuật</a></li>
        <li class="nav-item"><a class="nav-link" :class="{ active: activeTab === 'reviews' }"
            @click="activeTab = 'reviews'">Đánh giá</a></li>
        <li class="nav-item"><a class="nav-link" :class="{ active: activeTab === 'qna' }"
            @click="activeTab = 'qna'">Hỏi đáp</a></li>
      </ul>

      <div class="border-0 p-4 rounded-bottom bg-white">
        <!-- 📝 Tab mô tả sản phẩm -->
        <div v-if="activeTab === 'description'">
          <p v-html="product.moTaSanPham || 'Đang cập nhật...'"></p>
          <div v-if="sortedNoiDungChiTiet.length" class="mb-3 d-flex gap-2">
            <button
              v-if="!isAllExpanded"
              class="btn btn-primary btn-sm"
              @click="toggleAll(true)"
            >
              <i class="fas fa-chevron-down me-1"></i> Mở tất cả
            </button>

            <button
              v-else
              class="btn btn-outline-secondary btn-sm"
              @click="toggleAll(false)"
            >
              <i class="fas fa-chevron-up me-1"></i> Đóng tất cả
            </button>
          </div>
          <div v-if="sortedNoiDungChiTiet.length" class="accordion" id="accordionNoiDung">
            <div
              class="accordion-item"
              v-for="(item, index) in sortedNoiDungChiTiet"
              :key="item.maNoiDung"
            >
              <h2 class="accordion-header" :id="`heading-${index}`">
                <button
                  class="accordion-button collapsed fw-bold fs-5"
                  type="button"
                  data-bs-toggle="collapse"
                  :data-bs-target="`#collapse-${index}`"
                  aria-expanded="false"
                  :aria-controls="`collapse-${index}`"
                >
                  {{ item.tenPhan || `Phần ${index + 1}` }}
                </button>
              </h2>

              <div
                :id="`collapse-${index}`"
                class="accordion-collapse collapse"
                :aria-labelledby="`heading-${index}`"
                ref="collapses"
              >
                <div
                  class="accordion-body text-secondary"
                  v-html="item.noiDung?.trim() || 'Đang cập nhật nội dung...'"
                ></div>
              </div>
            </div>
          </div>
          <div v-else>
            <p>Chưa có nội dung chi tiết cho sản phẩm.</p>
          </div>
        </div>

        <!-- ⚙️ Tab Thông số kỹ thuật -->
        <div v-else-if="activeTab === 'specs'" class="px-2 py-3">
          <div class="row">
            <!-- Duyệt từng nhóm danh mục thông số -->
            <div
              class="col-12 col-md-6 mb-4"
              v-for="(specs, groupName) in groupByDanhMuc(product.thongSos)"
              :key="groupName"
            >
              <div class="border rounded-4 shadow-sm p-3 h-100">
                <h5 class="fw-semibold text-primary mb-3">
                  {{ groupName }}
                </h5>
                <ul class="list-unstyled mb-0">
                  <li
                    v-for="(spec, idx) in specs"
                    :key="idx"
                    class="d-flex justify-content-between align-items-start py-2"
                    :class="{ 'border-bottom': idx !== specs.length - 1 }"
                  >
                    <span class="text-secondary" style="min-width: 120px;">
                      {{ spec.tenThongSo.trim() }}
                    </span>
                    <span class="fw-medium text-dark text-end flex-grow-1">
                      {{ spec.giaTri }}
                    </span>
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>


        <!-- ⭐ Tab đánh giá -->
        <div v-else-if="activeTab === 'reviews'">
          <h5 class="mb-3 text-primary">Đánh giá từ khách hàng</h5>
          <div class="mb-3">
            <button class="btn btn-primary rounded-pill" @click="resetForm">
              <i class="fas fa-plus me-2"></i>Viết đánh giá
            </button>
          </div>

          <div class="bg-light rounded-4 p-4 mb-4 shadow-sm" style="background-color: rgba(59, 130, 246, 0.1) !important;">
          <!-- ⭐ Điểm trung bình -->
          <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between mb-3 animate-fade-slide">
            <div class="d-flex align-items-center mb-2 mb-md-0">
              <div class="text-warning fs-5 me-3">
                <i
                  v-for="n in 5"
                  :key="n"
                  :class="['me-1', getStarClass(n, product.diemDanhGiaTrungBinh)]"
                  style="color: #ffc107;"
                ></i>
              </div>
              <div>
                <strong class="text-dark">{{ product.diemDanhGiaTrungBinh?.toFixed(1) || '0.0' }} / 5</strong>
                <span class="text-muted ms-2">({{ product.tongSoDanhGia || 0 }} đánh giá)</span>
              </div>
            </div>
            <small class="text-muted text-md-end">
              Dựa trên <strong>{{ product.tongSoDanhGia || 0 }}</strong> lượt đánh giá
            </small>
          </div>

          <!-- 📊 Biểu đồ đánh giá theo sao -->
          <div class="d-flex flex-column gap-2">
            <div
              v-for="(star, index) in [5, 4, 3, 2, 1]"
              :key="star"
              class="d-flex align-items-center gap-2 animate-fade-slide"
              :style="{ animationDelay: `${index * 0.2}s` }"
            >
              <span class="fw-semibold text-secondary" style="width: 45px;">
                {{ star }} <i class="fas fa-star text-warning"></i>
              </span>
              <div class="progress flex-grow-1" style="height: 10px; background-color: #dee1e6;">
                <div
                  class="progress-bar bg-warning"
                  role="progressbar"
                  :style="{ width: getStarPercent(star) + '%' }"
                  aria-valuemin="0"
                  aria-valuemax="100"
                ></div>
              </div>
              <span class="text-muted" style="width: 40px; text-align: right;">
                {{ getStarPercent(star).toFixed(0) }}%
              </span>
            </div>
          </div>
        </div>

          <!-- Danh sách đánh giá -->
          <div v-if="danhGiaList.length">
            <div
              v-for="(dg, idx) in danhGiaList"
              :key="idx"
              class="border-bottom py-3 px-2 rounded-4 bg-white shadow-sm mb-3"
              style="border-left: 4px solid #0d6efd;"
            >
              <div class="d-flex align-items-start">
                <div class="me-3">
                  <img
                    :src="getAvatarUrl(dg.avatarNguoiDanhGia)"
                    :title="dg.hoTenNguoiDanhGia"
                    width="48"
                    height="48"
                    class="rounded-circle"
                  />
                </div>
                <div class="flex-fill">
                  <strong class="text-dark fs-6">{{ dg.hoTenNguoiDanhGia }}</strong>
                  <div class="text-warning small mb-1">
                    <i
                      v-for="n in 5"
                      :key="n"
                      class="fas me-1"
                      :class="{
                        'fa-star': true,
                        'text-warning': n <= dg.diemDanhGia,
                        'saoRong': n > dg.diemDanhGia
                      }"
                      style="font-size: 1.2rem;"
                    ></i>

                    <span class="text-muted ms-2">({{ dg.diemDanhGia }}/5)</span>
                  </div>
                  <p class="mb-1" style="color: #374151;">{{ dg.noiDung }}</p>
                  <small class="text-muted">{{ new Date(dg.ngayTao).toLocaleString() }}</small>

                  <!-- Phản hồi cửa hàng -->
                  <div v-if="dg.reply" class="border-bottom py-3 px-2 rounded-3 shadow-sm  p-3 mt-2"
                    style="border-left: 4px solid #0d6efd; background-color: rgba(59, 130, 246, 0.1);"
                  >
                    <strong class="d-block mb-1 text-primary">
                      <i class="fa-solid fa-shop me-2"></i>Phản hồi từ cửa hàng:
                    </strong>
                    <p class="mb-0 ms-4 ps-1">{{ dg.reply }}</p>
                  </div>
                  

                  <!-- Hành động nếu đúng tài khoản -->
                  <div v-if="dg.maTaiKhoan === maTaiKhoan" class="mt-2">
                    <button class="btn btn-sm btn-outline-warning me-2" @click="editDanhGia(dg)">
                      <i class="fas fa-edit me-1"></i>Sửa
                    </button>
                    <button class="btn btn-sm btn-outline-danger" @click="deleteDanhGia(dg.maDanhGia)">
                      <i class="fas fa-trash me-1"></i>Xoá
                    </button>
                  </div>
                  <!-- Nếu đang sửa đánh giá này -->
                  <div v-if="isEditing && danhGiaForm.maDanhGia === dg.maDanhGia" class="mt-3">
                    <form @submit.prevent="submitDanhGia">
                      <div class="mb-2">
                        <textarea
                          class="form-control"
                          rows="3"
                          v-model="danhGiaForm.noiDung"
                          placeholder="Nhập nội dung đánh giá..."
                          required
                        ></textarea>
                      </div>
                      <div class="mb-2 d-flex flex-column">
                        <div>
                          <label class="form-label mb-1 me-3">Số sao:</label>
                          <i
                            v-for="star in 5"
                            :key="star"
                            class="fas fa-star me-1"
                            :class="{
                              'text-warning': star <= danhGiaForm.diemDanhGia,
                              'text-secondary': star > danhGiaForm.diemDanhGia
                            }"
                            @click="danhGiaForm.diemDanhGia = star"
                            style="cursor: pointer; font-size: 1.2rem;"
                          ></i>
                        </div>
                      </div>
                      <div class="d-flex justify-content-end">
                        <button class="btn btn-success btn-sm me-2" type="submit">Cập nhật</button>
                        <button class="btn btn-outline-secondary btn-sm" @click="cancelEdit" type="button">Hủy</button>
                      </div>
                    </form>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div v-else>
            <p class="text-muted">Chưa có đánh giá nào cho sản phẩm này.</p>
          </div>

          <!-- Form đánh giá (chỉ hiển thị nếu không trong chế độ sửa) -->
          <div class="mt-4" v-if="!isEditing && kiemTraDanhGia.coTheDanhGia">
            <h5 class="text-primary">Gửi đánh giá của bạn</h5>
            <form @submit.prevent="submitDanhGia">
              <div class="mb-3">
                <textarea
                  class="form-control border border-primary-subtle shadow-sm"
                  rows="4"
                  placeholder="Hãy chia sẻ cảm nhận của bạn..."
                  v-model="danhGiaForm.noiDung"
                  required
                ></textarea>
              </div>

              <div class="mb-3">
                <label class="form-label">Chọn số sao:</label>
                <div>
                  <i
                    v-for="star in 5"
                    :key="star"
                    class="fas fa-star me-1"
                    :class="{
                      'text-warning': star <= danhGiaForm.diemDanhGia,
                      'saoRong': star > danhGiaForm.diemDanhGia
                    }"
                    @click="danhGiaForm.diemDanhGia = star"
                    style="cursor: pointer; font-size: 1.25rem;"
                  ></i>
                </div>
              </div>

              <div>
                <button class="btn btn-success rounded-pill shadow-sm px-4" type="submit">
                  <i class="fas fa-paper-plane me-2"></i>Gửi đánh giá
                </button>

              </div>
            </form>
            
          </div>
          <div v-else-if="!kiemTraDanhGia.coTheDanhGia" class="alert alert-info mt-4">
            <i class="fas fa-info-circle me-2"></i>
            Bạn cần mua sản phẩm để có thể đánh giá, hoặc bạn đã đánh giá trước đó.
          </div>




        </div>

        <!-- ❓ Tab hỏi đáp -->
        <div v-else-if="activeTab === 'qna'">
          <div class="d-flex flex-column align-items-center justify-content-center text-center py-5">
            <i class="fas fa-question-circle mb-3" style="font-size: 4rem; color: #d1d5db;"></i>
            <h3 class="h5 fw-bold text-secondary mb-2">Hỏi đáp đang cập nhật</h3>
            <p class="text-muted mb-0">
              Chúng tôi sẽ sớm cập nhật mục hỏi đáp để giải đáp thắc mắc của bạn.
            </p>
          </div>
        </div>


      </div>
    </div>

    <!-- 🧩 Sản phẩm liên quan -->
    <section id="promo-highlight" class="km-section rounded-4 border-top position-relative mb-5 mt-5">
      <div class="container-xl position-relative">

        <div class="text-center mb-4 border-bottom pb-3">
          <h2 class="fw-bold mb-2 d-flex justify-content-center align-items-center gap-2">
            <i class="fas fa-link me-2"></i>
            <span>Sản phẩm liên quan</span>
          </h2>
          <p class="fs-5">Săn ngay những ưu đãi siêu hấp dẫn trong hôm nay</p>
        </div>


        <!-- Danh sách cuộn ngang -->
        <div class="scroll-wrapper">
          <!-- Mờ hai bên -->
          <div class="fade-left"></div>
          <div class="fade-right"></div>
          <!-- Nút cuộn -->
          <button v-show="showLeft" class="scroll-btn left rounded-circle" @click="scrollLeft">
              <i class="fas fa-chevron-left"></i>
          </button>
          <button v-show="showRight" class="scroll-btn right rounded-circle" @click="scrollRight">
              <i class="fas fa-chevron-right"></i>
          </button>

          <div
            ref="scrollContainer"
            class="product-scroll d-flex gap-3 overflow-auto px-2 pb-2"
            v-dragscroll.horizontal
          >
            <div
              v-for="sp in relatedProducts" :key="sp.maSanPham"
              class="flex-shrink-0"
              style="width: 270px"
            >
              <CartSP
                :sanPham="sp"
                :hienThiTraGop="true"
                :hienThiGiamGia="true"
                :hienThiYeuThich="false"
                :hienThiThemVaoGio="true"
              />
            </div>
          </div>
        </div>


        
      </div>
    </section>

  </div>
</template>

<script setup>
import { ref, onMounted, computed, inject, watch, nextTick, onBeforeUnmount } from 'vue';
import CKEditorWrapper from '../../components/CKEditorWrapper.vue';
import { useRoute, useRouter } from 'vue-router';
import { api } from '../../services/api';
import { useToast } from "vue-toastification";
import Swal from 'sweetalert2';
import CartSP from '../../components/SanPhamCard.vue';


import AddedToCartToast from "../../components/AddedToCartToast.vue";
import { Carousel } from 'bootstrap'; 

const thumbRef = ref(null);
const showThumbScroll = ref(false);

const relatedProducts = ref([]);
const relatedLoading = ref(false);


const promoProducts = ref([]);
const scrollContainer = ref(null);
const showLeft = ref(false);
const showRight = ref(false);

const scrollLeft = () => {
  scrollContainer.value?.scrollBy({ left: -300, behavior: "smooth" });
};
const scrollRight = () => {
  scrollContainer.value?.scrollBy({ left: 300, behavior: "smooth" });
};
const updateScrollButtons = () => {
  const el = scrollContainer.value;
  if (!el) return;
  showLeft.value = el.scrollLeft > 0;
  showRight.value = el.scrollLeft + el.clientWidth < el.scrollWidth - 10;
};


const carouselInstance = ref(null)
let boundEvents = []

const register = (el, evt, fn) => {
  if (!el) return
  el.addEventListener(evt, fn)
  boundEvents.push({ el, evt, fn })
}
const unbindAll = () => {
  boundEvents.forEach(({ el, evt, fn }) => el.removeEventListener(evt, fn))
  boundEvents = []
}

const destroyCarousel = () => {
  try {
    const inst = Carousel.getInstance(carouselRef.value)
    inst?.dispose?.()
  } catch (_) {}
  carouselInstance.value = null
}

const resizeHandler = () => checkThumbOverflow()




const scrollThumbs = (direction) => {
  const container = thumbRef.value;
  const scrollAmount = 100; // px
  if (direction === 'left') {
    container.scrollBy({ left: -scrollAmount, behavior: 'smooth' });
  } else {
    container.scrollBy({ left: scrollAmount, behavior: 'smooth' });
  }
};
const checkThumbOverflow = () => {
  const el = thumbRef.value;
  if (!el) return;
  showThumbScroll.value = el.scrollWidth > el.clientWidth;
};


// Kéo chuột
let isThumbDragging = false;
let thumbStartX = 0;
let scrollLeftStart = 0;

// CKEditor không import mà dùng window.ClassicEditor từ CDN
const editor = window.ClassicEditor;

const route = useRoute();
const router = useRouter();
const maSanPham = route.params.maSanPham;

const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080';
const isEditing = ref(false)
const product = ref({});
const images = ref([]);
const mainImage = ref('');
const quantity = ref(1);
const activeTab = ref('description');
const maTaiKhoan = localStorage.getItem("maTaiKhoan")
const danhGiaList = ref([]);
const danhGiaForm = ref({
  maDanhGia: null, // để lưu id đánh giá khi sửa
  noiDung: '',
  diemDanhGia: 5,
  maSanPham: maSanPham,
  maTaiKhoan: localStorage.getItem("maTaiKhoan")
})
const sortedNoiDungChiTiet = computed(() => {
  if (!product.value.noiDungChiTiets) return [];
  return [...product.value.noiDungChiTiets]
    .filter(item => !item.daXoa) // bỏ nội dung đã xoá
    .sort((a, b) => {
      if (a.thuTu == null) return 1;
      if (b.thuTu == null) return -1;
      return a.thuTu - b.thuTu;
    });
});

const carouselRef = ref(null); // Tham chiếu DOM carousel

const goToSlide = (index) => {
  const inst = Carousel.getInstance(carouselRef.value) || new Carousel(carouselRef.value)
  inst.to(index)
  mainImage.value = images.value[index]
}



const collapses = ref([])
const isAllExpanded = ref(false) // ban đầu là đóng hết
function toggleAll(open) {
  isAllExpanded.value = open

  collapses.value.forEach(el => {
    const collapseInstance = bootstrap.Collapse.getOrCreateInstance(el)
    open ? collapseInstance.show() : collapseInstance.hide()
  })
}


const toast = useToast();
const loadCartCount = inject("loadCartCount");

const loadDanhGia = async () => {
  try {
    const res = await api.get(`/public/danh-gia/${maSanPham}`);
    danhGiaList.value = Array.isArray(res) ? res: [];


  } catch (err) {
    console.error('Lỗi khi lấy đánh giá:', err);
    danhGiaList.value = []; // fallback nếu lỗi
  }
};
const kiemTraDanhGia = ref({
  daMua: false,
  daDanhGia: false,
  coTheDanhGia: false
});

const checkKiemTraDanhGia = async () => {
  try {
    const res = await api.get(`/public/danh-gia/kiem-tra`, {
      params: {
        maSanPham,
        maTaiKhoan
      }
    });
    if (res) {
      kiemTraDanhGia.value = res;

    }
  } catch (err) {
    console.error("Lỗi kiểm tra đánh giá:", err);
  }
};
async function initCarouselAndThumbs() {
  await nextTick()
  destroyCarousel()
  unbindAll()

  const carouselEl = carouselRef.value
  if (!carouselEl) return

  // Khởi tạo carousel
  carouselInstance.value = new Carousel(carouselEl)

  // Đồng bộ mainImage khi chuyển slide
  const onSlid = (e) => {
    const idx = e.to
    mainImage.value = images.value[idx]
  }
  register(carouselEl, 'slid.bs.carousel', onSlid)

  // Kéo thả cho carousel chính
  const inner = carouselEl.querySelector('.carousel-inner')
  let isDragging = false, startX = 0
  const getX = (e) => e.pageX ?? e.touches?.[0]?.screenX

  const onDown = (e) => { isDragging = true; startX = getX(e) }
  const onMove = (e) => {
    if (!isDragging) return
    const diff = getX(e) - startX
    if (Math.abs(diff) > 50) {
      diff > 0 ? carouselInstance.value.prev() : carouselInstance.value.next()
      isDragging = false
    }
  }
  const onUp = () => { isDragging = false }

  register(inner, 'mousedown', onDown)
  register(inner, 'mousemove', onMove)
  register(window, 'mouseup', onUp)
  register(inner, 'touchstart', onDown)
  register(inner, 'touchend', onMove)

  // Kéo ngang cho thumbnail
  const thumbEl = thumbRef.value
  if (thumbEl) {
    let thumbDrag = false, thumbStartX = 0, scrollStart = 0, touchX = 0

    const onThumbDown = (e) => {
      thumbDrag = true
      thumbStartX = (e.pageX ?? e.touches?.[0]?.clientX) - thumbEl.offsetLeft
      scrollStart = thumbEl.scrollLeft
      thumbEl.style.cursor = 'grabbing'
    }
    const onThumbMove = (e) => {
      if (!thumbDrag) return
      const x = (e.pageX ?? e.touches?.[0]?.clientX) - thumbEl.offsetLeft
      const walk = (x - thumbStartX) * 1.2
      thumbEl.scrollLeft = scrollStart - walk
    }
    const onThumbUp = () => { thumbDrag = false; thumbEl.style.cursor = 'default' }

    register(thumbEl, 'mousedown', onThumbDown)
    register(thumbEl, 'mousemove', onThumbMove)
    register(thumbEl, 'mouseup', onThumbUp)
    register(thumbEl, 'mouseleave', onThumbUp)

    register(thumbEl, 'touchstart', (e) => { touchX = e.touches[0].clientX })
    register(thumbEl, 'touchmove', (e) => {
      const nx = e.touches[0].clientX
      thumbEl.scrollLeft += (touchX - nx)
      touchX = nx
    })
  }

  checkThumbOverflow()
  window.addEventListener('resize', resizeHandler)
}
async function loadProductData(id) {
  // Reset nhẹ UI cho lần chuyển
  images.value = []
  mainImage.value = ''
  quantity.value = 1
  activeTab.value = 'description'
  isEditing.value = false
  danhGiaList.value = []
  kiemTraDanhGia.value = { daMua: false, daDanhGia: false, coTheDanhGia: false }

  const data = await getSanPhamChiTiet(id)
  if (!data) return

  product.value = data
  images.value = data.mediaList?.map(m => getImageSrc(m.duongDan)) || []
  mainImage.value = data.mediaChinh ? getImageSrc(data.mediaChinh) : (images.value[0] || '')

  await initCarouselAndThumbs()
  await fetchRelated(id, data.maDanhMuc)
  await loadDanhGia()
  await checkKiemTraDanhGia()

  // 👉 tự cuộn lên đầu sau khi đổi
  window.scrollTo({ top: 0, behavior: 'smooth' })
}



const fetchRelated = async (maSanPham, maDanhMuc) => {
  relatedLoading.value = true;
  try {
    // 1) Thử endpoint chuyên dụng (nếu backend có)
    // try {
    //   const byId = await api.get(`/public/san-pham/${maSanPham}/lien-quan`, { params: { limit: 8 } });
    //   const list = Array.isArray(byId?.content) ? byId.content : (Array.isArray(byId) ? byId : []);
    //   if (list.length) {
    //     relatedProducts.value = list.filter(sp => sp.maSanPham !== maSanPham && !sp.spDaXoa);
    //     return;
    //   }
    // } catch { /* sang fallback */ }

    // 2) Fallback: lấy theo danh mục
    console.log('Fallback: lấy sản phẩm theo danh mục', maDanhMuc);
    if (!maDanhMuc) { relatedProducts.value = []; return; }

    const byCate = await api.get(`/public/san-pham/theo-danh-muc/${maDanhMuc}`, {
      params: { page: 0, size: 20 } // tuỳ backend của bạn
    });

    const list = Array.isArray(byCate?.content) ? byCate.content : (Array.isArray(byCate) ? byCate : []);
    relatedProducts.value = list
      .filter(sp => sp.maSanPham !== maSanPham && !sp.spDaXoa)
      .slice(0, 100);

  } catch (e) {
    console.error('Lỗi lấy sản phẩm liên quan:', e);
    relatedProducts.value = [];
  } finally {
    relatedLoading.value = false;
  }
};




// 👉 Tính phần trăm mỗi số sao
const getStarPercent = (star) => {
  const total = product.value.tongSoDanhGia || 0;
  if (!total || !product.value.soSaoTheoDanhGia) return 0;

  const count = product.value.soSaoTheoDanhGia[star] || 0;
  return (count / total) * 100;
};

function getStarClass(index, score) {
  const diff = score - (index - 1);

  if (diff >= 0.75) return 'fas fa-star';           // >= 0.75 → sao đầy
  else if (diff >= 0.25) return 'fas fa-star-half-alt'; // 0.25 - 0.74 → sao nửa
  else return 'far fa-star';                        // < 0.25 → sao rỗng
}



const submitDanhGia = async () => {
  try {
    if (isEditing.value) {
      // Sửa đánh giá
      await api.put(`/danh-gia/sua/${danhGiaForm.value.maDanhGia}`, danhGiaForm.value);
      Swal.fire({
        icon: 'success',
        title: '🎉 Cảm ơn bạn đã đánh giá!',
        text: 'Đánh giá của bạn đã được ghi nhận.',
        showConfirmButton: false,
        timer: 2500,
        backdrop: `
          rgba(168, 168, 168, 0.112)
          url("https://cdn.dribbble.com/users/60166/screenshots/2245763/check.gif")
          left top
          no-repeat
        `
      });
    } else {
      // Thêm mới đánh giá
      await api.post('/danh-gia/them', danhGiaForm.value);
      Swal.fire({
        icon: 'success',
        title: '🎉 Cảm ơn bạn đã đánh giá!',
        text: 'Đánh giá của bạn đã được ghi nhận.',
        showConfirmButton: false,
        timer: 2500,
        backdrop: `
          rgba(168, 168, 168, 0.112)
          url("https://cdn.dribbble.com/users/60166/screenshots/2245763/check.gif")
          left top
          no-repeat
        `
      });
    }
    resetForm()
    await loadDanhGia()
    await checkKiemTraDanhGia() // ← thêm dòng này

  } catch (error) {
    console.error('Lỗi khi gửi/cập nhật đánh giá:', error)
    Swal.fire({
      icon: 'error',
      title: 'Oops...',
      text: 'Đã có lỗi xảy ra! Vui lòng thử lại sau.',
    });

  }
}

const editDanhGia = (dg) => {
  danhGiaForm.value.maDanhGia = dg.maDanhGia
  danhGiaForm.value.noiDung = dg.noiDung
  danhGiaForm.value.diemDanhGia = dg.diemDanhGia
  isEditing.value = true
}

const cancelEdit = () => {
  resetForm()
}
const resetForm = () => {
  danhGiaForm.value = {
    maDanhGia: null,
    noiDung: '',
    diemDanhGia: 5,
    maSanPham: maSanPham,
    maTaiKhoan: maTaiKhoan
  }
  isEditing.value = false
}

const deleteDanhGia = async (maDanhGia) => {
  if (!confirm("Bạn có chắc muốn xóa đánh giá này?")) return
  try {
    await api.delete(`/danh-gia/xoa/${maDanhGia}`);
    Swal.fire({
      icon: 'success',
      title: '🗑️ Đã xoá đánh giá',
      text: 'Cảm ơn bạn đã phản hồi.',
      timer: 2000,
      showConfirmButton: false
    });

    resetForm()
    await loadDanhGia()
    await checkKiemTraDanhGia() // ← thêm dòng này
  } catch (error) {
    console.error('Lỗi khi xóa đánh giá:', error)
    Swal.fire({
      icon: 'error',
      title: 'Oops...',
      text: 'Đã có lỗi xảy ra! Vui lòng thử lại sau.',
    });
  }
}


const getSanPhamChiTiet = async (maSanPham) => {
  try {
    const res = await api.get(`/public/san-pham/${maSanPham}/chi-tiet`);
    return res;
  } catch (error) {
    console.error("❌ Lỗi khi lấy chi tiết sản phẩm:", error);
    return null;
  }
};
function groupByDanhMuc(thongSos) {
  const result = {};
  thongSos
    .filter(spec => !spec.daXoa)
    .forEach(spec => {
      const group = spec.tenDanhMucThongSo?.trim() || 'Chưa phân loại';
      if (!result[group]) result[group] = [];
      result[group].push(spec);
    });
  return result;
}

const handleAddToCart = async () => {
  try {
    await api.post("/gio-hang/add", {
      maSanPham: product.value.maSanPham,
      soLuong: quantity.value,
    });

    const res = await api.get(`/gio-hang`);
    const addedItem = res.find(item => item.maSanPham === product.value.maSanPham);

    if (addedItem) {
      let selected = JSON.parse(localStorage.getItem("selectedItems")) || [];
      if (!selected.includes(addedItem.maChiTiet)) {
        selected.push(addedItem.maChiTiet);
        localStorage.setItem("selectedItems", JSON.stringify(selected));
      }
    }

    await loadCartCount?.();
    toast.success({
      component: AddedToCartToast,
      props: { router: router },
    });
    checkThumbOverflow();
    window.addEventListener('resize', checkThumbOverflow);
    // sau khi await api.post("/gio-hang/add", { ... }) OK
    window.dispatchEvent(new CustomEvent('cart:add', { detail: { qty: quantity.value } }))


  } catch (error) {
    console.error("❌ Lỗi thêm giỏ hàng:", error);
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

      if (ketQua.isConfirmed) {
        router.push("/auth"); // hoặc /dang-nhap nếu đúng route của bạn
      }
  }
};


const handleBuyNow = async () => {
  try {
    if (!product.value?.maSanPham) return;

    // Chặn khi hết hàng
    if ((product.value.soLuong ?? 0) <= 0) {
      await Swal.fire({
        icon: 'warning',
        title: 'Hết hàng',
        text: 'Sản phẩm hiện đã hết hàng.',
      });
      return;
    }

    // Số lượng mong muốn (clamp về [1, tồn kho])
    const desired = Math.max(1, Math.min(quantity.value || 1, product.value.soLuong));

    // 1) Đảm bảo sản phẩm có trong giỏ (server có thể cộng dồn -> ta set lại ở bước 3)
    await api.post('/gio-hang/add', {
      maSanPham: product.value.maSanPham,
      soLuong: desired,
    });

    // 2) Lấy lại giỏ để tìm item vừa add
    const currentCart = await api.get('/gio-hang');
    const item = currentCart?.find(i => i.maSanPham === product.value.maSanPham && !i.spDaXoa);

    if (!item) {
      throw new Error('Không tìm thấy sản phẩm trong giỏ sau khi thêm.');
    }

    // 3) Ép số lượng = desired (tránh trường hợp API add cộng dồn)
    const cappedQty = Math.min(desired, item.soLuongConLai ?? desired);
    if (item.soLuong !== cappedQty) {
      await api.put('/gio-hang/update', { maSanPham: item.maSanPham, soLuong: cappedQty });
    }

    // 4) Chỉ chọn duy nhất item này để thanh toán
    localStorage.setItem('selectedItems', JSON.stringify([item.maChiTiet]));

    // 5) Cập nhật badge giỏ rồi sang trang thanh toán
    // sau khi await api.post("/gio-hang/add", { ... }) OK
    window.dispatchEvent(new CustomEvent('cart:add', { detail: { qty: quantity.value } }))

    await loadCartCount?.();
    router.push('/thanh-toan');
  } catch (error) {
    console.error('❌ Lỗi mua ngay:', error);

    // Trường hợp thường gặp: 401 chưa đăng nhập
    const result = await Swal.fire({
      title: '🔒 Bạn chưa đăng nhập',
      html: `
        <div style="font-size: 15px; color: #555;">
          Vui lòng <b>đăng nhập</b> để mua hàng.<br/>
          Bạn muốn tiếp tục đến trang đăng nhập?
        </div>
      `,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: '<i class="fas fa-sign-in-alt me-2"></i> Đăng nhập ngay',
      cancelButtonText: '🡐 Ở lại trang',
      reverseButtons: true,
      buttonsStyling: false,
      customClass: {
        confirmButton: 'btn btn-primary px-4 py-2 rounded-pill',
        cancelButton: 'btn btn-outline-secondary px-4 py-2 rounded-pill me-2'
      }
    });
    if (result.isConfirmed) router.push('/auth');
  }
};


const getImageSrc = (anh) => {
  if (!anh) return "https://thumb.ac-illust.com/4e/4e859a1c3225615c8f16e6c7c8b7a4bb_t.jpeg";
  const isLink = anh.startsWith("http") || anh.startsWith("//");
  return isLink ? anh : `${API_BASE}/${anh}`;
};
const getAvatarUrl  = (anh) => {
  if (!anh) return "https://cdn-icons-png.flaticon.com/512/149/149071.png";
  const isLink = anh.startsWith("http") || anh.startsWith("//");
  return isLink ? anh : `${API_BASE}/${anh}`;
};

const discountPercent = computed(() => {
  if (product.value.gia && product.value.giaKhuyenMai && product.value.gia > product.value.giaKhuyenMai) {
    return Math.round((1 - product.value.giaKhuyenMai / product.value.gia) * 100);
  }
  return 0;
});

function increaseQty() {
  quantity.value++;
}
function decreaseQty() {
  if (quantity.value > 1) quantity.value--;
}

onMounted(async () => {
  await loadProductData(maSanPham) 
  loadDanhGia();
  checkKiemTraDanhGia();
  updateScrollButtons();
  scrollContainer.value?.addEventListener("scroll", updateScrollButtons);
  

  try {
    const data = await getSanPhamChiTiet(maSanPham);
    
    if (data) {
      product.value = data;
      images.value = data.mediaList?.map((m) => getImageSrc(m.duongDan)) || [];
      mainImage.value = data.mediaChinh ? getImageSrc(data.mediaChinh) : (images.value[0] || '');

      fetchRelated(maSanPham, data.maDanhMuc);
      // ✅ Carousel chính
      const carouselEl = carouselRef.value;
      const carousel = new Carousel(carouselEl);

      // Cập nhật mainImage khi slide thay đổi
      carouselEl.addEventListener('slid.bs.carousel', (event) => {
        const newIndex = event.to;
        mainImage.value = images.value[newIndex];
      });

      // Kéo chuột carousel chính
      const inner = carouselEl.querySelector('.carousel-inner');
      let isDragging = false;
      let startX = 0;

      inner.addEventListener('mousedown', (e) => {
        isDragging = true;
        startX = e.pageX;
      });

      inner.addEventListener('mousemove', (e) => {
        if (!isDragging) return;
        const diff = e.pageX - startX;
        if (Math.abs(diff) > 50) {
          diff > 0 ? carousel.prev() : carousel.next();
          isDragging = false;
        }
      });

      document.addEventListener('mouseup', () => {
        isDragging = false;
      });

      // Cảm ứng (mobile) carousel chính
      let touchStartX = 0;
      inner.addEventListener('touchstart', (e) => {
        touchStartX = e.changedTouches[0].screenX;
      });

      inner.addEventListener('touchend', (e) => {
        const touchEndX = e.changedTouches[0].screenX;
        const diff = touchEndX - touchStartX;
        if (Math.abs(diff) > 50) {
          diff > 0 ? carousel.prev() : carousel.next();
        }
      });

      // ✅ Thumbnail ảnh nhỏ (kéo chuột và cảm ứng)
      const thumbEl = thumbRef.value;
      let isThumbDragging = false;
      let thumbStartX = 0;
      let scrollLeftStart = 0;

      thumbEl.addEventListener('mousedown', (e) => {
        isThumbDragging = true;
        thumbStartX = e.pageX - thumbEl.offsetLeft;
        scrollLeftStart = thumbEl.scrollLeft;
        thumbEl.style.cursor = 'grabbing';
      });

      thumbEl.addEventListener('mouseleave', () => {
        isThumbDragging = false;
        thumbEl.style.cursor = 'default';
      });

      thumbEl.addEventListener('mouseup', () => {
        isThumbDragging = false;
        thumbEl.style.cursor = 'default';
      });

      thumbEl.addEventListener('mousemove', (e) => {
        if (!isThumbDragging) return;
        const x = e.pageX - thumbEl.offsetLeft;
        const walk = (x - thumbStartX) * 1.2;
        thumbEl.scrollLeft = scrollLeftStart - walk;
      });

      thumbEl.addEventListener('touchstart', (e) => {
        touchStartX = e.touches[0].clientX;
      });

      thumbEl.addEventListener('touchmove', (e) => {
        const touchX = e.touches[0].clientX;
        const diff = touchStartX - touchX;
        thumbEl.scrollLeft += diff;
        touchStartX = touchX;
      });
    }
  } catch (err) {
    console.error("❌ Lỗi khi load:", err);
  }
});


watch(() => route.params.maSanPham, async (newId) => {
  if (!newId) return
  await loadProductData(newId)
})

onBeforeUnmount(() => {
  destroyCarousel()
  unbindAll()
  window.removeEventListener('resize', resizeHandler)
  scrollContainer.value?.removeEventListener('scroll', updateScrollButtons)
})




</script>






<style scoped>
.thumb:hover {
  transform: scale(1.05);
  transition: all 0.3s ease;
}

.nav-tabs .nav-link {
  border: none !important;
}

.custom-tabs {
  border-bottom: none !important;
  /* Xóa gạch ngang tổng thể */
}

.custom-tabs .nav-link {
  border: none !important;
  color: #727272 !important;
  padding: 10px 15px;
  transition: all 0.2s ease;
  cursor: pointer;
}

.noidung-item {
  box-shadow: 0 4px 16px rgba(32, 42, 226, 0.17);
}

.nav-tabs {
  border-bottom: #8b8b8b;
  /* Xóa gạch ngang tổng thể */
}


.custom-tabs {
  border-bottom: 1px solid #dee2e6 !important;
  /* Gạch ngang tổng thể UL */
}

.custom-tabs .nav-link {
  position: relative;
  border: none !important;
  color: #333;
  padding: 10px 15px;
  font-weight: 500;
  transition: color 0.3s ease;
}

.custom-tabs .nav-link::after {
  content: "";
  position: absolute;
  left: 0;
  bottom: 0;
  width: 0%;
  height: 2px;
  background-color: #0d6efd;
  transition: width 0.3s ease;
}

.custom-tabs .nav-link.active {
  color: #0d6efd !important;
}

.custom-tabs .nav-link.active::after {
  width: 100%;
}

.custom-tabs .nav-link:hover {
  color: #0d6efd !important;
}

.card-img-top {
  width: 100%;
  height: 450px;
  /* 📏 Chiều cao cố định cho ảnh chính */
  object-fit: contain;
  /* Hoặc cover nếu muốn cắt ảnh kín khung */
}

.thumb {
  width: 80px;
  height: 80px;
  object-fit: contain;
  /* Hoặc cover tuỳ bạn muốn hiển thị đầy đủ hay cắt */
  cursor: pointer;
  border: none;
  transition: all 0.3s ease;
}

.thumb:hover {
  transform: scale(1.05);
}

.border-primary {
  border: 2px solid #0d6efd !important;
}

.carousel-control-next {
  color: #333;
}

.quantity-group {
  border: 1px solid #ced4da;
  overflow: hidden;
  border-radius: 6px;
}

.quantity-input {
  width: 50px;
  height: 38px;
  padding: 0;
}

.btn-outline-secondary {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 38px;
  /* ✅ Cùng chiều cao với input */
  padding: 0 10px;
}

.btn-outline-secondary i {
  font-size: 20px;
  /* Không quá lớn để cân đối */
}


button.btn-sm i {
  transition: transform 0.3s ease;
}


.my-prev {
  left: 10px;
}

.my-next {
  right: 10px;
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
  background: rgba(0, 123, 255, 0.648);
  color: #fff;
}

.position-absolute {
  background-color: #3880ea;
}

.carousel-inner img {
  user-select: none;
  pointer-events: none; /* tránh sự kiện click trong lúc kéo */
}

.thumb-container {
  scroll-behavior: smooth;
}

.thumb-scroll-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  z-index: 10;
  width: 32px;
  height: 32px;
  border: none;
  background-color: rgba(255, 255, 255, 0.8);
  border-radius: 50%;
  box-shadow: 0 0 6px rgba(0, 0, 0, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.thumb-scroll-btn.start {
  left: 0;
}

.thumb-scroll-btn.end {
  right: 0;
}

.thumb-scroll-btn:hover {
  background-color: rgba(0, 123, 255, 0.8);
  color: white;
}

.accordion-button::after {
  transition: transform 0.2s ease-in-out;
}
.accordion-button.collapsed::after {
  transform: rotate(0deg);
}
.accordion-button:not(.collapsed)::after {
  transform: rotate(180deg);
}

textarea.form-control {
  border-radius: 0.5rem;
  resize: none;
}
textarea.form-control:hover {
  box-shadow: 0 4px 16px rgba(32, 42, 226, 0.17) !important;
}
textarea.form-control:focus{
  box-shadow: 0 4px 16px rgba(32, 42, 226, 0.17) !important;
}
.bg-light.border-start {
  background-color: #f8f9fa;
  
}

.rating-container {
  display: flex;
  flex-wrap: wrap;
  gap: 10px; /* khoảng cách giữa các thanh */
}

.rating-bar {
  flex: 1 1 calc((100% - 40px) / 5); /* 5 cột trên 1 dòng, trừ 4 khoảng cách = 40px */
  min-width: 180px; /* đảm bảo không bị quá nhỏ trên mobile */
  box-sizing: border-box;
}


.promo-badge {
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #f59e0b, #f97316);
  color: white;
  font-weight: bold;
  padding: 0.25rem 0.75rem;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  font-size: 14px;
}
.text-success {
  color: #16a34a !important;
}
.bg-red-600 {
  background-color: #dc2626; /* đỏ đậm */
}

.bg-red-600:hover,
.hover\:bg-red-700:hover {
  background-color: #b91c1c; /* đỏ đậm hơn khi hover */
}

.saoRong{
  color: #d1d5db; /* màu xám nhạt cho sao rỗng */
}

.progress-bar {
  transition: width 0.5s ease;
}
/* ⚡ Mượt khi chạy thanh progress */
.progress-bar {
  transition: width 1.2s ease-in-out;
}

/* 🌟 Hiệu ứng fade + slide lên */
@keyframes fadeSlideUp {
  from {
    opacity: 0;
    transform: translateY(15px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.animate-fade-slide {
  opacity: 0;
  animation: fadeSlideUp 0.8s forwards ease-out;
}

.km-section {
  background: linear-gradient(100deg, #4f46e5, #06b6d4, #22d3ee);
background-size: 200% 200%;
animation: gradientShift 12s ease infinite;
  color: white;
  padding-top: 4rem;
  padding-bottom: 4rem;
  transition: background 0.5s ease-in-out;
}

/* Scroll ngang */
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
}
.product-scroll::-webkit-scrollbar {
  display: none;
}

/* Nút cuộn */
.scroll-btn {
  width: 40px;
  height: 40px;
  position: absolute;
  top: 55%;
  transform: translateY(-50%);
  z-index: 10;
  background: rgba(255, 255, 255, 0.9);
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
  background-color: rgba(255, 255, 255, 1);
}
.scroll-btn.left {
  left: -5px;
}
.scroll-btn.right {
  right: -5px;
}

/* Hover rung SALE */
@keyframes shake {
  0% { transform: rotate(0deg); }
  20% { transform: rotate(-5deg); }
  40% { transform: rotate(5deg); }
  60% { transform: rotate(-4deg); }
  80% { transform: rotate(4deg); }
  100% { transform: rotate(0deg); }
}
.hover-shake:hover .badge-khuyen-mai {
  animation: shake 0.5s ease-in-out;
}



.fade-left,
.fade-right {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 60px;
  pointer-events: none;
  z-index: 5;
}

/* .fade-left {
  left: 0;
  background: linear-gradient(to right, #4f46e5, rgba(239, 68, 68, 0)) !important;
}

.fade-right {
  right: 0;
  background: linear-gradient(to left, #06b6d4, rgba(236, 72, 153, 0)) !important;
} */


@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}
</style>
