package com.webbandientu.server.Repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.webbandientu.server.Entity.MediaSanPhamEntity;

@Repository
public interface MediaSanPhamRepository extends JpaRepository<MediaSanPhamEntity, String> {
    List<MediaSanPhamEntity> findByNhomMedia_MaNhomMedia(String maNhomMedia);
    // Thêm nếu có quan hệ trực tiếp với NoiDungChiTiet
    // List<MediaSanPhamEntity> findByNoiDungChiTiet_MaNoiDung(String maNoiDung);
    List<MediaSanPhamEntity> findBySanPham_MaSanPham(String maSanPham);

}