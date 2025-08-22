package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SanPhamResponseDTO {
    private String maSanPham;
    private String tenSanPham;
    private BigDecimal gia;
    private BigDecimal giaKhuyenMai;
    private Integer soLuong;
    private String maThuongHieu; // Chỉ lấy maThuongHieu thay vì toàn bộ ThuongHieuSanPhamEntity
    private String tenThuongHieu;
    private String maDanhMuc;    // Chỉ lấy maDanhMuc thay vì toàn bộ DanhMucSanPhamEntity
    private String anhChinh;     // ✅ Thêm trường ảnh chính
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
    private List<ThongSoSanPhamResponseDTO> thongSoKyThuat;
    private List<ThongTinSanPhamDTO> thongTinSP;
    private Long daBan;

	public String getMaSanPham() {
		return maSanPham;
	}
	public void setMaSanPham(String maSanPham) {
		this.maSanPham = maSanPham;
	}
	
	public List<ThongTinSanPhamDTO> getThongTinSP() {
		return thongTinSP;
	}
	public void setThongTinSP(List<ThongTinSanPhamDTO> thongTinSP) {
		this.thongTinSP = thongTinSP;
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
	public String getMaThuongHieu() {
		return maThuongHieu;
	}
	public void setMaThuongHieu(String maThuongHieu) {
		this.maThuongHieu = maThuongHieu;
	}
	public String getMaDanhMuc() {
		return maDanhMuc;
	}
	public void setMaDanhMuc(String maDanhMuc) {
		this.maDanhMuc = maDanhMuc;
	}
	public String getAnhChinh() {
		return anhChinh;
	}
	public void setAnhChinh(String anhChinh) {
		this.anhChinh = anhChinh;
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
	public List<ThongSoSanPhamResponseDTO> getThongSoKyThuat() {
		return thongSoKyThuat;
	}
	public void setThongSoKyThuat(List<ThongSoSanPhamResponseDTO> thongSoKyThuat) {
		this.thongSoKyThuat = thongSoKyThuat;
	}
	
}
