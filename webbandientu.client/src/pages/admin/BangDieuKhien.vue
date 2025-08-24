
<template>
  <div>
    <h2 class="mb-4 fw-bold">Bảng điều khiển Admin</h2>

    <!-- Cards thống kê -->
    <div class="row g-4 mb-5">
      <div class="col-md-3" v-for="(item, idx) in statsCards" :key="idx">
        <div class="card shadow-sm text-center p-3 stat-card hover-card border-0">
          <div :class="item.iconContainer" style="width: 50px; height: 50px;">
            <i :class="item.icon"></i>
          </div>
          <h6 class="text-muted mb-1">{{ item.title }}</h6>
          <h4 class="fw-bold">{{ item.value }}</h4>
          <div :class="item.growthClass + ' small mt-1'" v-if="item.growthText">
            <i :class="item.growthIcon"></i> {{ item.growthText }}
          </div>
        </div>
      </div>
    </div>

    <!-- Đơn hàng gần đây -->
    <div class="mb-5">
      <h4 class="fw-bold mb-3">Đơn hàng gần đây</h4>
      <div class="table-responsive rounded-4 shadow-sm overflow-hidden card-style" v-if="recentOrders.length">
        <table class="table align-middle modern-table mb-0">
          <thead>
            <tr>
              <th>Mã đơn</th>
              <th>Khách hàng</th>
              <th>Ngày đặt</th>
              <th>Tổng tiền</th>
              <th>Trạng thái</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in recentOrders" :key="order.maDonHang">
              <td class="fw-semibold text-primary">{{ order.maDonHang }}</td>
              <td class="text-muted">{{ order.tenNguoiMua || 'Khách hàng' }}</td>
              <td>{{ formatDate(order.ngayTao) }}</td>
              <td>{{ formatCurrency(order.tongTienSauGiam) }}</td>
              <td>
                <span :class="statusClass(order.trangThai)" class="badge rounded-pill px-3 py-2 fw-semibold small-text">
                  {{ getTrangThaiLabel(order.trangThai) }}
                </span>
              </td>
              <td><a href="#" class="text-primary fw-semibold" @click.prevent="viewOrderDetails(order.maDonHang)">Xem</a></td>
            </tr>
          </tbody>
        </table>
        <div class="px-3 py-2 text-end">
          <a href="#" class="text-primary fw-semibold" @click.prevent="showAllOrders">Tất cả đơn hàng →</a>
        </div>
      </div>
      <div v-else class="text-center p-3">Không có đơn hàng gần đây.</div>
    </div>

    <!-- Modal chi tiết đơn hàng -->
    <div v-if="selectedOrder" class="modal" tabindex="-1" style="display: block;">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Chi tiết đơn hàng #{{ selectedOrder.maDonHang }}</h5>
            <button type="button" class="btn-close" @click="selectedOrder = null"></button>
          </div>
          <div class="modal-body">
            <p><strong>Khách hàng:</strong> {{ selectedOrder.tenNguoiMua || 'Khách hàng' }}</p>
            <p><strong>Ngày đặt:</strong> {{ formatDate(selectedOrder.ngayTao) }}</p>
            <p><strong>Tổng tiền:</strong> {{ formatCurrency(selectedOrder.tongTienSauGiam) }}</p>
            <p><strong>Trạng thái:</strong> {{ getTrangThaiLabel(selectedOrder.trangThai) }}</p>
            <h6>Chi tiết sản phẩm:</h6>
            <ul v-if="orderDetails.length">
              <li v-for="detail in orderDetails" :key="detail.maChiTiet" class="list-group-item d-flex align-items-center">
                <img
                  v-if="detail.imageUrl"
                  :src="detail.imageUrl"
                  :alt="detail.tenSanPham || 'Sản phẩm không xác định'"
                  class="me-3 rounded-3"
                  style="width: 40px; height: 40px; object-fit: cover;"
                  @error="onImageError($event)"
                />
                <div>
                  {{ detail.tenSanPham || 'Đang tải...' }} - Số lượng: {{ detail.soLuong || 0 }}
                </div>
              </li>
            </ul>
            <p v-else>Không có chi tiết sản phẩm.</p>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="selectedOrder = null">Đóng</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Danh sách tất cả đơn hàng tháng qua -->
    <div v-if="showAllOrdersModal" class="modal" tabindex="-1" style="display: block;">
      <div class="modal-dialog modal-lg">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Tất cả đơn hàng tháng qua</h5>
            <button type="button" class="btn-close" @click="showAllOrdersModal = false"></button>
          </div>
          <div class="modal-body">
            <div class="table-responsive">
              <table class="table align-middle modern-table mb-0">
                <thead>
                  <tr>
                    <th>Mã đơn</th>
                    <th>Khách hàng</th>
                    <th>Ngày đặt</th>
                    <th>Tổng tiền</th>
                    <th>Trạng thái</th>
                    <th>Hành động</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="order in pastMonthOrders" :key="order.maDonHang">
                    <td class="fw-semibold text-primary">{{ order.maDonHang }}</td>
                    <td class="text-muted">{{ order.tenNguoiMua || 'Khách hàng' }}</td>
                    <td>{{ formatDate(order.ngayTao) }}</td>
                    <td>{{ formatCurrency(order.tongTienSauGiam) }}</td>
                    <td>
                      <span :class="statusClass(order.trangThai)" class="badge rounded-pill px-3 py-2 fw-semibold small-text">
                        {{ getTrangThaiLabel(order.trangThai) }}
                      </span>
                    </td>
                    <td><a href="#" class="text-primary fw-semibold" @click.prevent="viewOrderDetails(order.maDonHang)">Xem</a></td>
                  </tr>
                </tbody>
              </table>
            </div>
            <p class="mt-3"><strong>Tổng doanh thu tháng qua:</strong> {{ formatCurrency(monthlyRevenue) }}</p>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="showAllOrdersModal = false">Đóng</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Sản phẩm bán chạy & Hoạt động -->
    <div class="row g-4">
      <div class="col-lg-6">
        <div class="card shadow-sm p-3 rounded-4 no-border-item">
          <h5 class="fw-bold mb-3">Sản phẩm bán chạy</h5>
          <ul class="list-group list-group-flush">
            <li v-for="(product, idx) in topProducts" :key="idx" class="list-group-item d-flex align-items-center" v-if="topProducts.length">
              <img
                :src="productImages[product.maSanPham] || 'https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg'"
                :alt="product.tenSanPham"
                class="me-3 rounded-3"
                style="width: 40px; height: 40px; object-fit: cover;"
                @error="onImageError($event)"
              />
              <div class="flex-grow-1">
                <div class="fw-semibold">{{ product.tenSanPham }}</div>
                <small class="text-muted">Đã bán: {{ product.soLuongBan || 0 }}</small>
              </div>
              <span class="fw-bold text-primary">{{ formatCurrency(product.gia) }}</span>
            </li>
            <li v-else class="list-group-item text-center">Không có sản phẩm bán chạy.</li>
          </ul>
        </div>
      </div>

      <div class="col-lg-6">
        <div class="card shadow-sm p-3 rounded-4 no-border-item">
          <h5 class="fw-bold mb-3">Hoạt động gần đây</h5>
          <ul class="list-group list-group-flush">
            <li v-for="(activity, index) in recentActivities" :key="index" class="list-group-item d-flex align-items-center" v-if="recentActivities.length">
              <div
                class="rounded-circle d-flex justify-content-center align-items-center me-3"
                :style="`width: 36px; height: 36px; background-color: ${activity.color}; color: white;`"
              >
                <i :class="activity.icon"></i>
              </div>
              <div>
                <div class="fw-medium">{{ activity.title }}</div>
                <small class="text-muted">{{ activity.time }}</small>
              </div>
            </li>
            <li v-else class="list-group-item text-center">Không có hoạt động gần đây.</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const API_BASE_URL = 'http://localhost:8080/api/admin'
