package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Entity.GioHangEntity;

import java.util.List;

public interface GioHangService {
    GioHangEntity getOrCreateCart();

    List<ChiTietGioHangEntity> getCartDetails();

    void addProductToCart(String maSanPham, int soLuong);

    void removeProductFromCart(String maSanPham);

    void updateProductQuantity(String maSanPham, int soLuong);

    void clearCart();
    
    int getCartCount();

}
