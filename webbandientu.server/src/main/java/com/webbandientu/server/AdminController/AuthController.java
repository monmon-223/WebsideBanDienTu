package com.webbandientu.server.AdminController;

import com.webbandientu.server.Dao.TaiKhoanDao;
import com.webbandientu.server.Entity.TaiKhoanEntity;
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

        TaiKhoanEntity tk = taiKhoanService.getByEmail(email)
            .orElseThrow(() -> new RuntimeException("Email không tồn tại"));

        if (!passwordEncoder.matches(matKhau, tk.getMatKhau())) {
            return ResponseEntity.badRequest().body("Sai mật khẩu");
        }

        if (tk.isDaXoa()) {
            return ResponseEntity.status(403).body("Tài khoản đã bị xoá");
        }

        String token = jwtTokenUtil.generateToken(tk.getMaTaiKhoan());
        tk.setToken(token);
        taiKhoanService.save(tk);

        return ResponseEntity.ok(Map.of(
            "token", token,
            "role", tk.getVaiTro(),
            "maTaiKhoan", tk.getMaTaiKhoan()
        ));
    }
}
