package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.NhomMediaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.NhomMediaSanPhamRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Service.NhomMediaSanPhamService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class NhomMediaSanPhamServiceImpl implements NhomMediaSanPhamService {

    private static final Logger logger = LoggerFactory.getLogger(NhomMediaSanPhamServiceImpl.class);

    @Autowired
    private NhomMediaSanPhamRepository nhomMediaSanPhamRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Override
    public NhomMediaSanPhamEntity createNhomMedia(NhomMediaSanPhamEntity nhomMedia) {
        if (nhomMedia.getTenNhom() == null || nhomMedia.getTenNhom().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên nhóm media không được để trống");
        }
        Optional<SanPhamEntity> sanPham = sanPhamRepository.findById(nhomMedia.getSanPham().getMaSanPham());
        if (sanPham.isPresent()) {
            nhomMedia.setSanPham(sanPham.get());
        } else {
            throw new RuntimeException("Sản phẩm không tồn tại");
        }
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            nhomMedia.setNguoiTao(currentUser);
        }
        nhomMedia.setMaNhomMedia(UUID.randomUUID().toString()); // Sinh ID tự động
        nhomMedia.setNgayTao(LocalDateTime.now());
        nhomMedia.setDaXoa(false);
        return nhomMediaSanPhamRepository.save(nhomMedia);
    }

    @Override
    public NhomMediaSanPhamEntity updateNhomMedia(String maNhomMedia, NhomMediaSanPhamEntity nhomMedia) {
        NhomMediaSanPhamEntity existing = nhomMediaSanPhamRepository.findById(maNhomMedia)
                .orElseThrow(() -> new RuntimeException("Nhóm media không tồn tại"));
        if (nhomMedia.getTenNhom() != null && !nhomMedia.getTenNhom().trim().isEmpty()) {
            existing.setTenNhom(nhomMedia.getTenNhom());
        }
        if (nhomMedia.getMoTa() != null) {
            existing.setMoTa(nhomMedia.getMoTa());
        }
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return nhomMediaSanPhamRepository.save(existing);
    }

    @Override
    public void deleteNhomMedia(String maNhomMedia) {
        NhomMediaSanPhamEntity existing = nhomMediaSanPhamRepository.findById(maNhomMedia)
                .orElseThrow(() -> new RuntimeException("Nhóm media không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        nhomMediaSanPhamRepository.save(existing);
    }

    @Override
    public List<NhomMediaSanPhamEntity> getAllNhomMedias() {
        return nhomMediaSanPhamRepository.findAll();
    }

    @Override
    public Optional<NhomMediaSanPhamEntity> getNhomMediaById(String maNhomMedia) {
        logger.info("Searching NhomMedia by maNhomMedia: {}", maNhomMedia);
        return nhomMediaSanPhamRepository.findById(maNhomMedia);
    }

    @Override
    public NhomMediaSanPhamEntity findOrCreateNhomMedia(SanPhamEntity sanPham) {
        logger.info("Searching or creating NhomMedia for maSanPham: {}", sanPham.getMaSanPham());
        Optional<NhomMediaSanPhamEntity> existing = nhomMediaSanPhamRepository
                .findBySanPham_MaSanPhamAndDaXoaFalse(sanPham.getMaSanPham());
        if (existing.isPresent()) {
            logger.info("Found existing NhomMedia: maNhomMedia={}", existing.get().getMaNhomMedia());
            return existing.get();
        }
        logger.info("Creating new NhomMedia for maSanPham: {}", sanPham.getMaSanPham());
        NhomMediaSanPhamEntity newNhomMedia = new NhomMediaSanPhamEntity();
        newNhomMedia.setSanPham(sanPham);
        newNhomMedia.setTenNhom("Nhóm media mặc định cho " + sanPham.getMaSanPham());
        newNhomMedia.setNgayTao(LocalDateTime.now());
        newNhomMedia.setDaXoa(false);
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            newNhomMedia.setNguoiTao(currentUser);
        }
        return nhomMediaSanPhamRepository.save(newNhomMedia);
    }

    @Override
    public void updateNhomMediaDescription(NhomMediaSanPhamEntity nhomMedia) {
        long mediaCount = nhomMedia.getMediaSanPhams().stream().filter(m -> !m.isDaXoa()).count();
        nhomMedia.setMoTa("Chứa " + mediaCount + " ảnh");
        nhomMediaSanPhamRepository.save(nhomMedia);
    }

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
}