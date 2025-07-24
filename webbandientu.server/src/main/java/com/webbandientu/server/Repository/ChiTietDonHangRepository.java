package com.webbandientu.server.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.webbandientu.server.Entity.ChiTietDonHangEntity;

public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHangEntity, String> {
    List<ChiTietDonHangEntity> findByDonHang_MaDonHang(String maDonHang);
    
    @Query("SELECT ct.sanPham.maSanPham AS maSanPham, SUM(ct.soLuong) AS soLuongDaBan " +
            "FROM ChiTietDonHangEntity ct " +
            "WHERE ct.daXoa = false " +
            "GROUP BY ct.sanPham.maSanPham")
     List<Object[]> thongKeSoLuongSanPhamDaBan();
     

     
     @Query(value = "SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END " +
    	        "FROM ChiTietDonHang ct " +
    	        "JOIN DonHang dh ON ct.maDonHang = dh.maDonHang " +
    	        "WHERE dh.maTaiKhoan = :maTaiKhoan " +
    	        "AND ct.maSanPham = :maSanPham " +
    	        "AND dh.trangThai <> N'DaHuy' " +
    	        "AND ct.daXoa = 0", nativeQuery = true)
    	int countUserPurchasedProduct(@Param("maTaiKhoan") String maTaiKhoan,
    	                              @Param("maSanPham") String maSanPham);




}