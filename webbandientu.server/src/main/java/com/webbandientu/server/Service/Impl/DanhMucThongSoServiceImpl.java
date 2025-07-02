package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.DanhMucThongSoEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.DanhMucThongSoRepository;
import com.webbandientu.server.Service.DanhMucThongSoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DanhMucThongSoServiceImpl implements DanhMucThongSoService {

    @Autowired
    private DanhMucThongSoRepository danhMucThongSoRepository;

    @Override
    public DanhMucThongSoEntity createDanhMucThongSo(DanhMucThongSoEntity danhMucThongSo) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            danhMucThongSo.setNguoiTao(currentUser);
        }
        danhMucThongSo.setNgayTao(LocalDateTime.now());
        danhMucThongSo.setDaXoa(false);
        return danhMucThongSoRepository.save(danhMucThongSo);
    }

    @Override
    public DanhMucThongSoEntity updateDanhMucThongSo(String maDanhMucThongSo, DanhMucThongSoEntity danhMucThongSo) {
        DanhMucThongSoEntity existing = danhMucThongSoRepository.findById(maDanhMucThongSo)
                .orElseThrow(() -> new RuntimeException("Danh mục thông số không tồn tại"));
        existing.setTenDanhMuc(danhMucThongSo.getTenDanhMuc());
        existing.setMoTa(danhMucThongSo.getMoTa());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return danhMucThongSoRepository.save(existing);
    }

    @Override
    public void deleteDanhMucThongSo(String maDanhMucThongSo) {
        DanhMucThongSoEntity existing = danhMucThongSoRepository.findById(maDanhMucThongSo)
                .orElseThrow(() -> new RuntimeException("Danh mục thông số không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        danhMucThongSoRepository.save(existing);
    }

    @Override
    public Optional<DanhMucThongSoEntity> getDanhMucThongSoById(String maDanhMucThongSo) {
        return danhMucThongSoRepository.findById(maDanhMucThongSo);
    }

    @Override
    public List<DanhMucThongSoEntity> getAllDanhMucThongSos() {
        return danhMucThongSoRepository.findAll();
    }

    @Override
    public void activateDanhMucThongSo(String maDanhMucThongSo) {
        DanhMucThongSoEntity existing = danhMucThongSoRepository.findById(maDanhMucThongSo)
                .orElseThrow(() -> new RuntimeException("Danh mục thông số không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            danhMucThongSoRepository.save(existing);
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