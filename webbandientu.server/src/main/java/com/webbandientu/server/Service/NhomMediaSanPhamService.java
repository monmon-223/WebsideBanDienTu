package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.NhomMediaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;

import java.util.List;
import java.util.Optional;

public interface NhomMediaSanPhamService {
    NhomMediaSanPhamEntity createNhomMedia(NhomMediaSanPhamEntity nhomMedia);
    NhomMediaSanPhamEntity updateNhomMedia(String maNhomMedia, NhomMediaSanPhamEntity nhomMedia);
    void deleteNhomMedia(String maNhomMedia);
    List<NhomMediaSanPhamEntity> getAllNhomMedias();
    Optional<NhomMediaSanPhamEntity> getNhomMediaById(String maNhomMedia);
    

    NhomMediaSanPhamEntity findOrCreateNhomMedia(SanPhamEntity sanPham);
    void updateNhomMediaDescription(NhomMediaSanPhamEntity nhomMedia);
}