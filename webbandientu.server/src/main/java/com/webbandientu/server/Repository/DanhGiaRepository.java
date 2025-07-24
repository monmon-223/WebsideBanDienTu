package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.DanhGiaSanPhamEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DanhGiaRepository extends JpaRepository<DanhGiaSanPhamEntity, String> {
	List<DanhGiaSanPhamEntity> findBySanPham_MaSanPham(String ma);
	List<DanhGiaSanPhamEntity> findBySanPham_MaSanPhamAndDaXoaFalse(String ma);
	boolean existsBySanPham_MaSanPhamAndTaiKhoan_MaTaiKhoanAndDaXoaFalse(String maSanPham, String maTaiKhoan);

	
}