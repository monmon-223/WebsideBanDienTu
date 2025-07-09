package com.webbandientu.server.DTO;

import lombok.Data;

@Data
public class TaoDonHangRequestDTO {
    private String diaChiGiaoHang;
    private String phuongThucThanhToan; // "Vietcombank" hoặc "Momo"
}
