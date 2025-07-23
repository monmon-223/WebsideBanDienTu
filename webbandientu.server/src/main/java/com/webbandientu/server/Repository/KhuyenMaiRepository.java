package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.KhuyenMaiEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KhuyenMaiRepository extends JpaRepository<KhuyenMaiEntity, String> {

    // 📌 Tìm theo mã giảm giá (dùng trong API áp dụng khuyến mãi)
    Optional<KhuyenMaiEntity> findByMaGiamGia(String maGiamGia);
}
