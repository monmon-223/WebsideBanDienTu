package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ThuongHieuSanPhamDTO {
    private String maThuongHieu;
    private String tenThuongHieu;
    private String quocGia;
    private Integer thoiHanBaoHanh;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
	public String getMaThuongHieu() {
		return maThuongHieu;
	}
	public void setMaThuongHieu(String maThuongHieu) {
		this.maThuongHieu = maThuongHieu;
	}
	public String getTenThuongHieu() {
		return tenThuongHieu;
	}
	public void setTenThuongHieu(String tenThuongHieu) {
		this.tenThuongHieu = tenThuongHieu;
	}
	public String getQuocGia() {
		return quocGia;
	}
	public void setQuocGia(String quocGia) {
		this.quocGia = quocGia;
	}
	public Integer getThoiHanBaoHanh() {
		return thoiHanBaoHanh;
	}
	public void setThoiHanBaoHanh(Integer thoiHanBaoHanh) {
		this.thoiHanBaoHanh = thoiHanBaoHanh;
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
