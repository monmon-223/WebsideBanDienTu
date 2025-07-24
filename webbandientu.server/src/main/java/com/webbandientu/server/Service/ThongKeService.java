package com.webbandientu.server.Service;

import com.webbandientu.server.DTO.DoanhThuTheoThangDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface ThongKeService {

    List<DoanhThuTheoThangDTO> getDoanhThuTheoThang(); // Thống kê nhiều tháng

    Long getTongDoanhThu(); // Tổng toàn hệ thống

    Long getTongDoanhThuThang(int nam, int thang); // Tổng 1 tháng cụ thể

    Long getTongDoanhThuTrongKhoang(LocalDateTime start, LocalDateTime end); // Tổng trong khoảng thời gian
}
