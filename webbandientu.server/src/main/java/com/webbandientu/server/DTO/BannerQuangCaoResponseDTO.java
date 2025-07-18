package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BannerQuangCaoResponseDTO {
    private String maBanner;
    private String tenBanner;
    private String duongDanHinhAnh;
    private String sanPhamId; // Trả về mã sản phẩm thay vì object
    private String lienKet;
    private int thuTu;
    private LocalDateTime ngayBatDau;
    private LocalDateTime ngayKetThuc;
    private boolean laHoatDong;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
	public String getMaBanner() {
		return maBanner;
	}
	public void setMaBanner(String maBanner) {
		this.maBanner = maBanner;
	}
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
	public LocalDateTime getNgayTao() {
		return ngayTao;
	}
	public void setNgayTao(LocalDateTime ngayTao) {
		this.ngayTao = ngayTao;
	}
	public LocalDateTime getNgayCapNhat() {
		return ngayCapNhat;
	}
	public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
		this.ngayCapNhat = ngayCapNhat;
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
    
    
}