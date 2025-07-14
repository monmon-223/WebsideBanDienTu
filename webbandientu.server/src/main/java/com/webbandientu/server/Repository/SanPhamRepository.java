package com.webbandientu.server.Repository;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.webbandientu.server.Entity.SanPhamEntity;


public interface SanPhamRepository extends JpaRepository<SanPhamEntity, String>  {
	List<SanPhamEntity> findByTenSanPhamContainingIgnoreCase(String keyword);

}
