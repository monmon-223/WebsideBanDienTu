package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NoiDungChiTietResponseDTO {
    private String maNoiDung;
    private String tenPhan;
    private String noiDung;
    private Integer thuTu;
    private String maMedia; // Chỉ lấy maMedia thay vì toàn bộ MediaSanPhamEntity
    private String maThongTin; // Thêm để tham chiếu đến ThongTinSanPhamEntity
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
}