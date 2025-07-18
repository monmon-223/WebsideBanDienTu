package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NoiDungChiTietResponseDTO {
    private String maNoiDung;
    private String tenPhan;
    private String noiDung;
    private Integer thuTu;
    private String maMedia; // Chỉ lấy maMedia thay vì toàn bộ MediaSanPhamEntity
    private String maThongTin; // Thêm để tham chiếu đến ThongTinSanPhamEntity
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
	public String getMaNoiDung() {
		return maNoiDung;
	}
	public void setMaNoiDung(String maNoiDung) {
		this.maNoiDung = maNoiDung;
	}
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
	public String getMaMedia() {
		return maMedia;
	}
	public void setMaMedia(String maMedia) {
		this.maMedia = maMedia;
	}
	public String getMaThongTin() {
		return maThongTin;
	}
	public void setMaThongTin(String maThongTin) {
		this.maThongTin = maThongTin;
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