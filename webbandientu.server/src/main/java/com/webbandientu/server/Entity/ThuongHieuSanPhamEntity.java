package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ThuongHieuSanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThuongHieuSanPhamEntity {

    @Id
    @Column(length = 255, nullable = false)
    private String maThuongHieu;

    @Column(length = 50, nullable = false)
    private String tenThuongHieu;

    @Column(length = 50)
    private String quocGia;

    private Integer thoiHanBaoHanh;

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
        if (maThuongHieu == null || maThuongHieu.isEmpty()) {
            maThuongHieu = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
