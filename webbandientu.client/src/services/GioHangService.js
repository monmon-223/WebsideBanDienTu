import { api } from "./api";

// 🛒 Service quản lý giỏ hàng
export const cartService = {
  /**
   * Lấy danh sách sản phẩm trong giỏ hàng
   * @param {string} maTaiKhoan
   * @returns {Promise}
   */
  getCart(maTaiKhoan) {
    return api.get(`/gio-hang/${maTaiKhoan}`);
  },

  /**
   * Thêm sản phẩm vào giỏ hàng
   * @param {string} maTaiKhoan
   * @param {string} maSanPham
   * @param {number} soLuong
   * @returns {Promise}
   */
  addToCart(maTaiKhoan, maSanPham, soLuong) {
    const params = new URLSearchParams();
    params.append("maTaiKhoan", maTaiKhoan);
    params.append("maSanPham", maSanPham);
    params.append("soLuong", soLuong);

    return api.post(`/gio-hang/add?${params.toString()}`);
  },

  /**
   * Cập nhật số lượng sản phẩm trong giỏ hàng
   * @param {string} maTaiKhoan
   * @param {string} maSanPham
   * @param {number} soLuong
   * @returns {Promise}
   */
  updateQuantity(maTaiKhoan, maSanPham, soLuong) {
    const params = new URLSearchParams();
    params.append("maTaiKhoan", maTaiKhoan);
    params.append("maSanPham", maSanPham);
    params.append("soLuong", soLuong);

    return api.put(`/gio-hang/update?${params.toString()}`, {});
  },

  /**
   * Xóa một sản phẩm khỏi giỏ hàng
   * @param {string} maTaiKhoan
   * @param {string} maSanPham
   * @returns {Promise}
   */
  removeItem(maTaiKhoan, maSanPham) {
    const params = new URLSearchParams();
    params.append("maTaiKhoan", maTaiKhoan);
    params.append("maSanPham", maSanPham);

    return api.delete(`/gio-hang/remove?${params.toString()}`);
  },

  /**
   * Xóa toàn bộ giỏ hàng
   * @param {string} maTaiKhoan
   * @returns {Promise}
   */
  clearCart(maTaiKhoan) {
    const params = new URLSearchParams();
    params.append("maTaiKhoan", maTaiKhoan);

    return api.delete(`/gio-hang/clear?${params.toString()}`);
  }
};
