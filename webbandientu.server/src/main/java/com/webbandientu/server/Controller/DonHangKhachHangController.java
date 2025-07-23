package com.webbandientu.server.Controller;

import com.webbandientu.server.DTO.DonHangChiTietKhachHangDTO;
import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.KiemTraTonKhoDTO;
import com.webbandientu.server.DTO.TaoDonHangRequestDTO;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Entity.KhuyenMaiEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.GioHangEntity;
import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Repository.GioHangRepository;
import com.webbandientu.server.Repository.ChiTietGioHangRepository;
import com.webbandientu.server.Repository.KhuyenMaiRepository;
import com.webbandientu.server.Service.DonHangService;
import com.webbandientu.server.Service.PayOSService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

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
    private KhuyenMaiRepository khuyenMaiRepository;

    @Autowired
    private PayOSService payOSService;
    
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
    
    @GetMapping("/kiem-tra-ma-giam/{ma}")
    public ResponseEntity<?> kiemTraMaGiamGia(@PathVariable String ma) {
        Optional<KhuyenMaiEntity> kmOpt = khuyenMaiRepository.findByMaGiamGiaAndLaHoatDongTrueAndDaXoaFalse(ma);

        if (kmOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Mã giảm giá không tồn tại hoặc đã hết hạn"));
        }

        KhuyenMaiEntity km = kmOpt.get();
        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(km.getNgayBatDau()) || now.isAfter(km.getNgayKetThuc())) {
            return ResponseEntity.status(400).body(Map.of("message", "Mã giảm giá đã hết hạn"));
        }

        if (km.getGioiHanSuDung() != null && km.getGioiHanSuDung() <= 0) {
            return ResponseEntity.status(400).body(Map.of("message", "Mã giảm giá đã hết lượt sử dụng"));
        }

        return ResponseEntity.ok(Map.of(
                "phanTramGiam", km.getPhanTramGiam(),
                "moTa", km.getTenKhuyenMai()
        ));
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
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Có lỗi khi tạo đơn hàng: " + ex.getMessage());
        }
    }

    @PostMapping("/tao-don-hang-payment")
    public ResponseEntity<?> createPayment(@RequestBody TaoDonHangRequestDTO request) {
        try {
            DonHangEntity donHang = donHangService.taoDonHang(request);

            Long orderCode = System.currentTimeMillis();
            String returnUrl = "http://localhost:5173/khach-hang/don-hang";
            String cancelUrl = "http://localhost:5173";

            String description = "DH#" + donHang.getMaDonHang().substring(0, 8);
            if (description.length() > 25) {
                description = description.substring(0, 25);
            }

            donHang.setOrderCode(orderCode);
            donHangService.updateDonHang(donHang.getMaDonHang(), donHang);

            String paymentUrl = payOSService.createPaymentUrl(
                    orderCode,
                    donHang.getTongTien(),
                    description,
                    returnUrl,
                    cancelUrl
            );

            Map<String, String> result = new HashMap<>();
            result.put("paymentUrl", paymentUrl);

            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Có lỗi khi xử lý thanh toán: " + ex.getMessage());
        }
    }

    // ✅ Callback PayOS - update trạng thái an toàn
    @PostMapping("/callback-thanh-toan")
    public ResponseEntity<String> callbackThanhToan(@RequestBody Map<String, Object> payload) {
        try {
//            log.info("👉 Nhận callback từ PayOS: {}", payload);

            // Lấy data
            Map<String, Object> data = (Map<String, Object>) payload.get("data");
            if (data == null) {
            	//   log.error("❌ Payload không chứa 'data'");
                return ResponseEntity.badRequest().body("Payload không chứa 'data'");
            }

            Object orderCodeObj = data.get("orderCode");
            if (orderCodeObj == null) {
            	//     log.error("❌ Không tìm thấy orderCode trong data");
                return ResponseEntity.badRequest().body("Không tìm thấy orderCode");
            }

            Long orderCode = Long.parseLong(orderCodeObj.toString());
            String status = payload.get("code").toString();

            //   log.info("➡️ orderCode nhận được: {}", orderCode);
            //    log.info("➡️ Trạng thái thanh toán: {}", status);

            if ("00".equalsIgnoreCase(status)) {
                Optional<DonHangEntity> optDonHang = donHangService.findByOrderCode(orderCode);
                if (optDonHang.isPresent()) {
                    DonHangEntity donHang = optDonHang.get();
                    //      log.info("💡 Trạng thái hiện tại: {}", donHang.getTrangThai());

                    if ("Chờ thanh toán".equalsIgnoreCase(donHang.getTrangThai())) {
                        donHang.setTrangThai("Đã Thanh Toán - Đang vận chuyển");
                        donHang.setNgayCapNhat(LocalDateTime.now());
                        donHangService.updateDonHang(donHang.getMaDonHang(), donHang);

                        //     log.info("✅ Đã cập nhật trạng thái: Đã Thanh Toán - Đang vận chuyển");
                    } else {
                    	//     log.warn("⚠️ Trạng thái hiện tại không hợp lệ để cập nhật: {}", donHang.getTrangThai());
                    }
                } else {
                	//    log.warn("⚠️ Không tìm thấy đơn hàng với orderCode: {}", orderCode);
                }
            } else {
            	//  log.warn("⚠️ Callback nhận trạng thái khác 00: {}", status);
            }

            return ResponseEntity.ok("Callback xử lý thành công");
        } catch (Exception e) {
        	//   log.error("❌ Lỗi xử lý callback: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("Lỗi xử lý callback: " + e.getMessage());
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
}
