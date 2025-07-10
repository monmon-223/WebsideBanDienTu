package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ThongTinNguoiDungRepository extends JpaRepository<ThongTinNguoiDungEntity, String> {
    Optional<ThongTinNguoiDungEntity> findByTaiKhoan_MaTaiKhoan(String maTaiKhoan);
}
