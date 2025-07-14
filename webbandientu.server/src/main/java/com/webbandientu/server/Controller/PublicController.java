package com.webbandientu.server.Controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.webbandientu.server.DTO.DanhMucSanPhamDTO;
import com.webbandientu.server.DTO.SanPhamChiTietDTO;
import com.webbandientu.server.DTO.SanPhamResponseDTO;
import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Request.ApiResponse;
import com.webbandientu.server.Service.DanhMucSanPhamService;
import com.webbandientu.server.Service.SanPhamService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    @Autowired
    private DanhMucSanPhamService danhMucSanPhamService;

    @Autowired
    private SanPhamService sanPhamService;

    /**
     * API lấy tất cả danh mục sản phẩm
     */
    @GetMapping("/danh-muc")
    public ResponseEntity<ApiResponse<List<DanhMucSanPhamDTO>>> layTatCaDanhMuc() {
        try {
            List<DanhMucSanPhamEntity> list = danhMucSanPhamService.getAll();
            List<DanhMucSanPhamDTO> dtoList = list.stream()
                    .map(this::convertToDanhMucDTO)
                    .collect(Collectors.toList());
            if (dtoList.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(404, "Không tìm thấy danh mục nào.", null));
            }
            return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách danh mục thành công.", dtoList));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Lỗi hệ thống: " + e.getMessage(), null));
        }
    }

    /**
     * API lấy tất cả sản phẩm
     */
    @GetMapping("/san-pham/tat-ca")
    public ResponseEntity<ApiResponse<List<SanPhamResponseDTO>>> layTatCaSanPham() {
        List<SanPhamEntity> list = sanPhamService.getAll();
        List<SanPhamResponseDTO> dtoList = list.stream()
                .map(this::convertToSanPhamDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách sản phẩm thành công.", dtoList));
    }

    /**
     * API lấy sản phẩm theo mã danh mục
     */
    @GetMapping("/san-pham/theo-danh-muc/{maDanhMuc}")
    public ResponseEntity<ApiResponse<List<SanPhamResponseDTO>>> laySanPhamTheoDanhMuc(@PathVariable String maDanhMuc) {
        List<SanPhamEntity> list = sanPhamService.getByDanhMuc(maDanhMuc);
        if (list.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "Không tìm thấy sản phẩm thuộc danh mục này.", null));
        }
        List<SanPhamResponseDTO> dtoList = list.stream()
                .map(this::convertToSanPhamDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse<>(200, "Lấy sản phẩm theo danh mục thành công.", dtoList));
    }

    /**
     * API lấy sản phẩm mới nhất
     */
    @GetMapping("/san-pham/moi-nhat")
    public ResponseEntity<ApiResponse<List<SanPhamResponseDTO>>> laySanPhamMoiNhat(@RequestParam(defaultValue = "10") int limit) {
        List<SanPhamEntity> list = sanPhamService.getNewest(limit);
        List<SanPhamResponseDTO> dtoList = list.stream()
                .map(this::convertToSanPhamDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách sản phẩm mới nhất thành công.", dtoList));
    }

    /**
     * API lấy chi tiết sản phẩm
     */
    @GetMapping("/san-pham/{maSanPham}/chi-tiet")
    public ResponseEntity<ApiResponse<SanPhamChiTietDTO>> getChiTietSanPham(@PathVariable String maSanPham) {
        try {
            SanPhamChiTietDTO dto = sanPhamService.getChiTietSanPham(maSanPham);
            return ResponseEntity.ok(new ApiResponse<>(200, "Lấy chi tiết sản phẩm thành công.", dto));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "Không tìm thấy sản phẩm.", null));
        }
    }
    
    /**
     * API tìm kiếm sản phẩm theo tên
     */
    @GetMapping("/san-pham/tim-kiem")
    public ResponseEntity<ApiResponse<List<SanPhamResponseDTO>>> timKiemSanPham(
            @RequestParam String query,
            @RequestParam(required = false) String maDanhMuc,
            @RequestParam(required = false) String maThuongHieu,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String sort
    ) {
        try {
            List<SanPhamEntity> list = sanPhamService.searchByKeyword(query, maDanhMuc, maThuongHieu, minPrice, maxPrice, sort);
            if (list.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(404, "Không tìm thấy sản phẩm nào.", null));
            }
            List<SanPhamResponseDTO> dtoList = list.stream()
                    .map(this::convertToSanPhamDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse<>(200, "Tìm kiếm thành công.", dtoList));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Lỗi hệ thống: " + e.getMessage(), null));
        }
    }




    /**
     * Chuyển Entity danh mục sang DTO
     */
    private DanhMucSanPhamDTO convertToDanhMucDTO(DanhMucSanPhamEntity entity) {
        DanhMucSanPhamDTO dto = new DanhMucSanPhamDTO();
        dto.setMaDanhMuc(entity.getMaDanhMuc());
        dto.setTenDanhMuc(entity.getTenDanhMuc());
        dto.setIcon(entity.getIcon());
        dto.setMoTa(entity.getMoTa());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        return dto;
    }

    /**
     * Chuyển Entity sản phẩm sang DTO
     */
    private SanPhamResponseDTO convertToSanPhamDTO(SanPhamEntity entity) {
        SanPhamResponseDTO dto = new SanPhamResponseDTO();
        dto.setMaSanPham(entity.getMaSanPham());
        dto.setTenSanPham(entity.getTenSanPham());
        dto.setGia(entity.getGia());
        dto.setGiaKhuyenMai(entity.getGiaKhuyenMai());
        dto.setSoLuong(entity.getSoLuong());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        dto.setAnhChinh(entity.getAnhChinh());

        if (entity.getThuongHieu() != null) {
            dto.setMaThuongHieu(entity.getThuongHieu().getMaThuongHieu());
        }
        if (entity.getDanhMuc() != null) {
            dto.setMaDanhMuc(entity.getDanhMuc().getMaDanhMuc());
        }
        return dto;
    }
}
