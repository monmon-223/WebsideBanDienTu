package com.webbandientu.server.Service;

import com.webbandientu.server.DTO.DoanhThuTheoThangDTO;
import com.webbandientu.server.DTO.TrangThaiDonHangTheoThangDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ThongKeService {

    List<DoanhThuTheoThangDTO> getDoanhThuTheoThang(); // Thống kê nhiều tháng

    Long getTongDoanhThu(); // Tổng toàn hệ thống

    Long getTongDoanhThuThang(int nam, int thang); // Tổng 1 tháng cụ thể

    Long getTongDoanhThuTrongKhoang(LocalDateTime start, LocalDateTime end); // Tổng trong khoảng thời gian
    
    Map<String, Long> getDoanhThu2ThangGanNhat(int nam, int thang);

    Long getTongSoDonHang();
    List<TrangThaiDonHangTheoThangDTO> getThongKeTrangThaiTheoThang(int nam, int thang);


    Long getSoDonHangThang(int nam, int thang);
    Map<String, Long> getDonHang2ThangGanNhat(int nam, int thang);



}
