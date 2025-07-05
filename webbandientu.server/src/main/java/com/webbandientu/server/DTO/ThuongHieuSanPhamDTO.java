package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ThuongHieuSanPhamDTO {
    private String maThuongHieu;
    private String tenThuongHieu;
    private String quocGia;
    private Integer thoiHanBaoHanh;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
}
