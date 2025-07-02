package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.DanhMucThongSoEntity;

import java.util.List;
import java.util.Optional;

public interface DanhMucThongSoService {
    DanhMucThongSoEntity createDanhMucThongSo(DanhMucThongSoEntity danhMucThongSo);
    DanhMucThongSoEntity updateDanhMucThongSo(String maDanhMucThongSo, DanhMucThongSoEntity danhMucThongSo);
    void deleteDanhMucThongSo(String maDanhMucThongSo);
    Optional<DanhMucThongSoEntity> getDanhMucThongSoById(String maDanhMucThongSo);
    List<DanhMucThongSoEntity> getAllDanhMucThongSos();
    void activateDanhMucThongSo(String maDanhMucThongSo);
}