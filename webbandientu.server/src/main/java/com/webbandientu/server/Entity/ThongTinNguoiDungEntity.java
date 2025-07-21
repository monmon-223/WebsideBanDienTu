package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ThongTinNguoiDung")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"taiKhoan", "nguoiTao", "nguoiCapNhat", "nguoiXoa"})
public class ThongTinNguoiDungEntity {

    @Id
    @Column(name = "maThongTin", length = 255, nullable = false)
    private String maThongTin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maTaiKhoan", nullable = false)
    private TaiKhoanEntity taiKhoan;

    @Column(name = "hoTen", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "dienThoai", length = 20)
    private String dienThoai;

    @Column(name = "ngaySinh")
    private LocalDate ngaySinh;

    @Column(name = "gioiTinh", length = 10)
    private String gioiTinh;

    @Column(name = "anhDaiDien", length = 255)
    private String anhDaiDien;

    @Column(name = "ngayTao", nullable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    private TaiKhoanEntity nguoiTao;

    @Column(name = "ngayCapNhat")
    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    private TaiKhoanEntity nguoiCapNhat;

    @Column(name = "daXoa", nullable = false)
    private boolean daXoa;

    @Column(name = "ngayXoa")
    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    private TaiKhoanEntity nguoiXoa;

    @PrePersist
    public void prePersist() {
        if (maThongTin == null || maThongTin.isEmpty()) {
            maThongTin = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
