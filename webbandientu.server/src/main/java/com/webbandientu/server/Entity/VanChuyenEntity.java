package com.webbandientu.server.Entity;

import jakarta.persistence.*;


import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "VanChuyen")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VanChuyenEntity {

    @Id
    @Column(name = "maVanChuyen", length = 255)
    private String maVanChuyen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDonHang", nullable = false)
    private DonHangEntity donHang;

    @Column(name = "donViVanChuyen", length = 100, nullable = false)
    private String donViVanChuyen;

    @Column(name = "chiPhiVanChuyen", columnDefinition = "decimal(12,2)", nullable = false)
    private BigDecimal chiPhiVanChuyen;


    @Column(name = "thoiGianGiaoDuKien")
    private LocalDateTime thoiGianGiaoDuKien;

    @Column(name = "trangThaiGiaoHang", length = 20)
    private String trangThaiGiaoHang;

    @Column(name = "diaChiNhanHang", length = 255, nullable = false)
    private String diaChiNhanHang;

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
        if (maVanChuyen == null || maVanChuyen.isEmpty()) {
            maVanChuyen = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
        if (trangThaiGiaoHang == null) trangThaiGiaoHang = "ChoGiao";
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
