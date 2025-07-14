package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DonHangChiTietKhachHangDTO {
    // ---- Thông tin tổng quan đơn hàng ----
    private String maDonHang;
    private LocalDateTime ngayTao;
    private String trangThai;
    private String diaChiGiaoHang;
    private String phuongThucGiaoHang;
    private String phuongThucThanhToan;
    private Long tongTien;
    private String noiDungChuyenKhoan;

    // ---- Danh sách chi tiết sản phẩm trong đơn ----
    private List<SanPhamTrongDonDTO> danhSachSanPham;

    @Data
    public static class SanPhamTrongDonDTO {
        private String maSanPham;
        private String tenSanPham;
        private Integer soLuong;
        private BigDecimal giaBan;
        private String duongDanHinhAnh; // Ảnh đại diện chính
    }
}
