package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.ChiTietDonHangEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHangEntity, String> {
    List<ChiTietDonHangEntity> findByDonHang_MaDonHang(String maDonHang);
}