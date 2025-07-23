package com.webbandientu.server.Repository;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.webbandientu.server.Entity.SanPhamEntity;


public interface SanPhamRepository extends JpaRepository<SanPhamEntity, String>  {
	List<SanPhamEntity> findByTenSanPhamContainingIgnoreCase(String keyword);
	
	@Query(value = """
		    SELECT sp.maSanPham, sp.tenSanPham, sp.gia, sp.giaKhuyenMai, sp.soLuong,
		           sp.ngayTao, sp.ngayCapNhat, sp.daXoa, sp.ngayXoa, sp.maDanhMuc,
		           sp.maKhuyenMai, sp.maThuongHieu, sp.nguoiTao, sp.nguoiCapNhat, sp.nguoiXoa, SUM(ct.soLuong) AS daBan
		    FROM SanPham sp
		    JOIN ChiTietDonHang ct ON ct.maSanPham = sp.maSanPham
		    WHERE sp.daXoa = 0 AND ct.daXoa = 0
		    GROUP BY sp.maSanPham, sp.tenSanPham, sp.gia, sp.giaKhuyenMai, sp.soLuong,
		             sp.ngayTao, sp.ngayCapNhat, sp.daXoa, sp.ngayXoa, sp.maDanhMuc,
		             sp.maKhuyenMai, sp.maThuongHieu, sp.nguoiTao, sp.nguoiCapNhat, sp.nguoiXoa
		    ORDER BY SUM(ct.soLuong) DESC
		    """, nativeQuery = true)
		List<Object[]> findTopBanChayRaw();



}
