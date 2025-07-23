package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.BannerQuangCaoEntity;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BannerQuangCaoRepository extends JpaRepository<BannerQuangCaoEntity, String> {
    // Thêm các phương thức tùy chỉnh nếu cần, ví dụ:
    List<BannerQuangCaoEntity> findByLaHoatDongAndNgayKetThucAfter(boolean laHoatDong, LocalDateTime now);
    
    List<BannerQuangCaoEntity> findByLaHoatDongTrueAndDaXoaFalseAndNgayKetThucAfter( LocalDateTime now);
}