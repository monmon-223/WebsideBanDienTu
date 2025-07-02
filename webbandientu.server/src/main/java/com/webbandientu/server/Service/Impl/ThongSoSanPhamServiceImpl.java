package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.ThongSoSanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.ThongSoSanPhamRepository;
import com.webbandientu.server.Service.ThongSoSanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ThongSoSanPhamServiceImpl implements ThongSoSanPhamService {

    @Autowired
    private ThongSoSanPhamRepository thongSoSanPhamRepository;

    @Override
    public ThongSoSanPhamEntity createThongSoSanPham(ThongSoSanPhamEntity thongSoSanPham) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            thongSoSanPham.setNguoiTao(currentUser);
        }
        thongSoSanPham.setNgayTao(LocalDateTime.now());
        thongSoSanPham.setDaXoa(false);
        return thongSoSanPhamRepository.save(thongSoSanPham);
    }

    @Override
    public ThongSoSanPhamEntity updateThongSoSanPham(String maThongSo, ThongSoSanPhamEntity thongSoSanPham) {
        ThongSoSanPhamEntity existing = thongSoSanPhamRepository.findById(maThongSo)
                .orElseThrow(() -> new RuntimeException("Thông số sản phẩm không tồn tại"));
        existing.setTenThongSo(thongSoSanPham.getTenThongSo());
        existing.setGiaTri(thongSoSanPham.getGiaTri());
        existing.setThuTu(thongSoSanPham.getThuTu());
        existing.setSanPham(thongSoSanPham.getSanPham());
        existing.setDanhMucThongSo(thongSoSanPham.getDanhMucThongSo());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return thongSoSanPhamRepository.save(existing);
    }

    @Override
    public void deleteThongSoSanPham(String maThongSo) {
        ThongSoSanPhamEntity existing = thongSoSanPhamRepository.findById(maThongSo)
                .orElseThrow(() -> new RuntimeException("Thông số sản phẩm không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        thongSoSanPhamRepository.save(existing);
    }

    @Override
    public Optional<ThongSoSanPhamEntity> getThongSoSanPhamById(String maThongSo) {
        return thongSoSanPhamRepository.findById(maThongSo);
    }

    @Override
    public List<ThongSoSanPhamEntity> getAllThongSoSanPhams() {
        return thongSoSanPhamRepository.findAll();
    }

    @Override
    public void activateThongSoSanPham(String maThongSo) {
        ThongSoSanPhamEntity existing = thongSoSanPhamRepository.findById(maThongSo)
                .orElseThrow(() -> new RuntimeException("Thông số sản phẩm không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            thongSoSanPhamRepository.save(existing);
        }
    }

    @Override
    public List<ThongSoSanPhamEntity> getThongSoBySanPhamId(String maSanPham) {
        return thongSoSanPhamRepository.findBySanPham_MaSanPham(maSanPham);
    }

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
}