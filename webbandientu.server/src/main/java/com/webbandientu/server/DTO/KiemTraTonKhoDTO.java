package com.webbandientu.server.DTO;

import lombok.Data;

@Data
public class KiemTraTonKhoDTO {
    private String maSanPham;
    private int soLuong;
	public String getMaSanPham() {
		return maSanPham;
	}
	public void setMaSanPham(String maSanPham) {
		this.maSanPham = maSanPham;
	}
	public int getSoLuong() {
		return soLuong;
	}
	public void setSoLuong(int soLuong) {
		this.soLuong = soLuong;
	}

   
}
