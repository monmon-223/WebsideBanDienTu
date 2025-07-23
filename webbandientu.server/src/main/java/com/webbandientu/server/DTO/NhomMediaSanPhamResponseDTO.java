package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NhomMediaSanPhamResponseDTO {
    private String maNhomMedia;
    private String maSanPham;
    private String tenNhom;
    private String moTa;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
    private long mediaCount;
	public String getMaNhomMedia() {
		return maNhomMedia;
	}
	public void setMaNhomMedia(String maNhomMedia) {
		this.maNhomMedia = maNhomMedia;
	}
	public String getMaSanPham() {
		return maSanPham;
	}
	public void setMaSanPham(String maSanPham) {
		this.maSanPham = maSanPham;
	}
	public String getTenNhom() {
		return tenNhom;
	}
	public void setTenNhom(String tenNhom) {
		this.tenNhom = tenNhom;
	}
	public String getMoTa() {
		return moTa;
	}
	public void setMoTa(String moTa) {
		this.moTa = moTa;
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
	public long getMediaCount() {
		return mediaCount;
	}
	public void setMediaCount(long mediaCount) {
		this.mediaCount = mediaCount;
	}
    
    
}