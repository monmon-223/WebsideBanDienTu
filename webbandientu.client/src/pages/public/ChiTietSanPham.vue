<template>
    <Layout>
        <div class="container my-2">
            <!-- Breadcrumb -->
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-4">
                    <li class="breadcrumb-item"><a href="#" class="text-decoration-none text-dark">Trang chủ</a></li>
                    <li class="breadcrumb-item"><a href="#" class="text-decoration-none text-dark">Điện thoại</a></li>
                    <li class="breadcrumb-item"><a href="#" class="text-decoration-none text-dark">Samsung</a></li>
                    <li class="breadcrumb-item active" aria-current="page">Galaxy S23 Ultra</li>
                </ol>
            </nav>

            <!-- Main Product -->
            <div class="row g-4">
                <!-- Gallery -->
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0">
                        <div class="position-relative">
                            <img :src="mainImage" class="card-img-top rounded" alt="Samsung Galaxy S23 Ultra">
                            <span class="badge bg-primary position-absolute top-0 end-0 m-2">-10%</span>
                        </div>
                        <div class="d-flex overflow-auto p-2">
                            <img v-for="(img, idx) in images" :key="idx" :src="img" class="img-thumbnail me-2 thumb" :class="{ 'border-primary': img === mainImage }" style="width: 80px; height: 80px; object-fit: cover; cursor: pointer; border: none;" @click="mainImage = img">
                        </div>
                    </div>
                </div>

                <!-- Info -->
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 p-4">
                        <h1 class="h3 mb-3">Samsung Galaxy S23 Ultra 5G 256GB</h1>
                        <div class="d-flex align-items-center mb-2">
                            <div class="text-warning me-2 fs-5">
                                <i class="fas fa-star"></i><i class="fas fa-star"></i>
                                <i class="fas fa-star"></i><i class="fas fa-star"></i>
                                <i class="fas fa-star-half-alt"></i>
                            </div>
                            <span class="text-muted">4.5 (128 đánh giá)</span>
                        </div>
                        <div class="mb-3">
                            <h2 class="h4 text-danger mb-1">26.990.000₫ <small class="text-muted text-decoration-line-through">29.990.000₫</small></h2>
                            <span class="badge bg-danger">Tiết kiệm 3.000.000₫</span>
                        </div>
                        <p>Giá đã bao gồm VAT</p>

                        <!-- Colors -->
                        <h5>Màu sắc</h5>
                        <div class="d-flex mb-3">
                            <button v-for="(color, idx) in colors" :key="idx" class="btn p-3 rounded-circle me-2 border-0 shadow-sm" :style="{ backgroundColor: color, width: '40px', height: '40px' }"></button>
                        </div>

                        <!-- Storage -->
                        <h5>Bộ nhớ</h5>
                        <div class="d-flex mb-3">
                            <button v-for="(option, idx) in storageOptions" :key="idx" class="btn btn-light me-2 px-3 py-2 rounded-pill" :class="{ 'border-primary border-2': option === selectedStorage }" @click="selectedStorage = option">
                                {{ option }}
                            </button>
                        </div>

                        <!-- Promotion -->
                        <h5>Khuyến mãi</h5>
                        <ul class="list-unstyled">
                            <li><i class="fas fa-check-circle text-success me-2"></i> Giảm thêm 1.000.000₫ khi thanh toán VNPAY</li>
                            <li><i class="fas fa-check-circle text-success me-2"></i> Tặng bảo hiểm rơi vỡ 12 tháng</li>
                            <li><i class="fas fa-check-circle text-success me-2"></i> Tặng phiếu mua hàng 500.000₫</li>
                            <li><i class="fas fa-check-circle text-success me-2"></i> Trả góp 0% lãi suất</li>
                        </ul>

                        <!-- Quantity & Buttons -->
                        <div class="d-flex mb-3">
                            <div class="input-group me-2" style="width: 120px;">
                                <button class="btn btn-outline-secondary" @click="decreaseQty">-</button>
                                <input type="number" class="form-control text-center border-0" v-model.number="quantity" min="1">
                                <button class="btn btn-outline-secondary" @click="increaseQty">+</button>
                            </div>
                            <button class="btn btn-primary flex-fill me-2 rounded-pill"><i class="fas fa-shopping-cart me-1"></i>Thêm vào giỏ</button>
                            <button class="btn btn-danger flex-fill rounded-pill"><i class="fas fa-bolt me-1"></i>Mua ngay</button>
                        </div>
                    </div>
                </div>
            </div>

            <div class="card shadow-sm border-0 p-4 rounded-4 noidung-item mt-5">
                <!-- Tabs -->
                <ul class="nav nav-tabs border-0 custom-tabs">
                    <li class="nav-item">
                        <a class="nav-link" :class="{ active: activeTab === 'description' }" @click="activeTab = 'description'">Mô tả sản phẩm</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" :class="{ active: activeTab === 'specs' }" @click="activeTab = 'specs'">Thông số kỹ thuật</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" :class="{ active: activeTab === 'reviews' }" @click="activeTab = 'reviews'">Đánh giá</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" :class="{ active: activeTab === 'qna' }" @click="activeTab = 'qna'">Hỏi đáp</a>
                    </li>
                </ul>


                <div class="border-0 p-4 rounded-bottom bg-white ">
                    <div v-if="activeTab === 'description'">
                        <h5>Thiết kế đẳng cấp</h5>
                        <p>Galaxy S23 Ultra sở hữu thiết kế khung viền nhôm, mặt lưng kính cường lực, mỏng nhẹ và bền bỉ.</p>
                        <h5>Màn hình Dynamic AMOLED 2X</h5>
                        <p>6.8 inch QHD+, tần số quét 120Hz, HDR10+, độ sáng cao cho trải nghiệm sống động.</p>
                    </div>
                    <div v-else-if="activeTab === 'specs'">
                        <ul>
                            <li>Màn hình: 6.8" QHD+, 120Hz</li>
                            <li>Chip: Snapdragon 8 Gen 2</li>
                            <li>RAM: 12GB, Bộ nhớ: 256GB</li>
                            <li>Pin: 5000mAh, Sạc nhanh 45W</li>
                        </ul>
                    </div>
                    <div v-else-if="activeTab === 'reviews'">
                        <p>Đánh giá từ khách hàng: 4.5/5 ⭐️</p>
                        <p>"Camera đỉnh, pin trâu, màn hình cực đẹp."</p>
                    </div>
                    <div v-else-if="activeTab === 'qna'">
                        <p>Q: S23 Ultra có hỗ trợ thẻ nhớ không?</p>
                        <p>A: Không, máy không hỗ trợ thẻ nhớ ngoài.</p>
                    </div>
                </div>



            </div>

            
            <!-- Related products -->
            <h4 class="mt-5 mb-3">Sản phẩm tương tự</h4>
            <div class="row g-3">
                <div class="col-md-3" v-for="(rp, idx) in related" :key="idx">
                    <div class="card border-0 shadow-sm h-100 rounded">
                        <img :src="rp.img" class="card-img-top rounded-top" alt="related">
                        <div class="card-body">
                            <h6 class="card-title">{{ rp.name }}</h6>
                            <p class="card-text text-danger">{{ rp.price }}</p>
                        </div>
                    </div>
                </div>
            </div>


        </div>
        
            
        
    </Layout>
