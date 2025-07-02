<template>
  <div class="container-fluid mt-4">
    <div class="row justify-content-center">
      <div class="col-12 col-xl-11">
        <div class="main-card">
          <div class="card-header text-center">
            <h1 class="title mb-2">
              <i class="fas fa-shopping-cart me-3"></i>Quản Lý Đơn Hàng
            </h1>
            <p class="header-subtitle">Hệ thống quản lý thông tin đơn hàng</p>
          </div>

          <!-- Bộ lọc -->
          <div class="row mb-4">
            <div class="col-md-3">
              <div class="card p-3 bg-white rounded-lg shadow-sm hover-lift">
                <label class="form-label fw-bold">
                  <i class="fas fa-info-circle me-2"></i>Trạng thái
                </label>
                <select v-model="filterTrangThai" class="form-select modern-select" @change="fetchDonHangList">
                  <option value="">Tất cả</option>
                  <option v-for="status in trangThaiOptions" :key="status" :value="status">{{ status }}</option>
                </select>
              </div>
            </div>
            <div class="col-md-3">
              <div class="card p-3 bg-white rounded-lg shadow-sm hover-lift">
                <label class="form-label fw-bold">
                  <i class="fas fa-user me-2"></i>Tên người tạo
                </label>
                <input v-model="filterTenNguoiTao" type="text" class="form-control modern-input" @input="fetchDonHangList" placeholder="Nhập tên người tạo..." />
              </div>
            </div>
            <div class="col-md-3">
              <div class="card p-3 bg-white rounded-lg shadow-sm hover-lift">
                <label class="form-label fw-bold">
                  <i class="fas fa-calendar-alt me-2"></i>Ngày tạo
                </label>
                <input v-model="filterNgayTao" type="date" class="form-control modern-input" @change="fetchDonHangList" />
              </div>
            </div>
            <div class="col-md-3">
              <div class="card p-3 bg-white rounded-lg shadow-sm hover-lift">
                <label class="form-label fw-bold">
                  <i class="fas fa-money-bill-wave me-2"></i>Khoảng giá (Tổng VNĐ)
                </label>
                <select v-model="filterGiaRange" class="form-select modern-select" @change="fetchDonHangList">
                  <option value="">Tất cả</option>
                  <option v-for="range in priceRanges" :key="range.value" :value="range.value">{{ range.label }}</option>
                </select>
              </div>
            </div>
          </div>

          <!-- Danh sách đơn hàng -->
          <div class="content-section">
            <div class="section-header d-flex justify-content-between align-items-center">
              <h5 class="section-title">
                <i class="fas fa-list me-2"></i>Danh Sách Đơn Hàng
              </h5>
            </div>
            <div class="table-container">
              <div class="table-responsive">
                <table class="table table-hover modern-table">
                  <thead>
                    <tr>
                      <th><i class="fas fa-key me-2"></i>Mã Đơn Hàng</th>
                      <th><i class="fas fa-calendar-alt me-2"></i>Ngày Tạo</th>
                      <th><i class="fas fa-user me-2"></i>Người Tạo</th>
                      <th><i class="fas fa-info-circle me-2"></i>Trạng Thái</th>
                      <th><i class="fas fa-money-bill-wave me-2"></i>Tổng Giá Trị (VNĐ)</th>
                      <th><i class="fas fa-cog me-2"></i>Hành Động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="donHang in donHangList" :key="donHang.maDonHang" class="table-row align-middle">
                      <td>{{ donHang.maDonHang }}</td>
                      <td>{{ donHang.ngayTao }}</td>
                      <td>{{ donHang.tenNguoiTao || 'Chưa có tên' }}</td>
                      <td>
                        <select v-model="donHang.trangThai" class="form-select modern-select" @change="updateTrangThai(donHang.maDonHang, donHang.trangThai)">
                          <option v-for="status in trangThaiOptions" :key="status" :value="status">{{ status }}</option>
                        </select>
                      </td>
                      <td>{{ donHang.tongGiaTri.toLocaleString('vi-VN') }}</td>
                      <td>
                        <button @click="showChiTiet(donHang.maDonHang)" class="btn btn-info modern-btn btn-sm me-2">
                          <i class="fas fa-eye me-2"></i>Xem chi tiết
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
                <p v-if="donHangList.length === 0" class="text-muted text-center py-3">Không có đơn hàng nào.</p>
              </div>
            </div>
          </div>

          <!-- Modal Chi Tiết Đơn Hàng -->
          <div v-if="showModal" class="modal fade show d-block" tabindex="-1" @click.self="closeModal">
            <div class="modal-overlay"></div>
            <div class="modal-dialog modal-xl modal-dialog-centered">
              <div class="modal-content modern-modal">
                <div class="modal-header bg-primary text-white">
                  <h5 class="modal-title">Chi Tiết Đơn Hàng: {{ selectedMaDonHang }}</h5>
                  <button type="button" class="btn-close btn-close-white" @click="closeModal"></button>
                </div>
                <div class="modal-body">
                  <div class="d-flex justify-content-end mb-3">
                    <button @click="openAddChiTietModal" class="btn btn-success modern-btn btn-sm">Thêm chi tiết</button>
                  </div>
                  <div class="card p-3 bg-white rounded-lg shadow-sm">
                    <div class="table-container">
                      <table class="table table-hover modern-table">
                        <thead>
                          <tr>
                            <th class="col-image"><i class="fas fa-image me-2"></i>Hình ảnh</th>
                            <th class="col-product-name"><i class="fas fa-tag me-2"></i>Tên Sản Phẩm</th>
                            <th class="col-quantity"><i class="fas fa-sort-numeric-up me-2"></i>Số Lượng</th>
                            <th class="col-price"><i class="fas fa-money-bill-wave me-2"></i>Giá Sản Phẩm</th>
                            <th class="col-total"><i class="fas fa-calculator me-2"></i>Thành tiền</th>
                            <th class="col-action"><i class="fas fa-cog me-2"></i>Hành Động</th>
                          </tr>
                        </thead>
                        <tbody>
                          <tr v-for="chiTiet in chiTietList" :key="chiTiet.maChiTiet" class="table-row align-middle">
                            <td>
                              <img :src="chiTiet.mediaChinhUrl" alt="Hình ảnh sản phẩm" style="width: 60px; height: 60px; object-fit: cover;" class="rounded shadow-sm" />
                              <span v-if="!chiTiet.mediaChinhUrl" class="text-danger">Không có ảnh</span>
                            </td>
                            <td>{{ chiTiet.tenSanPham || 'Chưa có tên' }}</td>
                            <td>{{ chiTiet.soLuong }}</td>
                            <td>{{ chiTiet.giaSanPham.toLocaleString('vi-VN') }} VNĐ</td>
                            <td>{{ chiTiet.giaBan.toLocaleString('vi-VN') }} VNĐ</td>
                            <td>
                              <button @click="openEditChiTietModal(chiTiet.maChiTiet)" class="btn btn-warning modern-btn btn-sm action-btn">
                                <i class="fas fa-edit me-2"></i>Sửa số lượng
                              </button>
                              <button @click="confirmDeleteChiTiet(chiTiet.maChiTiet)" class="btn btn-danger modern-btn btn-sm action-btn">
                                <i class="fas fa-trash me-2"></i>Xóa
                              </button>
                            </td>
                          </tr>
                        </tbody>
                      </table>
                      <p v-if="chiTietList.length === 0" class="text-muted text-center py-3">Không có chi tiết đơn hàng.</p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Modal Thêm Chi Tiết -->
          <div v-if="showAddModal" class="modal fade show d-block" tabindex="-1" @click.self="closeAddModal">
            <div class="modal-overlay"></div>
            <div class="modal-dialog modal-xl modal-dialog-centered">
              <div class="modal-content modern-modal">
                <div class="modal-header bg-success text-white">
                  <h5 class="modal-title">Thêm Chi Tiết Đơn Hàng (Số sản phẩm: {{ filteredProductList.length }})</h5>
                  <button type="button" class="btn-close btn-close-white" @click="closeAddModal"></button>
                </div>
                <div class="modal-body">
                  <!-- Bộ lọc sản phẩm -->
                  <div class="row mb-4">
                    <div class="col-md-3">
                      <div class="card p-2 bg-white rounded-lg shadow-sm hover-lift">
                        <label class="form-label fw-bold">
                          <i class="fas fa-tag me-2"></i>Tên sản phẩm
                        </label>
                        <input v-model="filterProductName" type="text" class="form-control modern-input" @input="filterProducts" placeholder="Nhập tên..." />
                      </div>
                    </div>
                    <div class="col-md-3">
                      <div class="card p-2 bg-white rounded-lg shadow-sm hover-lift">
                        <label class="form-label fw-bold">
                          <i class="fas fa-money-bill-wave me-2"></i>Khoảng giá
                        </label>
                        <select v-model="filterProductPriceRange" class="form-select modern-select" @change="filterProducts">
                          <option value="">Tất cả</option>
                          <option v-for="range in priceRanges" :key="range.value" :value="range.value">{{ range.label }}</option>
                        </select>
                      </div>
                    </div>
                    <div class="col-md-3">
                      <div class="card p-2 bg-white rounded-lg shadow-sm hover-lift">
                        <label class="form-label fw-bold">
                          <i class="fas fa-list me-2"></i>Danh mục
                        </label>
                        <select v-model="filterProductCategory" class="form-select modern-select" @change="filterProducts">
                          <option value="">Tất cả</option>
                          <option v-for="category in categories" :key="category.maDanhMuc" :value="category.tenDanhMuc">{{ category.tenDanhMuc }}</option>
                        </select>
                      </div>
                    </div>
                    <div class="col-md-3">
                      <div class="card p-2 bg-white rounded-lg shadow-sm hover-lift">
                        <label class="form-label fw-bold">
                          <i class="fas fa-shield-alt me-2"></i>Thương hiệu
                        </label>
                        <select v-model="filterProductBrand" class="form-select modern-select" @change="filterProducts">
                          <option value="">Tất cả</option>
                          <option v-for="brand in brands" :key="brand.maThuongHieu" :value="brand.tenThuongHieu">{{ brand.tenThuongHieu }}</option>
                        </select>
                      </div>
                    </div>
                  </div>

                  <div v-if="!chiTietForm.maSanPham" class="mb-4">
                    <label class="form-label fw-bold">Chọn sản phẩm</label>
                    <div class="card p-3 bg-white rounded-lg shadow-sm">
                      <table class="table table-hover modern-table product-table">
                        <thead>
                          <tr>
                            <th><i class="fas fa-image me-2"></i>Hình ảnh</th>
                            <th><i class="fas fa-tag me-2"></i>Tên Sản Phẩm</th>
                            <th><i class="fas fa-money-bill-wave me-2"></i>Giá</th>
                            <th><i class="fas fa-percent me-2"></i>Giá Khuyến Mãi</th>
                            <th><i class="fas fa-list me-2"></i>Danh mục</th>
                            <th><i class="fas fa-shield-alt me-2"></i>Thương hiệu</th>
                          </tr>
                        </thead>
                        <tbody>
                          <tr v-for="product in filteredProductList" :key="product.maSanPham" @click="selectProduct(product)" class="cursor-pointer hover-row">
                            <td>
                              <img :src="product.mediaChinhUrl" alt="Hình ảnh sản phẩm" style="width: 60px; height: 60px; object-fit: cover;" class="rounded shadow-sm" />
                              <span v-if="!product.mediaChinhUrl" class="text-danger">Không có ảnh</span>
                            </td>
                            <td>{{ product.tenSanPham }}</td>
                            <td>{{ product.gia ? product.gia.toLocaleString('vi-VN') + ' VNĐ' : 'N/A' }}</td>
                            <td>{{ product.giaKhuyenMai ? product.giaKhuyenMai.toLocaleString('vi-VN') + ' VNĐ' : 'N/A' }}</td>
                            <td>{{ product.category || 'Chưa có' }}</td>
                            <td>{{ product.brand || 'Chưa có' }}</td>
                          </tr>
                        </tbody>
                      </table>
                      <p v-if="filteredProductList.length === 0" class="text-muted text-center py-3">Không có sản phẩm nào để thêm.</p>
                    </div>
                  </div>
                  <div v-if="chiTietForm.maSanPham" class="text-center">
                    <div class="row justify-content-center">
                      <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Hình ảnh</label>
                        <img :src="chiTietForm.mediaChinhUrl" alt="Hình ảnh sản phẩm" style="width: 150px; height: 150px; object-fit: cover;" class="img-thumbnail mx-auto d-block shadow-sm" />
                      </div>
                      <div class="col-md-8">
                        <div class="row">
                          <div class="col-md-6 mb-3">
                            <label class="form-label fw-bold">Mã Sản Phẩm</label>
                            <p class="text-muted fw-bold">{{ chiTietForm.maSanPham }}</p>
                          </div>
                          <div class="col-md-6 mb-3">
                            <label class="form-label fw-bold">Tên Sản Phẩm</label>
                            <p class="text-muted fw-bold">{{ chiTietForm.tenSanPham }}</p>
                          </div>
                          <div class="col-md-6 mb-3">
                            <label class="form-label fw-bold">Giá Sản Phẩm</label>
                            <p class="text-muted fw-bold">{{ chiTietForm.giaSanPham.toLocaleString('vi-VN') }} VNĐ</p>
                          </div>
                          <div class="col-md-6 mb-3">
                            <label class="form-label fw-bold">Số Lượng</label>
                            <div class="input-group w-100 border rounded p-2 bg-white shadow-sm">
                              <button type="button" class="btn btn-outline-primary hover-scale" @click="decreaseQuantity">-</button>
                              <span class="flex-grow-1 text-center fw-bold">{{ chiTietForm.soLuong }}</span>
                              <button type="button" class="btn btn-outline-primary hover-scale" @click="increaseQuantity">+</button>
                            </div>
                          </div>
                          <div class="col-12 mb-4">
                            <label class="form-label fw-bold">Thành tiền</label>
                            <p class="text-muted fw-bold">{{ chiTietForm.giaBan.toLocaleString('vi-VN') }} VNĐ</p>
                          </div>
                          <div class="col-12 d-flex justify-content-center gap-2">
                            <button @click="createChiTietDonHang" class="btn btn-primary modern-btn">Lưu</button>
                            <button type="button" class="btn btn-secondary modern-btn" @click="resetForm">Hủy</button>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Modal Sửa Số Lượng -->
          <div v-if="showEditModal" class="modal fade show d-block" tabindex="-1" @click.self="closeEditModal">
            <div class="modal-overlay"></div>
            <div class="modal-dialog modal-dialog-centered">
              <div class="modal-content modern-modal">
                <div class="modal-header bg-warning text-white">
                  <h5 class="modal-title">Sửa Số Lượng - {{ chiTietForm.tenSanPham }}</h5>
                  <button type="button" class="btn-close btn-close-white" @click="closeEditModal"></button>
                </div>
                <div class="modal-body">
                  <form @submit.prevent="updateChiTietDonHang">
                    <div class="row">
                      <div class="col-md-6 mb-3">
                        <label class="form-label fw-bold">Mã Sản Phẩm</label>
                        <p class="text-muted fw-bold">{{ chiTietForm.maSanPham }}</p>
                      </div>
                      <div class="col-md-6 mb-3">
                        <label class="form-label fw-bold">Tên Sản Phẩm</label>
                        <p class="text-muted fw-bold">{{ chiTietForm.tenSanPham }}</p>
                      </div>
                      <div class="col-md-6 mb-3">
                        <label class="form-label fw-bold">Giá Sản Phẩm</label>
                        <p class="text-muted fw-bold">{{ chiTietForm.giaSanPham.toLocaleString('vi-VN') }} VNĐ</p>
                      </div>
                      <div class="col-md-6 mb-3">
                        <label class="form-label fw-bold">Số Lượng</label>
                        <input v-model.number="chiTietForm.soLuong" type="number" class="form-control modern-input" required min="1" @change="updateGiaBan" />
                      </div>
                      <div class="col-12 mb-3">
                        <label class="form-label fw-bold">Thành tiền</label>
                        <p class="text-muted fw-bold">{{ chiTietForm.giaBan.toLocaleString('vi-VN') }} VNĐ</p>
                      </div>
                    </div>
                    <div class="d-flex justify-content-end">
                      <button type="submit" class="btn btn-primary modern-btn">Cập nhật</button>
                    </div>
                  </form>
                </div>
              </div>
            </div>
          </div>

          <!-- Modal Xác Nhận Xóa -->
          <div v-if="showDeleteModal" class="modal fade show d-block" tabindex="-1" @click.self="closeDeleteModal">
            <div class="modal-overlay"></div>
            <div class="modal-dialog modal-dialog-centered">
              <div class="modal-content modern-modal">
                <div class="modal-header bg-danger text-white">
                  <h5 class="modal-title">Xác Nhận Xóa</h5>
                  <button type="button" class="btn-close btn-close-white" @click="closeDeleteModal"></button>
                </div>
                <div class="modal-body text-center">
                  <p>Bạn có chắc muốn xóa chi tiết này?</p>
                </div>
                <div class="modal-footer">
                  <button type="button" class="btn btn-secondary modern-btn" @click="closeDeleteModal">Hủy</button>
                  <button type="button" class="btn btn-danger modern-btn" @click="deleteChiTietConfirmed">Xác Nhận</button>
                </div>
              </div>
            </div>
          </div>

          <!-- Thông báo tùy chỉnh -->
          <div v-if="showNotification" class="custom-notification">
            {{ notificationMessage }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      donHangList: [],
      chiTietList: [],
      productList: [],
      filteredProductList: [],
      categories: [],
      brands: [],
      filterTrangThai: '',
      filterTenNguoiTao: '',
      filterNgayTao: '',
      filterGiaRange: '',
      filterProductName: '',
      filterProductPriceRange: '',
      filterProductCategory: '',
      filterProductBrand: '',
      searchProduct: '',
      selectedMaDonHang: '',
      showModal: false,
      showAddModal: false,
      showEditModal: false,
      showDeleteModal: false,
      showNotification: false,
      notificationMessage: '',
      chiTietForm: {
        maSanPham: '',
        tenSanPham: '',
        giaSanPham: 0,
        soLuong: 1,
        giaBan: 0,
        mediaChinhUrl: '',
        maChiTiet: ''
      },
      trangThaiOptions: ['Chờ xử lý', 'Chờ thanh toán', 'Đang vận chuyển', 'Đã giao', 'Hủy bỏ'],
      priceRanges: [
        { value: '0-99000', label: '0 - 99,000 VND' },
        { value: '100000-199000', label: '100,000 - 199,000 VND' },
        { value: '200000-299000', label: '200,000 - 299,000 VND' },
        { value: '300000-399000', label: '300,000 - 399,000 VND' },
        { value: '400000+', label: '400,000 VND trở lên' }
      ],
      baseUrl: 'http://localhost:8080',
      apiUrl: 'http://localhost:8080/api/admin'
    };
  },
  watch: {
    'chiTietForm.soLuong': {
      handler(newValue) {
        if (this.showEditModal || this.showAddModal) {
          this.updateGiaBan();
        }
      },
      immediate: true
    }
  },
  mounted() {
    this.fetchDonHangList();
    this.fetchCategories();
    this.fetchBrands();
  },
  methods: {
    async fetchDonHangList() {
      try {
        const params = {};
        if (this.filterTrangThai) params.trangThai = this.filterTrangThai;
        if (this.filterTenNguoiTao) params.tenNguoiTao = this.filterTenNguoiTao.trim();
        if (this.filterNgayTao) params.ngayTao = this.filterNgayTao;
        if (this.filterGiaRange) {
          const [min, max] = this.filterGiaRange.split('-');
          if (min) params.giaTu = parseInt(min);
          if (max) params.giaDen = max === '+' ? Infinity : parseInt(max);
        }
        const response = await axios.get(`${this.apiUrl}/don-hang`, { params });
        this.donHangList = await Promise.all(response.data.map(async (donHang) => {
          if (donHang.nguoiTao) {
            const taiKhoan = await this.fetchTaiKhoanInfo(donHang.nguoiTao);
            const chiTietResponse = await axios.get(`${this.apiUrl}/don-hang/${donHang.maDonHang}/chi-tiet`);
            // Loại bỏ trùng lặp dựa trên maChiTiet
            const uniqueChiTiet = Array.from(new Map(chiTietResponse.data.map(item => [item.maChiTiet, item])).values());
            const tongGiaTri = uniqueChiTiet.reduce((sum, item) => sum + item.giaBan, 0); // Cộng trực tiếp giaBan (thành tiền)
            console.log(`Mã đơn hàng: ${donHang.maDonHang}, Số chi tiết duy nhất: ${uniqueChiTiet.length}, Chi tiết:`, uniqueChiTiet);
            console.log(`Tổng giá trị tính được: ${tongGiaTri.toLocaleString('vi-VN')} VNĐ`);
            return { ...donHang, tenNguoiTao: taiKhoan.hoTen || 'Chưa có tên', tongGiaTri };
          }
          return donHang;
        }));
        this.donHangList = this.donHangList.filter(donHang => {
          const matchesTenNguoiTao = !this.filterTenNguoiTao || 
            (donHang.tenNguoiTao && donHang.tenNguoiTao.toLowerCase().includes(this.filterTenNguoiTao.toLowerCase()));
          const matchesNgayTao = !this.filterNgayTao || 
            (donHang.ngayTao && donHang.ngayTao.startsWith(this.filterNgayTao));
          const matchesGiaRange = !this.filterGiaRange || {
            '0-99000': donHang.tongGiaTri >= 0 && donHang.tongGiaTri <= 99000,
            '100000-199000': donHang.tongGiaTri >= 100000 && donHang.tongGiaTri <= 199000,
            '200000-299000': donHang.tongGiaTri >= 200000 && donHang.tongGiaTri <= 299000,
            '300000-399000': donHang.tongGiaTri >= 300000 && donHang.tongGiaTri <= 399000,
            '400000+': donHang.tongGiaTri >= 400000
          }[this.filterGiaRange.split('-')[0]] || false;
          return matchesTenNguoiTao && matchesNgayTao && matchesGiaRange;
        });
      } catch (error) {
        console.error('Lỗi khi tải danh sách đơn hàng:', error);
        this.showNotification('Đã xảy ra lỗi khi tải danh sách đơn hàng.');
      }
    },
    async fetchTaiKhoanInfo(maTaiKhoan) {
      try {
        const response = await axios.get(`${this.apiUrl}/taikhoan/${maTaiKhoan}`);
        return response.data || { hoTen: 'Chưa có tên' };
      } catch (error) {
        console.error('Lỗi khi tải thông tin tài khoản:', error);
        return { hoTen: 'Chưa có tên' };
      }
    },
    async showChiTiet(maDonHang) {
      this.selectedMaDonHang = maDonHang;
      try {
        const response = await axios.get(`${this.apiUrl}/don-hang/${maDonHang}/chi-tiet`);
        if (!response.data || response.data.length === 0) {
          this.chiTietList = [];
          this.showModal = true;
          return;
        }
        // Loại bỏ trùng lặp dựa trên maChiTiet
        const uniqueChiTiet = Array.from(new Map(response.data.map(item => [item.maChiTiet, item])).values());
        this.chiTietList = await Promise.all(uniqueChiTiet.map(async (item) => {
          const sanPham = await this.fetchSanPhamInfo(item.maSanPham);
          const mediaChinhUrl = await this.fetchMediaChinhUrl(item.maSanPham);
          return {
            ...item,
            tenSanPham: sanPham.tenSanPham || 'Chưa có tên',
            giaSanPham: sanPham.gia || item.giaBan || 0, // Giá sản phẩm gốc
            mediaChinhUrl: mediaChinhUrl || ''
          };
        }));
        console.log(`Chi tiết đơn hàng ${maDonHang}:`, this.chiTietList);
        this.showModal = true;
      } catch (error) {
        console.error('Lỗi khi tải chi tiết đơn hàng:', error);
        this.showNotification('Đã xảy ra lỗi khi tải chi tiết đơn hàng.');
      }
    },
    closeModal() {
      this.showModal = false;
      this.chiTietList = [];
    },
    async fetchSanPhamInfo(maSanPham) {
      try {
        const response = await axios.get(`${this.apiUrl}/san-pham/${maSanPham}`);
        const category = this.categories.find(c => c.maDanhMuc === response.data.maDanhMuc)?.tenDanhMuc || 'Chưa có';
        const brand = this.brands.find(b => b.maThuongHieu === response.data.maThuongHieu)?.tenThuongHieu || 'Chưa có';
        return {
          tenSanPham: response.data.tenSanPham,
          gia: response.data.gia || 0,
          giaKhuyenMai: response.data.giaKhuyenMai || null,
          category,
          brand
        };
      } catch (error) {
        console.error('Lỗi khi tải thông tin sản phẩm:', error);
        return { tenSanPham: 'Chưa có tên', gia: 0, giaKhuyenMai: null, category: 'Chưa có', brand: 'Chưa có' };
      }
    },
    async fetchMediaChinhUrl(maSanPham) {
      try {
        const response = await axios.get(`${this.apiUrl}/media-san-pham/chinh/${maSanPham}`);
        console.log('Media response:', response.data);
        return response.data.duongDan ? `${this.baseUrl}${response.data.duongDan}` : '';
      } catch (error) {
        console.error('Lỗi khi tải media chính:', error);
        return '';
      }
    },
    async fetchCategories() {
      try {
        const response = await axios.get(`${this.apiUrl}/danh-muc`);
        this.categories = response.data;
      } catch (error) {
        console.error('Lỗi khi tải danh mục:', error);
        this.categories = [];
      }
    },
    async fetchBrands() {
      try {
        const response = await axios.get(`${this.apiUrl}/thuong-hieu`);
        this.brands = response.data;
      } catch (error) {
        console.error('Lỗi khi tải thương hiệu:', error);
        this.brands = [];
      }
    },
    async fetchProductList() {
      try {
        const params = { tenSanPham: this.searchProduct };
        const response = await axios.get(`${this.apiUrl}/san-pham`, { params });
        this.productList = await Promise.all(response.data.map(async (product) => {
          const mediaChinhUrl = await this.fetchMediaChinhUrl(product.maSanPham);
          return { ...product, mediaChinhUrl };
        }));
        this.filterProducts();
      } catch (error) {
        console.error('Lỗi khi tải danh sách sản phẩm:', error);
        this.productList = [];
        this.filteredProductList = [];
      }
    },
    filterProducts() {
      let list = [...this.productList];
      const existingProductIds = this.chiTietList.map(item => item.maSanPham);
      list = list.filter(product => !existingProductIds.includes(product.maSanPham));

      if (this.filterProductName) {
        list = list.filter(product => product.tenSanPham.toLowerCase().includes(this.filterProductName.toLowerCase()));
      }
      if (this.filterProductPriceRange) {
        const [min, max] = this.filterProductPriceRange.split('-');
        const gia = product => product.giaKhuyenMai || product.gia || 0;
        list = list.filter(product => {
          const price = gia(product);
          return (!min || price >= parseInt(min)) && (!max || max === '+' || price <= parseInt(max));
        });
      }
      if (this.filterProductCategory) {
        list = list.filter(product => product.category === this.filterProductCategory);
      }
      if (this.filterProductBrand) {
        list = list.filter(product => product.brand === this.filterProductBrand);
      }
      this.filteredProductList = list;
    },
    selectProduct(product) {
      this.chiTietForm.maSanPham = product.maSanPham;
      this.chiTietForm.tenSanPham = product.tenSanPham;
      this.chiTietForm.giaSanPham = product.giaKhuyenMai || product.gia || 0;
      this.chiTietForm.mediaChinhUrl = product.mediaChinhUrl || '';
      this.chiTietForm.giaBan = this.chiTietForm.giaSanPham * this.chiTietForm.soLuong; // Tính thành tiền ban đầu
      this.$forceUpdate();
    },
    increaseQuantity() {
      this.chiTietForm.soLuong++;
      this.updateGiaBan();
    },
    decreaseQuantity() {
      if (this.chiTietForm.soLuong > 1) {
        this.chiTietForm.soLuong--;
        this.updateGiaBan();
      }
    },
    updateGiaBan() {
      this.chiTietForm.giaBan = (this.chiTietForm.giaSanPham || 0) * this.chiTietForm.soLuong;
    },
    resetForm() {
      this.chiTietForm = { maSanPham: '', tenSanPham: '', giaSanPham: 0, soLuong: 1, giaBan: 0, mediaChinhUrl: '', maChiTiet: '' };
      this.fetchProductList();
    },
    openAddChiTietModal() {
      this.chiTietForm = { maSanPham: '', tenSanPham: '', giaSanPham: 0, soLuong: 1, giaBan: 0, mediaChinhUrl: '', maChiTiet: '' };
      this.filterProductName = '';
      this.filterProductPriceRange = '';
      this.filterProductCategory = '';
      this.filterProductBrand = '';
      this.fetchProductList();
      this.showAddModal = true;
    },
    closeAddModal() {
      this.showAddModal = false;
      this.productList = [];
      this.filteredProductList = [];
    },
    async createChiTietDonHang() {
      if (!this.selectedMaDonHang || !this.chiTietForm.maSanPham || !this.chiTietForm.soLuong) {
        this.showNotification('Vui lòng chọn sản phẩm và nhập số lượng!');
        return;
      }
      try {
        const dataToSend = {
          maSanPham: this.chiTietForm.maSanPham,
          soLuong: this.chiTietForm.soLuong,
          giaBan: this.chiTietForm.giaBan // Gửi thành tiền đã tính
        };
        await axios.post(`${this.apiUrl}/don-hang/${this.selectedMaDonHang}/chi-tiet`, dataToSend);
        this.closeAddModal();
        this.showChiTiet(this.selectedMaDonHang);
        this.fetchDonHangList();
        this.showNotification('Thêm chi tiết đơn hàng thành công!');
      } catch (error) {
        console.error('Lỗi khi thêm chi tiết:', error);
        this.showNotification('Đã xảy ra lỗi khi thêm chi tiết đơn hàng.');
      }
    },
    openEditChiTietModal(maChiTiet) {
      const chiTiet = this.chiTietList.find(item => item.maChiTiet === maChiTiet);
      this.chiTietForm = {
        maChiTiet: maChiTiet,
        maSanPham: chiTiet.maSanPham,
        tenSanPham: chiTiet.tenSanPham,
        giaSanPham: chiTiet.giaSanPham,
        soLuong: chiTiet.soLuong,
        giaBan: chiTiet.giaBan, // Lấy giaBan từ API (thành tiền)
        mediaChinhUrl: chiTiet.mediaChinhUrl
      };
      this.showEditModal = true;
    },
    closeEditModal() {
      this.showEditModal = false;
    },
    async updateChiTietDonHang() {
      try {
        const dataToSend = {
          soLuong: this.chiTietForm.soLuong,
          giaBan: this.chiTietForm.giaBan // Gửi thành tiền đã cập nhật
        };
        await axios.put(`${this.apiUrl}/don-hang/chi-tiet/${this.chiTietForm.maChiTiet}`, dataToSend);
        this.closeEditModal();
        this.showChiTiet(this.selectedMaDonHang);
        this.fetchDonHangList();
        this.showNotification('Cập nhật chi tiết đơn hàng thành công!');
      } catch (error) {
        console.error('Lỗi khi sửa chi tiết:', error);
        this.showNotification('Đã xảy ra lỗi khi sửa chi tiết đơn hàng.');
      }
    },
    confirmDeleteChiTiet(maChiTiet) {
      this.chiTietForm.maChiTiet = maChiTiet;
      this.showDeleteModal = true;
    },
    closeDeleteModal() {
      this.showDeleteModal = false;
      this.chiTietForm.maChiTiet = '';
    },
    async deleteChiTietConfirmed() {
      try {
        await axios.delete(`${this.apiUrl}/don-hang/chi-tiet/${this.chiTietForm.maChiTiet}`);
        this.closeDeleteModal();
        this.showChiTiet(this.selectedMaDonHang);
        this.fetchDonHangList();
        this.showNotification('Xóa chi tiết đơn hàng thành công!');
      } catch (error) {
        console.error('Lỗi khi xóa chi tiết:', error);
        this.showNotification('Đã xảy ra lỗi khi xóa chi tiết đơn hàng.');
      }
    },
    async updateTrangThai(maDonHang, newStatus) {
      try {
        console.log('Sending status:', newStatus);
        const response = await axios.put(`${this.apiUrl}/don-hang/${maDonHang}/trang-thai`, { trangThai: newStatus });
        this.showNotification('Cập nhật trạng thái thành công!');
        await this.fetchDonHangList();
      } catch (error) {
        const errorMessage = error.response?.data?.message || 'Đã xảy ra lỗi khi cập nhật trạng thái.';
        console.error('Lỗi:', errorMessage);
        this.showNotification(errorMessage);
      }
    },
    showNotification(message) {
      this.notificationMessage = message;
      this.showNotification = true;
      setTimeout(() => {
        this.showNotification = false;
      }, 3000);
    }
  }
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css');

