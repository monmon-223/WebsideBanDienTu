package com.webbandientu.server.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;





public interface DanhMucSanPhamRepository extends JpaRepository<DanhMucSanPhamEntity, String> {
	
	List<DanhMucSanPhamEntity> findByDaXoaFalse();
	
	

	
}
