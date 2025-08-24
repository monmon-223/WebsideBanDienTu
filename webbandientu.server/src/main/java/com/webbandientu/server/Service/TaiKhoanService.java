package com.webbandientu.server.Service;

import com.webbandientu.server.DTO.TaiKhoanDTO;
import com.webbandientu.server.DTO.ThongTinNguoiDungDTO;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TaiKhoanService {
    List<TaiKhoanDTO> getAll();
    Optional<TaiKhoanEntity> getById(String id);
    TaiKhoanEntity save(TaiKhoanEntity taiKhoan);
    void delete(String id);
    Optional<TaiKhoanEntity> getByEmail(String email);
    ThongTinNguoiDungEntity saveThongTin(ThongTinNguoiDungEntity info);
    Optional<ThongTinNguoiDungEntity> getThongTinByTaiKhoanId(String maTaiKhoan);
    String uploadAvatar(MultipartFile file, String maTaiKhoan);
    ThongTinNguoiDungEntity updateThongTin(String maTaiKhoan, ThongTinNguoiDungEntity thongTin);
    void activateAccount(String maTaiKhoan);
    TaiKhoanEntity updateTaiKhoan(String maTaiKhoan, TaiKhoanEntity taiKhoan);
    TaiKhoanDTO convertToDTO(TaiKhoanEntity entity);
    ThongTinNguoiDungDTO convertToDTO(ThongTinNguoiDungEntity entity);
    
    ThongTinNguoiDungEntity convertToEntity(ThongTinNguoiDungDTO dto, ThongTinNguoiDungEntity entity) ;
    TaiKhoanEntity getCurrentUser();
    
    
    long countNewUsersToday();
    List<TaiKhoanDTO> getNewUsersToday();
    void updateLoginInfo(String maTaiKhoan, String token, LocalDateTime lastLoginAt);


}