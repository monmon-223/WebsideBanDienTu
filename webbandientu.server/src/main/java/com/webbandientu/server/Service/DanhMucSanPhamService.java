package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;

import java.util.List;
import java.util.Optional;

public interface DanhMucSanPhamService {
    List<DanhMucSanPhamEntity> getAll();

    Optional<DanhMucSanPhamEntity> getById(String maDanhMuc);

    DanhMucSanPhamEntity create(DanhMucSanPhamEntity danhMuc);

    DanhMucSanPhamEntity update(DanhMucSanPhamEntity danhMuc);

    void delete(String maDanhMuc);
}
