package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BannerQuangCaoResponseDTO {
    private String maBanner;
    private String tenBanner;
    private String duongDanHinhAnh;
    private String sanPhamId; // Trả về mã sản phẩm thay vì object
    private String lienKet;
    private int thuTu;
    private LocalDateTime ngayBatDau;
    private LocalDateTime ngayKetThuc;
    private boolean laHoatDong;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
}