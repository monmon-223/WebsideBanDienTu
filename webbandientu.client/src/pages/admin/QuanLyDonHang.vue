<template>
  <div class="order-management">
    <div class="main-card">
      <div class="card-header">
        <h1 class="title">
          <i class="fas fa-shopping-cart me-2"></i> Quản Lý Đơn Hàng
        </h1>
        <p class="header-subtitle">Hệ thống quản lý thông tin đơn hàng</p>
      </div>

      <!-- Bộ lọc -->
      <div class="content-section">
        <div class="section-header">
          <h5 class="section-title">
            <i class="fas fa-filter me-2"></i> Bộ Lọc
          </h5>
        </div>
        <div class="row mb-4">
          <div class="col-md-3">
            <div class="card p-3 bg-white rounded-lg shadow-sm">
              <label class="form-label">
                <i class="fas fa-info-circle me-2"></i> Trạng thái
              </label>
              <select
                v-model="filterTrangThai"
                class="form-select modern-input"
                @change="fetchDonHangList"
              >
                <option value="">Tất cả</option>
                <option
                  v-for="option in trangThaiOptions"
                  :key="option.value"
                  :value="option.value"
                >
                  {{ option.label }}
                </option>
              </select>
            </div>
          </div>
          <div class="col-md-3">
            <div class="card p-3 bg-white rounded-lg shadow-sm">
              <label class="form-label">
                <i class="fas fa-user me-2"></i> Tên người tạo
              </label>
              <input
                v-model="filterTenNguoiTao"
                type="text"
                class="form-control modern-input"
                @input="fetchDonHangList"
                placeholder="Nhập tên người tạo..."
              />
            </div>
          </div>
          <div class="col-md-3">
            <div class="card p-3 bg-white rounded-lg shadow-sm">
              <label class="form-label">
                <i class="fas fa-calendar-alt me-2"></i> Ngày tạo
              </label>
              <input
                v-model="filterNgayTao"
                type="date"
                class="form-control modern-input"
                @change="fetchDonHangList"
              />
            </div>
          </div>
          <div class="col-md-3">
            <div class="card p-3 bg-white rounded-lg shadow-sm">
              <label class="form-label">
                <i class="fas fa-money-bill-wave me-2"></i> Khoảng giá (Tổng
                VNĐ)
              </label>
              <select
                v-model="filterGiaRange"
                class="form-select modern-input"
                @change="fetchDonHangList"
              >
                <option value="">Tất cả</option>
                <option
                  v-for="range in priceRanges"
                  :key="range.value"
                  :value="range.value"
                >
                  {{ range.label }}
                </option>
              </select>
            </div>
          </div>
        </div>
      </div>

      <!-- Danh sách đơn hàng -->
      <div class="content-section">
        <div class="section-header">
          <h5 class="section-title">
            <i class="fas fa-list me-2"></i> Danh Sách Đơn Hàng
          </h5>
        </div>
        <div class="table-container">
          <div class="table-responsive">
            <table class="table table-hover modern-table">
              <thead>
                <tr>
                  <th><i class="fas fa-key me-2"></i> Mã Đơn Hàng</th>
                  <th style="width: 150px !important">
                    <i class="fas fa-calendar-alt me-2"></i> Ngày Tạo
                  </th>
                  <th style="width: 150px !important">
                    <i class="fas fa-user me-2"></i> Người Tạo
                  </th>
                  <th><i class="fas fa-info-circle me-2"></i> Trạng Thái</th>
                  <th>
                    <i class="fas fa-money-bill-wave me-2"></i> Tổng Giá Trị
                    (VNĐ)
                  </th>
                  <th><i class="fas fa-cog me-2"></i> Hành Động</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="donHang in donHangList"
                  :key="donHang.maDonHang"
                  class="table-row"
                >
                  <td class="fw-bold text-primary">{{ donHang.maDonHang }}</td>
                  <td
                    class="fw-medium"
                    v-html="formatDateTime(donHang.ngayTao)"
                  ></td>
                  <td class="text-muted">
                    <strong>{{ donHang.tenNguoiTao || 'N/A' }}</strong>
                      <br />
                    <small v-if="donHang.emailNguoiTao" class="text-secondary d-inline-flex align-items-center">
                      <i class="fas fa-envelope me-1"></i>{{ donHang.emailNguoiTao }}
                    </small>
                  </td>
                  
                  <td class="position-relative">
                    <div class="dropdown-status">
                      <span
                        :class="
                          getStatusClass(donHang.trangThai) + ' status-badge'
                        "
                        @click="
                          donHang.showStatusDropdown =
                            !donHang.showStatusDropdown
                        "
                        style="cursor: pointer"
                      >
                        {{ getTrangThaiLabel(donHang.trangThai) }}
                        <i class="fas fa-chevron-down ms-2"></i>
                      </span>

                      <ul
                        v-if="donHang.showStatusDropdown"
                        class="dropdown-menu-status shadow"
                        @mouseleave="donHang.showStatusDropdown = false"
                      >
                        <li
                          v-for="option in trangThaiOptions"
                          :key="option.value"
                          @click="changeStatusDropdown(donHang, option.value)"
                          :class="[
                            'dropdown-item-status',
                            { active: donHang.trangThai === option.value },
                          ]"
                        >
                          {{ option.label }}
                        </li>
                      </ul>
                    </div>
                  </td>

                  <td>
                    {{
                      donHang.tongTienSauGiam?.toLocaleString("vi-VN") || "0"
                    }}
                    VNĐ
                  </td>
                  <td>
                    <button
                      @click="showChiTiet(donHang.maDonHang)"
                      class="btn btn-info btn-sm action-btn"
                    >
                      <i class="fas fa-eye me-2"></i> Xem chi tiết
                    </button>
                    <button
                      @click="showVanChuyen(donHang.maDonHang)"
                      class="btn btn-primary btn-sm action-btn"
                    >
                      <i class="fas fa-truck me-2"></i> Xem vận chuyển
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
            <p
              v-if="donHangList.length === 0"
              class="text-muted text-center py-3"
            >
              Không có đơn hàng nào.
            </p>
          </div>
        </div>
      </div>

      <!-- Modal Chi Tiết Đơn Hàng -->
      <!-- Modal Chi Tiết Đơn Hàng -->
      <div
        v-if="showModal"
        class="position-fixed top-0 start-0 w-100 h-100 bg-dark bg-opacity-50 d-flex align-items-center justify-content-center"
        style="z-index: 1050"
        @click.self="closeModal"
        ref="invoiceContent"
      >
        <div
          class="bg-white rounded shadow p-4"
          style="
            width: 90%;
            max-width: 800px;
            max-height: 93vh;
            animation: fadeIn 0.3s;
            position: relative;
            display: flex;
            flex-direction: column;
          "
        >
          <!-- Nút đóng -->
          <button
            type="button"
            class="btn-close position-absolute top-0 end-0 m-3"
            @click="closeModal"
          ></button>

          <!-- Header -->
          <div class="d-flex justify-content-between align-items-center mb-2">
            <h4 class="fw-bold">Đơn hàng #{{ selectedMaDonHang }}</h4>
            <span
              :class="[
                'badge px-3 py-2 rounded-pill',
                getStatusClass(selectedOrder.trangThai),
              ]"
            >
              {{ getTrangThaiLabel(selectedOrder.trangThai) }}
            </span>
          </div>

          <p class="text-muted mb-0">
            Đặt ngày {{ formatDate(selectedOrder.ngayTao) }}
          </p>
          <div
            class="d-flex justify-content-between mt-2 pt-3 border-top border-bottom"
          >
            <!-- Cột bên trái -->
            <div class="pe-3 flex-grow-1">
              <h6 class="fw-bold mb-1">Địa Chỉ Giao Hàng</h6>
              <p class="mb-2">
                <strong>SĐT:</strong> {{ phoneNumber }}<br />
                <strong>Địa chỉ:</strong> {{ addressOnly }}
              </p>
            </div>

            <!-- Cột bên phải -->
            <div class="ps-3 border-start" style="min-width: 250px">
              <h6 class="fw-bold mb-1">Phương Thức Thanh Toán</h6>
              <p class="mb-0">
                {{ selectedOrder.phuongThucThanhToan || "Không rõ" }}
              </p>
            </div>
          </div>

          <!-- Danh sách sản phẩm -->
          <div class="flex-grow-1 overflow-y-auto" style="max-height: 300px">
            <div
              v-for="item in chiTietList"
              :key="item.maChiTiet"
              class="d-flex align-items-center border-bottom py-3"
            >
              <img
                :src="getImageSrc(item.mediaChinhUrl)"
                class="me-3 rounded"
                style="width: 60px; height: 60px; object-fit: cover"
              />
              <div class="flex-grow-1">
                <p class="fw-semibold mb-1">{{ item.tenSanPham }}</p>
                <small class="text-muted d-block"
                  >Số lượng: {{ item.soLuong }}</small
                >
              </div>
              <div class="text-end fw-bold">
                {{ item.giaBan.toLocaleString("vi-VN") }} ₫
              </div>
            </div>
          </div>

          <!-- Tổng cộng -->
          <div class="mt-4 border-top pt-3">
            <div class="d-flex justify-content-between align-items-center mb-2">
              <span>Tổng tiền trước giảm</span>
              <span class="fw-semibold">{{
                formatCurrency(selectedOrder.tongTienTruocGiam)
              }}</span>
            </div>
            <div
              class="d-flex justify-content-between align-items-center mb-2 text-danger"
            >
              <span>Giảm giá</span>
              <span>-{{ formatCurrency(selectedOrder.soTienGiam) }}</span>
            </div>
            <div
              class="d-flex justify-content-between align-items-center border-top pt-2"
            >
              <span class="fw-semibold">Tổng cộng</span>
              <span class="fw-bold text-primary fs-5">{{
                formatCurrency(selectedOrder.tongTienSauGiam)
              }}</span>
            </div>
          </div>
          <div class="d-flex justify-content-between mt-3">
            <button @click="printInvoice" class="btn btn-success">
              <i class="fas fa-file-invoice me-2"></i> Xuất hóa đơn
            </button>
          </div>
        </div>
      </div>

      <!-- Modal Thông Tin Vận Chuyển -->
      <div
        v-if="showVanChuyenModal"
        class="modal fade show d-block"
        tabindex="-1"
        @click.self="closeVanChuyenModal"
      >
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-md">
          <div class="modal-content modern-modal" style="z-index: 1051">
            <div
              class="modal-header"
              style="background-color: #10b981; padding: 1rem"
            >
              <h5 class="modal-title" style="color: white">
                <i class="fas fa-truck me-2"></i> Thông Tin Vận Chuyển:
                {{ selectedMaDonHang }}
              </h5>
              <button
                type="button"
                class="btn-close btn-close-white"
                @click="closeVanChuyenModal"
              ></button>
            </div>
            <div class="modal-body">
              <div v-if="!vanChuyen" class="text-muted text-center py-3">
                Không có thông tin vận chuyển cho đơn hàng này.
              </div>
              <div v-else class="card p-3 bg-white rounded-lg shadow-sm">
                <div class="row">
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Mã Vận Chuyển</label>
                    <p class="text-muted">{{ vanChuyen.maVanChuyen }}</p>
                  </div>
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Đơn Vị Vận Chuyển</label>
                    <p class="text-muted">{{ vanChuyen.donViVanChuyen }}</p>
                  </div>
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Chi Phí Vận Chuyển</label>
                    <p class="text-muted">
                      {{
                        vanChuyen.chiPhiVanChuyen.toLocaleString("vi-VN")
                      }}
                      VNĐ
                    </p>
                  </div>
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Thời Gian Giao Dự Kiến</label>
                    <p class="text-muted">
                      {{ formatDate(vanChuyen.thoiGianGiaoDuKien) }}
                    </p>
                  </div>
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Trạng Thái Giao Hàng</label>
                    <select
                      v-model="vanChuyen.trangThaiGiaoHang"
                      class="form-select modern-input"
                      :class="
                        getVanChuyenStatusClass(vanChuyen.trangThaiGiaoHang)
                      "
                      @change="
                        updateVanChuyenTrangThai(
                          vanChuyen.maVanChuyen,
                          vanChuyen.trangThaiGiaoHang
                        )
                      "
                    >
                      <option
                        v-for="status in trangThaiVanChuyenOptions"
                        :key="status"
                        :value="status"
                      >
                        {{ status }}
                      </option>
                    </select>
                  </div>
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Địa Chỉ Nhận Hàng</label>
                    <p
                      class="text-muted text-truncate"
                      :title="vanChuyen.diaChiNhanHang"
                    >
                      {{ vanChuyen.diaChiNhanHang }}
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Thêm Chi Tiết -->
      <div
        v-if="showAddModal"
        class="modal fade show d-block"
        tabindex="-1"
        @click.self="closeAddModal"
      >
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-xl">
          <div class="modal-content modern-modal" style="z-index: 1051">
            <div
              class="modal-header"
              style="background-color: #38a169; padding: 1rem"
            >
              <h5 class="modal-title" style="color: white">
                <i class="fas fa-plus me-2"></i> Thêm Chi Tiết Đơn Hàng (Số sản
                phẩm: {{ filteredProductList.length }})
              </h5>
              <button
                type="button"
                class="btn-close btn-close-white"
                @click="closeAddModal"
              ></button>
            </div>
            <div class="modal-body">
              <!-- Bộ lọc sản phẩm -->
              <div class="row mb-4">
                <div class="col-md-3">
                  <div class="card p-3 bg-white rounded-lg shadow-sm">
                    <label class="form-label">
                      <i class="fas fa-tag me-2"></i> Tên sản phẩm
                    </label>
                    <input
                      v-model="filterProductName"
                      type="text"
                      class="form-control modern-input"
                      @input="filterProducts"
                      placeholder="Nhập tên..."
                    />
                  </div>
                </div>
                <div class="col-md-3">
                  <div class="card p-3 bg-white rounded-lg shadow-sm">
                    <label class="form-label">
                      <i class="fas fa-money-bill-wave me-2"></i> Khoảng giá
                    </label>
                    <select
                      v-model="filterProductPriceRange"
                      class="form-select modern-input"
                      @change="filterProducts"
                    >
                      <option value="">Tất cả</option>
                      <option
                        v-for="range in priceRanges"
                        :key="range.value"
                        :value="range.value"
                      >
                        {{ range.label }}
                      </option>
                    </select>
                  </div>
                </div>
                <div class="col-md-3">
                  <div class="card p-3 bg-white rounded-lg shadow-sm">
                    <label class="form-label">
                      <i class="fas fa-list me-2"></i> Danh mục
                    </label>
                    <select
                      v-model="filterProductCategory"
                      class="form-select modern-input"
                      @change="filterProducts"
                    >
                      <option value="">Tất cả</option>
                      <option
                        v-for="category in categories"
                        :key="category.maDanhMuc"
                        :value="category.tenDanhMuc"
                      >
                        {{ category.tenDanhMuc }}
                      </option>
                    </select>
                  </div>
                </div>
                <div class="col-md-3">
                  <div class="card p-3 bg-white rounded-lg shadow-sm">
                    <label class="form-label">
                      <i class="fas fa-shield-alt me-2"></i> Thương hiệu
                    </label>
                    <select
                      v-model="filterProductBrand"
                      class="form-select modern-input"
                      @change="filterProducts"
                    >
                      <option value="">Tất cả</option>
                      <option
                        v-for="brand in brands"
                        :key="brand.maThuongHieu"
                        :value="brand.tenThuongHieu"
                      >
                        {{ brand.tenThuongHieu }}
                      </option>
                    </select>
                  </div>
                </div>
              </div>

              <div v-if="!chiTietForm.maSanPham" class="mb-4">
                <label
                  class="form-label section-title"
                  style="
                    background: linear-gradient(
                      135deg,
                      #2d3748 0%,
                      #4a5568 100%
                    );
                    color: white;
                    padding: 0.5rem 1rem;
                    border-radius: 8px;
                    display: inline-block;
                  "
                >
                  <i class="fas fa-list me-2"></i> Danh Sách Sản Phẩm
                </label>
                <div class="card p-3 bg-white rounded-lg shadow-sm">
                  <table class="table table-hover modern-table">
                    <thead>
                      <tr>
                        <th><i class="fas fa-image me-2"></i> Hình ảnh</th>
                        <th><i class="fas fa-tag me-2"></i> Tên Sản Phẩm</th>
                        <th><i class="fas fa-money-bill-wave me-2"></i> Giá</th>
                        <th>
                          <i class="fas fa-percent me-2"></i> Giá Khuyến Mãi
                        </th>
                        <th><i class="fas fa-list me-2"></i> Danh mục</th>
                        <th>
                          <i class="fas fa-shield-alt me-2"></i> Thương hiệu
                        </th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr
                        v-for="product in filteredProductList"
                        :key="product.maSanPham"
                        @click="selectProduct(product)"
                        class="table-row cursor-pointer"
                      >
                        <td>
                          <img
                            v-if="product.mediaChinhUrl"
                            :src="
                              'http://localhost:8080/' + product.mediaChinhUrl
                            "
                            alt="Hình ảnh sản phẩm"
                            class="media-thumbnail"
                          />
                          <span v-else class="text-danger">Không có ảnh</span>
                        </td>
                        <td>{{ product.tenSanPham }}</td>
                        <td>
                          {{
                            product.gia
                              ? product.gia.toLocaleString("vi-VN") + " VNĐ"
                              : "N/A"
                          }}
                        </td>
                        <td>
                          {{
                            product.giaKhuyenMai
                              ? product.giaKhuyenMai.toLocaleString("vi-VN") +
                                " VNĐ"
                              : "N/A"
                          }}
                        </td>
                        <td>{{ product.category || "Chưa có" }}</td>
                        <td>{{ product.brand || "Chưa có" }}</td>
                      </tr>
                    </tbody>
                  </table>
                  <p
                    v-if="filteredProductList.length === 0"
                    class="text-muted text-center py-3"
                  >
                    Không có sản phẩm nào để thêm.
                  </p>
                </div>
              </div>
              <div v-if="chiTietForm.maSanPham" class="text-center">
                <div class="row justify-content-center">
                  <div class="col-md-4 mb-3">
                    <label class="form-label">Hình ảnh</label>
                    <img
                      :src="
                        'http://localhost:8080/' + chiTietForm.mediaChinhUrl
                      "
                      alt="Hình ảnh sản phẩm"
                      class="media-thumbnail mx-auto d-block"
                    />
                  </div>
                  <div class="col-md-8">
                    <div class="row">
                      <div class="col-md-6 mb-3">
                        <label class="form-label">Mã Sản Phẩm</label>
                        <p class="text-muted fw-bold">
                          {{ chiTietForm.maSanPham }}
                        </p>
                      </div>
                      <div class="col-md-6 mb-3">
                        <label class="form-label">Tên Sản Phẩm</label>
                        <p class="text-muted fw-bold">
                          {{ chiTietForm.tenSanPham }}
                        </p>
                      </div>
                      <div class="col-md-6 mb-3">
                        <label class="form-label">Giá Sản Phẩm</label>
                        <p class="text-muted fw-bold">
                          {{
                            chiTietForm.giaSanPham.toLocaleString("vi-VN")
                          }}
                          VNĐ
                        </p>
                      </div>
                      <div class="col-md-6 mb-3">
                        <label class="form-label">Số Lượng</label>
                        <div
                          class="input-group w-100 border rounded p-2 bg-white shadow-sm"
                        >
                          <button
                            type="button"
                            class="btn btn-outline-primary"
                            @click="decreaseQuantity"
                          >
                            -
                          </button>
                          <span class="flex-grow-1 text-center fw-bold">{{
                            chiTietForm.soLuong
                          }}</span>
                          <button
                            type="button"
                            class="btn btn-outline-primary"
                            @click="increaseQuantity"
                          >
                            +
                          </button>
                        </div>
                      </div>
                      <div class="col-12 mb-4">
                        <label class="form-label">Thành tiền</label>
                        <p class="text-muted fw-bold">
                          {{ chiTietForm.giaBan.toLocaleString("vi-VN") }} VNĐ
                        </p>
                      </div>
                      <div class="col-12 d-flex justify-content-center gap-2">
                        <button
                          @click="createChiTietDonHang"
                          class="btn btn-primary modern-btn"
                        >
                          <i class="fas fa-save me-2"></i> Lưu
                        </button>
                        <button
                          type="button"
                          class="btn btn-secondary modern-btn"
                          @click="resetForm"
                        >
                          <i class="fas fa-times me-2"></i> Hủy
                        </button>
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
      <div
        v-if="showEditModal"
        class="modal fade show d-block"
        tabindex="-1"
        @click.self="closeEditModal"
      >
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-md">
          <div class="modal-content modern-modal" style="z-index: 1051">
            <div
              class="modal-header"
              style="background-color: #f59e0b; padding: 1rem"
            >
              <h5 class="modal-title" style="color: white">
                <i class="fas fa-edit me-2"></i> Sửa Số Lượng -
                {{ chiTietForm.tenSanPham }}
              </h5>
              <button
                type="button"
                class="btn-close btn-close-white"
                @click="closeEditModal"
              ></button>
            </div>
            <div class="modal-body">
              <form
                @submit.prevent="updateChiTietDonHang"
                class="form-container"
              >
                <div class="row">
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Mã Sản Phẩm</label>
                    <p class="text-muted fw-bold">
                      {{ chiTietForm.maSanPham }}
                    </p>
                  </div>
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Tên Sản Phẩm</label>
                    <p class="text-muted fw-bold">
                      {{ chiTietForm.tenSanPham }}
                    </p>
                  </div>
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Giá Sản Phẩm</label>
                    <p class="text-muted fw-bold">
                      {{ chiTietForm.giaSanPham.toLocaleString("vi-VN") }} VNĐ
                    </p>
                  </div>
                  <div class="col-md-6 mb-3">
                    <label class="form-label">Số Lượng</label>
                    <input
                      v-model.number="chiTietForm.soLuong"
                      type="number"
                      class="form-control modern-input"
                      required
                      min="1"
                      @change="updateGiaBan"
                    />
                  </div>
                  <div class="col-12 mb-3">
                    <label class="form-label">Thành tiền</label>
                    <p class="text-muted fw-bold">
                      {{ chiTietForm.giaBan.toLocaleString("vi-VN") }} VNĐ
                    </p>
                  </div>
                </div>
                <div class="d-flex justify-content-end gap-2">
                  <button type="submit" class="btn btn-primary modern-btn">
                    <i class="fas fa-save me-2"></i> Cập nhật
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Xác Nhận Xóa -->
      <div
        v-if="showDeleteModal"
        class="modal fade show d-block"
        tabindex="-1"
        @click.self="closeDeleteModal"
      >
        <div class="modal-overlay"></div>
        <div class="modal-dialog modal-dialog-centered modal-md">
          <div class="modal-content modern-modal" style="z-index: 1051">
            <div
              class="modal-header"
              style="background-color: #ef4444; padding: 1rem"
            >
              <h5 class="modal-title" style="color: white">
                <i class="fas fa-exclamation-triangle me-2"></i> Xác Nhận Xóa
              </h5>
              <button
                type="button"
                class="btn-close btn-close-white"
                @click="closeDeleteModal"
              ></button>
            </div>
            <div class="modal-body text-center">
              <p>Bạn có chắc muốn xóa chi tiết này?</p>
            </div>
            <div class="modal-footer">
              <button
                type="button"
                class="btn btn-secondary modern-btn"
                @click="closeDeleteModal"
              >
                <i class="fas fa-times me-2"></i> Hủy
              </button>
              <button
                type="button"
                class="btn btn-danger modern-btn"
                @click="deleteChiTietConfirmed"
              >
                <i class="fas fa-trash me-2"></i> Xác Nhận
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Toast Notifications -->
      <div class="toast-container position-fixed bottom-0 end-0 p-3">
        <div
          v-if="showNotification"
          :class="`toast show bg-${
            notificationMessage.includes('thành công') ? 'success' : 'error'
          } text-white`"
          role="alert"
        >
          <div class="toast-header">
            <i
              :class="`fas ${
                notificationMessage.includes('thành công')
                  ? 'fa-check-circle'
                  : 'fa-exclamation-circle'
              } me-2`"
            ></i>
            <strong class="me-auto">{{
              notificationMessage.includes("thành công") ? "Thành công" : "Lỗi"
            }}</strong>
            <button
              type="button"
              class="btn-close btn-close-white"
              @click="showNotification = false"
            ></button>
          </div>
          <div class="toast-body">
            {{ notificationMessage }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { api } from "../../services/api"; // Đường dẫn import tuỳ dự án của bạn

export default {
  name: "QuanLyDonHang",
  data() {
    return {
      donHangList: [],
      chiTietList: [],
      productList: [],
      filteredProductList: [],
      categories: [],
      brands: [],
      vanChuyen: null,
      filterTrangThai: "",
      filterTenNguoiTao: "",
      filterNgayTao: "",
      filterGiaRange: "",
      filterProductName: "",
      filterProductPriceRange: "",
      filterProductCategory: "",
      filterProductBrand: "",
      searchProduct: "",
      selectedMaDonHang: "",
      showModal: false,
      showAddModal: false,
      showEditModal: false,
      showDeleteModal: false,
      showVanChuyenModal: false,
      showNotification: false,
      notificationMessage: "",
      chiTietForm: {
        maSanPham: "",
        tenSanPham: "",
        giaSanPham: 0,
        soLuong: 1,
        giaBan: 0,
        mediaChinhUrl: "",
        maChiTiet: "",
      },
      trangThaiOptions: [
        { label: "Chờ xử lý", value: "ChoXuLy" },
        { label: "Chờ thanh toán", value: "ChoThanhToan" },
        { label: "Đang vận chuyển", value: "DangVanChuyen" },
        { label: "Đã giao", value: "DaGiao" },
        { label: "Huỷ đơn", value: "DaHuy" }, // Hiển thị "Huỷ đơn", backend nhận "Đã hủy"
      ],
      selectedOrder: {
        ngayTao: "",
        tongTienTruocGiam: 0,
        soTienGiam: 0,
        tongTienSauGiam: 0,
        trangThai: "",
      },

      trangThaiVanChuyenOptions: ["Chờ giao", "Đang giao", "DaGiao", "Hủy"],
      priceRanges: [
        { value: "0-99000", label: "0 - 99,000 VND" },
        { value: "100000-199000", label: "100,000 - 199,000 VND" },
        { value: "200000-299000", label: "200,000 - 299,000 VND" },
        { value: "300000-399000", label: "300,000 - 399,000 VND" },
        { value: "400000+", label: "400,000 VND trở lên" },
      ],
      API_BASE: import.meta.env.VITE_IMAGE_BASE_URL || "http://localhost:8080",
    };
  },
  watch: {
    "chiTietForm.soLuong": {
      handler(newValue) {
        if (this.showEditModal || this.showAddModal) {
          this.updateGiaBan();
        }
      },
      immediate: true,
    },
  },
  computed: {
    phoneNumber() {
      if (!this.selectedOrder || !this.selectedOrder.diaChiGiaoHang) return "";
      const parts = this.selectedOrder.diaChiGiaoHang.split(",");
      return parts.length > 0 ? parts[0].trim() : "";
    },
    addressOnly() {
      if (!this.selectedOrder || !this.selectedOrder.diaChiGiaoHang) return "";
      const parts = this.selectedOrder.diaChiGiaoHang.split(",");
      return parts.slice(1).join(",").trim();
    },
  },
  mounted() {
    this.fetchDonHangList();
    this.fetchCategories();
    this.fetchBrands();
  },
  methods: {
    getImageSrc(anhChinh) {
      if (!anhChinh)
        return "https://cdnv2.tgdd.vn/mwg-static/common/News/1569924/9.jpg";
      const isLink = anhChinh.startsWith("http") || anhChinh.startsWith("//");
      return isLink ? anhChinh : `${this.API_BASE}/${anhChinh}`;
    },

    formatDateTime(datetime) {
      if (!datetime) return "";
      return String(datetime).replace("T", "<br/>");
    },

    async fetchDonHangList() {
      try {
        const params = {};
        if (this.filterTrangThai) params.trangThai = this.filterTrangThai;
        if (this.filterTenNguoiTao)
          params.tenNguoiTao = this.filterTenNguoiTao.trim();
        if (this.filterNgayTao) params.ngayTao = this.filterNgayTao;
        if (this.filterGiaRange) {
          const [min, max] = this.filterGiaRange.split("-");
          if (min) params.giaTu = parseInt(min);
          if (max) params.giaDen = max === "+" ? Infinity : parseInt(max);
        }
        const response = await api.get(`/admin/don-hang`, { params });
        this.donHangList = await Promise.all(
          response.map(async (donHang) => {
            let tongGiaTri = 0;
            let chiPhiVanChuyen = 0;
            if (donHang.nguoiTao) {
              const taiKhoan = await this.fetchTaiKhoanInfo(donHang.nguoiTao);
              const chiTietResponse = await api.get(
                `/admin/don-hang/${donHang.maDonHang}/chi-tiet`
              );
              const uniqueChiTiet = Array.from(
                new Map(
                  chiTietResponse.map((item) => [item.maChiTiet, item])
                ).values()
              );
              tongGiaTri = uniqueChiTiet.reduce(
                (sum, item) => sum + item.giaBan,
                0
              );
              try {
                const vanChuyenResponse = await api.get(
                  `/admin/van-chuyen/don-hang/${donHang.maDonHang}`
                );
                chiPhiVanChuyen = vanChuyenResponse[0]?.chiPhiVanChuyen || 0;
              } catch (error) {
                console.warn(
                  `Không tìm thấy vận chuyển cho đơn hàng ${donHang.maDonHang}:`,
                  error
                );
              }
              tongGiaTri += chiPhiVanChuyen;
              return {
                ...donHang,
                tenNguoiTao: taiKhoan.hoTen || "Chưa có tên",
                emailNguoiTao: taiKhoan.email || "",
                tongGiaTri,
                chiPhiVanChuyen,
              };
            }
            return { ...donHang, tongGiaTri, chiPhiVanChuyen };
          })
        );
      } catch (error) {
        console.error("Lỗi khi tải đơn hàng:", error);
        this.showNotificationFunc("Đã xảy ra lỗi khi tải danh sách đơn hàng.");
      }
    },
    async fetchTaiKhoanInfo(maTaiKhoan) {
      try {
        const responsethongtin = await api.get(
          `/admin/taikhoan/${maTaiKhoan}/thongtin`
        );
        const response = await api.get(`/admin/taikhoan/${maTaiKhoan}`);
        return {
          hoTen: responsethongtin?.hoTen || "Chưa có tên",
          email: response?.email || "",
        };
      } catch (error) {
        console.error("Lỗi tải tài khoản:", error);
        return { hoTen: "Chưa có tên" };
      }
    },
    async showChiTiet(maDonHang) {
      this.selectedMaDonHang = maDonHang;
      try {
        const response = await api.get(`/admin/don-hang/${maDonHang}/chi-tiet`);
        const uniqueChiTiet = Array.from(
          new Map(response.map((item) => [item.maChiTiet, item])).values()
        );
        this.chiTietList = await Promise.all(
          uniqueChiTiet.map(async (item) => {
            const sanPham = await this.fetchSanPhamInfo(item.maSanPham);
            const mediaChinhUrl = await this.fetchMediaChinhUrl(item.maSanPham);
            return {
              ...item,
              tenSanPham: sanPham.tenSanPham || "Chưa có tên",
              giaSanPham: sanPham.gia || item.giaBan || 0,
              mediaChinhUrl: mediaChinhUrl || "",
            };
          })
        );
        this.selectedOrder =
          this.donHangList.find((d) => d.maDonHang === maDonHang) || {};

        this.showModal = true;
      } catch (error) {
        console.error("Lỗi chi tiết:", error);
        this.showNotificationFunc("Đã xảy ra lỗi khi tải chi tiết đơn hàng.");
      }
    },
    async showVanChuyen(maDonHang) {
      this.selectedMaDonHang = maDonHang;
      try {
        const response = await api.get(
          `/admin/van-chuyen/don-hang/${maDonHang}`
        );
        this.vanChuyen = response[0] || null;
        this.showVanChuyenModal = true;
      } catch (error) {
        console.error("Lỗi vận chuyển:", error);
        this.showNotificationFunc(
          "Đã xảy ra lỗi khi tải thông tin vận chuyển."
        );
      }
    },
    async updateVanChuyenTrangThai(maVanChuyen, newStatus) {
      try {
        await api.put(`/admin/van-chuyen/${maVanChuyen}/status`, {
          trangThaiGiaoHang: newStatus,
        });
        this.showNotificationFunc("Cập nhật trạng thái vận chuyển thành công!");
      } catch (error) {
        console.error("Lỗi:", error);
        this.showNotificationFunc(
          "Đã xảy ra lỗi khi cập nhật trạng thái vận chuyển."
        );
      }
    },
    async updateTrangThai(donHang) {
      try {
        await api.put(`/admin/don-hang/${donHang.maDonHang}/trang-thai`, {
          trangThai: donHang.trangThai,
        });
        this.showNotificationFunc("Cập nhật trạng thái thành công!");
        await this.fetchDonHangList();
      } catch (error) {
        console.error("Lỗi:", error);
        this.showNotificationFunc("Đã xảy ra lỗi khi cập nhật trạng thái.");
      }
    },
    closeVanChuyenModal() {
      this.showVanChuyenModal = false;
      this.vanChuyen = null;
    },
    formatDate(dateString) {
      if (!dateString) return "N/A";
      const date = new Date(dateString);
      return date.toLocaleString("vi-VN", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
      });
    },
    formatCurrency(value) {
      if (!value) return "0 ₫";
      return new Intl.NumberFormat("vi-VN", {
        style: "currency",
        currency: "VND",
      }).format(value);
    },
    getStatusClass(status) {
      switch (status) {
        case "ChoXuLy":
          return "badge bg-warning";
        case "ChoThanhToan":
          return "badge bg-info";
        case "DangVanChuyen":
          return "badge bg-primary";
        case "DaGiao":
          return "badge bg-success";
        case "DaHuy":
          return "badge bg-danger";
        case "Đã Thanh Toán - DangVanChuyen":
          return "badge bg-primary";
        default:
          return "";
      }
    },

    getTrangThaiLabel(statusCode) {
      const map = {
        ChoXuLy: "Chờ xử lý",
        ChoThanhToan: "Chờ thanh toán",
        DangVanChuyen: "Đang vận chuyển",
        DaGiao: "Đã giao",
        DaHuy: "Huỷ đơn",
      };
      return map[statusCode] || statusCode;
    },

    getVanChuyenStatusClass(status) {
      switch (status) {
        case "Chờ giao":
          return "badge bg-warning";
        case "Đang giao":
          return "badge bg-primary";
        case "DaGiao":
          return "badge bg-success";
        case "Hủy":
          return "badge bg-danger";
        default:
          return "";
      }
    },
    showNotificationFunc(message) {
      this.notificationMessage = message;
      this.showNotification = true;
      setTimeout(() => {
        this.showNotification = false;
        this.notificationMessage = "";
      }, 3000);
    },
    async fetchSanPhamInfo(maSanPham) {
      try {
        // Ghi log maSanPham để kiểm tra
        console.log("fetchSanPhamInfo called with maSanPham:", maSanPham);

        // Gọi API để lấy thông tin sản phẩm
        const response = await api.get(`/admin/san-pham/${maSanPham}`);
        console.log("API response:", response);

        // Kiểm tra dữ liệu response
        if (!response || !response.maDanhMuc || !response.maThuongHieu) {
          console.warn(
            "Phản hồi API thiếu maDanhMuc hoặc maThuongHieu:",
            response
          );
          return {
            tenSanPham: response?.tenSanPham || "Chưa có tên",
            gia: response?.gia || 0,
            giaKhuyenMai: response?.giaKhuyenMai || null,
            category: "Chưa có",
            brand: "Chưa có",
          };
        }

        // Ghi log dữ liệu categories và brands để kiểm tra
        console.log("this.categories:", this.categories);
        console.log("this.brands:", this.brands);

        // Tìm danh mục và thương hiệu
        const category =
          this.categories.find((c) => {
            const match = c.maDanhMuc === response.maDanhMuc;
            console.log(
              `So sánh maDanhMuc: ${c.maDanhMuc} === ${response.maDanhMuc} -> ${match}`
            );
            return match;
          })?.tenDanhMuc || "Chưa có";

        const brand =
          this.brands.find((b) => {
            const match = b.maThuongHieu === response.maThuongHieu;
            console.log(
              `So sánh maThuongHieu: ${b.maThuongHieu} === ${response.maThuongHieu} -> ${match}`
            );
            return match;
          })?.tenThuongHieu || "Chưa có";

        return {
          tenSanPham: response.tenSanPham || "Chưa có tên",
          gia: response.gia || 0,
          giaKhuyenMai: response.giaKhuyenMai || null,
          category,
          brand,
        };
      } catch (error) {
        console.error("Lỗi sản phẩm:", error);
        return {
          tenSanPham: "Chưa có tên",
          gia: 0,
          giaKhuyenMai: null,
          category: "Chưa có",
          brand: "Chưa có",
        };
      }
    },
    async fetchMediaChinhUrl(maSanPham) {
      try {
        const response = await api.get(
          `/admin/media-san-pham/chinh/${maSanPham}`
        );
        return response.duongDan ? response.duongDan : "";
      } catch (error) {
        console.error("Lỗi media:", error);
        return "";
      }
    },
    async fetchCategories() {
      try {
        const response = await api.get(`/admin/danh-muc`);
        this.categories = response;
      } catch (error) {
        console.error("Lỗi danh mục:", error);
        this.categories = [];
      }
    },
    async fetchBrands() {
      try {
        const response = await api.get(`/admin/thuong-hieu`);
        this.brands = response;
      } catch (error) {
        console.error("Lỗi thương hiệu:", error);
        this.brands = [];
      }
    },
    async fetchProductList() {
      try {
        // Prepare params, use empty string if searchProduct is invalid
        const searchTerm =
          typeof this.searchProduct === "string" &&
          this.searchProduct.trim() !== ""
            ? this.searchProduct
            : "";
        console.log("searchProduct value:", searchTerm);

        const params = searchTerm ? { tenSanPham: searchTerm } : {};
        const response = await api.get(`/admin/san-pham`, { params });
        console.log("response:", response);

        // Check if response is an array
        if (!response || !Array.isArray(response)) {
          console.warn("Dữ liệu API không phải mảng hoặc undefined:", response);
          this.productList = [];
          this.filteredProductList = [];
          return;
        }

        // Process product data
        this.productList = await Promise.all(
          response.map(async (product) => {
            const mediaChinhUrl = await this.fetchMediaChinhUrl(
              product.maSanPham
            );
            return { ...product, mediaChinhUrl };
          })
        );

        // Call filterProducts to filter the list
        this.filterProducts();
      } catch (error) {
        console.error("Lỗi khi tải danh sách sản phẩm:", error);
        this.productList = [];
        this.filteredProductList = [];
        // Optional: Show user notification
        this.$message?.error("Không thể tải danh sách sản phẩm");
      }
    },
    filterProducts() {
      let list = [...this.productList];
      const existingProductIds = this.chiTietList.map((item) => item.maSanPham);
      list = list.filter(
        (product) => !existingProductIds.includes(product.maSanPham)
      );

      if (this.filterProductName) {
        list = list.filter((product) =>
          product.tenSanPham
            .toLowerCase()
            .includes(this.filterProductName.toLowerCase())
        );
      }
      if (this.filterProductPriceRange) {
        const [min, max] = this.filterProductPriceRange.split("-");
        const gia = (product) => product.giaKhuyenMai || product.gia || 0;
        list = list.filter((product) => {
          const price = gia(product);
          return (
            (!min || price >= parseInt(min)) &&
            (!max || max === "+" || price <= parseInt(max))
          );
        });
      }
      if (this.filterProductCategory) {
        list = list.filter(
          (product) => product.category === this.filterProductCategory
        );
      }
      if (this.filterProductBrand) {
        list = list.filter(
          (product) => product.brand === this.filterProductBrand
        );
      }
      this.filteredProductList = list;
    },
    selectProduct(product) {
      this.chiTietForm.maSanPham = product.maSanPham;
      this.chiTietForm.tenSanPham = product.tenSanPham;
      this.chiTietForm.giaSanPham = product.giaKhuyenMai || product.gia || 0;
      this.chiTietForm.mediaChinhUrl = product.mediaChinhUrl || "";
      this.chiTietForm.giaBan =
        this.chiTietForm.giaSanPham * this.chiTietForm.soLuong;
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
      this.chiTietForm.giaBan =
        (this.chiTietForm.giaSanPham || 0) * this.chiTietForm.soLuong;
    },
    resetForm() {
      this.chiTietForm = {
        maSanPham: "",
        tenSanPham: "",
        giaSanPham: 0,
        soLuong: 1,
        giaBan: 0,
        mediaChinhUrl: "",
        maChiTiet: "",
      };
      this.fetchProductList();
    },
    openAddChiTietModal() {
      this.chiTietForm = {
        maSanPham: "",
        tenSanPham: "",
        giaSanPham: 0,
        soLuong: 1,
        giaBan: 0,
        mediaChinhUrl: "",
        maChiTiet: "",
      };
      this.filterProductName = "";
      this.filterProductPriceRange = "";
      this.filterProductCategory = "";
      this.filterProductBrand = "";
      this.fetchProductList();
      this.showAddModal = true;
    },

    changeStatusDropdown(donHang, newStatus) {
      if (donHang.trangThai !== newStatus) {
        donHang.trangThai = newStatus;
        this.updateTrangThai(donHang);
      }
      this.$set(donHang, "showStatusDropdown", false);
    },

    closeAddModal() {
      this.showAddModal = false;
      this.productList = [];
      this.filteredProductList = [];
    },
    async createChiTietDonHang() {
      if (
        !this.selectedMaDonHang ||
        !this.chiTietForm.maSanPham ||
        !this.chiTietForm.soLuong
      ) {
        this.showNotificationFunc("Vui lòng chọn sản phẩm và nhập số lượng!");
        return;
      }
      try {
        const dataToSend = {
          maSanPham: this.chiTietForm.maSanPham,
          soLuong: this.chiTietForm.soLuong,
          giaBan: this.chiTietForm.giaBan,
        };
        await api.post(
          `/admin/don-hang/${this.selectedMaDonHang}/chi-tiet`,
          dataToSend
        );
        this.closeAddModal();
        this.showChiTiet(this.selectedMaDonHang);
        this.fetchDonHangList();
        this.showNotificationFunc("Thêm chi tiết đơn hàng thành công!");
      } catch (error) {
        console.error("Lỗi khi thêm chi tiết:", error);
        this.showNotificationFunc("Đã xảy ra lỗi khi thêm chi tiết đơn hàng.");
      }
    },
    openEditChiTietModal(maChiTiet) {
      const chiTiet = this.chiTietList.find(
        (item) => item.maChiTiet === maChiTiet
      );
      this.chiTietForm = {
        maChiTiet: maChiTiet,
        maSanPham: chiTiet.maSanPham,
        tenSanPham: chiTiet.tenSanPham,
        giaSanPham: chiTiet.giaSanPham,
        soLuong: chiTiet.soLuong,
        giaBan: chiTiet.giaBan,
        mediaChinhUrl: chiTiet.mediaChinhUrl,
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
          giaBan: this.chiTietForm.giaBan,
        };
        await api.put(
          `/admin/don-hang/chi-tiet/${this.chiTietForm.maChiTiet}`,
          dataToSend
        );
        this.closeEditModal();
        this.showChiTiet(this.selectedMaDonHang);
        this.fetchDonHangList();
        this.showNotificationFunc("Cập nhật chi tiết đơn hàng thành công!");
      } catch (error) {
        console.error("Lỗi khi sửa chi tiết:", error);
        this.showNotificationFunc("Đã xảy ra lỗi khi sửa chi tiết đơn hàng.");
      }
    },
    confirmDeleteChiTiet(maChiTiet) {
      this.chiTietForm.maChiTiet = maChiTiet;
      this.showDeleteModal = true;
    },
    closeDeleteModal() {
      this.showDeleteModal = false;
      this.chiTietForm.maChiTiet = "";
    },

    async deleteChiTietConfirmed() {
      try {
        await api.delete(
          `/admin/don-hang/chi-tiet/${this.chiTietForm.maChiTiet}`
        );
        this.closeDeleteModal();
        this.showChiTiet(this.selectedMaDonHang);
        this.fetchDonHangList();
        this.showNotificationFunc("Xóa chi tiết đơn hàng thành công!");
      } catch (error) {
        console.error("Lỗi khi xóa chi tiết:", error);
        this.showNotificationFunc("Đã xảy ra lỗi khi xóa chi tiết đơn hàng.");
      }
    },
    closeModal() {
      this.showModal = false;
    },

    printInvoice() {
      const order = this.selectedOrder;
      const items = this.chiTietList;

      const orderDate = this.formatDate(order.ngayTao);
      const address = this.addressOnly || "";
      const phone = this.phoneNumber;
      const totalBefore = this.formatCurrency(order.tongTienTruocGiam);
      const discount = this.formatCurrency(order.soTienGiam);
      const totalAfter = this.formatCurrency(order.tongTienSauGiam);
      const logoUrl = window.location.origin + "/logo.png";

      const printWindow = window.open("", "", "width=900,height=700");
      printWindow.document.write(`
    <html>
      <head>
        <meta charset="UTF-8">
        <title>Hóa Đơn - ${this.selectedMaDonHang}</title>
        <style>
          body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background: #f8f9fa; }
          .invoice-container {
            background: #fff;
            padding: 30px;
            border-radius: 8px;
            max-width: 800px;
            margin: auto;
          }
          h2 { text-align: center; margin-bottom: 5px; }
          .subtitle { text-align: center; color: #555; margin-bottom: 20px; font-size: 14px; }
          .info-section { margin-bottom: 20px; }
          .info-section p { margin: 4px 0; font-size: 14px; }
          .table { width: 100%; border-collapse: collapse; margin-top: 10px; }
          .table th, .table td {
            border: 1px solid #ddd;
            padding: 8px;
            font-size: 14px;
          }
          .table th {
            background: #f1f1f1;
            text-align: left;
          }
          .totals { margin-top: 20px; font-size: 15px; }
          .totals div { display: flex; justify-content: space-between; margin-bottom: 8px; }
          .totals .final { font-weight: bold; font-size: 16px; color: #007bff; }
          .footer { text-align: center; font-size: 13px; margin-top: 30px; color: #777; }
        </style>
      </head>
      <body>
        <div class="invoice-container">
          
          <div style="text-align:center; margin-bottom: 20px;">
            <img src="${logoUrl}" alt="Logo công ty" style="width:120px; height:auto; margin-bottom:10px;" />
            <h2 style="margin-top: 2px;">HÓA ĐƠN BÁN HÀNG</h2>
          </div>

          <p class="subtitle">Đơn hàng #${
            this.selectedMaDonHang
          } - Ngày đặt: ${orderDate}</p>

          <div class="info-section">
            <p><strong>Người mua:</strong> ${
              order.tenNguoiTao || "Khách hàng"
            }</p>
            <p><strong>Email:</strong> ${order.emailNguoiTao || ""}</p>
            <p><strong>SĐT:</strong> ${phone}</p>
            <p><strong>Địa chỉ:</strong> ${address}</p>
            <p><strong>Phương thức thanh toán:</strong> ${
              order.phuongThucThanhToan || "Không rõ"
            }</p>
            <p><strong>Trạng thái:</strong> ${this.getTrangThaiLabel(
              order.trangThai
            )}</p>
          </div>

          <table class="table">
            <thead>
              <tr>
                <th>Sản phẩm</th>
                <th>Số lượng</th>
                <th>Đơn giá</th>
                <th>Thành tiền</th>
              </tr>
            </thead>
            <tbody>
              ${items
                .map(
                  (item) => `
                <tr>
                  <td>${item.tenSanPham}</td>
                  <td>${item.soLuong}</td>
                  <td>${item.giaBan.toLocaleString("vi-VN")} ₫</td>
                  <td>${(item.giaBan * item.soLuong).toLocaleString(
                    "vi-VN"
                  )} ₫</td>
                </tr>
              `
                )
                .join("")}
            </tbody>
          </table>

          <div class="totals">
            <div><span>Tổng tiền trước giảm:</span><span>${totalBefore}</span></div>
            <div><span>Giảm giá:</span><span>- ${discount}</span></div>
            <div class="final"><span>Tổng cộng:</span><span>${totalAfter}</span></div>
          </div>

          <div class="footer">
            Cảm ơn quý khách đã mua hàng!<br/>
            Hóa đơn được in từ hệ thống quản lý đơn hàng.
          </div>
        </div>
      </body>
    </html>
  `);

      printWindow.document.close();
      printWindow.focus();
      printWindow.print();
    },
  },
};
</script>

<style scoped>
@import url("https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css");

/* Main container */
.order-management {
  width: 100%;
  padding: 0 0.5rem;
}

/* Card */
.main-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* Card Header */
.card-header {
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  color: white;
  padding: 1.5rem;
  text-align: center;
  border: none;
}

.title {
  font-family: "Roboto", sans-serif;
  font-size: 1.75rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.header-subtitle {
  font-family: "Roboto", sans-serif;
  font-size: 1rem;
  color: #e2e8f0;
}

/* Content Section */
.content-section {
  padding: 1.5rem;
}

.section-header {
  margin-bottom: 1rem;
  border-bottom: 2px solid #e2e8f0;
  padding-bottom: 0.5rem;
}

.section-title {
  font-family: "Roboto", sans-serif;
  font-size: 1.3rem;
  font-weight: 600;
  color: #2d3748;
}

/* Table */
.table-container {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.modern-table {
  font-family: "Roboto", sans-serif;
  background: #ffffff;
}

.modern-table thead {
  background: linear-gradient(135deg, #f7fafc 0%, #edf2f7 100%);
}

.modern-table th {
  font-size: 0.9rem;
  font-weight: 600;
  color: #2d3748;
  padding: 1rem;
  text-transform: uppercase;
}

.modern-table td {
  font-size: 0.95rem;
  padding: 1rem;
  vertical-align: middle;
  border-bottom: 1px solid #e2e8f0;
}

.table-row:hover {
  background: rgba(45, 55, 72, 0.05);
}

.cursor-pointer {
  cursor: pointer;
}

.hover-row:hover {
  background: rgba(45, 55, 72, 0.1);
}

/* Images */
.media-thumbnail {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 10px;
  border: 2px solid #e2e8f0;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.media-thumbnail:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

/* Buttons */
.action-btn {
  font-family: "Roboto", sans-serif;
  font-size: 0.9rem;
  padding: 0.6rem 1rem;
  border-radius: 10px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.modern-btn {
  font-family: "Roboto", sans-serif;
  font-size: 1rem;
  font-weight: 500;
  padding: 0.75rem 1.5rem;
  border-radius: 10px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.modern-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.btn-primary {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  border: none;
  color: white;
}

.btn-secondary {
  background: #9ca3af;
  border: none;
  color: white;
}

.btn-success {
  background: #10b981;
  border: none;
  color: white;
}

.btn-warning {
  background: #f59e0b;
  border: none;
  color: white;
}

.btn-danger {
  background: #ef4444;
  border: none;
  color: white;
}

.btn-info {
  background: #3b82f6;
  border: none;
  color: white;
}

/* Badges */
.badge {
  font-family: "Roboto", sans-serif;
  font-size: 0.9rem;
  padding: 0.5rem 1rem;
  border-radius: 10px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

/* Modals */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1040;
}

.modern-modal {
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
  background-color: #ffffff;
  border: none;
  overflow: hidden;
  z-index: 1051;
}

.modal-header {
  padding: 1rem;
  border-bottom: 2px solid #e2e8f0;
}

.modal-title {
  font-family: "Roboto", sans-serif;
  font-size: 1.2rem;
  font-weight: 600;
  color: white;
}

.modal-body {
  padding: 1.5rem;
}

.form-container {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  background-color: #ffffff;
  color: #2d3748;
}

.form-label {
  font-family: "Roboto", sans-serif;
  font-size: 1rem;
  font-weight: 500;
  color: #2d3748;
  margin-bottom: 0.25rem;
}

.modern-input {
  font-family: "Roboto", sans-serif;
  font-size: 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  padding: 0.75rem;
  background-color: #ffffff;
  color: #2d3748;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
  appearance: none; /* Loại bỏ style mặc định của combobox */
  -webkit-appearance: none; /* Hỗ trợ cho Chrome/Safari */
  -moz-appearance: none; /* Hỗ trợ cho Firefox */
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' fill='%232d3748' viewBox='0 0 16 16'%3E%3Cpath d='M7.247 11.14 2.451 5.658C1.885 5.013 2.345 4 3.204 4h9.592a1 1 0 0 1 .753 1.659l-4.796 5.48a1 1 0 0 1-1.506 0z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 0.75rem center;
  background-size: 12px;
}

.modern-input:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.2);
}

/* Toast Notifications */
.toast-container {
  z-index: 1050;
}

.toast {
  font-family: "Roboto", sans-serif;
  background: #2d3748;
  border: 2px solid #4a5568;
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
  animation: fadeIn 0.3s ease-out;
}

.toast-header {
  background: transparent;
  border: none;
  padding: 1rem;
}

.toast-body {
  padding: 1rem;
}

.bg-success {
  background: #10b981 !important;
}

.bg-error {
  background: #ef4444 !important;
}

/* Responsive */
@media (max-width: 768px) {
  .order-management {
    padding: 0;
  }

  .card-header {
    padding: 1rem;
  }

  .title {
    font-size: 1.5rem;
  }

  .section-title {
    font-size: 1.2rem;
  }

  .modern-table th,
  .modern-table td {
    font-size: 0.85rem;
    padding: 0.75rem;
  }

  .media-thumbnail {
    width: 50px;
    height: 50px;
  }

  .action-btn {
    padding: 0.5rem;
    font-size: 0.8rem;
  }

  .modal-dialog {
    margin: 0.5rem;
  }
}

@media (max-width: 576px) {
  .section-title {
    font-size: 1.1rem;
  }

  .modern-input {
    padding: 0.5rem;
  }

  .modal-dialog {
    margin: 0.25rem;
  }
}

.dropdown-status {
  display: inline-block;
  position: relative;
}
.status-badge {
  transition: box-shadow 0.2s;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.08);
  padding-right: 1.5rem;
  user-select: none;
}
.status-badge:hover {
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.15);
  opacity: 0.95;
}
.dropdown-menu-status {
  width: 180px;
  position: absolute;
  top: 110%;
  left: 0;
  min-width: 160px;
  background: #fff;
  border-radius: 10px;
  z-index: 100;
  padding: 0.5rem 0;
  margin: 0;
  list-style: none;
  border: 1px solid #e2e8f0;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.dropdown-item-status {
  padding: 0.5rem 1.25rem;
  cursor: pointer;
  font-size: 1rem;
  color: #2d3748;
  transition: background 0.2s, color 0.2s;
}
.dropdown-item-status:hover,
.dropdown-item-status.active {
  background: #f3f4f6;
  color: #2563eb;
  font-weight: 600;
}

/* Animations */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
