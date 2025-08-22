package com.webbandientu.server.DTO;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DonHangResponseDTO {
    private String maDonHang;
    private LocalDateTime ngayTao;
    private String nguoiTao; // ID hoặc username của TaiKhoanEntity
    private String trangThai;
    private String diaChiGiaoHang;
    private String phuongThucGiaoHang;
    private String maTaiKhoan; // ID của tài khoản đặt hàng
    private String maKhuyenMai; // ID của khuyến mãi (nếu có)
    private LocalDateTime ngayCapNhat;
    private String nguoiCapNhat; // ID hoặc username
    private boolean daXoa;
    private LocalDateTime ngayXoa;
    private String nguoiXoa; // ID hoặc username
    private String nguoiDuyet; // ID hoặc username

    // ✅ Thêm cho phần thanh toán
    private Long tongTienTruocGiam;
    private Long soTienGiam;
    private Long tongTienSauGiam;
    private String phuongThucThanhToan;
    private String noiDungChuyenKhoan;
    
    

    
    private List<SanPhamDonHangDTO> danhSachSanPham;
    public List<SanPhamDonHangDTO> getDanhSachSanPham() { return danhSachSanPham; }
    public void setDanhSachSanPham(List<SanPhamDonHangDTO> danhSachSanPham) { this.danhSachSanPham = danhSachSanPham; }
    
	public String getMaDonHang() {
		return maDonHang;
	}
	public void setMaDonHang(String maDonHang) {
		this.maDonHang = maDonHang;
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
	public String getTrangThai() {
		return trangThai;
	}
	public void setTrangThai(String trangThai) {
		this.trangThai = trangThai;
	}
	public String getDiaChiGiaoHang() {
		return diaChiGiaoHang;
	}
	public void setDiaChiGiaoHang(String diaChiGiaoHang) {
		this.diaChiGiaoHang = diaChiGiaoHang;
	}
	public String getPhuongThucGiaoHang() {
		return phuongThucGiaoHang;
	}
	public void setPhuongThucGiaoHang(String phuongThucGiaoHang) {
		this.phuongThucGiaoHang = phuongThucGiaoHang;
	}
	public String getMaTaiKhoan() {
		return maTaiKhoan;
	}
	public void setMaTaiKhoan(String maTaiKhoan) {
		this.maTaiKhoan = maTaiKhoan;
	}
	public String getMaKhuyenMai() {
		return maKhuyenMai;
	}
	public void setMaKhuyenMai(String maKhuyenMai) {
		this.maKhuyenMai = maKhuyenMai;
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
	public String getNguoiDuyet() {
		return nguoiDuyet;
	}
	public void setNguoiDuyet(String nguoiDuyet) {
		this.nguoiDuyet = nguoiDuyet;
	}

	public String getPhuongThucThanhToan() {
		return phuongThucThanhToan;
	}
	public void setPhuongThucThanhToan(String phuongThucThanhToan) {
		this.phuongThucThanhToan = phuongThucThanhToan;
	}
	public String getNoiDungChuyenKhoan() {
		return noiDungChuyenKhoan;
	}
	public void setNoiDungChuyenKhoan(String noiDungChuyenKhoan) {
		this.noiDungChuyenKhoan = noiDungChuyenKhoan;
	}
    
    
} 
	