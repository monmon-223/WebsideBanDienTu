package com.webbandientu.server.DTO;

import lombok.Data;

@Data
public class NoiDungChiTietRequestDTO {
    private String tenPhan;
    private String noiDung;
    private Integer thuTu;
    private String maThongTin;
    private String maMedia;
    private String maSanPham;
	public String getTenPhan() {
		return tenPhan;
	}
	public void setTenPhan(String tenPhan) {
		this.tenPhan = tenPhan;
	}
	public String getNoiDung() {
		return noiDung;
	}
	public void setNoiDung(String noiDung) {
		this.noiDung = noiDung;
	}
	public Integer getThuTu() {
		return thuTu;
	}
	public void setThuTu(Integer thuTu) {
		this.thuTu = thuTu;
	}
	public String getMaThongTin() {
		return maThongTin;
	}
	public void setMaThongTin(String maThongTin) {
		this.maThongTin = maThongTin;
	}
	public String getMaMedia() {
		return maMedia;
	}
	public void setMaMedia(String maMedia) {
		this.maMedia = maMedia;
	}
	public String getMaSanPham() {
		return maSanPham;
	}
	public void setMaSanPham(String maSanPham) {
		this.maSanPham = maSanPham;
	}
    
    
}