.container-fluid {
  background: linear-gradient(135deg, #f0f4f8 0%, #d9e2ec 100%);
  min-height: 100vh;
  padding: 2rem 1rem;
  position: relative;
}

.main-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-header {
  background: linear-gradient(135deg, #5a67d8 0%, #4c51bf 100%);
  color: white;
  padding: 1.5rem;
  border: none;
}

.title {
  font-size: 2rem;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-subtitle {
  color: #a0aec0;
  font-size: 0.9rem;
  font-weight: 400;
}

.content-section {
  padding: 1.5rem;
}

.section-header {
  margin-bottom: 1rem;
  padding-bottom: 0.8rem;
  border-bottom: 1px solid #e2e8f0;
}

.section-title {
  color: #2d3748;
  font-weight: 600;
  font-size: 1.1rem;
  margin: 0;
}

.table-container {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.03);
}

.modern-table {
  margin: 0;
  border: none;
}

.modern-table thead {
  background: linear-gradient(135deg, #5a67d8 0%, #4c51bf 100%);
}

.modern-table thead th {
  border: none;
  padding: 1rem 1.2rem;
  font-weight: 600;
  color: #2d3748;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.3px;
  white-space: nowrap;
  text-align: center;
}

.modern-table tbody td {
  border: none;
  padding: 1rem 1.2rem;
  vertical-align: middle;
  border-bottom: 1px solid #edf2f7;
  text-align: center;
}

.table-row {
  animation: fadeIn 0.2s ease-out;
}

.modern-input {
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  padding: 0.75rem;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.modern-input:focus {
  border-color: #5a67d8;
  box-shadow: 0 0 0 3px rgba(90, 103, 216, 0.2);
}

.modern-select {
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  padding: 0.75rem;
  transition: border-color 0.3s ease;
}

.modern-select:focus {
  border-color: #5a67d8;
  box-shadow: 0 0 0 3px rgba(90, 103, 216, 0.2);
}

.modern-btn {
  padding: 0.6rem 1.2rem;
  border-radius: 8px;
  font-weight: 600;
  border: none;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.modern-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.btn-primary.modern-btn {
  background: linear-gradient(135deg, #5a67d8 0%, #4c51bf 100%);
}

.btn-secondary.modern-btn {
  background: #6c757d;
}

.btn-success.modern-btn {
  background: #38a169;
}

.btn-warning.modern-btn {
  background: #ecc94b;
}

.btn-danger.modern-btn {
  background: #e53e3e;
}

.btn-info.modern-btn {
  background: #3182ce;
}

/* Tùy chỉnh nút trong cột hành động */
.action-btn {
  padding: 0.5rem 1rem;
  font-size: 0.85rem;
  width: 100%;
  margin-bottom: 0.5rem;
  display: block;
}

.action-btn:last-child {
  margin-bottom: 0;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.2);
  z-index: -1;
}

.modern-modal {
  border: none;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  transform: scale(1.01);
  background: white;
  animation: modalFadeIn 0.2s ease-out;
}

.modern-modal .modal-header {
  border: none;
  padding: 1.2rem 1.5rem;
}

.modern-modal .modal-body {
  padding: 1.5rem;
}

.modern-modal .modal-footer {
  border: none;
  padding: 0.8rem 1.5rem 1.5rem;
  background: #f8fafc;
}

.status-active {
  color: #38a169;
  font-weight: 600;
}

.status-deleted {
  color: #e53e3e;
  font-weight: 600;
}

/* Tùy chỉnh thông báo */
.custom-notification {
  position: fixed;
  bottom: 20px;
  right: 20px;
  background-color: #4caf50;
  color: white;
  padding: 15px 20px;
  border-radius: 5px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
  z-index: 1000;
  animation: fadeInOut 3s ease-out forwards;
}

@keyframes fadeInOut {
  0% { opacity: 0; transform: translateY(20px); }
  10% { opacity: 1; transform: translateY(0); }
  90% { opacity: 1; transform: translateY(0); }
  100% { opacity: 0; transform: translateY(20px); }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes modalFadeIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1.01); }
}

/* Tăng chiều rộng modal chi tiết đơn hàng */
.modal-xl {
  max-width: 90%;
}

/* Đảm bảo bảng trong modal responsive */
.modal-body .table-container {
  overflow-x: auto;
  width: 100%;
}

/* Đặt chiều rộng cho các cột trong bảng chi tiết đơn hàng */
.col-image {
  width: 15%;
}
.col-product-name {
  width: 25%;
}
.col-quantity {
  width: 10%;
}
.col-price {
  width: 20%;
}
.col-total {
  width: 20%;
}
.col-action {
  width: 20%;
}

/* Đảm bảo nội dung không bị cắt ngắn */
.modern-table th,
.modern-table td {
  min-width: 120px;
  white-space: normal;
  padding: 0.75rem;
  text-align: center;
}

@media (max-width: 768px) {
  .container-fluid {
    padding: 1.5rem 0.5rem;
  }

  .title {
    font-size: 1.6rem;
  }

  .card-header {
    padding: 1.2rem;
  }

  .content-section {
    padding: 1rem;
  }

  .modern-table thead th,
  .modern-table tbody td {
    padding: 0.6rem 1rem;
    font-size: 0.85rem;
  }

  .modern-btn {
    width: 100%;
    margin-bottom: 0.5rem;
  }

  .modal-dialog {
    margin: 0.5rem;
  }

  .modern-table th,
  .modern-table td {
    min-width: 100px;
  }
}

@media (max-width: 576px) {
  .nav-pills {
    flex-direction: column;
  }

  .nav-pills .nav-link {
    margin-bottom: 0.4rem;
  }

  .modern-table thead th,
  .modern-table tbody td {
    font-size: 0.8rem;
    padding: 0.5rem;
  }

  .modern-table th,
  .modern-table td {
    min-width: 80px;
  }
}
</style>