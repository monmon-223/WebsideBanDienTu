package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Entity.GioHangEntity;

import java.util.List;

public interface GioHangService {
    GioHangEntity getOrCreateCart(String maTaiKhoan);

    List<ChiTietGioHangEntity> getCartDetails(String maTaiKhoan);

    void addProductToCart(String maTaiKhoan, String maSanPham, int soLuong);

    void removeProductFromCart(String maTaiKhoan, String maSanPham);

    void updateProductQuantity(String maTaiKhoan, String maSanPham, int soLuong);

    void clearCart(String maTaiKhoan);
}
