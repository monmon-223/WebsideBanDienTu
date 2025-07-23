package com.webbandientu.server.DTO;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import lombok.Data;

@Data
public class SanPhamChiTietDTO {
    private String maSanPham;
    private String tenSanPham;
    private BigDecimal gia;
    private BigDecimal giaKhuyenMai;
    private Integer soLuong;
    
    private String maDanhMuc;
    private String tenDanhMuc;
    private String iconDanhMuc;

    private String tenThuongHieu;
    private String quocGia;

    private BigDecimal phanTramGiam;
    private String tenKhuyenMai;

    private String moTaSanPham;
    private List<NoiDungChiTietResponseDTO> noiDungChiTiets;

    private List<ThongSoSanPhamResponseDTO> thongSos;

    private List<MediaSanPhamResponseDTO> mediaList;
    private String mediaChinh;

    private Double diemDanhGiaTrungBinh;
    private Long tongSoDanhGia;
    private HashMap<Integer, Long> soSaoTheoDanhGia;
    
    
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
	public Integer getSoLuong() {
		return soLuong;
	}
	public void setSoLuong(Integer soLuong) {
		this.soLuong = soLuong;
	}
	public String getTenDanhMuc() {
		return tenDanhMuc;
	}
	public void setTenDanhMuc(String tenDanhMuc) {
		this.tenDanhMuc = tenDanhMuc;
	}
	public String getIconDanhMuc() {
		return iconDanhMuc;
	}
	public void setIconDanhMuc(String iconDanhMuc) {
		this.iconDanhMuc = iconDanhMuc;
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
	public BigDecimal getPhanTramGiam() {
		return phanTramGiam;
	}
	public void setPhanTramGiam(BigDecimal phanTramGiam) {
		this.phanTramGiam = phanTramGiam;
	}
	public String getTenKhuyenMai() {
		return tenKhuyenMai;
	}
	public void setTenKhuyenMai(String tenKhuyenMai) {
		this.tenKhuyenMai = tenKhuyenMai;
	}
	public String getMoTaSanPham() {
		return moTaSanPham;
	}
	public void setMoTaSanPham(String moTaSanPham) {
		this.moTaSanPham = moTaSanPham;
	}
	public List<NoiDungChiTietResponseDTO> getNoiDungChiTiets() {
		return noiDungChiTiets;
	}
	public void setNoiDungChiTiets(List<NoiDungChiTietResponseDTO> noiDungChiTiets) {
		this.noiDungChiTiets = noiDungChiTiets;
	}
	public List<ThongSoSanPhamResponseDTO> getThongSos() {
		return thongSos;
	}
	public void setThongSos(List<ThongSoSanPhamResponseDTO> thongSos) {
		this.thongSos = thongSos;
	}
	public List<MediaSanPhamResponseDTO> getMediaList() {
		return mediaList;
	}
	public void setMediaList(List<MediaSanPhamResponseDTO> mediaList) {
		this.mediaList = mediaList;
	}
	public String getMediaChinh() {
		return mediaChinh;
	}
	public void setMediaChinh(String mediaChinh) {
		this.mediaChinh = mediaChinh;
	}
	public Double getDiemDanhGiaTrungBinh() {
		return diemDanhGiaTrungBinh;
	}
	public void setDiemDanhGiaTrungBinh(Double diemDanhGiaTrungBinh) {
		this.diemDanhGiaTrungBinh = diemDanhGiaTrungBinh;
	}
	public Long getTongSoDanhGia() {
		return tongSoDanhGia;
	}
	public void setTongSoDanhGia(Long tongSoDanhGia) {
		this.tongSoDanhGia = tongSoDanhGia;
	}
    
    
}

