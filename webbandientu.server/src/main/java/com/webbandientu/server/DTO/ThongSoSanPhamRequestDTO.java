package com.webbandientu.server.DTO;

import lombok.Data;

@Data
public class ThongSoSanPhamRequestDTO {
    private String maSanPham;
    private String maDanhMucThongSo;
    private String tenThongSo;
    private String giaTri;
    private Integer thuTu;
}