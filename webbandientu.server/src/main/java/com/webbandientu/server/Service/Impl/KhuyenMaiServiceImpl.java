package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.KhuyenMaiEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.KhuyenMaiRepository;
import com.webbandientu.server.Service.KhuyenMaiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class KhuyenMaiServiceImpl implements KhuyenMaiService {

    @Autowired
    private KhuyenMaiRepository khuyenMaiRepository;

    @Override
    public KhuyenMaiEntity createKhuyenMai(KhuyenMaiEntity khuyenMai) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            khuyenMai.setNguoiTao(currentUser);
        }
        khuyenMai.setNgayTao(LocalDateTime.now());
        khuyenMai.setLaHoatDong(true);
        khuyenMai.setDaXoa(false);
        return khuyenMaiRepository.save(khuyenMai);
    }

    @Override
    public KhuyenMaiEntity updateKhuyenMai(String maKhuyenMai, KhuyenMaiEntity khuyenMai) {
        KhuyenMaiEntity existing = khuyenMaiRepository.findById(maKhuyenMai)
                .orElseThrow(() -> new RuntimeException("Khuyến mãi không tồn tại"));
        existing.setTenKhuyenMai(khuyenMai.getTenKhuyenMai());
        existing.setPhanTramGiam(khuyenMai.getPhanTramGiam());
        existing.setNgayBatDau(khuyenMai.getNgayBatDau());
        existing.setNgayKetThuc(khuyenMai.getNgayKetThuc());
        existing.setGioiHanSuDung(khuyenMai.getGioiHanSuDung());
        existing.setLaHoatDong(khuyenMai.isLaHoatDong());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return khuyenMaiRepository.save(existing);
    }

    @Override
    public void deleteKhuyenMai(String maKhuyenMai) {
        KhuyenMaiEntity existing = khuyenMaiRepository.findById(maKhuyenMai)
                .orElseThrow(() -> new RuntimeException("Khuyến mãi không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        khuyenMaiRepository.save(existing);
    }

    @Override
    public Optional<KhuyenMaiEntity> getKhuyenMaiById(String maKhuyenMai) {
        return khuyenMaiRepository.findById(maKhuyenMai);
    }

    @Override
    public List<KhuyenMaiEntity> getAllKhuyenMais() {
        return khuyenMaiRepository.findAll();
    }

    @Override
    public void activateKhuyenMai(String maKhuyenMai) {
        KhuyenMaiEntity existing = khuyenMaiRepository.findById(maKhuyenMai)
                .orElseThrow(() -> new RuntimeException("Khuyến mãi không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            khuyenMaiRepository.save(existing);
        }
    }

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
}