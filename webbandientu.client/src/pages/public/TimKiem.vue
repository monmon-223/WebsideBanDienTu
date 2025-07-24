<template>
  <div class="container py-5">
    <!-- Header -->
    <div class="text-center mb-4">
      <h1 class="fw-bold text-primary">TechStore Search</h1>
      <p class="text-muted">Tìm kiếm sản phẩm điện tử phù hợp với nhu cầu của bạn</p>
    </div>

    <!-- Search bar -->
    <div class="mx-auto mb-4" style="max-width: 600px;">
      <form class="w-100 d-flex align-items-center mx-4 position-relative" @submit.prevent="handleSearch">
        <input
          type="text"
          v-model="searchText"
          class="form-control tim-kiem rounded-pill shadow ps-4 pe-5 py-2"
          placeholder="Tìm kiếm sản phẩm..."
        />
        <i
          class="fas fa-search position-absolute"
          style="right: 20px; color: #888; cursor: pointer;"
          @click="handleSearch"
        ></i>
      </form>
    </div>

    <!-- Filters -->
    <div class="d-flex flex-wrap gap-2 justify-content-center mb-4">
      <v-select
        v-model="selectedCategory"
        :options="categoryOptions"
        label="label"
        :reduce="option => option.value"
        placeholder="Tất cả danh mục"
        class="v-select rounded-pill"
        clearable
        :searchable="false" 
      >

        <template #option="{ option }">
          <span v-if="option && option.icon" v-html="option.icon" class="me-2"></span>
          <span v-if="option && option.label">{{ option.label }}</span>
        </template>

        <template #selected-option="{ option }">
          <span v-if="option && option.icon" v-html="option.icon" class="me-2"></span>
          <span v-if="option && option.label">{{ option.label }}</span>
        </template>


        <!-- Icon dropdown -->
        <template #open-indicator>
          <i class="fas fa-chevron-down"></i>
        </template>
      </v-select>



      <select v-model="selectedPrice" class="form-select" style="width: auto;">
        <option value="">Tất cả giá</option>
        <option value="0-5000000">Dưới 5 triệu</option>
        <option value="5000000-10000000">5 triệu - 10 triệu</option>
        <option value="10000000-20000000">10 triệu - 20 triệu</option>
        <option value="20000000-50000000">20 triệu - 50 triệu</option>
        <option value="50000000+">Trên 50 triệu</option>
      </select>

      <select v-model="selectedBrand" class="form-select" style="width: auto;">
        <option value="">Tất cả thương hiệu</option>
        <option value="apple">Apple</option>
        <option value="samsung">Samsung</option>
        <option value="sony">Sony</option>
        <option value="lg">LG</option>
        <option value="dell">Dell</option>
        <option value="hp">HP</option>
        <option value="asus">Asus</option>
      </select>

      <button @click="resetFilters" class="btn btn-outline-secondary">
        <i class="fas fa-sync-alt me-1"></i> Đặt lại
      </button>
    </div>

    <!-- Sort -->
    <div class="d-flex justify-content-end mb-3">
      <div class="d-flex align-items-center">
        <span class="me-2 text-muted">Sắp xếp:</span>
        <select v-model="selectedSort" class="form-select" style="width: auto;">
          <option value="relevance">Liên quan</option>
          <option value="price-low">Giá tăng dần</option>
          <option value="price-high">Giá giảm dần</option>
          <option value="rating">Đánh giá cao</option>
          <option value="newest">Mới nhất</option>
        </select>
      </div>
    </div>

    <!-- Results -->
    <div v-if="loading" class="text-center py-5">
      <div class="spinner-border text-primary" role="status"></div>
      <p class="mt-3">Đang tải kết quả...</p>
    </div>

    <div v-else-if="results.length === 0" class="text-center text-muted py-5">
      <i class="fas fa-search fa-3x mb-3"></i>
      <p>Không tìm thấy sản phẩm nào.</p>
    </div>

    <div v-else class="row g-3">
      <div v-for="sp in results" :key="sp.maSanPham" class="col-6 col-md-4 col-lg-3">
        
        <SanPhamCard
            :sanPham="sp"
            nhanNoiBat="MỚI"
            mauChuDao="#198754"
            :hienThiGiamGia="true"
            :hienThiTraGop="true"
            :hienThiThemVaoGio="true"
            :hienThiYeuThich="true"
            :hienThiDaBan="true"
          />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watchEffect, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '@/services/api'
import SanPhamCard from '@/components/SanPhamCard.vue'
import vSelect from "vue3-select"
import "vue3-select/dist/vue3-select.css"
import '@fortawesome/fontawesome-free/css/all.min.css'


