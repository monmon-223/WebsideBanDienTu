package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import net.minidev.json.annotate.JsonIgnore;

import java.time.LocalDateTime;

@Entity
@Table(name = "BannerQuangCao")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BannerQuangCaoEntity {

    @Id
    @Column(name = "maBanner", length = 255)
    private String maBanner;

    @Column(name = "tenBanner", length = 100, nullable = false)
    private String tenBanner;

    @Column(name = "duongDanHinhAnh", length = 255, nullable = false)
    private String duongDanHinhAnh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    private SanPhamEntity sanPham;

    @Column(name = "lienKet", length = 255)
    private String lienKet;

    @Column(name = "thuTu", nullable = false)
    private int thuTu;

    @Column(name = "ngayBatDau", nullable = false)
    private LocalDateTime ngayBatDau;

    @Column(name = "ngayKetThuc", nullable = false)
    private LocalDateTime ngayKetThuc;

    @Column(name = "laHoatDong", nullable = false)
    private boolean laHoatDong;

    @Column(name = "ngayTao")
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    @JsonIgnore
    private TaiKhoanEntity nguoiTao;


    @Column(name = "ngayCapNhat")
    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    private TaiKhoanEntity nguoiCapNhat;

    @Column(name = "daXoa")
    private boolean daXoa;

    @Column(name = "ngayXoa")
    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    private TaiKhoanEntity nguoiXoa;

    @PrePersist
    public void prePersist() {
        if (maBanner == null || maBanner.isEmpty()) {
            maBanner = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }

	public String getMaBanner() {
		return maBanner;
	}

	public void setMaBanner(String maBanner) {
		this.maBanner = maBanner;
	}

	public String getTenBanner() {
		return tenBanner;
	}

	public void setTenBanner(String tenBanner) {
		this.tenBanner = tenBanner;
	}

	public String getDuongDanHinhAnh() {
		return duongDanHinhAnh;
	}

	public void setDuongDanHinhAnh(String duongDanHinhAnh) {
		this.duongDanHinhAnh = duongDanHinhAnh;
	}

	public SanPhamEntity getSanPham() {
		return sanPham;
	}

	public void setSanPham(SanPhamEntity sanPham) {
		this.sanPham = sanPham;
	}

	public String getLienKet() {
		return lienKet;
	}

	public void setLienKet(String lienKet) {
		this.lienKet = lienKet;
	}

	public int getThuTu() {
		return thuTu;
	}

	public void setThuTu(int thuTu) {
		this.thuTu = thuTu;
	}

	public LocalDateTime getNgayBatDau() {
		return ngayBatDau;
	}

	public void setNgayBatDau(LocalDateTime ngayBatDau) {
		this.ngayBatDau = ngayBatDau;
	}

	public LocalDateTime getNgayKetThuc() {
		return ngayKetThuc;
	}

	public void setNgayKetThuc(LocalDateTime ngayKetThuc) {
		this.ngayKetThuc = ngayKetThuc;
	}

	public boolean isLaHoatDong() {
		return laHoatDong;
	}

	public void setLaHoatDong(boolean laHoatDong) {
		this.laHoatDong = laHoatDong;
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
    
    
}
