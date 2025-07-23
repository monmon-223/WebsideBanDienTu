package com.webbandientu.server.KhachHangController;

import com.webbandientu.server.DTO.ChiTietGioHangDTO;
import com.webbandientu.server.Request.ApiResponse;
import com.webbandientu.server.Request.GioHangRequest;
import com.webbandientu.server.Service.GioHangService;
import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/gio-hang")
@RequiredArgsConstructor
public class GioHangController {
	@Autowired
    private GioHangService gioHangService;

    @GetMapping
    public ApiResponse<List<ChiTietGioHangDTO>> getCartDetails() {
        try {
            List<ChiTietGioHangEntity> chiTietList = gioHangService.getCartDetails();

            // Convert sang DTO
            List<ChiTietGioHangDTO> dtoList = chiTietList.stream().map(item -> {
                ChiTietGioHangDTO dto = new ChiTietGioHangDTO();
                dto.setMaChiTiet(item.getMaChiTiet());
                dto.setTenDanhMuc(item.getSanPham().getDanhMuc() != null ? item.getSanPham().getDanhMuc().getTenDanhMuc() : null);
                dto.setMaSanPham(item.getSanPham().getMaSanPham());
                dto.setTenSanPham(item.getSanPham().getTenSanPham());
                dto.setSoLuong(item.getSoLuong());
                dto.setGia(item.getSanPham().getGia());
                dto.setGiaKhuyenMai(item.getSanPham().getGiaKhuyenMai());
                dto.setAnhChinh(item.getSanPham().getAnhChinh());
                dto.setSoLuongConLai(item.getSanPham().getSoLuong());
                dto.setSpDaXoa(item.getSanPham().isDaXoa());


                
                return dto;
            }).collect(Collectors.toList());

            return new ApiResponse<>(HttpStatus.OK.value(), "Lấy giỏ hàng thành công", dtoList);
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
