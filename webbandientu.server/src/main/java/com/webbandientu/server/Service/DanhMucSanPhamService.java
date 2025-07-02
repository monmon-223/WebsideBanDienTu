package com.webbandientu.server.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;

public interface DanhMucSanPhamService {
    List<DanhMucSanPhamEntity> getAll();

    Optional<DanhMucSanPhamEntity> getById(String maDanhMuc);

    DanhMucSanPhamEntity create(DanhMucSanPhamEntity danhMuc);

    DanhMucSanPhamEntity update(DanhMucSanPhamEntity danhMuc);

    void delete(String maDanhMuc);

    DanhMucSanPhamEntity createDanhMuc(DanhMucSanPhamEntity danhMuc, MultipartFile iconFile);
    DanhMucSanPhamEntity updateDanhMuc(String maDanhMuc, DanhMucSanPhamEntity danhMuc, MultipartFile iconFile);
    void deleteDanhMuc(String maDanhMuc);
    Optional<DanhMucSanPhamEntity> getDanhMucById(String maDanhMuc);
    List<DanhMucSanPhamEntity> getAllDanhMucs();
    void activateDanhMuc(String maDanhMuc);
}
