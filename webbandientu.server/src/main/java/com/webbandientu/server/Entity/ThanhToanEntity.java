package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ThanhToan")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThanhToanEntity {

    @Id
    @Column(name = "maThanhToan", length = 255)
    private String maThanhToan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDonHang", nullable = false)
    private DonHangEntity donHang;

    @Column(name = "phuongThucThanhToan", length = 50, nullable = false)
    private String phuongThucThanhToan;

    @Column(name = "soTien", columnDefinition = "decimal(12,2)", nullable = false)
    private BigDecimal soTien;


    @Column(name = "maGiaoDich", length = 100, unique = true)
    private String maGiaoDich;

    @Column(name = "trangThai", length = 20)
    private String trangThai;

    @Column(name = "ngayThanhToan")
    private LocalDateTime ngayThanhToan;

    @Column(name = "ngayTao")
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    private TaiKhoanEntity nguoiTao;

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
    @JoinColumn(name = "nguoiXacNhan")
    private TaiKhoanEntity nguoiXacNhan;

    @PrePersist
    public void prePersist() {
        if (maThanhToan == null || maThanhToan.isEmpty()) {
            maThanhToan = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
        if (trangThai == null) trangThai = "ChoXuLy";
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
