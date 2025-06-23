package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "GioHang")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GioHangEntity {

    @Id
    @Column(name = "maGioHang", length = 255)
    private String maGioHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maTaiKhoan", nullable = false)
    private TaiKhoanEntity taiKhoan;

    @PrePersist
    public void prePersist() {
        if (maGioHang == null || maGioHang.isEmpty()) {
            maGioHang = java.util.UUID.randomUUID().toString();
        }
    }
}


