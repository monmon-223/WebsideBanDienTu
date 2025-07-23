package com.webbandientu.server.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.webbandientu.server.Entity.KhuyenMaiEntity;

import java.util.Optional;

@Repository
public interface KhuyenMaiRepository extends JpaRepository<KhuyenMaiEntity, String> {

    // ✅ Thêm phương thức truy vấn động
    Optional<KhuyenMaiEntity> findByMaGiamGiaAndLaHoatDongTrueAndDaXoaFalse(String maGiamGia);
}
