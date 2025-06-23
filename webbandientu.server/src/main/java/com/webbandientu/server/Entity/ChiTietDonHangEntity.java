package com.webbandientu.server.Entity;

import jakarta.persistence.*;


import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "ChiTietDonHang")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChiTietDonHangEntity {

    @Id
    @Column(name = "maChiTiet", length = 255)
    private String maChiTiet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDonHang", nullable = false)
    private DonHangEntity donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    private SanPhamEntity sanPham;

    @Column(name = "soLuong", nullable = false)
    private int soLuong;

    @Column(name = "giaBan", columnDefinition = "decimal(12,2)", nullable = false)
    private BigDecimal giaBan;
    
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

    @PrePersist
    public void prePersist() {
        if (maChiTiet == null || maChiTiet.isEmpty()) {
            maChiTiet = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}

