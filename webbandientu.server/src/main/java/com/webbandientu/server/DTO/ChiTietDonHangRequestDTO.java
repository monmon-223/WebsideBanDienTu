package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChiTietDonHangRequestDTO {
    private String maDonHang;
    private String maSanPham;
    private int soLuong;
    private BigDecimal giaBan;
}