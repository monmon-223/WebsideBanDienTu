package com.webbandientu.server.Request;

import lombok.Data;

@Data
public class DangKyRequest {
    private String email;
    private String matKhau;
    private String hoTen;
    private String dienThoai;
    private String gioiTinh;
}