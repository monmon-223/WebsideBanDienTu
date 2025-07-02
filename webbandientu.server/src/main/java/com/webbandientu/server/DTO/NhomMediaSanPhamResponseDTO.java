package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NhomMediaSanPhamResponseDTO {
    private String maNhomMedia;
    private String maSanPham;
    private String tenNhom;
    private String moTa;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
    private long mediaCount;
}