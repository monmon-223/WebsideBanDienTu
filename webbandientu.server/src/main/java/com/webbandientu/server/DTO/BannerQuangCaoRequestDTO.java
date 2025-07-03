package com.webbandientu.server.DTO;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BannerQuangCaoRequestDTO {
    private String tenBanner;
    private String duongDanHinhAnh;
    private String sanPhamId; // Thay vì object SanPham
    private String lienKet;
    private int thuTu;
    private LocalDateTime ngayBatDau;
    private LocalDateTime ngayKetThuc;
    private boolean laHoatDong;
}