package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.KhuyenMaiEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.KhuyenMaiRepository;
import com.webbandientu.server.Service.KhuyenMaiService;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class KhuyenMaiServiceImpl implements KhuyenMaiService {

    @Autowired
    private KhuyenMaiRepository khuyenMaiRepository;

    @Override
    public KhuyenMaiEntity createKhuyenMai(KhuyenMaiEntity khuyenMai) {
        // Chuẩn hoá: chỉ giữ 1 loại giảm, loại còn lại set null
        if (khuyenMai.getPhanTramGiam() != null && khuyenMai.getPhanTramGiam().compareTo(BigDecimal.ZERO) > 0) {
            khuyenMai.setSoTienGiam(null);
        } else if (khuyenMai.getSoTienGiam() != null && khuyenMai.getSoTienGiam() > 0) {
            khuyenMai.setPhanTramGiam(null);
        }
        // Validate rule “chỉ 1 trong 2”
        validateDiscountType(khuyenMai);

        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            khuyenMai.setNguoiTao(currentUser);
        }
        khuyenMai.setNgayTao(LocalDateTime.now());
        khuyenMai.setLaHoatDong(true);
        khuyenMai.setDaXoa(false);
        return khuyenMaiRepository.save(khuyenMai);
    }


    @Override
    public KhuyenMaiEntity updateKhuyenMai(String maKhuyenMai, KhuyenMaiEntity khuyenMai) {
        KhuyenMaiEntity existing = khuyenMaiRepository.findById(maKhuyenMai)
                .orElseThrow(() -> new RuntimeException("Khuyến mãi không tồn tại"));

        // Chuẩn hoá: chỉ giữ 1 loại giảm, loại còn lại set null
        BigDecimal pt = khuyenMai.getPhanTramGiam();
        Long st = khuyenMai.getSoTienGiam();
        boolean hasPercent = pt != null && pt.compareTo(BigDecimal.ZERO) > 0;
        boolean hasAmount  = st != null && st > 0;

        if (hasPercent) {
            khuyenMai.setSoTienGiam(null);
        } else if (hasAmount) {
            khuyenMai.setPhanTramGiam(null);
        }
        // Validate rule “chỉ 1 trong 2”
        validateDiscountType(khuyenMai);

        existing.setTenKhuyenMai(khuyenMai.getTenKhuyenMai());
        existing.setPhanTramGiam(khuyenMai.getPhanTramGiam()); // <- có thể null
        existing.setSoTienGiam(khuyenMai.getSoTienGiam());      // <- thêm dòng này để lưu số tiền giảm
        existing.setNgayBatDau(khuyenMai.getNgayBatDau());
        existing.setNgayKetThuc(khuyenMai.getNgayKetThuc());
        existing.setGioiHanSuDung(khuyenMai.getGioiHanSuDung());
        existing.setLaHoatDong(khuyenMai.isLaHoatDong());

        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return khuyenMaiRepository.save(existing);
    }

    
    @Override
    public void validateDiscountType(KhuyenMaiEntity khuyenMai) {
        boolean hasPercent = khuyenMai.getPhanTramGiam() != null && khuyenMai.getPhanTramGiam().compareTo(BigDecimal.ZERO) > 0;
        boolean hasFixedAmount = khuyenMai.getSoTienGiam() != null && khuyenMai.getSoTienGiam() > 0;

        if (hasPercent && hasFixedAmount) {
            throw new IllegalArgumentException("Chỉ được chọn giảm theo phần trăm hoặc số tiền, không đồng thời cả hai.");
        }

        if (!hasPercent && !hasFixedAmount) {
            throw new IllegalArgumentException("Phải chọn ít nhất một loại giảm giá: phần trăm hoặc số tiền.");
        }
    }



    @Override
    public void deleteKhuyenMai(String maKhuyenMai) {
        KhuyenMaiEntity existing = khuyenMaiRepository.findById(maKhuyenMai)
                .orElseThrow(() -> new RuntimeException("Khuyến mãi không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        khuyenMaiRepository.save(existing);
    }

    @Override
    public Optional<KhuyenMaiEntity> getKhuyenMaiById(String maKhuyenMai) {
        return khuyenMaiRepository.findById(maKhuyenMai);
    }

    @Override
    public List<KhuyenMaiEntity> getAllKhuyenMais() {
        return khuyenMaiRepository.findAll();
    }

    @Override
    public void activateKhuyenMai(String maKhuyenMai) {
        KhuyenMaiEntity existing = khuyenMaiRepository.findById(maKhuyenMai)
                .orElseThrow(() -> new RuntimeException("Khuyến mãi không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            khuyenMaiRepository.save(existing);
        }
    }
    
    @Override
    public Optional<KhuyenMaiEntity> findByMaGiamGia(String maGiamGia) {
        return khuyenMaiRepository.findByMaGiamGia(maGiamGia);
    }

    

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
    
    
    
    @Override
    @Transactional
    public void tru1Luot(String maGiamGia) {
        // Bỏ qua nếu không có mã
        if (maGiamGia == null) return;
        String code = maGiamGia.trim();
        if (code.isEmpty()) return;

        int rows = khuyenMaiRepository.consumeOneIfValid(code, LocalDateTime.now());
        if (rows == 0) {
            // Không hợp lệ: hết hạn, đã xoá, không hoạt động hoặc hết lượt
            throw new IllegalStateException("Mã khuyến mãi không còn hiệu lực hoặc đã hết lượt dùng.");
        }
    }

    
    
    
    
}