const route = useRoute()
const router = useRouter()

const searchQuery = ref(route.query.query || "")
const searchText = ref(searchQuery.value)

const results = ref([])
const loading = ref(false)

const selectedCategory = ref("")
const selectedPrice = ref("")
const selectedBrand = ref("")
const selectedSort = ref("newest")

const categories = ref([])

const categoryOptions = ref([])

const loadCategories = async () => {
  try {
    const res = await api.get('/public/danh-muc')
    categories.value = res || []
    categoryOptions.value = [
      { label: "Tất cả danh mục", value: "", icon: "" },
      ...categories.value.map(c => ({
        label: c.tenDanhMuc,
        value: c.maDanhMuc,
        icon: c.icon || ""
      }))
    ]
    console.log("✅ Danh mục đã tải:", categories.value)
    console.log("✅ Tùy chọn danh mục:", categoryOptions.value)
  } catch (err) {
    console.error("❌ Lỗi lấy danh mục:", err.data?.message || err.message)
    categories.value = []
    categoryOptions.value = [{ label: "Tất cả danh mục", value: "" }]
  }
}
loadCategories()

const buildQueryParams = () => {
  let params = `query=${encodeURIComponent(searchQuery.value || "")}`
  if (selectedCategory.value) params += `&maDanhMuc=${encodeURIComponent(selectedCategory.value)}`
  if (selectedBrand.value) params += `&maThuongHieu=${encodeURIComponent(selectedBrand.value)}`
  if (selectedPrice.value) {
    if (selectedPrice.value.includes('+')) {
      const min = selectedPrice.value.replace('+', '')
      params += `&minPrice=${min}`
    } else {
      const [min, max] = selectedPrice.value.split('-')
      if (min) params += `&minPrice=${min}`
      if (max) params += `&maxPrice=${max}`
    }
  }
  if (selectedSort.value && selectedSort.value !== 'relevance') params += `&sort=${selectedSort.value}`
  return params
}


const handleSearch = () => {
  const query = searchText.value.trim()
  // if (!query) return
  router.push({ path: '/tim-kiem', query: { query } })
}

const searchProducts = async () => {
  loading.value = true
  try {
    const params = buildQueryParams()
    const res = await api.get(`/public/san-pham/tim-kiem?${params}`)
    results.value = res || []
  } catch (error) {
    console.error("❌ Lỗi tìm kiếm:", error.data?.message || error.message)
    results.value = []
  } finally {
    loading.value = false
  }
}


watchEffect(() => {
  searchQuery.value = route.query.query || ""
  searchText.value = searchQuery.value
  searchProducts()
})

watch([selectedCategory, selectedPrice, selectedBrand, selectedSort], () => {
  if (searchQuery.value) {
    searchProducts()
  }
})

const resetFilters = () => {
  selectedCategory.value = ""
  selectedPrice.value = ""
  selectedBrand.value = ""
  selectedSort.value = "newest"
  searchProducts()
}
</script>

<style scoped>
.tim-kiem {
  border: 2px solid #ccc;
  font-size: 20px;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
  width: 100%;
  max-width: 600px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.tim-kiem:focus {
  box-shadow: 0 2px 4px rgba(13, 48, 204, 0.25);
  border: 2px solid #0d30cc;
}



.category-select {
  
  padding: 0.5rem 1.5rem;
  background-color: #fff;
  border: 1px solid #ced4da;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.category-select:focus {
  border-color: #0d6efd;
  box-shadow: 0 0 0 0.2rem rgba(13, 110, 253, 0.25);
}

.category-select option {
  padding: 0.5rem;
}

.v-select {
  min-width: 200px;
  max-width: 220px;
}
.v-select .vs__dropdown-toggle {
  border-radius: 50rem; /* bo tròn kiểu pill */
  border: 1px solid #ced4da;
  background-color: #fff;
  padding: 0.375rem 1rem;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.v-select .vs__dropdown-toggle:focus {
  border-color: #0d6efd;
  box-shadow: 0 0 0 0.2rem rgba(13, 110, 253, 0.25);
}

.v-select .vs__selected {
  margin-right: 0.5rem;
}

.v-select .vs__actions {
  margin-right: 0.5rem;
}

.v-select .vs__open-indicator {
  color: #888;
  transition: transform 0.3s;
}

.v-select.vs--open .vs__open-indicator {
  transform: rotate(180deg);
}
.v-select .vs__dropdown-option {
  display: flex;
  align-items: center;
  padding: 0.5rem 0.75rem;
}


</style>
