package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NhomMediaSanPhamDTO {
    private String maNhomMedia;
    private String maSanPham;
    private String tenNhom; // Bắt buộc, không được để null
    private String moTa;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
}