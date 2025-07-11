package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "DonHang")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonHangEntity {

    @Id
    @Column(name = "maDonHang", length = 255)
    private String maDonHang;

    @Column(name = "ngayTao", nullable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    private TaiKhoanEntity nguoiTao;

    @Column(name = "trangThai", length = 50, nullable = false)
    private String trangThai;

    @Column(name = "diaChiGiaoHang", length = 255, nullable = false)
    private String diaChiGiaoHang;

    @Column(name = "phuongThucGiaoHang", length = 50)
    private String phuongThucGiaoHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maTaiKhoan", nullable = false)
    private TaiKhoanEntity taiKhoan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maKhuyenMai")
    private KhuyenMaiEntity khuyenMai;

    @Column(name = "ngayCapNhat")
    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    private TaiKhoanEntity nguoiCapNhat;

    @Column(name = "daXoa")
    private boolean daXoa;

    @Column(name = "ngayXoa")
    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    private TaiKhoanEntity nguoiXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiDuyet")
    private TaiKhoanEntity nguoiDuyet;

    @Column(name = "tongTien")
    private Long tongTien;  // ✅ dùng Long thay vì Integer

    @Column(name = "phuongThucThanhToan", length = 50)
    private String phuongThucThanhToan; // "Vietcombank", "Momo"

    @Column(name = "noiDungChuyenKhoan", length = 255)
    private String noiDungChuyenKhoan;

    @PrePersist
    public void prePersist() {
        if (maDonHang == null || maDonHang.isEmpty()) {
            maDonHang = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
        if (trangThai == null) trangThai = "ChoXuLy";
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
    
    @Column(name = "orderCode", unique = true)
    private Long orderCode;

}
