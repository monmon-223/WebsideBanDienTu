package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "HoaDon")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HoaDonEntity {

    @Id
    @Column(name = "maHoaDon", length = 255)
    private String maHoaDon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDonHang", nullable = false)
    private DonHangEntity donHang;

    @Column(name = "soHoaDon", length = 50, nullable = false, unique = true)
    private String soHoaDon;

    @Column(name = "thueVAT", columnDefinition = "decimal(5,2)")
    private BigDecimal thueVAT;

    @Column(name = "tongTien", columnDefinition = "decimal(12,2)", nullable = false)
    private BigDecimal tongTien;


    @Column(name = "ngayXuatHoaDon")
    private LocalDateTime ngayXuatHoaDon;

    @Column(name = "ngayTao")
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiLap")
    private TaiKhoanEntity nguoiLap;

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
        if (maHoaDon == null || maHoaDon.isEmpty()) {
            maHoaDon = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        if (ngayXuatHoaDon == null) ngayXuatHoaDon = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
