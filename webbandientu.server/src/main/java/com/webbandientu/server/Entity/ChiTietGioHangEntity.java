package com.webbandientu.server.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import lombok.*;
import net.minidev.json.annotate.JsonIgnore;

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
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private GioHangEntity gioHang;

  
    
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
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
