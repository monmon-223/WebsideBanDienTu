package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "TaiKhoan")
@Data
@ToString(exclude = {"nguoiTao", "nguoiCapNhat", "nguoiXoa"})
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class TaiKhoanEntity {

    @Id
    @Column(name = "maTaiKhoan", length = 255, nullable = false)
    private String maTaiKhoan;

    @Column(name = "matKhau", length = 255, nullable = false)
    private String matKhau;

    @Column(name = "vaiTro", length = 20, nullable = false)
    private String vaiTro;

    @Column(name = "email", length = 100, nullable = false, unique = true)
    private String email;

    @Column(name = "token", length = 255)
    private String token;

    @Column(name = "ngayTao", nullable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao", referencedColumnName = "maTaiKhoan")
    private TaiKhoanEntity nguoiTao;

    @Column(name = "ngayCapNhat")
    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat", referencedColumnName = "maTaiKhoan")
    private TaiKhoanEntity nguoiCapNhat;

    @Column(name = "daXoa", nullable = false)
    private boolean daXoa;

    @Column(name = "ngayXoa")
    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa", referencedColumnName = "maTaiKhoan")
    private TaiKhoanEntity nguoiXoa;
    
 // 🌟 Các trường OTP
    @Column(name = "otp_code", length = 10)
    private String otpCode;

    @Column(name = "otp_expiration")
    private LocalDateTime otpExpiration;

    @Column(name = "otp_verified")
    private Boolean otpVerified;

    @PrePersist
    public void prePersist() {
        if (maTaiKhoan == null || maTaiKhoan.isEmpty()) {
            maTaiKhoan = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
