package com.webbandientu.server.Controller;

import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Request.DangKyRequest;
import com.webbandientu.server.Security.JwtTokenUtil;
import com.webbandientu.server.Service.TaiKhoanService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final TaiKhoanService taiKhoanService;
    private final JwtTokenUtil jwtTokenUtil;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email");
        String matKhau = loginData.get("matKhau");

        // 🔎 Kiểm tra tồn tại email
        TaiKhoanEntity tk = taiKhoanService.getByEmail(email).orElse(null);

        // 🚫 Nếu không tồn tại hoặc sai mật khẩu → trả chung
        if (tk == null || !passwordEncoder.matches(matKhau, tk.getMatKhau())) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "status", "fail",
                    "message", "Email hoặc mật khẩu không chính xác"
                ));
        }

        // 🚫 Kiểm tra tài khoản bị xóa
        if (tk.isDaXoa()) {
            return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                    "status", "fail",
                    "message", "Tài khoản đã bị xóa hoặc vô hiệu hóa"
                ));
        }

        // ✅ Đăng nhập thành công → tạo token
        String token = jwtTokenUtil.generateToken(tk.getMaTaiKhoan(), tk.getVaiTro());
        tk.setToken(token);
        taiKhoanService.save(tk);

        // ✅ Lấy thông tin người dùng
        ThongTinNguoiDungEntity thongTin = taiKhoanService.getThongTinByTaiKhoanId(tk.getMaTaiKhoan()).orElse(null);

        Map<String, Object> res = new HashMap<>();
        res.put("status", "success");
        res.put("message", "Đăng nhập thành công");
        res.put("token", token);
        res.put("role", tk.getVaiTro() != null ? tk.getVaiTro() : "");
        res.put("maTaiKhoan", tk.getMaTaiKhoan());
        res.put("hoTen", thongTin != null && thongTin.getHoTen() != null ? thongTin.getHoTen() : "");
        res.put("gioiTinh", thongTin != null && thongTin.getGioiTinh() != null ? thongTin.getGioiTinh() : "");
        res.put("anhDaiDien", thongTin != null && thongTin.getAnhDaiDien() != null ? thongTin.getAnhDaiDien() : "");
        res.put("email", tk.getEmail() != null ? tk.getEmail() : "");
        res.put("soDienThoai", thongTin != null && thongTin.getDienThoai() != null ? thongTin.getDienThoai() : "");

        return ResponseEntity.ok(res);

    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody DangKyRequest request) {
        // 🔎 Kiểm tra email tồn tại
        if (taiKhoanService.getByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "status", "fail",
                    "message", "Email đã tồn tại trong hệ thống"
                ));
        }

        // ✅ Mã hoá mật khẩu
        String encodedPassword = passwordEncoder.encode(request.getMatKhau());

        // ✅ Tạo tài khoản
        TaiKhoanEntity taiKhoan = TaiKhoanEntity.builder()
            .email(request.getEmail())
            .matKhau(encodedPassword)
            .vaiTro("KhachHang")
            .build();

        taiKhoanService.save(taiKhoan);

        // ✅ Tạo thông tin người dùng
        ThongTinNguoiDungEntity thongTin = ThongTinNguoiDungEntity.builder()
            .taiKhoan(taiKhoan)
            .hoTen(request.getHoTen())
            .dienThoai(request.getDienThoai())
            .gioiTinh(request.getGioiTinh())
            .build();

        taiKhoanService.saveThongTin(thongTin); // Hàm này bạn cần có trong service

        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Đăng ký thành công"
        ));
    }
}
