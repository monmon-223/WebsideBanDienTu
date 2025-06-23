package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "NhomMediaSanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhomMediaSanPhamEntity {

    @Id
    @Column(name = "maNhomMedia", length = 255)
    private String maNhomMedia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    private SanPhamEntity sanPham;

    @Column(name = "tenNhom", length = 100, nullable = false)
    private String tenNhom;

    @Column(name = "moTa", length = 255)
    private String moTa;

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
        if (maNhomMedia == null || maNhomMedia.isEmpty()) {
            maNhomMedia = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
