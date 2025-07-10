package com.webbandientu.server.DTO;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class SanPhamChiTietDTO {
    private String maSanPham;
    private String tenSanPham;
    private BigDecimal gia;
    private BigDecimal giaKhuyenMai;
    private Integer soLuong;

    private String tenDanhMuc;
    private String iconDanhMuc;

    private String tenThuongHieu;
    private String quocGia;

    private BigDecimal phanTramGiam;
    private String tenKhuyenMai;

    private String moTaSanPham;
    private List<NoiDungChiTietResponseDTO> noiDungChiTiets;

    private List<ThongSoSanPhamResponseDTO> thongSos;

    private List<MediaSanPhamResponseDTO> mediaList;
    private String mediaChinh;

    private Double diemDanhGiaTrungBinh;
    private Long tongSoDanhGia;
}

