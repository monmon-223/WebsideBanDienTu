package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VanChuyenRequestDTO {
    private String maDonHang; 
    private String donViVanChuyen;
    private BigDecimal chiPhiVanChuyen;
    private LocalDateTime thoiGianGiaoDuKien;
    private String trangThaiGiaoHang;
    private String diaChiNhanHang;
}