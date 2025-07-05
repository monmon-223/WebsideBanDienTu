package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import net.minidev.json.annotate.JsonIgnore;

import java.time.LocalDateTime;

@Entity
@Table(name = "DanhMucSanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DanhMucSanPhamEntity {

    @Id
    @Column(length = 255, nullable = false)
    private String maDanhMuc;

    @Column(length = 50, nullable = false)
    private String tenDanhMuc;
    
    @Column(length = 255, nullable = false)
    private String icon;

    
    @Column(length = 255)
    private String moTa;
    
    @Column(nullable = false)
    private LocalDateTime ngayTao;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    @JsonIgnore
    private TaiKhoanEntity nguoiTao;

    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    @JsonIgnore
    private TaiKhoanEntity nguoiCapNhat;

    @Column(nullable = false)
    private boolean daXoa;

    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    @JsonIgnore
    private TaiKhoanEntity nguoiXoa;

    @PrePersist
    public void prePersist() {
        if (maDanhMuc == null || maDanhMuc.isEmpty()) {
            maDanhMuc = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
