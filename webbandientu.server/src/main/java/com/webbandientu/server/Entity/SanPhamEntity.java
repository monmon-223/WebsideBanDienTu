package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "SanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanPhamEntity {

    @Id
    @Column(length = 255, nullable = false)
    private String maSanPham;

    @Column(length = 100, nullable = false)
    private String tenSanPham;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal gia;
    
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal giaKhuyenMai;

    @Column(nullable = false)
    private int soLuong;
    

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maThuongHieu")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ThuongHieuSanPhamEntity thuongHieu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDanhMuc")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private DanhMucSanPhamEntity danhMuc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maKhuyenMai")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private KhuyenMaiEntity khuyenMai;

    @Column(nullable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity nguoiTao;

    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity nguoiCapNhat;

    @Column(nullable = false)
    private boolean daXoa;

    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TaiKhoanEntity nguoiXoa;

    @PrePersist
    public void prePersist() {
        if (maSanPham == null || maSanPham.isEmpty()) {
            maSanPham = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
    
//    @Transient
//    private List<MediaSanPhamEntity> mediaList;
    
    @Transient
    private String anhChinh;
    @Transient
    private Long daBan;

    
    public Long getDaBan() {
        return daBan;
    }

    public void setDaBan(Long daBan) {
        this.daBan = daBan;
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

	public int getSoLuong() {
		return soLuong;
	}

	public void setSoLuong(int soLuong) {
		this.soLuong = soLuong;
	}

	public ThuongHieuSanPhamEntity getThuongHieu() {
		return thuongHieu;
	}

	public void setThuongHieu(ThuongHieuSanPhamEntity thuongHieu) {
		this.thuongHieu = thuongHieu;
	}

	public DanhMucSanPhamEntity getDanhMuc() {
		return danhMuc;
	}

	public void setDanhMuc(DanhMucSanPhamEntity danhMuc) {
		this.danhMuc = danhMuc;
	}

	public KhuyenMaiEntity getKhuyenMai() {
		return khuyenMai;
	}

	public void setKhuyenMai(KhuyenMaiEntity khuyenMai) {
		this.khuyenMai = khuyenMai;
	}

	public LocalDateTime getNgayTao() {
		return ngayTao;
	}

	public void setNgayTao(LocalDateTime ngayTao) {
		this.ngayTao = ngayTao;
	}

	public TaiKhoanEntity getNguoiTao() {
		return nguoiTao;
	}

	public void setNguoiTao(TaiKhoanEntity nguoiTao) {
		this.nguoiTao = nguoiTao;
	}

	public LocalDateTime getNgayCapNhat() {
		return ngayCapNhat;
	}

	public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
		this.ngayCapNhat = ngayCapNhat;
	}

	public TaiKhoanEntity getNguoiCapNhat() {
		return nguoiCapNhat;
	}

	public void setNguoiCapNhat(TaiKhoanEntity nguoiCapNhat) {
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

	public TaiKhoanEntity getNguoiXoa() {
		return nguoiXoa;
	}

	public void setNguoiXoa(TaiKhoanEntity nguoiXoa) {
		this.nguoiXoa = nguoiXoa;
	}

	public String getAnhChinh() {
		return anhChinh;
	}

	public void setAnhChinh(String anhChinh) {
		this.anhChinh = anhChinh;
	}
    
    
}
