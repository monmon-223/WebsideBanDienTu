package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "DeXuatSanPhamAI")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeXuatSanPhamAIEntity {

    @Id
    @Column(nullable = false)
    private String maDeXuat;

    // User nhận gợi ý
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maTaiKhoan")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity taiKhoan;

    // Sản phẩm được AI gợi ý
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private SanPhamEntity sanPham;

    // Điểm tin cậy của mô hình AI (0-1)
    @Column(precision = 5, scale = 4)
    private BigDecimal diemTinCay;

    @Column(nullable = false)
    private LocalDateTime thoiGian;

    @Column(nullable = false, length = 50)
    private String nguonMoHinh; // 'AI', 'Google', 'AWS'

    @PrePersist
    public void prePersist() {
        if (maDeXuat == null || maDeXuat.isEmpty()) {
            maDeXuat = java.util.UUID.randomUUID().toString();
        }
        if (thoiGian == null) {
            thoiGian = LocalDateTime.now();
        }
        if (nguonMoHinh == null || nguonMoHinh.isEmpty()) {
            nguonMoHinh = "AI";
        }
    }
}
