package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.KhuyenMaiEntity;

import java.util.List;
import java.util.Optional;

public interface KhuyenMaiService {
    KhuyenMaiEntity createKhuyenMai(KhuyenMaiEntity khuyenMai);
    KhuyenMaiEntity updateKhuyenMai(String maKhuyenMai, KhuyenMaiEntity khuyenMai);
    void deleteKhuyenMai(String maKhuyenMai);
    Optional<KhuyenMaiEntity> getKhuyenMaiById(String maKhuyenMai);
    List<KhuyenMaiEntity> getAllKhuyenMais();
    void activateKhuyenMai(String maKhuyenMai);
}