</template>

<script setup>
import { ref } from 'vue'
import Layout from '../../layouts/Layout.vue'

const images = [
  'https://images.samsung.com/vn/smartphones/galaxy-s23-ultra/images/galaxy-s23-ultra-highlights-kv.jpg',
  'https://images.samsung.com/vn/smartphones/galaxy-s23-ultra/images/galaxy-s23-ultra-highlights-back-s.jpg',
  'https://images.samsung.com/vn/smartphones/galaxy-s23-ultra/images/galaxy-s23-ultra-highlights-spen-s.jpg',
  'https://images.samsung.com/vn/smartphones/galaxy-s23-ultra/images/galaxy-s23-ultra-highlights-camera-s.jpg'
]
const mainImage = ref(images[0])
const colors = ['#000000', '#C0C0C0', '#6A5ACD', '#228B22']
const storageOptions = ['128GB', '256GB', '512GB', '1TB']
const selectedStorage = ref('256GB')
const quantity = ref(1)
const activeTab = ref('description')

function increaseQty() {
  quantity.value++
}
function decreaseQty() {
  if (quantity.value > 1) quantity.value--
}

const related = [
  { name: 'Samsung Galaxy S23', price: '20.990.000₫', img: 'https://images.samsung.com/vn/smartphones/galaxy-s23/images/galaxy-s23-highlights-kv.jpg' },
  { name: 'Samsung Galaxy S23+', price: '23.990.000₫', img: 'https://images.samsung.com/vn/smartphones/galaxy-s23-plus/images/galaxy-s23-plus-highlights-kv.jpg' },
  { name: 'Galaxy Z Fold4', price: '35.990.000₫', img: 'https://images.samsung.com/vn/smartphones/galaxy-z-fold4/images/galaxy-z-fold4-highlights-kv.jpg' },
  { name: 'Samsung S22 Ultra', price: '22.490.000₫', img: 'https://images.samsung.com/vn/smartphones/galaxy-s22-ultra/images/galaxy-s22-ultra-highlights-kv.jpg' }
]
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
  border-bottom: none !important; /* Xóa gạch ngang tổng thể */
}

.custom-tabs .nav-link {
  border: none !important;
  color: #727272 !important;
  padding: 10px 15px;
  transition: all 0.2s ease;
  cursor: pointer;
}

.noidung-item {
 
}

.nav-tabs {
  border-bottom: #8b8b8b; /* Xóa gạch ngang tổng thể */
}


.custom-tabs {
  border-bottom: 1px solid #dee2e6 !important; /* Gạch ngang tổng thể UL */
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



</style>
