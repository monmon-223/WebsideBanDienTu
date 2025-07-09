package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DonHangResponseDTO {
    private String maDonHang;
    private LocalDateTime ngayTao;
    private String nguoiTao; // ID hoặc username của TaiKhoanEntity
    private String trangThai;
    private String diaChiGiaoHang;
    private String phuongThucGiaoHang;
    private String maTaiKhoan; // ID của tài khoản đặt hàng
    private String maKhuyenMai; // ID của khuyến mãi (nếu có)
    private LocalDateTime ngayCapNhat;
    private String nguoiCapNhat; // ID hoặc username
    private boolean daXoa;
    private LocalDateTime ngayXoa;
    private String nguoiXoa; // ID hoặc username
    private String nguoiDuyet; // ID hoặc username

    // ✅ Thêm cho phần thanh toán
    private long tongTien;
    private String phuongThucThanhToan;
    private String noiDungChuyenKhoan;
} 
	