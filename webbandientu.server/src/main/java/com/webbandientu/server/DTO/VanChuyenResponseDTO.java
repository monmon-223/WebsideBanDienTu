package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VanChuyenResponseDTO {
    private String maVanChuyen;
    private String maDonHang; // Trả về mã đơn hàng
    private String donViVanChuyen;
    private BigDecimal chiPhiVanChuyen;
    private LocalDateTime thoiGianGiaoDuKien;
    private String trangThaiGiaoHang;
    private String diaChiNhanHang;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
}