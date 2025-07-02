package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.NoiDungChiTietEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinSanPhamEntity;
import com.webbandientu.server.Repository.NoiDungChiTietRepository;
import com.webbandientu.server.Repository.ThongTinSanPhamRepository;
import com.webbandientu.server.Service.NoiDungChiTietService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NoiDungChiTietServiceImpl implements NoiDungChiTietService {

    @Autowired
    private NoiDungChiTietRepository noiDungChiTietRepository;

    @Autowired
    private ThongTinSanPhamRepository thongTinSanPhamRepository;

    @Override
    public NoiDungChiTietEntity createNoiDungChiTiet(NoiDungChiTietEntity noiDungChiTiet) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            noiDungChiTiet.setNguoiTao(currentUser);
        }
        noiDungChiTiet.setNgayTao(LocalDateTime.now());
        noiDungChiTiet.setDaXoa(false);
        return noiDungChiTietRepository.save(noiDungChiTiet);
    }

    @Override
    public NoiDungChiTietEntity updateNoiDungChiTiet(String maNoiDung, NoiDungChiTietEntity noiDungChiTiet) {
        NoiDungChiTietEntity existing = noiDungChiTietRepository.findById(maNoiDung)
                .orElseThrow(() -> new RuntimeException("Nội dung chi tiết không tồn tại"));
        existing.setTenPhan(noiDungChiTiet.getTenPhan());
        existing.setNoiDung(noiDungChiTiet.getNoiDung());
        existing.setThuTu(noiDungChiTiet.getThuTu());
        existing.setMedia(noiDungChiTiet.getMedia());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return noiDungChiTietRepository.save(existing);
    }

    @Override
    public NoiDungChiTietEntity updateNoiDungByThongTin(String maThongTin, NoiDungChiTietEntity noiDungChiTiet) {
        Optional<ThongTinSanPhamEntity> thongTin = thongTinSanPhamRepository.findById(maThongTin);
        if (thongTin.isPresent()) {
            noiDungChiTiet.setThongTinSanPham(thongTin.get());
            Optional<NoiDungChiTietEntity> existing = noiDungChiTietRepository.findByThongTinSanPham_MaThongTin(maThongTin);
            if (existing.isPresent()) {
                NoiDungChiTietEntity entity = existing.get();
                entity.setTenPhan(noiDungChiTiet.getTenPhan());
                entity.setNoiDung(noiDungChiTiet.getNoiDung());
                entity.setThuTu(noiDungChiTiet.getThuTu());
                entity.setMedia(noiDungChiTiet.getMedia());
                TaiKhoanEntity currentUser = getCurrentUser();
                if (currentUser != null) {
                    entity.setNguoiCapNhat(currentUser);
                }
                entity.setNgayCapNhat(LocalDateTime.now());
                return noiDungChiTietRepository.save(entity);
            } else {
                return createNoiDungChiTiet(noiDungChiTiet);
            }
        }
        throw new RuntimeException("Thông tin sản phẩm không tồn tại");
    }

    @Override
    public void deleteNoiDungChiTiet(String maNoiDung) {
        NoiDungChiTietEntity existing = noiDungChiTietRepository.findById(maNoiDung)
                .orElseThrow(() -> new RuntimeException("Nội dung chi tiết không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        noiDungChiTietRepository.save(existing);
    }

    @Override
    public Optional<NoiDungChiTietEntity> getNoiDungChiTietById(String maNoiDung) {
        return noiDungChiTietRepository.findById(maNoiDung);
    }

    @Override
    public List<NoiDungChiTietEntity> getAllNoiDungChiTiets() {
        return noiDungChiTietRepository.findAll();
    }

    @Override
    public void activateNoiDungChiTiet(String maNoiDung) {
        NoiDungChiTietEntity existing = noiDungChiTietRepository.findById(maNoiDung)
                .orElseThrow(() -> new RuntimeException("Nội dung chi tiết không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            noiDungChiTietRepository.save(existing);
        }
    }

    @Override
    public List<NoiDungChiTietEntity> getNoiDungChiTietsByThongTin(String maThongTin) {
        return noiDungChiTietRepository.findAllByThongTinSanPham_MaThongTin(maThongTin);
    }
    

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
}