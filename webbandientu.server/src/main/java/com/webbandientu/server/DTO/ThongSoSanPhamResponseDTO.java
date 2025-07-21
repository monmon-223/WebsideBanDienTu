package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ThongSoSanPhamResponseDTO {
    private String maThongSo;
    private String maSanPham; // Thay vì liên kết trực tiếp với SanPhamEntity
    private String maDanhMucThongSo; // Thay vì liên kết trực tiếp với DanhMucThongSoEntity
    private String tenDanhMucThongSo;
    private String tenThongSo;
    private String giaTri;
    private Integer thuTu;
    private LocalDateTime ngayTao;
    private String nguoiTao; // ID hoặc thông tin cơ bản của nguoiTao
    private LocalDateTime ngayCapNhat;
    private String nguoiCapNhat; // ID hoặc thông tin cơ bản của nguoiCapNhat
    private boolean daXoa;
    private LocalDateTime ngayXoa;
    private String nguoiXoa; // ID hoặc thông tin cơ bản của nguoiXoa
	public String getMaThongSo() {
		return maThongSo;
	}
	public void setMaThongSo(String maThongSo) {
		this.maThongSo = maThongSo;
	}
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
	public LocalDateTime getNgayTao() {
		return ngayTao;
	}
	public void setNgayTao(LocalDateTime ngayTao) {
		this.ngayTao = ngayTao;
	}
	public String getNguoiTao() {
		return nguoiTao;
	}
	public void setNguoiTao(String nguoiTao) {
		this.nguoiTao = nguoiTao;
	}
	public LocalDateTime getNgayCapNhat() {
		return ngayCapNhat;
	}
	public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
		this.ngayCapNhat = ngayCapNhat;
	}
	public String getNguoiCapNhat() {
		return nguoiCapNhat;
	}
	public void setNguoiCapNhat(String nguoiCapNhat) {
		this.nguoiCapNhat = nguoiCapNhat;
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
	public String getNguoiXoa() {
		return nguoiXoa;
	}
	public void setNguoiXoa(String nguoiXoa) {
		this.nguoiXoa = nguoiXoa;
	}
    
    
}