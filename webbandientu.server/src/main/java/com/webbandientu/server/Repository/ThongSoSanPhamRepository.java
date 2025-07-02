package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.ThongSoSanPhamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ThongSoSanPhamRepository extends JpaRepository<ThongSoSanPhamEntity, String> {
    List<ThongSoSanPhamEntity> findBySanPham_MaSanPham(String maSanPham);
}