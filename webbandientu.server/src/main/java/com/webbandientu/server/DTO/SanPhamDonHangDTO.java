// src/main/java/com/webbandientu/server/DTO/SanPhamDonHangDTO.java
package com.webbandientu.server.DTO;

import lombok.Data;

@Data
public class SanPhamDonHangDTO {
    private String tenSanPham;
    private Integer soLuong;
    private Long giaBan;              // đơn giá (đã KM nếu có)
    private String duongDanHinhAnh;   // optional
}
