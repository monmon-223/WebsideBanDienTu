package com.webbandientu.server.DTO;

import lombok.Data;
import java.util.List;

@Data
public class TaoDonHangRequestDTO {
    private UserInfoDTO userInfo;
    private List<KiemTraTonKhoDTO> items;
    private Long tongTienTruocGiam;
    private Long soTienGiam;
    private Long tongTienSauGiam;
    private String maGiamGia;

    private String phuongThucThanhToan; // "cod", "bank", "ewallet", "card"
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

	public String getPhuongThucThanhToan() {
		return phuongThucThanhToan;
	}
	public void setPhuongThucThanhToan(String phuongThucThanhToan) {
		this.phuongThucThanhToan = phuongThucThanhToan;
	}
    
    
}
