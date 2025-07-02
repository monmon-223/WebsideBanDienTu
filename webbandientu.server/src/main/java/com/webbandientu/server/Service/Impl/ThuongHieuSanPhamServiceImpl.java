package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.ThuongHieuSanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.ThuongHieuSanPhamRepository;
import com.webbandientu.server.Service.ThuongHieuSanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ThuongHieuSanPhamServiceImpl implements ThuongHieuSanPhamService {

    @Autowired
    private ThuongHieuSanPhamRepository thuongHieuRepository;

    @Override
    public ThuongHieuSanPhamEntity createThuongHieu(ThuongHieuSanPhamEntity thuongHieu) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            thuongHieu.setNguoiTao(currentUser);
        }
        thuongHieu.setNgayTao(LocalDateTime.now());
        thuongHieu.setDaXoa(false);
        return thuongHieuRepository.save(thuongHieu);
    }

    @Override
    public ThuongHieuSanPhamEntity updateThuongHieu(String maThuongHieu, ThuongHieuSanPhamEntity thuongHieu) {
        ThuongHieuSanPhamEntity existing = thuongHieuRepository.findById(maThuongHieu)
                .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại"));
        existing.setTenThuongHieu(thuongHieu.getTenThuongHieu());
        existing.setQuocGia(thuongHieu.getQuocGia());
        existing.setThoiHanBaoHanh(thuongHieu.getThoiHanBaoHanh());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return thuongHieuRepository.save(existing);
    }

    @Override
    public void deleteThuongHieu(String maThuongHieu) {
        ThuongHieuSanPhamEntity existing = thuongHieuRepository.findById(maThuongHieu)
                .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        thuongHieuRepository.save(existing);
    }

    @Override
    public Optional<ThuongHieuSanPhamEntity> getThuongHieuById(String maThuongHieu) {
        return thuongHieuRepository.findById(maThuongHieu);
    }

    @Override
    public List<ThuongHieuSanPhamEntity> getAllThuongHieus() {
        return thuongHieuRepository.findAll();
    }

    @Override
    public void activateThuongHieu(String maThuongHieu) {
        ThuongHieuSanPhamEntity existing = thuongHieuRepository.findById(maThuongHieu)
                .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            thuongHieuRepository.save(existing);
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