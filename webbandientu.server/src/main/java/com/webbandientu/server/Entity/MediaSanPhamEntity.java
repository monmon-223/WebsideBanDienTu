package com.webbandientu.server.Entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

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

    @Builder.Default
    @Column(name = "laChinh", nullable = false, columnDefinition = "bit default 0")
    private boolean laChinh = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNhomMedia")
    @ToString.Exclude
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