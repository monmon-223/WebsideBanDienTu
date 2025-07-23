package com.webbandientu.server.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.webbandientu.server.Entity.TaiKhoanEntity;





public interface TaiKhoanRepository extends JpaRepository<TaiKhoanEntity, String> {
	
	Optional<TaiKhoanEntity> findByEmailAndDaXoaFalse(String email);

	
}
