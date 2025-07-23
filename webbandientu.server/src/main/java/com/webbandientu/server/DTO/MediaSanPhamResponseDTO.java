package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MediaSanPhamResponseDTO {
    private String maMedia;
    private String maSanPham;
    private String tenMedia;
    private String duongDan;
    private boolean laChinh;
    private String maNhomMedia;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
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
	public String getTenMedia() {
		return tenMedia;
	}
	public void setTenMedia(String tenMedia) {
		this.tenMedia = tenMedia;
	}
	public String getDuongDan() {
		return duongDan;
	}
	public void setDuongDan(String duongDan) {
		this.duongDan = duongDan;
	}
	public boolean isLaChinh() {
		return laChinh;
	}
	public void setLaChinh(boolean laChinh) {
		this.laChinh = laChinh;
	}
	public String getMaNhomMedia() {
		return maNhomMedia;
	}
	public void setMaNhomMedia(String maNhomMedia) {
		this.maNhomMedia = maNhomMedia;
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