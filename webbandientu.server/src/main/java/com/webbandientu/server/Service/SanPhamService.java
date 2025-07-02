package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.SanPhamEntity;

import java.util.List;
import java.util.Optional;

public interface SanPhamService {
    SanPhamEntity createSanPham(SanPhamEntity sanPham);
    SanPhamEntity updateSanPham(String maSanPham, SanPhamEntity sanPham);
    void deleteSanPham(String maSanPham);
    Optional<SanPhamEntity> getSanPhamById(String maSanPham);
    List<SanPhamEntity> getAllSanPhams();
    void activateSanPham(String maSanPham);
}