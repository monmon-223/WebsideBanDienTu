package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ChiTietGioHang")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChiTietGioHangEntity {

    @Id
    @Column(name = "maChiTiet", length = 255)
    private String maChiTiet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maGioHang", nullable = false)
    private GioHangEntity gioHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    private SanPhamEntity sanPham;

    @Column(name = "soLuong", nullable = false)
    private int soLuong;

    @PrePersist
    public void prePersist() {
        if (maChiTiet == null || maChiTiet.isEmpty()) {
            maChiTiet = java.util.UUID.randomUUID().toString();
        }
    }
}
