package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.DanhMucSanPhamRepository;
import com.webbandientu.server.Service.DanhMucSanPhamService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

    @Override
    public DanhMucSanPhamEntity create(DanhMucSanPhamEntity danhMuc) {
        return danhMucSanPhamRepository.save(danhMuc);
    }

    @Override
    public DanhMucSanPhamEntity update(DanhMucSanPhamEntity danhMuc) {
        return danhMucSanPhamRepository.save(danhMuc);
    }

    @Override
    public void delete(String maDanhMuc) {
        danhMucSanPhamRepository.deleteById(maDanhMuc);
    }

   

    private static final String UPLOAD_DIR = "D:\\FPT Polytechnic\\datn\\WebBanDienTu\\webbandientu.client\\public\\uploads\\icons\\";

    @Override
    public DanhMucSanPhamEntity createDanhMuc(DanhMucSanPhamEntity danhMuc, MultipartFile iconFile) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            danhMuc.setNguoiTao(currentUser);
        }
        danhMuc.setNgayTao(LocalDateTime.now());
        danhMuc.setDaXoa(false);

        // Xử lý upload ảnh
        if (iconFile != null && !iconFile.isEmpty()) {
            try {
                String fileName = UUID.randomUUID().toString() + "_" + iconFile.getOriginalFilename();
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Path filePath = uploadPath.resolve(fileName);
                iconFile.transferTo(filePath.toFile());
                danhMuc.setIcon("/uploads/icons/" + fileName); // Lưu đường dẫn tương đối
            } catch (IOException e) {
                throw new RuntimeException("Lỗi khi lưu ảnh: " + e.getMessage());
            }
        }

        return danhMucSanPhamRepository.save(danhMuc);
    }

    @Override
    public DanhMucSanPhamEntity updateDanhMuc(String maDanhMuc, DanhMucSanPhamEntity danhMuc, MultipartFile iconFile) {
        DanhMucSanPhamEntity existing = danhMucSanPhamRepository.findById(maDanhMuc)
                .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại"));
        existing.setTenDanhMuc(danhMuc.getTenDanhMuc());
        existing.setMoTa(danhMuc.getMoTa());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());

        // Xử lý upload ảnh mới (nếu có)
        if (iconFile != null && !iconFile.isEmpty()) {
            try {
                String fileName = UUID.randomUUID().toString() + "_" + iconFile.getOriginalFilename();
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Path filePath = uploadPath.resolve(fileName);
                iconFile.transferTo(filePath.toFile());
                existing.setIcon("/uploads/icons/" + fileName); // Cập nhật đường dẫn mới
            } catch (IOException e) {
                throw new RuntimeException("Lỗi khi lưu ảnh: " + e.getMessage());
            }
        }

        return danhMucSanPhamRepository.save(existing);
    }

    @Override
    public void deleteDanhMuc(String maDanhMuc) {
        DanhMucSanPhamEntity existing = danhMucSanPhamRepository.findById(maDanhMuc)
                .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        danhMucSanPhamRepository.save(existing);
    }

    @Override
    public Optional<DanhMucSanPhamEntity> getDanhMucById(String maDanhMuc) {
        return danhMucSanPhamRepository.findById(maDanhMuc);
    }

    @Override
    public List<DanhMucSanPhamEntity> getAllDanhMucs() {
        return danhMucSanPhamRepository.findAll();
    }

    @Override
    public void activateDanhMuc(String maDanhMuc) {
        DanhMucSanPhamEntity existing = danhMucSanPhamRepository.findById(maDanhMuc)
                .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            danhMucSanPhamRepository.save(existing);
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
