package com.webbandientu.server.Entity;

import jakarta.persistence.*;


import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "VanChuyen")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VanChuyenEntity {

    @Id
    @Column(name = "maVanChuyen", length = 255)
    private String maVanChuyen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDonHang", nullable = false)
    private DonHangEntity donHang;

    @Column(name = "donViVanChuyen", length = 100, nullable = false)
    private String donViVanChuyen;

    @Column(name = "chiPhiVanChuyen", columnDefinition = "decimal(12,2)", nullable = false)
    private BigDecimal chiPhiVanChuyen;


    @Column(name = "thoiGianGiaoDuKien")
    private LocalDateTime thoiGianGiaoDuKien;

    @Column(name = "trangThaiGiaoHang", length = 20)
    private String trangThaiGiaoHang;

    @Column(name = "diaChiNhanHang", length = 255, nullable = false)
    private String diaChiNhanHang;

    @Column(name = "ngayTao")
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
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
        if (maVanChuyen == null || maVanChuyen.isEmpty()) {
            maVanChuyen = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
        if (trangThaiGiaoHang == null) trangThaiGiaoHang = "ChoGiao";
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }

	public String getMaVanChuyen() {
		return maVanChuyen;
	}

	public void setMaVanChuyen(String maVanChuyen) {
		this.maVanChuyen = maVanChuyen;
	}

	public DonHangEntity getDonHang() {
		return donHang;
	}

	public void setDonHang(DonHangEntity donHang) {
		this.donHang = donHang;
	}

	public String getDonViVanChuyen() {
		return donViVanChuyen;
	}

	public void setDonViVanChuyen(String donViVanChuyen) {
		this.donViVanChuyen = donViVanChuyen;
	}

	public BigDecimal getChiPhiVanChuyen() {
		return chiPhiVanChuyen;
	}

	public void setChiPhiVanChuyen(BigDecimal chiPhiVanChuyen) {
		this.chiPhiVanChuyen = chiPhiVanChuyen;
	}

	public LocalDateTime getThoiGianGiaoDuKien() {
		return thoiGianGiaoDuKien;
	}

	public void setThoiGianGiaoDuKien(LocalDateTime thoiGianGiaoDuKien) {
		this.thoiGianGiaoDuKien = thoiGianGiaoDuKien;
	}

	public String getTrangThaiGiaoHang() {
		return trangThaiGiaoHang;
	}

	public void setTrangThaiGiaoHang(String trangThaiGiaoHang) {
		this.trangThaiGiaoHang = trangThaiGiaoHang;
	}

	public String getDiaChiNhanHang() {
		return diaChiNhanHang;
	}

	public void setDiaChiNhanHang(String diaChiNhanHang) {
		this.diaChiNhanHang = diaChiNhanHang;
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
