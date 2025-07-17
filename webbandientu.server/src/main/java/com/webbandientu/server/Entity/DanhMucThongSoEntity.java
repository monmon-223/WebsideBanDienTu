package com.webbandientu.server.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "DanhMucThongSo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DanhMucThongSoEntity {

    @Id
    @Column(length = 255, nullable = false)
    private String maDanhMucThongSo;

    @Column(length = 50, nullable = false)
    private String tenDanhMuc;

    @Column(length = 255)
    private String moTa;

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
        if (maDanhMucThongSo == null || maDanhMucThongSo.isEmpty()) {
            maDanhMucThongSo = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }

	public String getMaDanhMucThongSo() {
		return maDanhMucThongSo;
	}

	public void setMaDanhMucThongSo(String maDanhMucThongSo) {
		this.maDanhMucThongSo = maDanhMucThongSo;
	}

	public String getTenDanhMuc() {
		return tenDanhMuc;
	}

	public void setTenDanhMuc(String tenDanhMuc) {
		this.tenDanhMuc = tenDanhMuc;
	}

	public String getMoTa() {
		return moTa;
	}

	public void setMoTa(String moTa) {
		this.moTa = moTa;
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
