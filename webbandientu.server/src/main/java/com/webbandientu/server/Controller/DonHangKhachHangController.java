package com.webbandientu.server.Controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.webbandientu.server.DTO.CapNhatDiaChiRequestDTO;
import com.webbandientu.server.DTO.DonHangChiTietKhachHangDTO;
import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.KhuyenMaiDTO;
import com.webbandientu.server.DTO.KiemTraTonKhoDTO;
import com.webbandientu.server.DTO.TaoDonHangRequestDTO;
import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Entity.GioHangEntity;
import com.webbandientu.server.Entity.KhuyenMaiEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.ChiTietGioHangRepository;
import com.webbandientu.server.Repository.GioHangRepository;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Request.ApiResponse;
import com.webbandientu.server.Service.DonHangService;
import com.webbandientu.server.Service.KhuyenMaiService;
import com.webbandientu.server.Service.OrderMailService;
import com.webbandientu.server.Service.PayOSService;
import com.webbandientu.server.Service.VnPayService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/don-hang")
public class DonHangKhachHangController {

    @Autowired
    private DonHangService donHangService;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private GioHangRepository gioHangRepository;

    @Autowired
    private ChiTietGioHangRepository chiTietGioHangRepository;
    
    @Autowired
    private KhuyenMaiService khuyenMaiService;

    @Autowired
    private PayOSService payOSService;
    
    @Autowired
    private VnPayService vnPayService;
    
    @Autowired
    private OrderMailService orderMailService;


    // ✅ API lấy tất cả đơn hàng của khách hàng
    @GetMapping("/khach-hang/tat-ca")
    public ResponseEntity<List<DonHangChiTietKhachHangDTO>> layTatCaDonHangKhachHang(HttpServletRequest request) {
        List<DonHangChiTietKhachHangDTO> list = donHangService.layTatCaDonHangTheoKhachHang(request);
        return ResponseEntity.ok(list);
    }

    // ✅ API lấy đơn hàng theo trạng thái
    @GetMapping("/khach-hang/trang-thai/{trangThai}")
    public ResponseEntity<List<DonHangChiTietKhachHangDTO>> layDonHangTrangThaiKhachHang(@PathVariable String trangThai, HttpServletRequest request) {
        List<DonHangChiTietKhachHangDTO> list = donHangService.layDonHangTheoTrangThaiKhachHang(trangThai, request);
        return ResponseEntity.ok(list);
    }

