package com.webbandientu.server.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.webbandientu.server.Entity.TaiKhoanEntity;





public interface TaiKhoanRepository extends JpaRepository<TaiKhoanEntity, String> {
	
	Optional<TaiKhoanEntity> findByEmailAndDaXoaFalse(String email);
	
	
	 long countByNgayTaoBetween(LocalDateTime start, LocalDateTime end);
	 List<TaiKhoanEntity> findByNgayTaoBetween(LocalDateTime start, LocalDateTime end);
	 
	 @Modifying
	    @Query("UPDATE TaiKhoanEntity t SET t.token = :token, t.lastLoginAt = :lastLoginAt WHERE t.maTaiKhoan = :maTaiKhoan")
	    void updateLoginInfo(@Param("maTaiKhoan") String maTaiKhoan,
	                         @Param("token") String token,
	                         @Param("lastLoginAt") LocalDateTime lastLoginAt);

	
}