const API_BASE = import.meta.env.VITE_IMAGE_BASE_URL || 'http://localhost:8080'

const statsCards = ref([])
const recentOrders = ref([])
const topProducts = ref([])
const recentActivities = ref([])
const productImages = ref({})
const selectedOrder = ref(null)
const orderDetails = ref([])
const showAllOrdersModal = ref(false)
const pastMonthOrders = ref([])
const monthlyRevenue = ref(0)

const formatCurrency = (value) => {
  return value ? value.toLocaleString('vi-VN', { style: 'currency', currency: 'VND' }) : '0 ₫'
}

const formatDate = (dateString) => {
  if (!dateString) return 'N/A'
  const date = new Date(dateString)
  return date.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}

const statusClass = (status) => {
  switch (status) {
    case 'DaGiao': return 'bg-success text-white'
    case 'DangXuLy': return 'bg-warning text-dark'
    case 'DangGiao':
    case 'DangVanChuyen': return 'bg-info text-white'
    case 'DaHuy': return 'bg-danger text-white'
    default: return 'bg-secondary text-white'
  }
}


const viewOrderDetails = async (maDonHang) => {
  try {
    const response = await axios.get(`${API_BASE_URL}/don-hang/${maDonHang}/chi-tiet`)
    orderDetails.value = await Promise.all(response.data.map(async (detail) => {
      const product = await fetchProductDetails(detail.maSanPham)
      return {
        ...detail,
        tenSanPham: product?.tenSanPham || 'Đang tải...',
        imageUrl: await fetchProductImage(detail.maSanPham)
      }
    }))
    console.log('Order details:', orderDetails.value) // Debug dữ liệu
    selectedOrder.value = recentOrders.value.find(order => order.maDonHang === maDonHang)
  } catch (error) {
    console.error(`Error fetching details for order ${maDonHang}:`, error)
    orderDetails.value = []
  }
}