    // ✅ Lấy thông tin thanh toán tạm thời
    @GetMapping("/tong-tien")
    public ResponseEntity<?> getThongTinThanhToanTamThoi() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        
        TaiKhoanEntity user = taiKhoanRepository.findByEmailAndDaXoaFalse(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));


        GioHangEntity gioHang = gioHangRepository.findByTaiKhoan(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));

        List<ChiTietGioHangEntity> list = chiTietGioHangRepository.findByGioHang(gioHang);
        if (list.isEmpty()) {
            return ResponseEntity.badRequest().body("Giỏ hàng trống");
        }

        BigDecimal tongTien = list.stream()
                .map(ct -> {
                    BigDecimal gia = ct.getSanPham().getGiaKhuyenMai() != null
                            ? ct.getSanPham().getGiaKhuyenMai()
                            : ct.getSanPham().getGia();
                    return gia.multiply(BigDecimal.valueOf(ct.getSoLuong()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String noiDung = "thanhtoan_" + user.getMaTaiKhoan() + "_tamthoi";

        Map<String, Object> result = new HashMap<>();
        result.put("tongTien", tongTien.longValue());
        result.put("noiDungChuyenKhoan", noiDung);

        return ResponseEntity.ok(result);
    }

    @PostMapping("/thanh-toan")
    public ResponseEntity<DonHangResponseDTO> thanhToan(@RequestBody TaoDonHangRequestDTO request) {
        DonHangEntity donHang = donHangService.taoDonHang(request);
        DonHangResponseDTO response = donHangService.convertToResponseDTO(donHang);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/tao-don-hang-cod")
    public ResponseEntity<?> createDonHangCOD(@RequestBody TaoDonHangRequestDTO request) {
        try {
            donHangService.kiemTraTonKho(request.getItems());
            DonHangEntity donHang = donHangService.taoDonHang(request);
            donHangService.xoaChiTietGioHangTheoDanhSach(request.getItems());
            DonHangResponseDTO response = donHangService.convertToResponseDTO(donHang);
            khuyenMaiService.tru1Luot(request.getMaGiamGia());
 
            String email = request.getUserInfo().getEmail();

            // Gửi mail: đặt COD => chưa thanh toán
            orderMailService.sendOrderPlacedEmail(email, response, false, null);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Có lỗi khi tạo đơn hàng: " + ex.getMessage());
        }
    }

 // ✅ API thanh toán qua PayOS
    @PostMapping("/tao-don-hang-payos")
    public ResponseEntity<?> createPayment(@RequestBody TaoDonHangRequestDTO request) {
        try {
            DonHangEntity donHang = donHangService.taoDonHang(request);

            Long orderCode = System.currentTimeMillis();
            String returnUrl = "http://tech-store.io.vn/thanh-toan-ket-qua?orderCode=" + orderCode + "&status=PAID";
            String cancelUrl = "http://tech-store.io.vn/thanh-toan-ket-qua?orderCode=" + orderCode + "&status=CANCELLED";

            String description = "DH#" + donHang.getMaDonHang().substring(0, 8);
            if (description.length() > 25) {
                description = description.substring(0, 25);
            }

            donHang.setOrderCode(orderCode);
            donHangService.updateDonHang(donHang.getMaDonHang(), donHang);
            
            Long tongTienSauGiamLong = donHang.getTongTienSauGiam();
            Long tongTienTruocGiamLong = donHang.getTongTienTruocGiam();

            BigDecimal tongTienSauGiam = tongTienSauGiamLong != null ? BigDecimal.valueOf(tongTienSauGiamLong) : null;
            BigDecimal tongTienTruocGiam = tongTienTruocGiamLong != null ? BigDecimal.valueOf(tongTienTruocGiamLong) : BigDecimal.ZERO;

            BigDecimal amountToPay = (tongTienSauGiam != null && tongTienSauGiam.compareTo(BigDecimal.ZERO) > 0)
                    ? tongTienSauGiam
                    : tongTienTruocGiam;

            long tongTien = amountToPay.longValue();

            String paymentUrl = payOSService.createPaymentUrl(
                    orderCode,
                    tongTien,
                    description,
                    returnUrl,
                    cancelUrl
            );


            Map<String, String> result = new HashMap<>();
            result.put("paymentUrl", paymentUrl);
            khuyenMaiService.tru1Luot(request.getMaGiamGia());
            
            DonHangResponseDTO response = donHangService.convertToResponseDTO(donHang);
            String email = request.getUserInfo().getEmail();
            orderMailService.sendOrderPlacedEmail(email, response, false, paymentUrl);

            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Có lỗi khi xử lý thanh toán: " + ex.getMessage());
        }
    }
    
    @PostMapping("/tao-don-hang-vnpay")
    public ResponseEntity<?> createPaymentVNPAY(@RequestBody TaoDonHangRequestDTO request, HttpServletRequest httpReq) {
        try {
            DonHangEntity donHang = donHangService.taoDonHang(request);

            Long orderCode = System.currentTimeMillis();
            donHang.setOrderCode(orderCode);
            donHangService.updateDonHang(donHang.getMaDonHang(), donHang);

            Long tongTienSauGiamLong = donHang.getTongTienSauGiam();
            Long tongTienTruocGiamLong = donHang.getTongTienTruocGiam();

            BigDecimal tongTienSauGiam = tongTienSauGiamLong != null ? BigDecimal.valueOf(tongTienSauGiamLong) : null;
            BigDecimal tongTienTruocGiam = tongTienTruocGiamLong != null ? BigDecimal.valueOf(tongTienTruocGiamLong) : BigDecimal.ZERO;

            BigDecimal amountToPay = (tongTienSauGiam != null && tongTienSauGiam.compareTo(BigDecimal.ZERO) > 0)
                    ? tongTienSauGiam
                    : tongTienTruocGiam;

            long tongTien = amountToPay.longValue();
            String clientIp = httpReq.getRemoteAddr();

            String paymentUrl = vnPayService.createPaymentUrl(tongTien, clientIp);

            Map<String, String> result = new HashMap<>();
            result.put("paymentUrl", paymentUrl);
            khuyenMaiService.tru1Luot(request.getMaGiamGia());
            
            DonHangResponseDTO response = donHangService.convertToResponseDTO(donHang);
            String email = request.getUserInfo().getEmail();
            orderMailService.sendOrderPlacedEmail(email, response, false, paymentUrl);

            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Có lỗi khi xử lý VNPAY: " + ex.getMessage());
        }
    }


    // ✅ Callback PayOS - update trạng thái an toàn
    @PostMapping("/callback-thanh-toan")
    public ResponseEntity<String> callbackThanhToan(@RequestBody Map<String, Object> payload) {
        try {
            // Lấy data từ payload gửi từ PayOS
            Map<String, Object> data = (Map<String, Object>) payload.get("data");
            if (data == null) {
                return ResponseEntity.badRequest().body("Payload không chứa 'data'");
            }

            Object orderCodeObj = data.get("orderCode");
            if (orderCodeObj == null) {
                return ResponseEntity.badRequest().body("Không tìm thấy orderCode trong dữ liệu");
            }

            Long orderCode = Long.parseLong(orderCodeObj.toString());
            String status = payload.get("code").toString(); // "00" = thành công, "01" = hủy

            Optional<DonHangEntity> optDonHang = donHangService.findByOrderCode(orderCode);
            if (optDonHang.isEmpty()) {
                return ResponseEntity.badRequest().body("Không tìm thấy đơn hàng với orderCode: " + orderCode);
            }

            DonHangEntity donHang = optDonHang.get();

            // Cập nhật trạng thái đơn hàng tùy theo kết quả thanh toán
            if ("00".equalsIgnoreCase(status)) {
                if ("ChoThanhToan".equalsIgnoreCase(donHang.getTrangThai())) {
                    donHang.setTrangThai("DangVanChuyen");
                }
            } else if ("01".equalsIgnoreCase(status)) {
                if ("ChoThanhToan".equalsIgnoreCase(donHang.getTrangThai())) {
                    donHang.setTrangThai("DaHuy");
                }
            }

            donHang.setNgayCapNhat(LocalDateTime.now());
            donHangService.updateDonHang(donHang.getMaDonHang(), donHang);

            return ResponseEntity.ok("Đã cập nhật trạng thái đơn hàng theo callback từ PayOS");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Lỗi xử lý callback PayOS: " + e.getMessage());
        }
    }
    
    
//    @GetMapping("/khuyen-mai/apply")
//    public ResponseEntity<?> applyKhuyenMai(@RequestParam("maGiamGia") String maGiamGia) {
//        Optional<KhuyenMaiEntity> optional = khuyenMaiService.findByMaGiamGia(maGiamGia);
//        if (optional.isEmpty()) {
//            return ResponseEntity
//                    .status(HttpStatus.BAD_REQUEST)
//                    .body(new ApiResponse<>(400, "Mã giảm giá không tồn tại.", null));
//        }
//
//        KhuyenMaiEntity khuyenMai = optional.get();
//        if (!khuyenMai.isValid()) {
//            return ResponseEntity
//                    .status(HttpStatus.BAD_REQUEST)
//                    .body(new ApiResponse<>(400, "Mã giảm giá không còn hiệu lực.", null));
//        }
//
//        KhuyenMaiDTO dto = convertToKhuyenMaiDTO(khuyenMai);
//        return ResponseEntity
//                .ok(new ApiResponse<>(200, "Áp dụng mã giảm giá thành công.", dto));
//    }


    @GetMapping("/return-url")
    public ResponseEntity<String> handleReturnUrl(
            @RequestParam("orderCode") Long orderCode,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "cancel", defaultValue = "false") boolean cancel
    ) {
        Optional<DonHangEntity> optional = donHangService.findByOrderCode(orderCode);
        if (optional.isEmpty()) {
            return ResponseEntity.badRequest().body("Không tìm thấy đơn hàng với orderCode: " + orderCode);
        }

        DonHangEntity donHang = optional.get();

        if (cancel) {
            donHang.setTrangThai("DaHuy");
        } else if ("PAID".equalsIgnoreCase(status)) {
            donHang.setTrangThai("DangVanChuyen");
        } else {
            donHang.setTrangThai("ChoThanhToan"); // fallback hoặc trạng thái chưa thanh toán
        }

        donHang.setNgayCapNhat(LocalDateTime.now());
        donHangService.updateDonHang(donHang.getMaDonHang(), donHang);

        return ResponseEntity.ok("Cập nhật trạng thái đơn hàng từ return-url thành công");
    }


    
    @GetMapping("/khuyen-mai/apply")
    public ResponseEntity<?> applyKhuyenMai(@RequestParam("maGiamGia") String maGiamGia) {
        Optional<KhuyenMaiEntity> optional = khuyenMaiService.findByMaGiamGia(maGiamGia);
        if (optional.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(400, "Mã giảm giá không tồn tại.", null));
        }

        KhuyenMaiEntity khuyenMai = optional.get();
        if (!khuyenMai.isValid()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(400, "Mã giảm giá không còn hiệu lực.", null));
        }

        KhuyenMaiDTO dto = convertToKhuyenMaiDTO(khuyenMai);
        return ResponseEntity
                .ok(new ApiResponse<>(200, "Áp dụng mã giảm giá thành công.", dto));
    }
    
    
 // ✅ Cập nhật địa chỉ giao hàng cho KH (chỉ khi đơn Chờ xử lý)
    @PutMapping("/{maDonHang}/dia-chi")
    public ResponseEntity<?> capNhatDiaChiGiaoHang(
            @PathVariable String maDonHang,
            @Valid @RequestBody CapNhatDiaChiRequestDTO req
    ) {
        // Lấy user hiện tại theo email 
        
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;

        if (principal instanceof org.springframework.security.core.userdetails.User u) {
            email = u.getUsername();
        } else if (principal instanceof TaiKhoanEntity tk) {
            email = tk.getEmail();
        } else if (principal instanceof String s) {
            email = s; // có thể đã là email
        } else {
            email = SecurityContextHolder.getContext().getAuthentication().getName();
        }

        System.out.println("Email----------" + email);

        
 
        TaiKhoanEntity user = taiKhoanRepository.findByEmailAndDaXoaFalse(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"+ email));

        try {
            DonHangEntity updated = donHangService.capNhatDiaChiGiaoHangChoKhach(maDonHang, user, req.getDiaChiGiaoHang().trim());
            return ResponseEntity.ok("Cập nhật địa chỉ giao hàng thành công");
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Có lỗi khi cập nhật địa chỉ: " + ex.getMessage());
        }
    }




    // Các API CRUD admin (giữ nguyên)
    @PostMapping
    public ResponseEntity<DonHangEntity> createDonHang(@RequestBody DonHangEntity donHang) {
        DonHangEntity created = donHangService.createDonHang(donHang);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{maDonHang}")
    public ResponseEntity<DonHangEntity> updateDonHang(@PathVariable String maDonHang, @RequestBody DonHangEntity donHang) {
        DonHangEntity updated = donHangService.updateDonHang(maDonHang, donHang);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{maDonHang}")
    public ResponseEntity<Void> deleteDonHang(@PathVariable String maDonHang) {
        donHangService.deleteDonHang(maDonHang);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{maDonHang}")
    public ResponseEntity<DonHangEntity> getById(@PathVariable String maDonHang) {
        Optional<DonHangEntity> result = donHangService.getDonHangById(maDonHang);
        return result.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }


    @GetMapping("/trang-thai/{trangThai}")
    public ResponseEntity<List<DonHangEntity>> getByTrangThai(@PathVariable String trangThai) {
        return ResponseEntity.ok(donHangService.getDonHangsByTrangThai(trangThai));
    }

    @GetMapping("/nguoi-tao/{nguoiTaoId}")
    public ResponseEntity<List<DonHangEntity>> getByNguoiTao(@PathVariable String nguoiTaoId) {
        return ResponseEntity.ok(donHangService.getDonHangsByNguoiTao(nguoiTaoId));
    }

    @GetMapping("/loc")
    public ResponseEntity<List<DonHangEntity>> getByTrangThaiAndNguoiTao(@RequestParam String trangThai, @RequestParam String nguoiTaoId) {
        return ResponseEntity.ok(donHangService.getDonHangsByTrangThaiAndNguoiTao(trangThai, nguoiTaoId));
    }

    @GetMapping("/dto/{maDonHang}")
    public ResponseEntity<DonHangResponseDTO> getDTOById(@PathVariable String maDonHang) {
        Optional<DonHangEntity> entity = donHangService.getDonHangById(maDonHang);
        return entity.map(donHangService::convertToResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/kiemtratonkho")
    public String kiemTraTonKho(@RequestBody List<KiemTraTonKhoDTO> listCheck) throws Exception {
        donHangService.kiemTraTonKho(listCheck);
        return "Tất cả sản phẩm đều đủ tồn kho";
    }
    
    @PutMapping("/{maDonHang}/trang-thai")
    public ResponseEntity<?> updateTrangThaiDonHang(
            @PathVariable String maDonHang,
            @RequestBody Map<String, String> body) {

        Optional<DonHangEntity> optional = donHangService.getDonHangById(maDonHang);
        if (optional.isEmpty()) {
            return ResponseEntity.status(404).body("Không tìm thấy đơn hàng");
        }

        String newStatus = body.get("trangThai");
        if (newStatus == null || newStatus.isBlank()) {
            return ResponseEntity.badRequest().body("Thiếu trường trạng thái");
        }

        DonHangEntity donHang = optional.get();
        donHang.setTrangThai(newStatus);
        donHang.setNgayCapNhat(LocalDateTime.now());

        DonHangEntity updated = donHangService.updateDonHang(maDonHang, donHang);
        return ResponseEntity.ok("Đã cập nhật trạng thái đơn hàng");
    }
    
    
    private KhuyenMaiDTO convertToKhuyenMaiDTO(KhuyenMaiEntity entity) {
        if (entity == null) return null;

        KhuyenMaiDTO dto = new KhuyenMaiDTO();
        dto.setMaKhuyenMai(entity.getMaKhuyenMai());
        dto.setTenKhuyenMai(entity.getTenKhuyenMai());
        dto.setPhanTramGiam(entity.getPhanTramGiam());
        dto.setSoTienGiam(entity.getSoTienGiam());
        dto.setNgayBatDau(entity.getNgayBatDau());
        dto.setNgayKetThuc(entity.getNgayKetThuc());
        dto.setMaGiamGia(entity.getMaGiamGia());
        return dto;
    }

}
