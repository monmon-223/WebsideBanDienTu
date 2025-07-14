package com.webbandientu.server.DTO;

import lombok.Data;
import java.util.List;

@Data
public class TaoDonHangRequestDTO {
    private UserInfoDTO userInfo;
    private List<KiemTraTonKhoDTO> items;
    private int tongTien;
    private String phuongThucThanhToan; // "cod", "bank", "ewallet", "card"
}
