package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import net.minidev.json.annotate.JsonIgnore;

import java.time.LocalDateTime;

@Entity
@Table(name = "BannerQuangCao")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BannerQuangCaoEntity {

    @Id
    @Column(name = "maBanner", length = 255)
    private String maBanner;

    @Column(name = "tenBanner", length = 100, nullable = false)
    private String tenBanner;

    @Column(name = "duongDanHinhAnh", length = 255, nullable = false)
    private String duongDanHinhAnh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    private SanPhamEntity sanPham;

    @Column(name = "lienKet", length = 255)
    private String lienKet;

    @Column(name = "thuTu", nullable = false)
    private int thuTu;

    @Column(name = "ngayBatDau", nullable = false)
    private LocalDateTime ngayBatDau;

    @Column(name = "ngayKetThuc", nullable = false)
    private LocalDateTime ngayKetThuc;

    @Column(name = "laHoatDong", nullable = false)
    private boolean laHoatDong;

    @Column(name = "ngayTao")
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    @JsonIgnore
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
        if (maBanner == null || maBanner.isEmpty()) {
            maBanner = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
