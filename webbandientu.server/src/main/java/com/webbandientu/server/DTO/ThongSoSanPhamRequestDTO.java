package com.webbandientu.server.DTO;

import lombok.Data;

@Data
public class ThongSoSanPhamRequestDTO {
    private String maSanPham;
    private String maDanhMucThongSo;
    private String tenThongSo;
    private String giaTri;
    private Integer thuTu;
	public String getMaSanPham() {
		return maSanPham;
	}
	public void setMaSanPham(String maSanPham) {
		this.maSanPham = maSanPham;
	}
	public String getMaDanhMucThongSo() {
		return maDanhMucThongSo;
	}
	public void setMaDanhMucThongSo(String maDanhMucThongSo) {
		this.maDanhMucThongSo = maDanhMucThongSo;
	}
	public String getTenThongSo() {
		return tenThongSo;
	}
	public void setTenThongSo(String tenThongSo) {
		this.tenThongSo = tenThongSo;
	}
	public String getGiaTri() {
		return giaTri;
	}
	public void setGiaTri(String giaTri) {
		this.giaTri = giaTri;
	}
	public Integer getThuTu() {
		return thuTu;
	}
	public void setThuTu(Integer thuTu) {
		this.thuTu = thuTu;
	}
    
    
}