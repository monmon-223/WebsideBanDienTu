package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.KhuyenMaiEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface KhuyenMaiService {
    KhuyenMaiEntity createKhuyenMai(KhuyenMaiEntity khuyenMai);
    KhuyenMaiEntity updateKhuyenMai(String maKhuyenMai, KhuyenMaiEntity khuyenMai);
    void deleteKhuyenMai(String maKhuyenMai);
    Optional<KhuyenMaiEntity> getKhuyenMaiById(String maKhuyenMai);
    List<KhuyenMaiEntity> getAllKhuyenMais();
    void activateKhuyenMai(String maKhuyenMai);
//    KhuyenMaiEntity validateAndApplyDiscount(String maGiamGia, BigDecimal tongTienTruocGiam);
    Optional<KhuyenMaiEntity> findByMaGiamGia(String maGiamGia);
    void validateDiscountType(KhuyenMaiEntity khuyenMai);
    void tru1Luot (String maGiamGia);
}