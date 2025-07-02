package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.NoiDungChiTietEntity;

import java.util.List;
import java.util.Optional;

public interface NoiDungChiTietService {
    NoiDungChiTietEntity createNoiDungChiTiet(NoiDungChiTietEntity noiDungChiTiet);
    NoiDungChiTietEntity updateNoiDungChiTiet(String maNoiDung, NoiDungChiTietEntity noiDungChiTiet);
    NoiDungChiTietEntity updateNoiDungByThongTin(String maThongTin, NoiDungChiTietEntity noiDungChiTiet);
    void deleteNoiDungChiTiet(String maNoiDung);
    Optional<NoiDungChiTietEntity> getNoiDungChiTietById(String maNoiDung);
    List<NoiDungChiTietEntity> getAllNoiDungChiTiets();
    void activateNoiDungChiTiet(String maNoiDung);
    List<NoiDungChiTietEntity> getNoiDungChiTietsByThongTin(String maThongTin); // Thêm phương thức lấy danh sách nội dung
}