package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.ThongTinSanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.ThongTinSanPhamRepository;
import com.webbandientu.server.Service.ThongTinSanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ThongTinSanPhamServiceImpl implements ThongTinSanPhamService {

    @Autowired
    private ThongTinSanPhamRepository thongTinSanPhamRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Override
    public ThongTinSanPhamEntity createThongTinSanPham(ThongTinSanPhamEntity thongTinSanPham) {
        if (thongTinSanPham.getSanPham() == null || thongTinSanPham.getSanPham().getMaSanPham() == null) {
            throw new IllegalArgumentException("Mã sản phẩm không được để trống");
        }
        Optional<SanPhamEntity> sanPham = sanPhamRepository.findById(thongTinSanPham.getSanPham().getMaSanPham());
        if (!sanPham.isPresent()) {
            throw new RuntimeException("Sản phẩm không tồn tại");
        }
        thongTinSanPham.setSanPham(sanPham.get());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            thongTinSanPham.setNguoiTao(currentUser);
        }
        thongTinSanPham.setNgayTao(LocalDateTime.now());
        thongTinSanPham.setDaXoa(false);
        return thongTinSanPhamRepository.save(thongTinSanPham);
    }

    @Override
    public ThongTinSanPhamEntity updateThongTinSanPham(String maThongTin, ThongTinSanPhamEntity thongTinSanPham) {
        ThongTinSanPhamEntity existing = thongTinSanPhamRepository.findById(maThongTin)
                .orElseThrow(() -> new RuntimeException("Thông tin sản phẩm không tồn tại"));
        existing.setMoTa(thongTinSanPham.getMoTa());
        existing.setDanhSachDacTinh(thongTinSanPham.getDanhSachDacTinh());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return thongTinSanPhamRepository.save(existing);
    }

    @Override
    public void deleteThongTinSanPham(String maThongTin) {
        ThongTinSanPhamEntity existing = thongTinSanPhamRepository.findById(maThongTin)
                .orElseThrow(() -> new RuntimeException("Thông tin sản phẩm không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        thongTinSanPhamRepository.save(existing);
    }

    @Override
    public Optional<ThongTinSanPhamEntity> getThongTinSanPhamById(String maThongTin) {
        return thongTinSanPhamRepository.findById(maThongTin);
    }

    @Override
    public List<ThongTinSanPhamEntity> getAllThongTinSanPhams() {
        return thongTinSanPhamRepository.findAll();
    }

    @Override
    public void activateThongTinSanPham(String maThongTin) {
        ThongTinSanPhamEntity existing = thongTinSanPhamRepository.findById(maThongTin)
                .orElseThrow(() -> new RuntimeException("Thông tin sản phẩm không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            thongTinSanPhamRepository.save(existing);
        }
    }

    @Override
    public boolean existsBySanPhamMaSanPham(String maSanPham) {
        return thongTinSanPhamRepository.existsBySanPham_MaSanPhamAndDaXoaFalse(maSanPham);
    }

    @Override
    public List<ThongTinSanPhamEntity> getThongTinSanPhamByMaSanPham(String maSanPham) {
        return thongTinSanPhamRepository.findBySanPham_MaSanPhamAndDaXoaFalse(maSanPham);
    }

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
}