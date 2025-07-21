package com.webbandientu.server.Config;


import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Service.TaiKhoanService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

	@Autowired
    private TaiKhoanService taiKhoanService;
	@Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        String emailAdmin = "admin@webbandientu.vn";

        // 🔍 Kiểm tra nếu admin chưa tồn tại
        if (taiKhoanService.getByEmail(emailAdmin).isEmpty()) {
            TaiKhoanEntity admin = new TaiKhoanEntity();
            admin.setEmail(emailAdmin);
            admin.setMatKhau(passwordEncoder.encode("123456")); // Mật khẩu mặc định
            admin.setVaiTro("QuanTri");
            admin.setDaXoa(false);

            taiKhoanService.save(admin);
            System.out.println("✅ Đã tạo tài khoản quản trị mặc định: " + emailAdmin);
        } else {
            System.out.println("ℹ️ Tài khoản admin đã tồn tại.");
        }
    }
}