const fetchProductDetails = async (maSanPham) => {
  try {
    const response = await axios.get(`${API_BASE_URL}/san-pham/${maSanPham}`)
    return response.data
  } catch (error) {
    console.error(`Error fetching product details for maSanPham ${maSanPham}:`, error)
    return null
  }
}

const getTrangThaiLabel = (status) => {
  const map = {
    ChoXuLy: 'Chờ xử lý',
    ChoThanhToan: 'Chờ thanh toán',
    DangVanChuyen: 'Đang vận chuyển',
    DaGiao: 'Đã giao',
    DaHuy: 'Huỷ đơn',
    DangXuLy: 'Đang xử lý',
    DangGiao: 'Đang giao'
  }
  return map[status] || status
}


const fetchProductImage = async (maSanPham) => {
  try {
    const response = await axios.get(`${API_BASE_URL}/media-san-pham/chinh/${maSanPham}`)
    const duongDan = response.data?.duongDan || null
    return duongDan ? getImageSrc(duongDan) : 'https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg'
  } catch (error) {
    console.error(`Error fetching product image for maSanPham ${maSanPham}:`, error)
    return 'https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg'
  }
}

const showAllOrders = async () => {
  const now = new Date()
  const pastMonth = new Date(now.setMonth(now.getMonth() - 1))
  try {
    const response = await axios.get(`${API_BASE_URL}/don-hang`, {
      params: { fromDate: pastMonth.toISOString().split('T')[0], toDate: new Date().toISOString().split('T')[0] }
    })
    pastMonthOrders.value = response.data
    monthlyRevenue.value = pastMonthOrders.value.reduce((sum, order) => sum + (order.tongTienSauGiam|| 0), 0)
    showAllOrdersModal.value = true
  } catch (error) {
    console.error('Error fetching past month orders:', error)
    pastMonthOrders.value = []
    monthlyRevenue.value = 0
  }
}

const fetchOrderDetails = async (maDonHang) => {
  try {
    const response = await axios.get(`${API_BASE_URL}/don-hang/${maDonHang}/chi-tiet`)
    return response.data
  } catch (error) {
    console.error(`Error fetching details for order ${maDonHang}:`, error)
    return []
  }
}

const calculateSoldQuantities = async (orders) => {
  const soldQuantities = {}
  for (const order of orders) {
    if (order.trangThai === 'DaGiao') {
      const details = await fetchOrderDetails(order.maDonHang)
      details.forEach(detail => {
        soldQuantities[detail.maSanPham] = (soldQuantities[detail.maSanPham] || 0) + (detail.soLuong || 0)
      })
    }
  }
  return soldQuantities
}

const isSameLocalDay = (dateLike, ref = new Date()) => {
  const d1 = new Date(dateLike)
  const d2 = new Date(ref)
  return (
    d1.getFullYear() === d2.getFullYear() &&
    d1.getMonth() === d2.getMonth() &&
    d1.getDate() === d2.getDate()
  )
}



