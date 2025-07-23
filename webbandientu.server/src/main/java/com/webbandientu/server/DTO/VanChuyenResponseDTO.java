package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VanChuyenResponseDTO {
    private String maVanChuyen;
    private String maDonHang; // Trả về mã đơn hàng
    private String donViVanChuyen;
    private BigDecimal chiPhiVanChuyen;
    private LocalDateTime thoiGianGiaoDuKien;
    private String trangThaiGiaoHang;
    private String diaChiNhanHang;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
	public String getMaVanChuyen() {
		return maVanChuyen;
	}
	public void setMaVanChuyen(String maVanChuyen) {
		this.maVanChuyen = maVanChuyen;
	}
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