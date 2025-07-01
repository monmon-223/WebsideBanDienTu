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

    /**
     * ✅ Lấy danh sách chi tiết giỏ hàng của một tài khoản
     */
    @GetMapping("/{maTaiKhoan}")
    public ApiResponse<List<ChiTietGioHangEntity>> getCartDetails(@PathVariable String maTaiKhoan) {
        try {
            List<ChiTietGioHangEntity> chiTietList = gioHangService.getCartDetails(maTaiKhoan);
            return new ApiResponse<>(HttpStatus.OK.value(), "Lấy giỏ hàng thành công", chiTietList);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }

    /**
     * ✅ Thêm sản phẩm vào giỏ hàng
     * Body: { "maTaiKhoan": "...", "maSanPham": "...", "soLuong": 1 }
     */
    @PostMapping("/add")
    public ApiResponse<Void> addProductToCart(@RequestBody GioHangRequest request) {
        try {
            gioHangService.addProductToCart(request.getMaTaiKhoan(), request.getMaSanPham(), request.getSoLuong());
            return new ApiResponse<>(HttpStatus.OK.value(), "Đã thêm sản phẩm vào giỏ hàng", null);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }

    /**
     * ✅ Cập nhật số lượng sản phẩm trong giỏ hàng
     * Body: { "maTaiKhoan": "...", "maSanPham": "...", "soLuong": 2 }
     */
    @PutMapping("/update")
    public ApiResponse<Void> updateProductQuantity(@RequestBody GioHangRequest request) {
        try {
            gioHangService.updateProductQuantity(request.getMaTaiKhoan(), request.getMaSanPham(), request.getSoLuong());
            return new ApiResponse<>(HttpStatus.OK.value(), "Cập nhật số lượng thành công", null);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }

    /**
     * ✅ Xóa sản phẩm khỏi giỏ hàng
     * Body: { "maTaiKhoan": "...", "maSanPham": "..." }
     */
    @DeleteMapping("/remove")
    public ApiResponse<Void> removeProductFromCart(@RequestBody GioHangRequest request) {
        try {
            gioHangService.removeProductFromCart(request.getMaTaiKhoan(), request.getMaSanPham());
            return new ApiResponse<>(HttpStatus.OK.value(), "Đã xoá sản phẩm khỏi giỏ hàng", null);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }

    /**
     * ✅ Xóa toàn bộ giỏ hàng
     * Body: { "maTaiKhoan": "..." }
     */
    @DeleteMapping("/clear")
    public ApiResponse<Void> clearCart(@RequestBody GioHangRequest request) {
        try {
            gioHangService.clearCart(request.getMaTaiKhoan());
            return new ApiResponse<>(HttpStatus.OK.value(), "Đã xoá toàn bộ giỏ hàng", null);
        } catch (Exception e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
        }
    }
}
