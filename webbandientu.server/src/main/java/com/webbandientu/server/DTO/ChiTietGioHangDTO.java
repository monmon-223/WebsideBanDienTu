package com.webbandientu.server.DTO;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ChiTietGioHangDTO {
    private String maChiTiet;
    private String maSanPham;
    private String tenSanPham;
    private int soLuong;
    private BigDecimal gia;           // Giá gốc
    private BigDecimal giaKhuyenMai; 
    private String tenDanhMuc; 
    private String anhChinh;
    private Integer soLuongConLai;
    private Boolean SpDaXoa;
	public String getMaChiTiet() {
		return maChiTiet;
	}
	public void setMaChiTiet(String maChiTiet) {
		this.maChiTiet = maChiTiet;
	}
	public String getMaSanPham() {
		return maSanPham;
	}
	public void setMaSanPham(String maSanPham) {
		this.maSanPham = maSanPham;
	}
	public String getTenSanPham() {
		return tenSanPham;
	}
	public void setTenSanPham(String tenSanPham) {
		this.tenSanPham = tenSanPham;
	}
	public int getSoLuong() {
		return soLuong;
	}
	public void setSoLuong(int soLuong) {
		this.soLuong = soLuong;
	}
	public BigDecimal getGia() {
		return gia;
	}
	public void setGia(BigDecimal gia) {
		this.gia = gia;
	}
	public BigDecimal getGiaKhuyenMai() {
		return giaKhuyenMai;
	}
	public void setGiaKhuyenMai(BigDecimal giaKhuyenMai) {
		this.giaKhuyenMai = giaKhuyenMai;
	}
	public String getTenDanhMuc() {
		return tenDanhMuc;
	}
	public void setTenDanhMuc(String tenDanhMuc) {
		this.tenDanhMuc = tenDanhMuc;
	}
	public String getAnhChinh() {
		return anhChinh;
	}
	public void setAnhChinh(String anhChinh) {
		this.anhChinh = anhChinh;
	}
	public Integer getSoLuongConLai() {
		return soLuongConLai;
	}
	public void setSoLuongConLai(Integer soLuongConLai) {
		this.soLuongConLai = soLuongConLai;
	}
	public Boolean getSpDaXoa() {
		return SpDaXoa;
	}
	public void setSpDaXoa(Boolean spDaXoa) {
		SpDaXoa = spDaXoa;
	}
    
    
    
}
