package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.VanChuyenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VanChuyenRepository extends JpaRepository<VanChuyenEntity, String> {
    List<VanChuyenEntity> findByDonHang_MaDonHang(String maDonHang);
}