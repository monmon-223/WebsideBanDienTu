package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Entity.GioHangEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChiTietGioHangRepository extends JpaRepository<ChiTietGioHangEntity, String> {
    List<ChiTietGioHangEntity> findByGioHang(GioHangEntity gioHang);

    Optional<ChiTietGioHangEntity> findByGioHangAndSanPham(GioHangEntity gioHang, SanPhamEntity sanPham);
    void deleteAllByGioHang(GioHangEntity gioHang);

}
