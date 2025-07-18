package com.webbandientu.server.DTO;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BannerQuangCaoRequestDTO {
    private String tenBanner;
    private String duongDanHinhAnh;
    private String sanPhamId; // Thay vì object SanPham
    private String lienKet;
    private int thuTu;
    private LocalDateTime ngayBatDau;
    private LocalDateTime ngayKetThuc;
    private boolean laHoatDong;
	public String getTenBanner() {
		return tenBanner;
	}
	public void setTenBanner(String tenBanner) {
		this.tenBanner = tenBanner;
	}
	public String getDuongDanHinhAnh() {
		return duongDanHinhAnh;
	}
	public void setDuongDanHinhAnh(String duongDanHinhAnh) {
		this.duongDanHinhAnh = duongDanHinhAnh;
	}
	public String getSanPhamId() {
		return sanPhamId;
	}
	public void setSanPhamId(String sanPhamId) {
		this.sanPhamId = sanPhamId;
	}
	public String getLienKet() {
		return lienKet;
	}
	public void setLienKet(String lienKet) {
		this.lienKet = lienKet;
	}
	public int getThuTu() {
		return thuTu;
	}
	public void setThuTu(int thuTu) {
		this.thuTu = thuTu;
	}
	public LocalDateTime getNgayBatDau() {
		return ngayBatDau;
	}
	public void setNgayBatDau(LocalDateTime ngayBatDau) {
		this.ngayBatDau = ngayBatDau;
	}
	public LocalDateTime getNgayKetThuc() {
		return ngayKetThuc;
	}
	public void setNgayKetThuc(LocalDateTime ngayKetThuc) {
		this.ngayKetThuc = ngayKetThuc;
	}
	public boolean isLaHoatDong() {
		return laHoatDong;
	}
	public void setLaHoatDong(boolean laHoatDong) {
		this.laHoatDong = laHoatDong;
	}
    
    
}