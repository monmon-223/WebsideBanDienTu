package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaiKhoanDTO {
    private String maTaiKhoan;
    private String matKhau;
    private String vaiTro;
    private String email;
    private String token;
    private LocalDateTime ngayTao;
    private String nguoiTaoMaTaiKhoan; // Thay vì entity, chỉ lấy maTaiKhoan
    private LocalDateTime ngayCapNhat;
    private String nguoiCapNhatMaTaiKhoan;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
    private String nguoiXoaMaTaiKhoan;
    private String otpCode;
    private LocalDateTime otpExpiration;
    private Boolean otpVerified;
}