package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.Repository.DonHangRepository;
import com.webbandientu.server.Service.DonHangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DonHangServiceImpl implements DonHangService {

    @Autowired
    private DonHangRepository donHangRepository;

    @Override
    public DonHangEntity createDonHang(DonHangEntity donHang) {
        donHang.setNgayTao(LocalDateTime.now());
        return donHangRepository.save(donHang);
    }

    @Override
    public DonHangEntity updateDonHang(String maDonHang, DonHangEntity donHang) {
        DonHangEntity existing = donHangRepository.findById(maDonHang)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
        existing.setTrangThai(donHang.getTrangThai());
        existing.setDiaChiGiaoHang(donHang.getDiaChiGiaoHang());
        existing.setPhuongThucGiaoHang(donHang.getPhuongThucGiaoHang());
        existing.setKhuyenMai(donHang.getKhuyenMai());
        existing.setNguoiCapNhat(donHang.getNguoiCapNhat());
        existing.setNgayCapNhat(LocalDateTime.now());
        return donHangRepository.save(existing);
    }

    @Override
    public void deleteDonHang(String maDonHang) {
        donHangRepository.deleteById(maDonHang);
    }

    @Override
    public Optional<DonHangEntity> getDonHangById(String maDonHang) {
        return donHangRepository.findById(maDonHang);
    }

    @Override
    public List<DonHangEntity> getAllDonHangs() {
        return donHangRepository.findAll();
    }

    @Override
    public List<DonHangEntity> getDonHangsByTrangThai(String trangThai) {
        return donHangRepository.findByTrangThai(trangThai);
    }

    @Override
    public List<DonHangEntity> getDonHangsByNguoiTao(String nguoiTaoId) {
        return donHangRepository.findByNguoiTao_MaTaiKhoan(nguoiTaoId);
    }

    @Override
    public List<DonHangEntity> getDonHangsByTrangThaiAndNguoiTao(String trangThai, String nguoiTaoId) {
        return donHangRepository.findByTrangThaiAndNguoiTao_MaTaiKhoan(trangThai, nguoiTaoId);
    }

    @Override
    public DonHangResponseDTO convertToResponseDTO(DonHangEntity entity) {
        DonHangResponseDTO dto = new DonHangResponseDTO();
        dto.setMaDonHang(entity.getMaDonHang());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNguoiTao(entity.getNguoiTao() != null ? entity.getNguoiTao().getMaTaiKhoan() : null);
        dto.setTrangThai(entity.getTrangThai());
        dto.setDiaChiGiaoHang(entity.getDiaChiGiaoHang());
        dto.setPhuongThucGiaoHang(entity.getPhuongThucGiaoHang());
        dto.setMaTaiKhoan(entity.getTaiKhoan() != null ? entity.getTaiKhoan().getMaTaiKhoan() : null);
        dto.setMaKhuyenMai(entity.getKhuyenMai() != null ? entity.getKhuyenMai().getMaKhuyenMai() : null);
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setNguoiCapNhat(entity.getNguoiCapNhat() != null ? entity.getNguoiCapNhat().getMaTaiKhoan() : null);
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        dto.setNguoiXoa(entity.getNguoiXoa() != null ? entity.getNguoiXoa().getMaTaiKhoan() : null);
        dto.setNguoiDuyet(entity.getNguoiDuyet() != null ? entity.getNguoiDuyet().getMaTaiKhoan() : null);
        return dto;
    }
}