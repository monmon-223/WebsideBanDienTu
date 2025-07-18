package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DonHangChiTietKhachHangDTO {
    // ---- Thông tin tổng quan đơn hàng ----
    private String maDonHang;
    private LocalDateTime ngayTao;
    private String trangThai;
    private String diaChiGiaoHang;
    private String phuongThucGiaoHang;
    private String phuongThucThanhToan;
    private Long tongTien;
    private String noiDungChuyenKhoan;

    // ---- Danh sách chi tiết sản phẩm trong đơn ----
    private List<SanPhamTrongDonDTO> danhSachSanPham;

    @Data
    public static class SanPhamTrongDonDTO {
        private String maSanPham;
        private String tenSanPham;
        private Integer soLuong;
        private BigDecimal giaBan;
        private String duongDanHinhAnh; // Ảnh đại diện chính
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
		public Integer getSoLuong() {
			return soLuong;
		}
		public void setSoLuong(Integer soLuong) {
			this.soLuong = soLuong;
		}
		public BigDecimal getGiaBan() {
			return giaBan;
		}
		public void setGiaBan(BigDecimal giaBan) {
			this.giaBan = giaBan;
		}
		public String getDuongDanHinhAnh() {
			return duongDanHinhAnh;
		}
		public void setDuongDanHinhAnh(String duongDanHinhAnh) {
			this.duongDanHinhAnh = duongDanHinhAnh;
		}
        
        
    }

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

	public String getPhuongThucThanhToan() {
		return phuongThucThanhToan;
	}

	public void setPhuongThucThanhToan(String phuongThucThanhToan) {
		this.phuongThucThanhToan = phuongThucThanhToan;
	}

	public Long getTongTien() {
		return tongTien;
	}

	public void setTongTien(Long tongTien) {
		this.tongTien = tongTien;
	}

	public String getNoiDungChuyenKhoan() {
		return noiDungChuyenKhoan;
	}

	public void setNoiDungChuyenKhoan(String noiDungChuyenKhoan) {
		this.noiDungChuyenKhoan = noiDungChuyenKhoan;
	}

	public List<SanPhamTrongDonDTO> getDanhSachSanPham() {
		return danhSachSanPham;
	}

	public void setDanhSachSanPham(List<SanPhamTrongDonDTO> danhSachSanPham) {
		this.danhSachSanPham = danhSachSanPham;
	}
    
    
}
