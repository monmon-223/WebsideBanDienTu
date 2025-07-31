package com.webbandientu.server.Repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.webbandientu.server.Entity.HanhViNguoiDungEntity;

public interface HanhViNguoiDungRepository extends JpaRepository<HanhViNguoiDungEntity, String> {

    // Lấy danh sách hành vi theo tài khoản
    List<HanhViNguoiDungEntity> findByTaiKhoan_MaTaiKhoan(String maTaiKhoan);

    // Lấy hành vi trong khoảng thời gian
    List<HanhViNguoiDungEntity> findByThoiGianBetween(LocalDateTime start, LocalDateTime end);

    // Đếm số lần add_to_cart của 1 user
    @Query("""
        SELECT COUNT(h) FROM HanhViNguoiDungEntity h
        WHERE h.taiKhoan.maTaiKhoan = :maTaiKhoan AND h.loaiHanhVi = 'add_to_cart'
        """)
    long countAddToCartByUser(@Param("maTaiKhoan") String maTaiKhoan);

    // Thống kê sản phẩm được xem nhiều nhất (trong 30 ngày)
    @Query(value = """
        SELECT TOP 10 h.maSanPham, COUNT(*) AS soLan
        FROM HanhViNguoiDung h
        WHERE h.loaiHanhVi = 'view' 
          AND h.thoiGian >= DATEADD(DAY,-30,GETDATE())
        GROUP BY h.maSanPham
        ORDER BY COUNT(*) DESC
        """, nativeQuery = true)
    List<Object[]> findTopViewedSanPham30Days();
}
