package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ThongTinSanPhamDTO {
    private String maThongTin;
    private String moTa;
    private String danhSachDacTinh;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
	public String getMaThongTin() {
		return maThongTin;
	}
	public void setMaThongTin(String maThongTin) {
		this.maThongTin = maThongTin;
	}
	public String getMoTa() {
		return moTa;
	}
	public void setMoTa(String moTa) {
		this.moTa = moTa;
	}
	public String getDanhSachDacTinh() {
		return danhSachDacTinh;
	}
	public void setDanhSachDacTinh(String danhSachDacTinh) {
		this.danhSachDacTinh = danhSachDacTinh;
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