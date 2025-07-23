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

	public String getMaThongTin() {
		return maThongTin;
	}

	public void setMaThongTin(String maThongTin) {
		this.maThongTin = maThongTin;
	}

	public TaiKhoanEntity getTaiKhoan() {
		return taiKhoan;
	}

	public void setTaiKhoan(TaiKhoanEntity taiKhoan) {
		this.taiKhoan = taiKhoan;
	}

	public String getHoTen() {
		return hoTen;
	}

	public void setHoTen(String hoTen) {
		this.hoTen = hoTen;
	}

	public String getDienThoai() {
		return dienThoai;
	}

	public void setDienThoai(String dienThoai) {
		this.dienThoai = dienThoai;
	}

	public LocalDate getNgaySinh() {
		return ngaySinh;
	}

	public void setNgaySinh(LocalDate ngaySinh) {
		this.ngaySinh = ngaySinh;
	}

	public String getGioiTinh() {
		return gioiTinh;
	}

	public void setGioiTinh(String gioiTinh) {
		this.gioiTinh = gioiTinh;
	}

	public String getAnhDaiDien() {
		return anhDaiDien;
	}

	public void setAnhDaiDien(String anhDaiDien) {
		this.anhDaiDien = anhDaiDien;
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
    
    
}
