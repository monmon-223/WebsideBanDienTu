package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.DTO.DoanhThuTheoThangDTO;
import com.webbandientu.server.Repository.DonHangRepository;
import com.webbandientu.server.Service.ThongKeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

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
}
