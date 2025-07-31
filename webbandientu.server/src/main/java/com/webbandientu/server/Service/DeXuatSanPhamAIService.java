package com.webbandientu.server.Service;

import java.util.List;

import com.webbandientu.server.Entity.DeXuatSanPhamAIEntity;

public interface DeXuatSanPhamAIService {

    DeXuatSanPhamAIEntity save(DeXuatSanPhamAIEntity entity);

    List<DeXuatSanPhamAIEntity> getRecommendationsForUser(String maTaiKhoan);

    void deleteRecommendationsForUser(String maTaiKhoan);

    List<DeXuatSanPhamAIEntity> getLatestRecommendations(String maTaiKhoan);

    List<DeXuatSanPhamAIEntity> getTodayRecommendations();
}