const fetchDashboardData = async () => {
  try {
    // Fetch products
    const productsResponse = await axios.get(`${API_BASE_URL}/san-pham`)
    let products = productsResponse.data

    // Fetch orders
    const ordersResponse = await axios.get(`${API_BASE_URL}/don-hang`)
    const orders = ordersResponse.data
    recentOrders.value = orders
      .sort((a, b) => new Date(b.ngayTao) - new Date(a.ngayTao))
      .slice(0, 3)

    // Lấy các đơn trong ngày (theo giờ máy client)
    const ordersToday = orders.filter(o => isSameLocalDay(o.ngayTao))

    // Doanh thu hôm nay: chỉ tính đơn ĐÃ GIAO trong ngày
    const revenueToday = orders
      .filter(o => isSameLocalDay(o.ngayCapNhat))
      .filter(o => o.trangThai === 'DaGiao')
      .reduce((sum, o) => sum + (o.tongTienSauGiam || 0), 0)

    


    // Preload images
    const imagePromises = products.map(product => fetchMainImage(product.maSanPham))
    await Promise.all(imagePromises)

    // Calculate sold quantities from order details for "DaGiao"
    const soldQuantities = await calculateSoldQuantities(orders)

    // Update products with sold quantities
    products = products.map(product => ({
      ...product,
      soLuongBan: soldQuantities[product.maSanPham] || 0
    }))

    // Sort top products by sold quantity
    topProducts.value = products
      .sort((a, b) => b.soLuongBan - a.soLuongBan)
      .slice(0, 3)

      const res = await axios.get(`${API_BASE_URL}/taikhoan/new-today`)
const newUsersToday = res.data.count
    // Calculate stats
    statsCards.value = [
      {
        title: 'Tổng sản phẩm',
        value: products.length,
        icon: 'fas fa-box text-primary',
        iconContainer:
          'rounded-circle bg-primary bg-opacity-10 d-flex align-items-center justify-content-center mx-auto mb-2'
      },
      {
        title: 'Đơn hàng hôm nay',
        value: ordersToday.length,
        icon: 'fas fa-shopping-bag text-success',
        iconContainer:
          'rounded-circle bg-success bg-opacity-10 d-flex align-items-center justify-content-center mx-auto mb-2'
      },
      {
        title: 'Doanh thu hôm nay',
        value: formatCurrency(revenueToday),
        icon: 'fas fa-sack-dollar text-warning',
        iconContainer:
          'rounded-circle bg-warning bg-opacity-10 d-flex align-items-center justify-content-center mx-auto mb-2'
      },
      {
        title: 'Người dùng mới hôm nay',
        value: newUsersToday,
        icon: 'fas fa-user-plus text-info',
        iconContainer:
          'rounded-circle bg-info bg-opacity-10 d-flex align-items-center justify-content-center mx-auto mb-2'
      }
    ]


    // Generate recent activities
    recentActivities.value = orders
      .sort((a, b) => new Date(b.ngayTao) - new Date(a.ngayTao))
      .slice(0, 3)
      .map(order => ({
        title: `Đơn hàng ${order.maDonHang} - ${getTrangThaiLabel(order.trangThai)}`,
        time: formatDate(order.ngayTao),
        icon: order.trangThai === 'DaGiao' ? 'fas fa-check' :
              order.trangThai === 'Đang giao' ? 'fas fa-truck' :
              'fas fa-hourglass',
        color: order.trangThai === 'DaGiao' ? '#d1fae5' :
               order.trangThai === 'Đang giao' ? '#e0f2fe' : '#fef3c7'
      }))
  } catch (error) {
    console.error('Error fetching dashboard data:', error)
  }
}

const fetchMainImage = async (maSanPham) => {
  if (productImages.value[maSanPham]) return productImages.value[maSanPham]
  try {
    const response = await axios.get(`${API_BASE_URL}/media-san-pham/chinh/${maSanPham}`)
    const duongDan = response.data?.duongDan || null
    productImages.value[maSanPham] = duongDan ? getImageSrc(duongDan) : 'https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg'
    return productImages.value[maSanPham]
  } catch (error) {
    console.error(`Error fetching main image for maSanPham ${maSanPham}:`, error)
    productImages.value[maSanPham] = 'https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg'
    return productImages.value[maSanPham]
  }
}

const getImageSrc = (mainImage) => {
  if (!mainImage) {
    return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg"
  }
  const isLink = mainImage.startsWith("http") || mainImage.startsWith("//")
  if (isLink) {
    return mainImage
  }
  return `${API_BASE}/${mainImage}`
}

const onImageError = (event) => {
  event.target.src = "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg"
}

onMounted(() => {
  fetchDashboardData()
})
</script>

<style scoped>
a {
  text-decoration: none !important;
}
.hover-card {
  transition: all 0.3s ease;
  border-radius: 12px;
}
.hover-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
}
.stat-card {
  border-radius: 16px;
  background: linear-gradient(135deg, #ffffff, #f9fafe);
}
.modern-table thead {
  background: linear-gradient(135deg, #f7fafc 0%, #edf2f7 100%);
  border: none;
}
.modern-table thead th {
  border: none;
  padding: 1rem;
  font-weight: 600;
  color: #2d3748;
}
.modern-table tbody td {
  border: none;
  padding: 0.9rem 1rem;
}
.modern-table tbody tr {
  transition: all 0.2s ease;
  border-bottom: 1px solid #e9ecef;
}
.modern-table tbody tr:hover {
  background: #f8f9fa;
}
.modern-table tbody tr:last-child {
  border-bottom: none;
}
.list-group-item {
  border: none !important;
  border-bottom: 1px solid #cccccd7e !important;
}
.list-group-item:last-child {
  border-bottom: none !important;
}
.no-border-item {
  border: none !important;
}
.modal {
  background: rgba(0, 0, 0, 0.5);
}
</style>