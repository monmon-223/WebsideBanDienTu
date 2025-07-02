package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MediaSanPhamResponseDTO {
    private String maMedia;
    private String maSanPham;
    private String tenMedia;
    private String duongDan;
    private boolean laChinh;
    private String maNhomMedia;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
}