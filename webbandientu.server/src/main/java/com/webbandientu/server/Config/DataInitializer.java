package com.webbandientu.server.Config;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Service.TaiKhoanService;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;
    private final TaiKhoanRepository taiKhoanRepository; // thêm repository trực tiếp
    private final TaiKhoanService taiKhoanService; // thêm repository trực tiếp


    @Override
    public void run(String... args) {
        String emailAdmin = "admin@tech-store.io.vn";

        if (taiKhoanService.getByEmail(emailAdmin).isEmpty()) {
            TaiKhoanEntity admin = new TaiKhoanEntity();
            admin.setEmail(emailAdmin);
            admin.setMatKhau(passwordEncoder.encode("123456"));
            admin.setVaiTro("QuanTri");
            admin.setDaXoa(false);

            taiKhoanRepository.save(admin); // Lưu thẳng qua repository
            System.out.println("✅ Đã tạo tài khoản quản trị mặc định: " + emailAdmin);
        } else {
            System.out.println("ℹ️ Tài khoản admin đã tồn tại.");
        }
    }
}
