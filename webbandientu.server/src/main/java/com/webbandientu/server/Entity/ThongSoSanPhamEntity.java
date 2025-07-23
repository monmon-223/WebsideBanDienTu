package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ThongSoSanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThongSoSanPhamEntity {

    @Id
    @Column(name = "maThongSo", length = 255)
    private String maThongSo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    private SanPhamEntity sanPham;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDanhMucThongSo", nullable = false)
    private DanhMucThongSoEntity danhMucThongSo;

    @Column(name = "tenThongSo", length = 50, nullable = false)
    private String tenThongSo;

    @Column(name = "giaTri", length = 100)
    private String giaTri;

    @Column(name = "thuTu")
    private Integer thuTu;

    @Column(name = "ngayTao", nullable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private TaiKhoanEntity nguoiTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private TaiKhoanEntity nguoiCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private TaiKhoanEntity nguoiXoa;


    @Column(name = "ngayCapNhat")
    private LocalDateTime ngayCapNhat;

    

    @Column(name = "daXoa", nullable = false)
    private boolean daXoa;

    @Column(name = "ngayXoa")
    private LocalDateTime ngayXoa;

    

    @PrePersist
    public void prePersist() {
        if (maThongSo == null || maThongSo.isEmpty()) {
            maThongSo = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }

	public String getMaThongSo() {
		return maThongSo;
	}

	public void setMaThongSo(String maThongSo) {
		this.maThongSo = maThongSo;
	}

	public SanPhamEntity getSanPham() {
		return sanPham;
	}

	public void setSanPham(SanPhamEntity sanPham) {
		this.sanPham = sanPham;
	}

	public DanhMucThongSoEntity getDanhMucThongSo() {
		return danhMucThongSo;
	}

	public void setDanhMucThongSo(DanhMucThongSoEntity danhMucThongSo) {
		this.danhMucThongSo = danhMucThongSo;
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

	public TaiKhoanEntity getNguoiTao() {
		return nguoiTao;
	}

	public void setNguoiTao(TaiKhoanEntity nguoiTao) {
		this.nguoiTao = nguoiTao;
	}

	public TaiKhoanEntity getNguoiCapNhat() {
		return nguoiCapNhat;
	}

	public void setNguoiCapNhat(TaiKhoanEntity nguoiCapNhat) {
		this.nguoiCapNhat = nguoiCapNhat;
	}

	public TaiKhoanEntity getNguoiXoa() {
		return nguoiXoa;
	}

	public void setNguoiXoa(TaiKhoanEntity nguoiXoa) {
		this.nguoiXoa = nguoiXoa;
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
