package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "HanhViNguoiDung")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HanhViNguoiDungEntity {

    @Id
    @Column(nullable = false)
    private String maHanhVi;

    // Liên kết tới tài khoản (có thể null nếu chưa đăng nhập)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maTaiKhoan")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity taiKhoan;

    @Column(nullable = false, length = 50)
    private String loaiHanhVi; // view, search, click, add_to_cart, purchase, review

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private SanPhamEntity sanPham;

    @Column(length = 255)
    private String noiDungTimKiem; // nếu là search thì có nội dung tìm kiếm

    @Column(nullable = false)
    private LocalDateTime thoiGian;

    @Column(length = 100)
    private String thietBi;

    @Column(length = 50)
    private String ip;

    @PrePersist
    public void prePersist() {
        if (maHanhVi == null || maHanhVi.isEmpty()) {
            maHanhVi = java.util.UUID.randomUUID().toString();
        }
        if (thoiGian == null) {
            thoiGian = LocalDateTime.now();
        }
    }
}
