package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface DanhMucSanPhamService {
    DanhMucSanPhamEntity createDanhMuc(DanhMucSanPhamEntity danhMuc, MultipartFile iconFile);
    DanhMucSanPhamEntity updateDanhMuc(String maDanhMuc, DanhMucSanPhamEntity danhMuc, MultipartFile iconFile);
    void deleteDanhMuc(String maDanhMuc);
    Optional<DanhMucSanPhamEntity> getDanhMucById(String maDanhMuc);
    List<DanhMucSanPhamEntity> getAllDanhMucs();
    void activateDanhMuc(String maDanhMuc);
}