package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.KhuyenMaiEntity;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface KhuyenMaiRepository extends JpaRepository<KhuyenMaiEntity, String> {

    // 📌 Tìm theo mã giảm giá (dùng trong API áp dụng khuyến mãi)
    Optional<KhuyenMaiEntity> findByMaGiamGia(String maGiamGia);
    
    
  
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE KhuyenMaiEntity k
           SET k.gioiHanSuDung = CASE
                                   WHEN k.gioiHanSuDung IS NULL THEN NULL
                                   ELSE k.gioiHanSuDung - 1
                                 END,
               k.ngayCapNhat = CURRENT_TIMESTAMP
         WHERE k.maGiamGia = :maGiamGia
           AND k.daXoa = false
           AND k.laHoatDong = true
           AND k.ngayBatDau <= :now
           AND k.ngayKetThuc >= :now
           AND (k.gioiHanSuDung IS NULL OR k.gioiHanSuDung > 0)
        """)
    int consumeOneIfValid(@Param("maGiamGia") String maGiamGia, @Param("now") LocalDateTime now);


}
