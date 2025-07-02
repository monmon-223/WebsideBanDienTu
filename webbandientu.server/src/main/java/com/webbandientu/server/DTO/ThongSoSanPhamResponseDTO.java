package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ThongSoSanPhamResponseDTO {
    private String maThongSo;
    private String maSanPham; // Thay vì liên kết trực tiếp với SanPhamEntity
    private String maDanhMucThongSo; // Thay vì liên kết trực tiếp với DanhMucThongSoEntity
    private String tenThongSo;
    private String giaTri;
    private Integer thuTu;
    private LocalDateTime ngayTao;
    private String nguoiTao; // ID hoặc thông tin cơ bản của nguoiTao
    private LocalDateTime ngayCapNhat;
    private String nguoiCapNhat; // ID hoặc thông tin cơ bản của nguoiCapNhat
    private boolean daXoa;
    private LocalDateTime ngayXoa;
    private String nguoiXoa; // ID hoặc thông tin cơ bản của nguoiXoa
}