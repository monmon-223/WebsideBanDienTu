package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
    
    @Column(name = "maNguoiGioiThieu", length = 255, nullable = true)
    private String maNguoiGioiThieu;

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
    





	public String getMaTaiKhoan() {
		return maTaiKhoan;
	}

	public void setMaTaiKhoan(String maTaiKhoan) {
		this.maTaiKhoan = maTaiKhoan;
	}
	
	public String getMaNguoiGioiThieu() {
		return maNguoiGioiThieu;
	}

	public void setMaNguoiGioiThieu(String maNguoiGioiThieu) {
		this.maNguoiGioiThieu = maNguoiGioiThieu;
	}


	public String getMatKhau() {
		return matKhau;
	}

	public void setMatKhau(String matKhau) {
		this.matKhau = matKhau;
	}

	public String getVaiTro() {
		return vaiTro;
	}

	public void setVaiTro(String vaiTro) {
		this.vaiTro = vaiTro;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public LocalDateTime getNgayTao() {
		return ngayTao;
	}

	public void setNgayTao(LocalDateTime ngayTao) {
		this.ngayTao = ngayTao;
	}

	public TaiKhoanEntity getNguoiTao() {
		return nguoiTao;
	}

	public void setNguoiTao(TaiKhoanEntity nguoiTao) {
		this.nguoiTao = nguoiTao;
	}

	public LocalDateTime getNgayCapNhat() {
		return ngayCapNhat;
	}

	public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
		this.ngayCapNhat = ngayCapNhat;
	}

	public TaiKhoanEntity getNguoiCapNhat() {
		return nguoiCapNhat;
	}

	public void setNguoiCapNhat(TaiKhoanEntity nguoiCapNhat) {
		this.nguoiCapNhat = nguoiCapNhat;
	}

	public boolean isDaXoa() {
		return daXoa;
	}

	public void setDaXoa(boolean daXoa) {
		this.daXoa = daXoa;
	}

	public LocalDateTime getNgayXoa() {
		return ngayXoa;
	}

	public void setNgayXoa(LocalDateTime ngayXoa) {
		this.ngayXoa = ngayXoa;
	}

	public TaiKhoanEntity getNguoiXoa() {
		return nguoiXoa;
	}

	public void setNguoiXoa(TaiKhoanEntity nguoiXoa) {
		this.nguoiXoa = nguoiXoa;
	}

	public String getOtpCode() {
		return otpCode;
	}

	public void setOtpCode(String otpCode) {
		this.otpCode = otpCode;
	}

	public LocalDateTime getOtpExpiration() {
		return otpExpiration;
	}

	public void setOtpExpiration(LocalDateTime otpExpiration) {
		this.otpExpiration = otpExpiration;
	}

	public Boolean getOtpVerified() {
		return otpVerified;
	}

	public void setOtpVerified(Boolean otpVerified) {
		this.otpVerified = otpVerified;
	}
	
	@Column(name = "last_login_at")
	private LocalDateTime lastLoginAt;

    
    
}
