package com.webbandientu.server.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<ApiResponse<List<DanhMucSanPhamEntity>>> layTatCaDanhMuc() {
        try {
            List<DanhMucSanPhamEntity> list = danhMucSanPhamService.getAll();
            if (list.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(404, "Không tìm thấy danh mục nào.", null));
            }
            return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách danh mục thành công.", list));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Lỗi hệ thống: " + e.getMessage(), null));
        }
    }

    /**
     * API lấy tất cả sản phẩm
     */
    @GetMapping("/san-pham/tat-ca")
    public ResponseEntity<ApiResponse<List<SanPhamEntity>>> layTatCaSanPham() {
        List<SanPhamEntity> list = sanPhamService.getAll();
        return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách sản phẩm thành công.", list));
    }

    /**
     * API lấy sản phẩm theo mã danh mục
     */
    @GetMapping("/san-pham/theo-danh-muc/{maDanhMuc}")
    public ResponseEntity<ApiResponse<List<SanPhamEntity>>> laySanPhamTheoDanhMuc(@PathVariable String maDanhMuc) {
        List<SanPhamEntity> list = sanPhamService.getByDanhMuc(maDanhMuc);
        if (list.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "Không tìm thấy sản phẩm thuộc danh mục này.", null));
        }
        return ResponseEntity.ok(new ApiResponse<>(200, "Lấy sản phẩm theo danh mục thành công.", list));
    }

    /**
     * API lấy sản phẩm mới nhất
     */
    @GetMapping("/san-pham/moi-nhat")
    public ResponseEntity<ApiResponse<List<SanPhamEntity>>> laySanPhamMoiNhat(@RequestParam(defaultValue = "10") int limit) {
        List<SanPhamEntity> list = sanPhamService.getNewest(limit);
        return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách sản phẩm mới nhất thành công.", list));
    }
}
