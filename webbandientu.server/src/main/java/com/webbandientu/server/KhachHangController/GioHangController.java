package com.webbandientu.server.KhachHangController;

import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Request.ApiResponse;
import com.webbandientu.server.Request.GioHangRequest;
import com.webbandientu.server.Service.GioHangService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gio-hang")
@RequiredArgsConstructor
public class GioHangController {

    private final GioHangService gioHangService;

    @GetMapping
    public ApiResponse<List<ChiTietGioHangEntity>> getCartDetails() {
        try {
            List<ChiTietGioHangEntity> chiTietList = gioHangService.getCartDetails();
            return new ApiResponse<>(HttpStatus.OK.value(), "Lấy giỏ hàng thành công", chiTietList);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }

    @PostMapping("/add")
    public ApiResponse<Void> addProductToCart(@RequestBody GioHangRequest request) {
        try {
            gioHangService.addProductToCart(request.getMaSanPham(), request.getSoLuong());
            return new ApiResponse<>(HttpStatus.OK.value(), "Đã thêm sản phẩm vào giỏ hàng", null);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }

    @PutMapping("/update")
    public ApiResponse<Void> updateProductQuantity(@RequestBody GioHangRequest request) {
        try {
            gioHangService.updateProductQuantity(request.getMaSanPham(), request.getSoLuong());
            return new ApiResponse<>(HttpStatus.OK.value(), "Cập nhật số lượng thành công", null);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }

    @DeleteMapping("/remove")
    public ApiResponse<Void> removeProductFromCart(@RequestBody GioHangRequest request) {
        try {
            gioHangService.removeProductFromCart(request.getMaSanPham());
            return new ApiResponse<>(HttpStatus.OK.value(), "Đã xoá sản phẩm khỏi giỏ hàng", null);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }

    @DeleteMapping("/clear")
    public ApiResponse<Void> clearCart() {
        try {
            gioHangService.clearCart();
            return new ApiResponse<>(HttpStatus.OK.value(), "Đã xoá toàn bộ giỏ hàng", null);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }
    
    @GetMapping("/count")
    public ApiResponse<Integer> getCartCount() {
        try {
            int count = gioHangService.getCartCount();
            return new ApiResponse<>(HttpStatus.OK.value(), "Lấy số lượng sản phẩm thành công", count);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), 0);
        }
    }

}
