package com.webbandientu.server.Controller;

import com.webbandientu.server.DTO.ThongTinNguoiDungDTO;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Service.TaiKhoanService;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
	@Autowired
    private TaiKhoanService taiKhoanService;
	@Autowired
    private PasswordEncoder passwordEncoder;

    // ✅ Lấy thông tin người dùng
    @GetMapping("/info")
    public ResponseEntity<?> getUserInfo(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body("Chưa đăng nhập");
        }

        TaiKhoanEntity tk = (TaiKhoanEntity) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
        if (tk == null) return ResponseEntity.badRequest().body("Không tìm thấy tài khoản");

        ThongTinNguoiDungEntity info = taiKhoanService.getThongTinByTaiKhoanId(tk.getMaTaiKhoan()).orElse(null);

        ThongTinNguoiDungDTO dto = new ThongTinNguoiDungDTO();
        dto.setEmail(tk.getEmail());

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
    public ResponseEntity<?> updateUserInfo(@RequestBody ThongTinNguoiDungEntity updatedInfo, Principal principal) {
        TaiKhoanEntity tk = (TaiKhoanEntity) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
        if (tk == null) return ResponseEntity.badRequest().body("Không tìm thấy tài khoản");

        ThongTinNguoiDungEntity info = taiKhoanService.getThongTinByTaiKhoanId(tk.getMaTaiKhoan())
                .orElse(new ThongTinNguoiDungEntity());

        info.setHoTen(updatedInfo.getHoTen());
        info.setDienThoai(updatedInfo.getDienThoai());

        // ✅ Chuẩn hóa giới tính
        String rawGender = updatedInfo.getGioiTinh();
        if (rawGender != null) {
            switch (rawGender.trim().toLowerCase()) {
                case "nam":
                    info.setGioiTinh("Nam");
                    break;
                case "nu":
                case "nữ":
                    info.setGioiTinh("Nu");
                    break;
                case "khac":
                case "khác":
                    info.setGioiTinh("Khac");
                    break;
                default:
                    info.setGioiTinh("Khac");
            }
        }

        info.setNgaySinh(updatedInfo.getNgaySinh());
        info.setTaiKhoan(tk);

        // ✅ Trả về DTO thay vì Entity để tránh lỗi Jackson/Hibernate proxy
        ThongTinNguoiDungEntity saved = taiKhoanService.saveThongTin(info);
        ThongTinNguoiDungDTO dto = taiKhoanService.convertToDTO(saved);
        return ResponseEntity.ok(dto);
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
}
