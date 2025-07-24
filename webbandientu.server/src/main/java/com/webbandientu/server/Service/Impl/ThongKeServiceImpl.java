package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.DTO.DoanhThuTheoThangDTO;
import com.webbandientu.server.DTO.TrangThaiDonHangTheoThangDTO;
import com.webbandientu.server.Repository.DonHangRepository;
import com.webbandientu.server.Service.ThongKeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ThongKeServiceImpl implements ThongKeService {

    @Autowired
    private DonHangRepository donHangRepository;

    @Override
    public List<DoanhThuTheoThangDTO> getDoanhThuTheoThang() {
        return donHangRepository.thongKeDoanhThuTheoThang();
    }

    @Override
    public Long getTongDoanhThu() {
        return donHangRepository.tinhTongDoanhThu();
    }

    @Override
    public Long getTongDoanhThuThang(int nam, int thang) {
        return donHangRepository.tinhTongDoanhThuThang(nam, thang);
    }

    @Override
    public Long getTongDoanhThuTrongKhoang(LocalDateTime start, LocalDateTime end) {
        return donHangRepository.tinhDoanhThuTrongKhoang(start, end);
    }
    
    @Override
    public Map<String, Long> getDoanhThu2ThangGanNhat(int nam, int thang) {
        // Tính tháng trước
        int prevMonth = thang - 1;
        int prevYear = nam;
        if (prevMonth <= 0) {
            prevMonth = 12;
            prevYear--;
        }

        // Lấy doanh thu từng tháng
        Long thangNay = donHangRepository.tinhTongDoanhThuThang(nam, thang);
        Long thangTruoc = donHangRepository.tinhTongDoanhThuThang(prevYear, prevMonth);

        return Map.of(
            "thangNay", thangNay != null ? thangNay : 0L,
            "thangTruoc", thangTruoc != null ? thangTruoc : 0L
        );
    }
    
    
    
    
    @Override
    public Long getTongSoDonHang() {
        return donHangRepository.demTongDonHang();
    }

    @Override
    public List<TrangThaiDonHangTheoThangDTO> getThongKeTrangThaiTheoThang(int nam, int thang) {
        return donHangRepository.thongKeTrangThaiTheoThang(nam, thang);
    }



    @Override
    public Long getSoDonHangThang(int nam, int thang) {
        return donHangRepository.demDonHangThang(nam, thang);
    }

    
    @Override
    public Map<String, Long> getDonHang2ThangGanNhat(int nam, int thang) {
        int thangHienTai = thang;
        int namHienTai = nam;
        
 

        int thangTruoc = thang - 1;
        int namTruoc = nam;
        if (thangTruoc <= 0) {
            thangTruoc = 12;
            namTruoc--;
        }

        long soDonThangNay = donHangRepository.demDonHangThang(namHienTai, thangHienTai);
        long soDonThangTruoc = donHangRepository.demDonHangThang(namTruoc, thangTruoc);

        return Map.of("thangNay", soDonThangNay, "thangTruoc", soDonThangTruoc);
    }



}
