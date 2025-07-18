package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VanChuyenRequestDTO {
    private String maDonHang; 
    private String donViVanChuyen;
    private BigDecimal chiPhiVanChuyen;
    private LocalDateTime thoiGianGiaoDuKien;
    private String trangThaiGiaoHang;
    private String diaChiNhanHang;
	public String getMaDonHang() {
		return maDonHang;
	}
	public void setMaDonHang(String maDonHang) {
		this.maDonHang = maDonHang;
	}
	public String getDonViVanChuyen() {
		return donViVanChuyen;
	}
	public void setDonViVanChuyen(String donViVanChuyen) {
		this.donViVanChuyen = donViVanChuyen;
	}
	public BigDecimal getChiPhiVanChuyen() {
		return chiPhiVanChuyen;
	}
	public void setChiPhiVanChuyen(BigDecimal chiPhiVanChuyen) {
		this.chiPhiVanChuyen = chiPhiVanChuyen;
	}
	public LocalDateTime getThoiGianGiaoDuKien() {
		return thoiGianGiaoDuKien;
	}
	public void setThoiGianGiaoDuKien(LocalDateTime thoiGianGiaoDuKien) {
		this.thoiGianGiaoDuKien = thoiGianGiaoDuKien;
	}
	public String getTrangThaiGiaoHang() {
		return trangThaiGiaoHang;
	}
	public void setTrangThaiGiaoHang(String trangThaiGiaoHang) {
		this.trangThaiGiaoHang = trangThaiGiaoHang;
	}
	public String getDiaChiNhanHang() {
		return diaChiNhanHang;
	}
	public void setDiaChiNhanHang(String diaChiNhanHang) {
		this.diaChiNhanHang = diaChiNhanHang;
	}
    
    
}