<template>
  <div class="container my-2">
    <!-- Breadcrumb -->
    <nav aria-label="breadcrumb">
      <ol class="breadcrumb mb-4">
        <li class="breadcrumb-item"><a href="/" class="text-decoration-none text-dark">Trang chủ</a></li>
        <li class="breadcrumb-item" v-if="product.tenDanhMuc"><a href="#" class="text-decoration-none text-dark">{{
          product.tenDanhMuc }}</a></li>
        <li class="breadcrumb-item active" aria-current="page">{{ product.tenSanPham }}</li>
      </ol>
    </nav>

    <!-- Main Product -->
    <div class="row g-4">
      <!-- Gallery -->
      <div class="col-lg-6">
        <div class="card shadow-sm border-0">
          <!-- Carousel -->
          <div id="mainCarousel" class="carousel slide mb-3" data-bs-ride="carousel">
            <div class="carousel-indicators custom-indicators">
              <button v-for="(img, index) in images" :key="index" type="button" data-bs-target="#mainCarousel"
                :data-bs-slide-to="index" :class="{ active: index === 0 }"></button>
            </div>

            <div class="carousel-inner">
              <div v-for="(img, index) in images" :key="index" class="carousel-item" :class="{ active: index === 0 }">
                <img :src="img" class="card-img-top rounded" :alt="product.tenSanPham" />
              </div>
              <span v-if="discountPercent > 0" class="badge position-absolute rounded-4 top-0 end-0 m-2">
                -{{ discountPercent }}%
              </span>
            </div>

            <button class="my-prev custom-btn border-0" type="button" data-bs-target="#mainCarousel"
              data-bs-slide="prev">
              <i class="fas fa-chevron-left"></i>
            </button>
            <button class="my-next custom-btn border-0" type="button" data-bs-target="#mainCarousel"
              data-bs-slide="next">
              <i class="fas fa-chevron-right"></i>
            </button>
          </div>

          <!-- Thumbnails -->
          <div class="d-flex overflow-auto p-2">
            <img v-for="(img, idx) in images" :key="idx" :src="img" class="img-thumbnail me-2 thumb"
              :class="{ 'border-primary': img === mainImage }" @click="mainImage = img" />
          </div>
        </div>
      </div>

      <!-- Info -->
      <div class="col-lg-6">
        <div class="card shadow-sm border-0 p-4">
          <h1 class="h3 mb-3">{{ product.tenSanPham }}</h1>
          <div class="d-flex align-items-center mb-2">
            <div class="text-warning me-2 fs-5">
              <i class="fas fa-star"></i><i class="fas fa-star"></i><i class="fas fa-star"></i><i
                class="fas fa-star"></i><i class="fas fa-star-half-alt"></i>
            </div>
            <span class="text-muted">{{ product.diemDanhGiaTrungBinh?.toFixed(1) || 0 }} ({{ product.tongSoDanhGia || 0
            }} đánh giá)</span>
          </div>
          <div class="mb-3">
            <h2 class="h4 text-danger mb-1">
              {{ product.giaKhuyenMai ? product.giaKhuyenMai.toLocaleString() + '₫' : product.gia?.toLocaleString() +
                '₫' }}
              <small v-if="product.giaKhuyenMai" class="text-muted text-decoration-line-through">{{
                product.gia?.toLocaleString() + '₫' }}</small>
            </h2>
            <span v-if="product.gia && product.giaKhuyenMai" class="badge bg-danger">Tiết kiệm {{ (product.gia -
              product.giaKhuyenMai).toLocaleString() }}₫</span>
          </div>

          <p>Còn lại:
            <span class="sl">
              {{ product.soLuong || 'Đang cập nhật' }}
            </span>
          </p>

          <p>Giá đã bao gồm VAT</p>
          <h5>Khuyến mãi</h5>
          <ul class="list-unstyled">
            <li><i class="fas fa-check-circle text-success me-2"></i> Giảm thêm 1.000.000₫ khi thanh toán VNPAY</li>
            <li><i class="fas fa-check-circle text-success me-2"></i> Tặng bảo hiểm rơi vỡ 12 tháng</li>
            <li><i class="fas fa-check-circle text-success me-2"></i> Tặng phiếu mua hàng 500.000₫</li>
            <li><i class="fas fa-check-circle text-success me-2"></i> Trả góp 0% lãi suất</li>
          </ul>

          <div class="d-flex flex-column mb-3">
            <div class="input-group quantity-group rounded-3  align-items-center mb-2" style="width: fit-content;">
              <button class="btn btn-outline-secondary border-0" @click="decreaseQty"><i
                  class="fa-regular fa-square-minus"></i></button>
              <input type="number" class="form-control text-center border-0 quantity-input" v-model.number="quantity"
                min="1" :max="product.soLuong" />
              <button class="btn btn-outline-secondary border-0" @click="increaseQty"><i
                  class="fa-regular fa-square-plus "></i></button>
            </div>
            <div class="d-flex w-100 mt-2">
              <button class="btn btn-primary flex-fill me-2 rounded-pill" @click.stop.prevent="handleAddToCart">
                <i class="fas fa-shopping-cart me-1"></i>Thêm vào giỏ
              </button>
              <button class="btn btn-danger flex-fill rounded-pill">
                <i class="fas fa-bolt me-1"></i>Mua ngay
              </button>
            </div>
          </div>

        </div>
      </div>
    </div>

    <!-- Content tabs -->
    <div class="card shadow-sm border-0 p-4 rounded-4 noidung-item mt-5">
      <ul class="nav nav-tabs border-0 custom-tabs">
        <li class="nav-item"><a class="nav-link" :class="{ active: activeTab === 'description' }"
            @click="activeTab = 'description'">Mô tả sản phẩm</a></li>
        <li class="nav-item"><a class="nav-link" :class="{ active: activeTab === 'specs' }"
            @click="activeTab = 'specs'">Thông số kỹ thuật</a></li>
        <li class="nav-item"><a class="nav-link" :class="{ active: activeTab === 'reviews' }"
            @click="activeTab = 'reviews'">Đánh giá</a></li>
        <li class="nav-item"><a class="nav-link" :class="{ active: activeTab === 'qna' }" @click="activeTab = 'qna'">Hỏi
            đáp</a></li>
      </ul>

      <div class="border-0 p-4 rounded-bottom bg-white">
        <div v-if="activeTab === 'description'">
          <p v-html="product.moTaSanPham || 'Đang cập nhật...'"></p>

          <div v-if="product.noiDungChiTiets && product.noiDungChiTiets.length">
            <div v-for="(item, index) in sortedNoiDungChiTiet" :key="item.maNoiDung" class="mb-4">
              <h4 class="fw-bold mt-4">{{ item.tenPhan }}</h4>
              <div v-html="item.noiDung"></div>
            </div>
          </div>
        </div>

        <div v-else-if="activeTab === 'specs'">
          <ul>
            <li v-for="(spec, idx) in product.thongSos" :key="idx">{{ spec.tenThongSo }}: {{ spec.giaTri }}</li>
          </ul>
        </div>
        <div v-else-if="activeTab === 'reviews'">
          <h5 class="mb-3">Đánh giá từ khách hàng</h5>

          <div v-if="danhGiaList.length">
            <div v-for="(dg, idx) in danhGiaList" :key="idx" class="border-bottom py-3">
              <strong>{{ dg.hoTenNguoiDanhGia }}</strong>
              <div class="text-warning small">
                <i v-for="n in 5" :key="n" class="fas"
                  :class="n <= dg.diemDanhGia ? 'fa-star' : 'fa-star text-muted'"></i>
              </div>
              <p class="mb-1" v-html="dg.noiDung"></p>
              <small class="text-muted">{{ new Date(dg.ngayTao).toLocaleString() }}</small>
              <div v-if="dg.reply" class="bg-light border rounded p-2 mt-2">
                <strong class="text-primary">Phản hồi từ cửa hàng:</strong>
                <p class="mb-0">{{ dg.reply }}</p>
              </div>
              <div v-if="dg.maTaiKhoan === maTaiKhoan" class="mt-2">
                <button class="btn btn-sm btn-warning me-2" @click="editDanhGia(dg)">Sửa</button>
                <button class="btn btn-sm btn-danger" @click="deleteDanhGia(dg.maDanhGia)">Xóa</button>
              </div>
            </div>
          </div>
          <div v-else>
            <p>Chưa có đánh giá nào cho sản phẩm này.</p>
          </div>

          <div class="mt-4">
            <h5>{{ isEditing ? 'Sửa đánh giá' : 'Gửi đánh giá của bạn' }}</h5>
            <form @submit.prevent="submitDanhGia">
              <div class="mb-2">
                <label class="form-label">Nội dung</label>
                <CKEditorWrapper v-model="danhGiaForm.noiDung" />
              </div>
              <div class="mb-2">
                <label class="form-label">Số sao</label>
                <select v-model="danhGiaForm.diemDanhGia" class="form-select" required>
                  <option :value="5">5 sao</option>
                  <option :value="4">4 sao</option>
                  <option :value="3">3 sao</option>
                  <option :value="2">2 sao</option>
                  <option :value="1">1 sao</option>
                </select>
              </div>
              <button class="btn btn-success" type="submit">{{ isEditing ? 'Cập nhật' : 'Gửi đánh giá' }}</button>
              <button v-if="isEditing" type="button" class="btn btn-secondary ms-2" @click="cancelEdit">Hủy</button>
            </form>
          </div>

        </div>
        <div v-else-if="activeTab === 'qna'">
          <p>Hỏi đáp đang cập nhật...</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, inject } from 'vue';
