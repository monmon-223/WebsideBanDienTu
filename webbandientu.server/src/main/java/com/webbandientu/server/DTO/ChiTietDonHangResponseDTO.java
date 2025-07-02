package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ChiTietDonHangResponseDTO {
    private String maChiTiet;
    private String maDonHang;
    private String maSanPham;
    private int soLuong;
    private BigDecimal giaBan;
    private LocalDateTime ngayTao;
    private String nguoiTao; // ID hoặc username
    private LocalDateTime ngayCapNhat;
    private String nguoiCapNhat; // ID hoặc username
    private boolean daXoa;
    private LocalDateTime ngayXoa;
    private String nguoiXoa; // ID hoặc username
}