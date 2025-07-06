package com.webbandientu.server.Controller;

import com.webbandientu.server.DTO.ThongTinNguoiDungDTO;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Service.TaiKhoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final TaiKhoanService taiKhoanService;
    private final PasswordEncoder passwordEncoder;

    // ✅ Lấy thông tin người dùng
    @GetMapping("/info")
    public ResponseEntity<?> getUserInfo(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body("Chưa đăng nhập");
        }

        String email = principal.getName();
        TaiKhoanEntity tk = taiKhoanService.getByEmail(email).orElse(null);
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
        String email = principal.getName();
        TaiKhoanEntity tk = taiKhoanService.getByEmail(email).orElse(null);
        if (tk == null) return ResponseEntity.badRequest().body("Không tìm thấy tài khoản");

        ThongTinNguoiDungEntity info = taiKhoanService.getThongTinByTaiKhoanId(tk.getMaTaiKhoan())
                .orElse(new ThongTinNguoiDungEntity());

        info.setHoTen(updatedInfo.getHoTen());
        info.setDienThoai(updatedInfo.getDienThoai());
        info.setGioiTinh(updatedInfo.getGioiTinh());
        info.setNgaySinh(updatedInfo.getNgaySinh());
        info.setTaiKhoan(tk);

        return ResponseEntity.ok(taiKhoanService.saveThongTin(info));
    }

    // ✅ Đổi mật khẩu
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> payload, Principal principal) {
        String email = principal.getName();
        String oldPass = payload.get("oldPassword");
        String newPass = payload.get("newPassword");

        TaiKhoanEntity tk = taiKhoanService.getByEmail(email).orElse(null);
        if (tk == null) {
            return ResponseEntity.status(404).body("Tài khoản không tồn tại");
        }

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
        String email = principal.getName();
        TaiKhoanEntity tk = taiKhoanService.getByEmail(email).orElse(null);
        if (tk == null) return ResponseEntity.badRequest().body("Tài khoản không tồn tại");

        String path = taiKhoanService.uploadAvatar(file, tk.getMaTaiKhoan());
        return ResponseEntity.ok(Map.of("status", "success", "path", path));
    }
}
