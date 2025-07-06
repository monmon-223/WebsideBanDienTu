package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface TaiKhoanService {

    Optional<TaiKhoanEntity> getByEmail(String email);

    Optional<TaiKhoanEntity> getById(String id);

    TaiKhoanEntity save(TaiKhoanEntity taiKhoan);

    void delete(String id);

    List<TaiKhoanEntity> getAll();

    Optional<ThongTinNguoiDungEntity> getThongTinByTaiKhoanId(String maTaiKhoan);

    ThongTinNguoiDungEntity saveThongTin(ThongTinNguoiDungEntity info);

    String uploadAvatar(MultipartFile file, String maTaiKhoan);
}
