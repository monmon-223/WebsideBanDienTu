package com.webbandientu.server.DTO;

import lombok.Data;

@Data
public class ThongTinNguoiDungDTO {
	private String maTaiKhoan;
    private String maThongTin;
    private String email;
    private String hoTen;
    private String dienThoai;
    private String gioiTinh;
    private String ngaySinh;
    private String anhDaiDien;
    private String role; // ✅ Thêm trường role
    private String maNguoiGioiThieu;
    private String emailNguoiGioiThieu;
    private Boolean nguoiGioiThieuDaNhap; 

    public String getMaThongTin() {
        return maThongTin;
    }

    public void setMaThongTin(String maThongTin) {
        this.maThongTin = maThongTin;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getDienThoai() {
        return dienThoai;
    }

    public void setDienThoai(String dienThoai) {
        this.dienThoai = dienThoai;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public String getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(String ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getAnhDaiDien() {
        return anhDaiDien;
    }

    public void setAnhDaiDien(String anhDaiDien) {
        this.anhDaiDien = anhDaiDien;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
