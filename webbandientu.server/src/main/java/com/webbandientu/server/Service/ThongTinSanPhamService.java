package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.ThongTinSanPhamEntity;

import java.util.List;
import java.util.Optional;

public interface ThongTinSanPhamService {
    ThongTinSanPhamEntity createThongTinSanPham(ThongTinSanPhamEntity thongTinSanPham);
    ThongTinSanPhamEntity updateThongTinSanPham(String maThongTin, ThongTinSanPhamEntity thongTinSanPham);
    void deleteThongTinSanPham(String maThongTin);
    Optional<ThongTinSanPhamEntity> getThongTinSanPhamById(String maThongTin);
    List<ThongTinSanPhamEntity> getAllThongTinSanPhams();
    void activateThongTinSanPham(String maThongTin);
    boolean existsBySanPhamMaSanPham(String maSanPham);
    List<ThongTinSanPhamEntity> getThongTinSanPhamByMaSanPham(String maSanPham);
}