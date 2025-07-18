package com.webbandientu.server.Request;

import lombok.Data;

@Data
public class GioHangRequest {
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
