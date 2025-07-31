package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.DeXuatSanPhamAIEntity;
import com.webbandientu.server.Repository.DeXuatSanPhamAIRepository;
import com.webbandientu.server.Service.DeXuatSanPhamAIService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeXuatSanPhamAIServiceImpl implements DeXuatSanPhamAIService {

    private final DeXuatSanPhamAIRepository deXuatRepo;

    @Override
    public DeXuatSanPhamAIEntity save(DeXuatSanPhamAIEntity entity) {
        return deXuatRepo.save(entity);
    }

    @Override
    public List<DeXuatSanPhamAIEntity> getRecommendationsForUser(String maTaiKhoan) {
        return deXuatRepo.findByTaiKhoan_MaTaiKhoanOrderByDiemTinCayDesc(maTaiKhoan);
    }

    @Override
    public void deleteRecommendationsForUser(String maTaiKhoan) {
        deXuatRepo.deleteByTaiKhoan_MaTaiKhoan(maTaiKhoan);
    }

    @Override
    public List<DeXuatSanPhamAIEntity> getLatestRecommendations(String maTaiKhoan) {
        return deXuatRepo.findLatestByUser(maTaiKhoan);
    }

    @Override
    public List<DeXuatSanPhamAIEntity> getTodayRecommendations() {
        return deXuatRepo.findTodayRecommendations();
    }
}
