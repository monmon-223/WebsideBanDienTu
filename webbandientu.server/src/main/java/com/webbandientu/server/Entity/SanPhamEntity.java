package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "SanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanPhamEntity {

    @Id
    @Column(length = 255, nullable = false)
    private String maSanPham;

    @Column(length = 100, nullable = false)
    private String tenSanPham;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal gia;
    
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal giaKhuyenMai;

    @Column(nullable = false)
    private int soLuong;
    
    @Column(nullable = true, precision = 12, scale = 2)
    private BigDecimal giaKhuyenMai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maThuongHieu")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ThuongHieuSanPhamEntity thuongHieu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDanhMuc")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private DanhMucSanPhamEntity danhMuc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maKhuyenMai")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private KhuyenMaiEntity khuyenMai;

    @Column(nullable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity nguoiTao;

    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity nguoiCapNhat;

    @Column(nullable = false)
    private boolean daXoa;

    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity nguoiXoa;

    @PrePersist
    public void prePersist() {
        if (maSanPham == null || maSanPham.isEmpty()) {
            maSanPham = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
    
//    @Transient
//    private List<MediaSanPhamEntity> mediaList;
    
    @Transient
    private String anhChinh;
}
