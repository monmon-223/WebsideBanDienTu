package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.ChiTietDonHangEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHangEntity, String> {
    List<ChiTietDonHangEntity> findByDonHang_MaDonHang(String maDonHang);
    
    @Query("SELECT ct.sanPham.maSanPham AS maSanPham, SUM(ct.soLuong) AS soLuongDaBan " +
            "FROM ChiTietDonHangEntity ct " +
            "WHERE ct.daXoa = false " +
            "GROUP BY ct.sanPham.maSanPham")
     List<Object[]> thongKeSoLuongSanPhamDaBan();
}