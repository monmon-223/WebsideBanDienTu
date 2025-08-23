package com.webbandientu.server.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.webbandientu.server.DTO.ThongTinNguoiDungDTO;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Repository.KhuyenMaiRepository;
import com.webbandientu.server.Service.KhuyenMaiService;
import com.webbandientu.server.Service.OTPService;
import com.webbandientu.server.Service.TaiKhoanService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
	@Autowired
    private TaiKhoanService taiKhoanService;
	@Autowired
    private PasswordEncoder passwordEncoder;
	@Autowired
	private KhuyenMaiService khuyenMaiService;
	@Autowired
	private OTPService otpService;

    // ✅ Lấy thông tin người dùng
	@GetMapping("/info")
	public ResponseEntity<?> getUserInfo(Principal principal) {
	    if (principal == null) {
	        return ResponseEntity.status(401).body("Chưa đăng nhập");
	    }

	    TaiKhoanEntity tk = (TaiKhoanEntity) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
	    if (tk == null) {
	        return ResponseEntity.badRequest().body("Không tìm thấy tài khoản");
	    }

	    // Lấy thông tin hồ sơ (nullable)
	    ThongTinNguoiDungEntity info = taiKhoanService
	            .getThongTinByTaiKhoanId(tk.getMaTaiKhoan())
	            .orElse(null);

	    // Chuẩn bị DTO trả về
	    ThongTinNguoiDungDTO dto = new ThongTinNguoiDungDTO();
	    dto.setEmail(tk.getEmail());
	    dto.setRole(tk.getVaiTro());
	    dto.setMaTaiKhoan(tk.getMaTaiKhoan()); // 👈 frontend của bạn đang dùng
	    // trạng thái đã nhập người giới thiệu
	    boolean daNhapNguoiGioiThieu = tk.getMaNguoiGioiThieu() != null && !tk.getMaNguoiGioiThieu().isBlank();
	    dto.setNguoiGioiThieuDaNhap(daNhapNguoiGioiThieu);
	    dto.setMaNguoiGioiThieu(tk.getMaNguoiGioiThieu());

	    // An toàn khi đọc email người giới thiệu
	    if (daNhapNguoiGioiThieu) {
	        // chỉ gọi DB khi có mã
	        taiKhoanService.getById(tk.getMaNguoiGioiThieu()).ifPresent(ref -> {
	            if (ref != null && ref.getEmail() != null) {
	                dto.setEmailNguoiGioiThieu(ref.getEmail());
	            }
	        });
	    }

	    // Map thông tin hồ sơ nếu có
	    if (info != null) {
	        dto.setMaThongTin(info.getMaThongTin());
	        dto.setHoTen(info.getHoTen());
	        dto.setDienThoai(info.getDienThoai());
	        dto.setGioiTinh(info.getGioiTinh());
	        dto.setNgaySinh(info.getNgaySinh() != null ? info.getNgaySinh().toString() : null);
	        dto.setAnhDaiDien(info.getAnhDaiDien());
	    }

	    return ResponseEntity.ok(dto);
	}


 // ✅ Cập nhật thông tin người dùng
    @PutMapping("/update")
    public ResponseEntity<?> updateUserInfo(@RequestBody ThongTinNguoiDungDTO dto) {
        TaiKhoanEntity currentUser = taiKhoanService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(401).body("Không xác thực");
        }

        // Nếu chưa có ThongTinNguoiDung -> tạo mới
        ThongTinNguoiDungEntity thongTin = taiKhoanService
                .getThongTinByTaiKhoanId(currentUser.getMaTaiKhoan())
                .orElseGet(() -> {
                    ThongTinNguoiDungEntity newInfo = new ThongTinNguoiDungEntity();
                    newInfo.setTaiKhoan(currentUser);
                    return newInfo;
                });

        // Cập nhật thông tin từ DTO
        taiKhoanService.convertToEntity(dto, thongTin);
        thongTin.setNguoiCapNhat(currentUser);
        thongTin.setNgayCapNhat(java.time.LocalDateTime.now());

        ThongTinNguoiDungEntity updated = taiKhoanService.saveThongTin(thongTin);
        ThongTinNguoiDungDTO updatedDTO = taiKhoanService.convertToDTO(updated);
        updatedDTO.setEmail(currentUser.getEmail());  // luôn trả email
        updatedDTO.setRole(currentUser.getVaiTro());  // giữ nguyên role

        return ResponseEntity.ok(updatedDTO);
    }

    // ✅ Đổi mật khẩu
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> payload, Principal principal) {
        TaiKhoanEntity tk = (TaiKhoanEntity) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
        if (tk == null) {
            return ResponseEntity.status(404).body("Tài khoản không tồn tại");
        }

        String oldPass = payload.get("oldPassword");
        String newPass = payload.get("newPassword");

        if (!passwordEncoder.matches(oldPass, tk.getMatKhau())) {
            return ResponseEntity.badRequest().body("Mật khẩu cũ không đúng");
        }

        tk.setMatKhau(passwordEncoder.encode(newPass));
        taiKhoanService.save(tk);

        return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công"));
    }

    // ✅ Upload avatar
    @PostMapping("/upload-avatar")
    public ResponseEntity<?> uploadAvatar(@RequestParam("file") MultipartFile file, Principal principal) {
        TaiKhoanEntity tk = (TaiKhoanEntity) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
        if (tk == null) return ResponseEntity.badRequest().body("Tài khoản không tồn tại");

        String path = taiKhoanService.uploadAvatar(file, tk.getMaTaiKhoan());
        return ResponseEntity.ok(Map.of("status", "success", "path", path));
    }
    
    
    


    // ...

    // ✅ Nhập email người giới thiệu -> lưu vào user hiện tại & sinh mã giảm giá 50k (1 tháng, 1 lần)
    @PostMapping("/referral/apply")
    @Transactional
    public ResponseEntity<?> applyReferral(@RequestBody Map<String, String> body, Principal principal) {
        // 1) Xác thực
        if (principal == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        }
        TaiKhoanEntity current = (TaiKhoanEntity) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
        ThongTinNguoiDungEntity currentinfo = taiKhoanService
	            .getThongTinByTaiKhoanId(current.getMaTaiKhoan())
	            .orElse(null);
        
        if (current == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Không tìm thấy tài khoản"));
        }

        // 2) Lấy & kiểm tra email người giới thiệu
        String referralEmail = (body != null) ? body.getOrDefault("referralEmail", "").trim() : "";
        if (referralEmail.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng nhập email người giới thiệu"));
        }
        if (current.getEmail() != null && current.getEmail().equalsIgnoreCase(referralEmail)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Không thể tự giới thiệu chính mình"));
        }
        if (current.getMaNguoiGioiThieu() != null && !current.getMaNguoiGioiThieu().isBlank()) {
            return ResponseEntity.status(409).body(Map.of("error", "Bạn đã nhập người giới thiệu trước đó"));
        }

        // 3) Tìm người giới thiệu
        var referrerOpt = taiKhoanService.getByEmail(referralEmail);
        if (referrerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Không tìm thấy email người giới thiệu"));
        }
        TaiKhoanEntity referrer = referrerOpt.get();

        // 4) Lưu mã người giới thiệu vào user hiện tại
        current.setMaNguoiGioiThieu(referrer.getMaTaiKhoan());
        taiKhoanService.save(current);

        // 5) Tạo khuyến mãi 50k, hạn 1 tháng, 1 lần dùng
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiry = now.plusMonths(1);

        com.webbandientu.server.Entity.KhuyenMaiEntity voucher = new com.webbandientu.server.Entity.KhuyenMaiEntity();
        voucher.setTenKhuyenMai("Referral bonus từ " + (current.getEmail() != null ? current.getEmail() : current.getMaTaiKhoan()));
        voucher.setMaGiamGia(generateUniqueCode(10)); // sinh mã không đụng hàng
        voucher.setSoTienGiam(50_000L);
        voucher.setPhanTramGiam(null);               // chỉ giảm theo số tiền
        voucher.setNgayBatDau(now);
        voucher.setNgayKetThuc(expiry);
        voucher.setGioiHanSuDung(1);                  // dùng 1 lần
        voucher.setLaHoatDong(true);
        voucher.setDaXoa(false);
        voucher.setNguoiTao(current);                 // để trace

        // (tuỳ chọn) dùng service để đồng nhất các xử lý tạo KM
        khuyenMaiService.validateDiscountType(voucher);
        
        voucher = khuyenMaiService.createKhuyenMai(voucher);
        if (referrer.getEmail() != null && !referrer.getEmail().isBlank()) {
            String referredBy = (currentinfo.getHoTen() != null && !currentinfo.getHoTen().isBlank())
                    ? currentinfo.getHoTen()
                    : (current.getEmail() != null ? current.getEmail() : current.getMaTaiKhoan());
            otpService.sendReferralVoucherEmail(
                    referrer.getEmail(),
                    voucher.getMaGiamGia(),
                    voucher.getSoTienGiam(),      // 50000
                    voucher.getNgayKetThuc(),     // now + 1 month
                    referredBy                    // tên/email người đã giới thiệu
            );
        }

        return ResponseEntity.ok(Map.of(
            "message", "Áp dụng người giới thiệu thành công.",
            "voucherCode", voucher.getMaGiamGia(),
            "discountAmount", voucher.getSoTienGiam(),
            "expiresAt", voucher.getNgayKetThuc().toString()
        ));
    }

    /** Helper: sinh mã giảm giá không trùng (loại O/0/I/1 cho dễ đọc) */
    private String generateUniqueCode(int len) {
        final String ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        String code;
        do {
            StringBuilder sb = new StringBuilder(len);
            for (int i = 0; i < len; i++) {
                int idx = (int) (Math.random() * ALPHANUM.length());
                sb.append(ALPHANUM.charAt(idx));
            }
            code = sb.toString();
        } while (khuyenMaiService.findByMaGiamGia(code).isPresent());
        return code;
    }

}
