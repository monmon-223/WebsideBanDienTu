package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ThongSoSanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThongSoSanPhamEntity {

    @Id
    @Column(name = "maThongSo", length = 255)
    private String maThongSo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    private SanPhamEntity sanPham;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDanhMucThongSo", nullable = false)
    private DanhMucThongSoEntity danhMucThongSo;

    @Column(name = "tenThongSo", length = 50, nullable = false)
    private String tenThongSo;

    @Column(name = "giaTri", length = 100)
    private String giaTri;

    @Column(name = "thuTu")
    private Integer thuTu;

    @Column(name = "ngayTao", nullable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private TaiKhoanEntity nguoiTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private TaiKhoanEntity nguoiCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private TaiKhoanEntity nguoiXoa;


    @Column(name = "ngayCapNhat")
    private LocalDateTime ngayCapNhat;

    

    @Column(name = "daXoa", nullable = false)
    private boolean daXoa;

    @Column(name = "ngayXoa")
    private LocalDateTime ngayXoa;

    

    @PrePersist
    public void prePersist() {
        if (maThongSo == null || maThongSo.isEmpty()) {
            maThongSo = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
