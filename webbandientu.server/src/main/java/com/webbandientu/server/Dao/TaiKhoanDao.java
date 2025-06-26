package com.webbandientu.server.Dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.webbandientu.server.Entity.TaiKhoanEntity;



public interface TaiKhoanDao extends JpaRepository<TaiKhoanEntity, String> {
	
	Optional<TaiKhoanEntity> findByEmailAndDaXoaFalse(String email);

	
}
