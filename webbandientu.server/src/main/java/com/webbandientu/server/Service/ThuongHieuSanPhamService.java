package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.ThuongHieuSanPhamEntity;

import java.util.List;
import java.util.Optional;

public interface ThuongHieuSanPhamService {
    ThuongHieuSanPhamEntity createThuongHieu(ThuongHieuSanPhamEntity thuongHieu);
    ThuongHieuSanPhamEntity updateThuongHieu(String maThuongHieu, ThuongHieuSanPhamEntity thuongHieu);
    void deleteThuongHieu(String maThuongHieu);
    Optional<ThuongHieuSanPhamEntity> getThuongHieuById(String maThuongHieu);
    List<ThuongHieuSanPhamEntity> getAllThuongHieus();
    void activateThuongHieu(String maThuongHieu);
}