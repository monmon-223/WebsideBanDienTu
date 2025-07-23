package com.webbandientu.server.Service;


import java.util.List;
import java.util.Optional;

import com.webbandientu.server.DTO.SanPhamChiTietDTO;
import com.webbandientu.server.Entity.SanPhamEntity;

public interface SanPhamService {
    List<SanPhamEntity> getAll();
    List<SanPhamEntity> getByDanhMuc(String maDanhMuc);
    List<SanPhamEntity> getNewest(int limit);
    SanPhamEntity createSanPham(SanPhamEntity sanPham);
    SanPhamEntity updateSanPham(String maSanPham, SanPhamEntity sanPham);
    void deleteSanPham(String maSanPham);
    Optional<SanPhamEntity> getSanPhamById(String maSanPham);
    List<SanPhamEntity> getAllSanPhams();
    void activateSanPham(String maSanPham);
    SanPhamChiTietDTO getChiTietSanPham(String maSanPham);
    List<SanPhamEntity> searchByKeyword(String keyword, String maDanhMuc, String maThuongHieu, Double minPrice, Double maxPrice, String sort);
    
    List<SanPhamEntity> getTopBanChay(int limit);
    List<SanPhamEntity> getSanPhamsCoKhuyenMai(int limit);


}
