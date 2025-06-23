package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "KhuyenMai")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KhuyenMaiEntity {

    @Id
    @Column(length = 255, nullable = false)
    private String maKhuyenMai;

    @Column(length = 100, nullable = false)
    private String tenKhuyenMai;

    @Column(length = 50, unique = true)
    private String maGiamGia;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal phanTramGiam;

    @Column(nullable = false)
    private LocalDateTime ngayBatDau;

    @Column(nullable = false)
    private LocalDateTime ngayKetThuc;

    private Integer gioiHanSuDung;

    @Column(nullable = false)
    private boolean laHoatDong;

    @Column(nullable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    private TaiKhoanEntity nguoiTao;

    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    private TaiKhoanEntity nguoiCapNhat;

    @Column(nullable = false)
    private boolean daXoa;

    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    private TaiKhoanEntity nguoiXoa;

    @PrePersist
    public void prePersist() {
        if (maKhuyenMai == null || maKhuyenMai.isEmpty()) {
            maKhuyenMai = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        laHoatDong = true;
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
