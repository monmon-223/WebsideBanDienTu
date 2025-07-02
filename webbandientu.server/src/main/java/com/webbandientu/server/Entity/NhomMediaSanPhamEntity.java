package com.webbandientu.server.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "NhomMediaSanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class NhomMediaSanPhamEntity {

    @Id
    @Column(name = "maNhomMedia", length = 255)
    private String maNhomMedia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ToString.Exclude
    private SanPhamEntity sanPham;

    @Column(name = "tenNhom", length = 100, nullable = false)
    private String tenNhom;

    @Column(name = "moTa", length = 255)
    private String moTa;

    @Column(name = "ngayTao")
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity nguoiTao;

    @Column(name = "ngayCapNhat")
    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity nguoiCapNhat;

    @Column(name = "daXoa")
    private boolean daXoa;

    @Column(name = "ngayXoa")
    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity nguoiXoa;

    @OneToMany(mappedBy = "nhomMedia", fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ToString.Exclude
    private List<MediaSanPhamEntity> mediaSanPhams;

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