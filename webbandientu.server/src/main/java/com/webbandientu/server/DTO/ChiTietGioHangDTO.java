package com.webbandientu.server.DTO;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ChiTietGioHangDTO {
    private String maChiTiet;
    private String maSanPham;
    private String tenSanPham;
    private int soLuong;
    private BigDecimal gia;           // Giá gốc
    private BigDecimal giaKhuyenMai; 
    private String tenDanhMuc; 
    private String anhChinh;
    private Integer soLuongConLai;
    private Boolean SpDaXoa;
    
}
