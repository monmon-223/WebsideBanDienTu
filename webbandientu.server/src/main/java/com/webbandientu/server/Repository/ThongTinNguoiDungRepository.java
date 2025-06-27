package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ThongTinNguoiDungRepository extends JpaRepository<ThongTinNguoiDungEntity, String> {
	
	Optional<ThongTinNguoiDungEntity> findByTaiKhoan_MaTaiKhoan(String maTaiKhoan);
	
}
