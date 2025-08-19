package com.webbandientu.server.Controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.webbandientu.server.DTO.BannerQuangCaoResponseDTO;
import com.webbandientu.server.DTO.ChiTietDonHangResponseDTO;
import com.webbandientu.server.DTO.DanhGiaSanPhamDTO;
import com.webbandientu.server.DTO.DanhMucSanPhamDTO;
import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.KiemTraDanhGiaResponseDTO;
import com.webbandientu.server.DTO.SanPhamChiTietDTO;
import com.webbandientu.server.DTO.SanPhamResponseDTO;
import com.webbandientu.server.Entity.DanhGiaSanPhamEntity;
import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import com.webbandientu.server.Entity.HanhViNguoiDungEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.ChiTietDonHangRepository;
import com.webbandientu.server.Repository.DanhGiaRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Repository.ThongTinNguoiDungRepository;
import com.webbandientu.server.Request.ApiResponse;
import com.webbandientu.server.Security.JwtTokenUtil;
import com.webbandientu.server.Service.ChiTietDonHangService;
import com.webbandientu.server.Service.DanhGiaService;
import com.webbandientu.server.Service.DanhMucSanPhamService;
import com.webbandientu.server.Service.DonHangService;
import com.webbandientu.server.Service.HanhViNguoiDungService;
import com.webbandientu.server.Service.SanPhamService;
import com.webbandientu.server.Service.BannerQuangCaoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    // ================== 🔌 INJECTION CÁC SERVICE ==================

	@Autowired private DanhMucSanPhamService danhMucSanPhamService;
    @Autowired private SanPhamService sanPhamService;
    @Autowired private DonHangService donHangService;
    @Autowired private ChiTietDonHangService chiTietDonHangService;
    @Autowired private BannerQuangCaoService bannerService;
    @Autowired private DanhGiaRepository danhGiaRepo;
    @Autowired private SanPhamRepository sanPhamRepo;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private ThongTinNguoiDungRepository thongTinRepo;
    @Autowired private ChiTietDonHangRepository chiTietDonHangRepository;
    @Autowired private DanhGiaService danhGiaService;

    // ==== THÊM 2 AUTOWIRED MỚI ====
    @Autowired private JwtTokenUtil jwtTokenUtil;
    @Autowired private HanhViNguoiDungService hanhViNguoiDungService;
    // ================== 🗂 API DANH MỤC SẢN PHẨM ==================

    /**
     * API lấy tất cả danh mục sản phẩm
     */
    @GetMapping("/danh-muc")
    public ResponseEntity<ApiResponse<List<DanhMucSanPhamDTO>>> layTatCaDanhMuc() {
        try {
            List<DanhMucSanPhamDTO> dtoList = danhMucSanPhamService.getAll().stream()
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

    // ================== 🛒 API SẢN PHẨM ==================

    /**
     * API lấy tất cả sản phẩm
     */
    @GetMapping("/san-pham/tat-ca")
    public ResponseEntity<ApiResponse<List<SanPhamResponseDTO>>> layTatCaSanPham() {
        List<SanPhamResponseDTO> dtoList = sanPhamService.getAll().stream()
                .map(this::convertToSanPhamDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách sản phẩm thành công.", dtoList));
    }

    /**
     * API lấy sản phẩm theo danh mục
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
     * API lấy sản phẩm mới nhất (theo giới hạn limit)
     */
    @GetMapping("/san-pham/moi-nhat")
    public ResponseEntity<ApiResponse<List<SanPhamResponseDTO>>> laySanPhamMoiNhat(@RequestParam(defaultValue = "10") int limit) {
        List<SanPhamResponseDTO> dtoList = sanPhamService.getNewest(limit).stream()
                .map(this::convertToSanPhamDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách sản phẩm mới nhất thành công.", dtoList));
    }
    
  
    /**
     * API lấy sản phẩm bán chạy nhất (top theo số lượng bán)
     */
    @GetMapping("/san-pham/ban-chay")
    public ResponseEntity<ApiResponse<List<SanPhamResponseDTO>>> laySanPhamBanChay(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<SanPhamEntity> list = sanPhamService.getTopBanChay(limit);
            if (list.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(404, "Không có sản phẩm bán chạy nào.", null));
            }

            List<SanPhamResponseDTO> dtoList = list.stream()
                    .map(this::convertToSanPhamDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách sản phẩm bán chạy thành công.", dtoList));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Lỗi hệ thống: " + e.getMessage(), null));
        }
    }
    
    /**
     * API lấy sản phẩm Khuyến Mãi
     */
    
    @GetMapping("/san-pham/khuyen-mai")
    public ResponseEntity<ApiResponse<List<SanPhamResponseDTO>>> laySanPhamKhuyenMai(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<SanPhamEntity> list = sanPhamService.getSanPhamsCoKhuyenMai(limit);

            if (list.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(404, "Không có sản phẩm khuyến mãi nào.", null));
            }

            List<SanPhamResponseDTO> dtoList = list.stream()
                    .map(this::convertToSanPhamDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(new ApiResponse<>(200, "Lấy danh sách sản phẩm khuyến mãi thành công.", dtoList));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Lỗi hệ thống: " + e.getMessage(), null));
        }
    }




    /**
     * API lấy chi tiết sản phẩm
     * Nếu có token thì lưu lại sự kiện "VIEW" vào bảng HanhViNguoiDung
     */
    @GetMapping("/san-pham/{maSanPham}/chi-tiet")
    public ResponseEntity<ApiResponse<SanPhamChiTietDTO>> getChiTietSanPham(
            @PathVariable String maSanPham,
            @RequestParam(required = false, name = "token") String token,
            @org.springframework.web.bind.annotation.RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        try {
            // Lấy chi tiết sản phẩm
            SanPhamChiTietDTO dto = sanPhamService.getChiTietSanPham(maSanPham);

            // Ưu tiên token từ Header nếu có
            String finalToken = null;
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                finalToken = authHeader.substring(7);
            } else if (token != null && !token.isBlank()) {
                finalToken = token;
            }

            // Nếu có token -> Giải mã và ghi lại hành vi "VIEW"
            if (finalToken != null && !finalToken.isBlank()) {
                try {
                    String maTaiKhoan = jwtTokenUtil.getUserIdFromToken(finalToken);
                    if (maTaiKhoan != null && !maTaiKhoan.isBlank()) {
                        // Tạo log hành vi
                        HanhViNguoiDungEntity hv = new HanhViNguoiDungEntity();
                        hv.setMaHanhVi(UUID.randomUUID().toString());
                        hv.setLoaiHanhVi("view");
                        hv.setThoiGian(LocalDateTime.now());

                        // Chỉ set khóa chính, không cần load full entity
                        SanPhamEntity sp = new SanPhamEntity();
                        sp.setMaSanPham(maSanPham);
                        hv.setSanPham(sp);

                        TaiKhoanEntity tk = new TaiKhoanEntity();
                        tk.setMaTaiKhoan(maTaiKhoan);
                        hv.setTaiKhoan(tk);

                        hanhViNguoiDungService.save(hv);
                    }
                } catch (Exception ex) {
                    System.out.println("Bỏ qua log VIEW vì token không hợp lệ: " + ex.getMessage());
                }
            }

            return ResponseEntity.ok(new ApiResponse<>(200, "Lấy chi tiết sản phẩm thành công.", dto));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "Không tìm thấy sản phẩm.", null));
        }
    }



    /**
     * API tìm kiếm sản phẩm theo từ khoá và bộ lọc
     */
    @GetMapping("/san-pham/tim-kiem")
    public ResponseEntity<ApiResponse<List<SanPhamResponseDTO>>> timKiemSanPham(
            @RequestParam String query,
            @RequestParam(required = false) String maDanhMuc,
            @RequestParam(required = false) String maThuongHieu,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String sort) {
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

    // ================== 📦 API ĐƠN HÀNG ==================

    /**
     * Lấy danh sách đơn hàng của người dùng
     */
    @GetMapping("/don-hang")
    public ResponseEntity<List<DonHangResponseDTO>> getDonHangByNguoiTao(@RequestParam String maTaiKhoan) {
        List<DonHangResponseDTO> dtoList = donHangService.getDonHangsByNguoiTao(maTaiKhoan).stream()
                .map(donHangService::convertToResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    /**
     * Lấy chi tiết đơn hàng
     */
    @GetMapping("/don-hang/{maDonHang}/chi-tiet")
    public ResponseEntity<List<ChiTietDonHangResponseDTO>> getChiTietDonHangsByDonHangId(@PathVariable String maDonHang) {
        List<ChiTietDonHangResponseDTO> dtoList = chiTietDonHangService.getChiTietDonHangsByDonHangId(maDonHang).stream()
                .map(chiTietDonHangService::convertToResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    /**
     * Xoá đơn hàng theo mã
     */
    @DeleteMapping("/don-hang/{maDonHang}")
    public ResponseEntity<Void> delete(@PathVariable String maDonHang) {
        donHangService.deleteDonHang(maDonHang);
        return ResponseEntity.ok().build();
    }

    // ================== ⭐ API ĐÁNH GIÁ SẢN PHẨM ==================



    /**
     * Lấy danh sách đánh giá theo mã sản phẩm
     */
    @GetMapping("/danh-gia/{maSanPham}")
    public ResponseEntity<List<DanhGiaSanPhamDTO>> getDanhGiaBySanPham(@PathVariable String maSanPham) {
        List<DanhGiaSanPhamDTO> danhGias = danhGiaRepo.findBySanPham_MaSanPham(maSanPham).stream().map(entity -> {
            DanhGiaSanPhamDTO dto = DanhGiaSanPhamDTO.fromEntity(entity);
            thongTinRepo.findByTaiKhoan_MaTaiKhoan(entity.getTaiKhoan().getMaTaiKhoan())
                .ifPresent(info -> {
                    dto.setHoTenNguoiDanhGia(info.getHoTen());
                    dto.setAvatarNguoiDanhGia(info.getAnhDaiDien());
                });
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(danhGias);
    }

    

    @GetMapping("/danh-gia/kiem-tra")
    public ResponseEntity<ApiResponse<KiemTraDanhGiaResponseDTO>> kiemTraDanhGia(
            @RequestParam String maTaiKhoan,
            @RequestParam String maSanPham) {
        try {
            // gọi service chính
            boolean coTheDanhGia = danhGiaService.coTheDanhGia(maTaiKhoan, maSanPham);

            // lấy chi tiết bổ sung
            int count = chiTietDonHangRepository.countUserPurchasedProduct(maTaiKhoan, maSanPham);
            boolean daMua = count > 0;

            boolean daDanhGia = danhGiaRepo.existsBySanPham_MaSanPhamAndTaiKhoan_MaTaiKhoanAndDaXoaFalse(maSanPham, maTaiKhoan);

            KiemTraDanhGiaResponseDTO response = new KiemTraDanhGiaResponseDTO(daMua, daDanhGia, coTheDanhGia);
            return ResponseEntity.ok(new ApiResponse<>(200, "Kiểm tra thành công", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Lỗi: " + e.getMessage(), null));
        }
    }



    /**
     * Thêm đánh giá mới
     */
    @PostMapping("/danh-gia/them")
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
    @PutMapping("/danh-gia/sua/{maDanhGia}")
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
    @DeleteMapping("/danh-gia/xoa/{maDanhGia}")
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
    
    // ================== 📦 API BANNER ==================
    @GetMapping("/banner/hien-thi")
    public ResponseEntity<ApiResponse<List<BannerQuangCaoResponseDTO>>> layBannerChoClient() {
        List<BannerQuangCaoResponseDTO> banners = bannerService.getBannersForClient(LocalDateTime.now());
        return ResponseEntity.ok(new ApiResponse<>(200, "Lấy banner cho client thành công.", banners));
    }

    // ================== 🛠️ HÀM CHUYỂN ĐỔI DTO ==================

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

        if (entity.getDanhMuc() != null)
            dto.setMaDanhMuc(entity.getDanhMuc().getMaDanhMuc());

        if (entity.getThuongHieu() != null) {
            dto.setMaThuongHieu(entity.getThuongHieu().getMaThuongHieu());
            dto.setTenThuongHieu(entity.getThuongHieu().getTenThuongHieu()); // 🔹 thêm dòng này
        }

        
        dto.setDaBan(entity.getDaBan());
        
        return dto;
        

    }
}
