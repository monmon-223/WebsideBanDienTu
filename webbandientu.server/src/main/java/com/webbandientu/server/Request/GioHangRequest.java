package com.webbandientu.server.Request;

import lombok.Data;

@Data
public class GioHangRequest {
    private String maTaiKhoan;
    private String maSanPham;
    private int soLuong;
}
