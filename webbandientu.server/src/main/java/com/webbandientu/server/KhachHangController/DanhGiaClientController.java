package com.webbandientu.server.KhachHangController;


import com.webbandientu.server.DTO.DanhGiaSanPhamDTO;
import com.webbandientu.server.DTO.KiemTraDanhGiaRequestDTO;
import com.webbandientu.server.DTO.KiemTraDanhGiaResponseDTO;
import com.webbandientu.server.Entity.DanhGiaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.ChiTietDonHangRepository;
import com.webbandientu.server.Repository.DanhGiaRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Repository.ThongTinNguoiDungRepository;
import com.webbandientu.server.Request.ApiResponse;
import com.webbandientu.server.Service.DanhGiaService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/danh-gia")
@RequiredArgsConstructor
public class DanhGiaClientController {

    @Autowired private DanhGiaRepository danhGiaRepo;
    @Autowired private DanhGiaService danhGiaService;
    @Autowired private ChiTietDonHangRepository chiTietDonHangRepository;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private SanPhamRepository sanPhamRepo;
    @Autowired private ThongTinNguoiDungRepository thongTinRepo;


    /**
     * Kiểm tra khả năng đánh giá (POST)
     */
//    @PostMapping("/kiem-tra")
//    public ResponseEntity<ApiResponse<KiemTraDanhGiaResponseDTO>> kiemTraDanhGia(
//            @RequestBody KiemTraDanhGiaRequestDTO request) {
//        try {
//            KiemTraDanhGiaResponseDTO response = danhGiaService.kiemTraDanhGia(
//                request.getMaTaiKhoan(), request.getMaSanPham()
//            );
//            return ResponseEntity.ok(new ApiResponse<>(200, "Kiểm tra thành công", response));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(new ApiResponse<>(500, "Lỗi: " + e.getMessage(), null));
//        }
//    }

    /**
     * Thêm đánh giá mới
     */
    @PostMapping("/them")
    public ResponseEntity<?> themDanhGia(@RequestBody DanhGiaSanPhamDTO dto) {
        try {
            SanPhamEntity sanPham = sanPhamRepo.findById(dto.getMaSanPham())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));
            TaiKhoanEntity taiKhoan = taiKhoanRepo.findById(dto.getMaTaiKhoan())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

            DanhGiaSanPhamEntity dg = new DanhGiaSanPhamEntity();
            dg.setMaDanhGia(UUID.randomUUID().toString());
            dg.setSanPham(sanPham);
            dg.setTaiKhoan(taiKhoan);
            dg.setDiemDanhGia(dto.getDiemDanhGia());
            dg.setNoiDung(dto.getNoiDung());
            dg.setReply(null);
            dg.setNgayTao(LocalDateTime.now());
            dg.setNguoiTao(taiKhoan);
            dg.setDaXoa(false);

            danhGiaRepo.save(dg);
            return ResponseEntity.ok("Đánh giá đã được ghi nhận.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Sửa đánh giá
     */
    @PutMapping("/sua/{maDanhGia}")
    public ResponseEntity<?> suaDanhGia(@PathVariable String maDanhGia, @RequestBody DanhGiaSanPhamDTO dto) {
        try {
            DanhGiaSanPhamEntity dg = danhGiaRepo.findById(maDanhGia)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));
            dg.setDiemDanhGia(dto.getDiemDanhGia());
            dg.setNoiDung(dto.getNoiDung());
            dg.setNgayTao(LocalDateTime.now());
            danhGiaRepo.save(dg);
            return ResponseEntity.ok("Cập nhật đánh giá thành công.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Xoá đánh giá
     */
    @DeleteMapping("/xoa/{maDanhGia}")
    public ResponseEntity<?> xoaDanhGia(@PathVariable String maDanhGia) {
        try {
            DanhGiaSanPhamEntity dg = danhGiaRepo.findById(maDanhGia)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));
            danhGiaRepo.delete(dg);
            return ResponseEntity.ok("Xóa đánh giá thành công.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }
}