import CKEditorWrapper from '../../components/CKEditorWrapper.vue';
import { useRoute, useRouter } from 'vue-router';
import { api } from '../../services/api';
import { useToast } from "vue-toastification";
import axios from 'axios';
import AddedToCartToast from "../../components/AddedToCartToast.vue";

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

const toast = useToast();
const loadCartCount = inject("loadCartCount");

const loadDanhGia = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/public/danh-gia/${maSanPham}`);
    danhGiaList.value = res.data;
  } catch (err) {
    console.error('Lỗi khi lấy đánh giá:', err);
  }
};

const submitDanhGia = async () => {
  try {
    if (isEditing.value) {
      // Sửa đánh giá
      await axios.put(`http://localhost:8080/api/public/danh-gia/sua/${danhGiaForm.value.maDanhGia}`, danhGiaForm.value)
      alert('Cập nhật đánh giá thành công!')
    } else {
      // Thêm mới đánh giá
      await axios.post('http://localhost:8080/api/public/danh-gia/them', danhGiaForm.value)
      alert('Gửi đánh giá thành công!')
    }
    resetForm()
    loadDanhGia()
  } catch (error) {
    console.error('Lỗi khi gửi/cập nhật đánh giá:', error)
    alert('Thao tác thất bại.')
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
    await axios.delete(`http://localhost:8080/api/public/danh-gia/xoa/${maDanhGia}`)
    alert("Xóa đánh giá thành công.")
    loadDanhGia()
  } catch (error) {
    console.error('Lỗi khi xóa đánh giá:', error)
    alert("Xóa thất bại.")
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
  } catch (error) {
    console.error("❌ Lỗi thêm giỏ hàng:", error);
    toast.error("Thêm vào giỏ hàng thất bại!");
  }
};

const getImageSrc = (anh) => {
  if (!anh) return "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSHaZS4N1qqhIiV4yw64MFswS7CEPy4ZaZxJg&s";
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
  loadDanhGia();
  try {
    const data = await getSanPhamChiTiet(maSanPham);
    if (data) {
      product.value = data;
      images.value = data.mediaList?.map((m) => getImageSrc(m.duongDan)) || [];
      mainImage.value = data.mediaChinh ? getImageSrc(data.mediaChinh) : (images.value[0] || '');
    }
  } catch (err) {
    console.error("❌ Lỗi khi load:", err);
  }
});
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

.noidung-item {}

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
  background: rgba(0, 123, 255, 0.648);
  color: #fff;
}

.position-absolute {
  background-color: #3880ea;
}
</style>
