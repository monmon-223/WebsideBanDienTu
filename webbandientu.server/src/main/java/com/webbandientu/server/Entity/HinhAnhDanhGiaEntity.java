package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "HinhAnhDanhGia")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HinhAnhDanhGiaEntity {

    @Id
    @Column(name = "maHinhAnh", length = 255)
    private String maHinhAnh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDanhGia", nullable = false)
    private DanhGiaSanPhamEntity danhGia;

    @Column(name = "duongDanHinhAnh", length = 500, nullable = false)
    private String duongDanHinhAnh;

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
        if (maHinhAnh == null || maHinhAnh.isEmpty()) {
            maHinhAnh = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
