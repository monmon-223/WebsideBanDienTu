package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.NoiDungChiTietEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NoiDungChiTietRepository extends JpaRepository<NoiDungChiTietEntity, String> {
    Optional<NoiDungChiTietEntity> findByThongTinSanPham_MaThongTin(String maThongTin);
    List<NoiDungChiTietEntity> findAllByThongTinSanPham_MaThongTin(String maThongTin);
    
}