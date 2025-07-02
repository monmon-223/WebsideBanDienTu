package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.NhomMediaSanPhamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NhomMediaSanPhamRepository extends JpaRepository<NhomMediaSanPhamEntity, String> {
    Optional<NhomMediaSanPhamEntity> findBySanPham_MaSanPhamAndDaXoaFalse(String maSanPham);
}