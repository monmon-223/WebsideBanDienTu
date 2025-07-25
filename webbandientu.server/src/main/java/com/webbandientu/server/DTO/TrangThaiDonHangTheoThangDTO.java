package com.webbandientu.server.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrangThaiDonHangTheoThangDTO {
    private int nam;
    private int thang;
    private String trangThai;
    private long soLuong;
    
    public TrangThaiDonHangTheoThangDTO(String trangThai, long soLuong) {
        this.trangThai = trangThai;
        this.soLuong = soLuong;
    }

}
