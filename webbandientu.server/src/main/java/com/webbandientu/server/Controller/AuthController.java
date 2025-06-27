package com.webbandientu.server.Controller;

import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Request.DangKyRequest;
import com.webbandientu.server.Security.JwtTokenUtil;
import com.webbandientu.server.Service.TaiKhoanService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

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

        // 🔍 Kiểm tra tài khoản tồn tại
        TaiKhoanEntity tk = taiKhoanService.getByEmail(email)
            .orElse(null);

        if (tk == null) {
            return ResponseEntity.status(404).body(Map.of(
                "status", "fail",
                "message", "Email không tồn tại trong hệ thống"
            ));
        }

        // ❌ Kiểm tra mật khẩu sai
        if (!passwordEncoder.matches(matKhau, tk.getMatKhau())) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "fail",
                "message", "Mật khẩu không chính xác"
            ));
        }

        // 🚫 Kiểm tra nếu tài khoản bị xoá
        if (tk.isDaXoa()) {
            return ResponseEntity.status(403).body(Map.of(
                "status", "fail",
                "message", "Tài khoản đã bị xoá hoặc vô hiệu hóa"
            ));
        }

        // ✅ Đăng nhập thành công → tạo token
        String token = jwtTokenUtil.generateToken(tk.getMaTaiKhoan());
        tk.setToken(token);
        taiKhoanService.save(tk);

        // ✅ Lấy thông tin người dùng (hoTen, gioiTinh)
        ThongTinNguoiDungEntity thongTin = taiKhoanService.getThongTinByTaiKhoanId(tk.getMaTaiKhoan())
            .orElse(null);

        return ResponseEntity.ok(Map.of(
        	    "status", "success",
        	    "message", "Đăng nhập thành công",
        	    "token", token,
        	    "role", tk.getVaiTro(),
        	    "maTaiKhoan", tk.getMaTaiKhoan(),
        	    "hoTen", thongTin != null ? thongTin.getHoTen() : "",
        	    "gioiTinh", thongTin != null ? thongTin.getGioiTinh() : ""
        	));

    }
    
    
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody DangKyRequest request) {
        // ✅ Kiểm tra email đã tồn tại chưa
        if (taiKhoanService.getByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of(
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

        taiKhoanService.saveThongTin(thongTin); // ❗Hàm này bạn cần thêm vào `TaiKhoanService`

        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Đăng ký thành công"
        ));
    }

}
