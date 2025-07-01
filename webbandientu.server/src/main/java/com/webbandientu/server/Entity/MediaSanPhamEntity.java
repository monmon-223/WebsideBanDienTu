package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "MediaSanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaSanPhamEntity {

    @Id
    @Column(name = "maMedia", length = 255)
    private String maMedia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    @JsonIgnore
    private SanPhamEntity sanPham;


    @Column(name = "tenMedia", length = 100, nullable = false)
    private String tenMedia;

    @Column(name = "duongDan", length = 255, nullable = false)
    private String duongDan;

    @Column(name = "laChinh", nullable = false)
    private boolean laChinh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNhomMedia")
    private NhomMediaSanPhamEntity nhomMedia;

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
        if (maMedia == null || maMedia.isEmpty()) {
            maMedia = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
