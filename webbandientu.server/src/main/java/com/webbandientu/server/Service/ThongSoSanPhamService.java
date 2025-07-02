package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.ThongSoSanPhamEntity;

import java.util.List;
import java.util.Optional;

public interface ThongSoSanPhamService {
    ThongSoSanPhamEntity createThongSoSanPham(ThongSoSanPhamEntity thongSoSanPham);
    ThongSoSanPhamEntity updateThongSoSanPham(String maThongSo, ThongSoSanPhamEntity thongSoSanPham);
    void deleteThongSoSanPham(String maThongSo);
    Optional<ThongSoSanPhamEntity> getThongSoSanPhamById(String maThongSo);
    List<ThongSoSanPhamEntity> getAllThongSoSanPhams();
    void activateThongSoSanPham(String maThongSo);
    List<ThongSoSanPhamEntity> getThongSoBySanPhamId(String maSanPham); // Thêm mới
}