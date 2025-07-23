package com.webbandientu.server.DTO;

  import lombok.Data;

  import java.time.LocalDateTime;

  @Data
  public class DanhMucSanPhamDTO {
      private String maDanhMuc;
      private String tenDanhMuc;
      private String icon;
      private String moTa;
      private LocalDateTime ngayTao;
      private LocalDateTime ngayCapNhat;
      private boolean daXoa;
      private LocalDateTime ngayXoa;
	  public String getMaDanhMuc() {
		  return maDanhMuc;
	  }
	  public void setMaDanhMuc(String maDanhMuc) {
		  this.maDanhMuc = maDanhMuc;
	  }
	  public String getTenDanhMuc() {
		  return tenDanhMuc;
	  }
	  public void setTenDanhMuc(String tenDanhMuc) {
		  this.tenDanhMuc = tenDanhMuc;
	  }
	  public String getIcon() {
		  return icon;
	  }
	  public void setIcon(String icon) {
		  this.icon = icon;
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