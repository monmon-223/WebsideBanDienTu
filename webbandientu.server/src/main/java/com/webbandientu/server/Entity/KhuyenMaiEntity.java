package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "KhuyenMai")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KhuyenMaiEntity {

    @Id
    @Column(length = 255, nullable = false)
    private String maKhuyenMai;
    

    @Column(length = 100, nullable = false)
    private String tenKhuyenMai;
    
    @Column(name = "maGiamGia", columnDefinition = "NVARCHAR(255)", nullable = false)
    private String maGiamGia;



    @Column(nullable = true,precision = 5, scale = 2)
    private BigDecimal phanTramGiam; // có thể null nếu giảm theo số tiền

    @Column(precision = 15, scale = 0)
    private Long soTienGiam; // có thể null nếu giảm theo phần trăm


    @Column(nullable = false)
    private LocalDateTime ngayBatDau;

    @Column(nullable = false)
    private LocalDateTime ngayKetThuc;

    private Integer gioiHanSuDung;

    @Column(nullable = false)
    private boolean laHoatDong;

    @Column(nullable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    private TaiKhoanEntity nguoiTao;

    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    private TaiKhoanEntity nguoiCapNhat;

    @Column(nullable = false)
    private boolean daXoa;

    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    private TaiKhoanEntity nguoiXoa;

    @PrePersist
    public void prePersist() {
        if (maKhuyenMai == null || maKhuyenMai.isEmpty()) {
            maKhuyenMai = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        laHoatDong = true;
        daXoa = false;
    }
    
    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        
        return !this.daXoa                             // chưa bị xóa
            && this.laHoatDong                        // còn hoạt động
            && (this.ngayBatDau.isBefore(now) || this.ngayBatDau.isEqual(now)) // đã bắt đầu
            && (this.ngayKetThuc.isAfter(now) || this.ngayKetThuc.isEqual(now)) // chưa hết hạn
            && (this.gioiHanSuDung == null || this.gioiHanSuDung > 0); // chưa vượt quá lượt dùng
    }


    public String getMaGiamGia() {
		return maGiamGia;
	}

	public void setMaGiamGia(String maGiamGia) {
		this.maGiamGia = maGiamGia;
	}

	@PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }

	public String getMaKhuyenMai() {
		return maKhuyenMai;
	}

	public void setMaKhuyenMai(String maKhuyenMai) {
		this.maKhuyenMai = maKhuyenMai;
	}

	public String getTenKhuyenMai() {
		return tenKhuyenMai;
	}

	public void setTenKhuyenMai(String tenKhuyenMai) {
		this.tenKhuyenMai = tenKhuyenMai;
	}

	public BigDecimal getPhanTramGiam() {
		return phanTramGiam;
	}

	public void setPhanTramGiam(BigDecimal phanTramGiam) {
		this.phanTramGiam = phanTramGiam;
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

	public Integer getGioiHanSuDung() {
		return gioiHanSuDung;
	}

	public void setGioiHanSuDung(Integer gioiHanSuDung) {
		this.gioiHanSuDung = gioiHanSuDung;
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
