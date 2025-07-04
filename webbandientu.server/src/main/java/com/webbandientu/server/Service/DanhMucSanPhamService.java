package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;

public interface DanhMucSanPhamService {
    DanhMucSanPhamEntity createDanhMuc(DanhMucSanPhamEntity danhMuc);
    DanhMucSanPhamEntity updateDanhMuc(String maDanhMuc, DanhMucSanPhamEntity danhMuc);
    void deleteDanhMuc(String maDanhMuc);
    Optional<DanhMucSanPhamEntity> getDanhMucById(String maDanhMuc);
    List<DanhMucSanPhamEntity> getAllDanhMucs();
    void activateDanhMuc(String maDanhMuc);
}
