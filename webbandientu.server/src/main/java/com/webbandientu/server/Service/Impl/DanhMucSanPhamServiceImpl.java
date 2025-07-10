package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.DanhMucSanPhamRepository;
import com.webbandientu.server.Service.DanhMucSanPhamService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DanhMucSanPhamServiceImpl implements DanhMucSanPhamService {
	
	@Autowired
    private DanhMucSanPhamRepository danhMucSanPhamRepository;

    @Override
    public List<DanhMucSanPhamEntity> getAll() {
        // Gọi method mới thay vì findAll()
        return danhMucSanPhamRepository.findByDaXoaFalse();
    }


    @Override
    public Optional<DanhMucSanPhamEntity> getById(String maDanhMuc) {
        return danhMucSanPhamRepository.findById(maDanhMuc);
    }


    @Autowired
    private DanhMucSanPhamRepository danhmucRepository;

    @Override
    public DanhMucSanPhamEntity createDanhMuc(DanhMucSanPhamEntity danhMuc) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            danhMuc.setNguoiTao(currentUser);
        }
        danhMuc.setNgayTao(LocalDateTime.now());
        danhMuc.setDaXoa(false);
        return danhmucRepository.save(danhMuc);
    }

    @Override
    public DanhMucSanPhamEntity updateDanhMuc(String maDanhMuc, DanhMucSanPhamEntity danhMuc) {
        DanhMucSanPhamEntity existing = danhmucRepository.findById(maDanhMuc)
                .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại"));
        existing.setTenDanhMuc(danhMuc.getTenDanhMuc());
        existing.setMoTa(danhMuc.getMoTa());
        existing.setIcon(danhMuc.getIcon());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return danhmucRepository.save(existing);
    }

    @Override
    public void deleteDanhMuc(String maDanhMuc) {
        DanhMucSanPhamEntity existing = danhmucRepository.findById(maDanhMuc)
                .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        danhmucRepository.save(existing);
    }

    @Override
    public Optional<DanhMucSanPhamEntity> getDanhMucById(String maDanhMuc) {
        return danhmucRepository.findById(maDanhMuc);
    }

    @Override
    public List<DanhMucSanPhamEntity> getAllDanhMucs() {
        return danhmucRepository.findAll();
    }

    @Override
    public void activateDanhMuc(String maDanhMuc) {
        DanhMucSanPhamEntity existing =danhmucRepository.findById(maDanhMuc)
                .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            danhmucRepository.save(existing);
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
