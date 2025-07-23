package com.webbandientu.server.DTO;

import lombok.Data;
import java.util.List;

@Data
public class TaoDonHangRequestDTO {
    private UserInfoDTO userInfo;
    private List<KiemTraTonKhoDTO> items;
    private int tongTien;
    private String phuongThucThanhToan; // "cod", "bank", "ewallet", "card"
    private String maGiamGia; // ✅ mới thêm để truyền mã từ FE

    public UserInfoDTO getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(UserInfoDTO userInfo) {
        this.userInfo = userInfo;
    }

    public List<KiemTraTonKhoDTO> getItems() {
        return items;
    }

    public void setItems(List<KiemTraTonKhoDTO> items) {
        this.items = items;
    }

    public int getTongTien() {
        return tongTien;
    }

    public void setTongTien(int tongTien) {
        this.tongTien = tongTien;
    }

    public String getPhuongThucThanhToan() {
        return phuongThucThanhToan;
    }

    public void setPhuongThucThanhToan(String phuongThucThanhToan) {
        this.phuongThucThanhToan = phuongThucThanhToan;
    }

    public String getMaGiamGia() {
        return maGiamGia;
    }

    public void setMaGiamGia(String maGiamGia) {
        this.maGiamGia = maGiamGia;
    }
}
