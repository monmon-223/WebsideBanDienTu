package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GioHangRepository extends JpaRepository<GioHangEntity, String> {
    Optional<GioHangEntity> findByTaiKhoan(TaiKhoanEntity taiKhoan);
}


