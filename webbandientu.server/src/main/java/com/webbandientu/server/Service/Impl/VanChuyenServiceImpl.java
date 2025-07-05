package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.DTO.VanChuyenRequestDTO;
import com.webbandientu.server.DTO.VanChuyenResponseDTO;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Entity.VanChuyenEntity;
import com.webbandientu.server.Repository.VanChuyenRepository;
import com.webbandientu.server.Service.VanChuyenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VanChuyenServiceImpl implements VanChuyenService {

    @Autowired
    private VanChuyenRepository vanChuyenRepository;


    @Override
    @Transactional
    public VanChuyenResponseDTO createVanChuyen(VanChuyenRequestDTO vanChuyenDTO) {
        if (vanChuyenDTO.getThoiGianGiaoDuKien() != null && vanChuyenDTO.getThoiGianGiaoDuKien().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Thời gian giao dự kiến phải sau thời điểm hiện tại.");
        }
        VanChuyenEntity vanChuyen = convertToEntity(vanChuyenDTO);
        VanChuyenEntity savedVanChuyen = vanChuyenRepository.save(vanChuyen);
        return convertToResponseDTO(savedVanChuyen);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VanChuyenResponseDTO> getVanChuyenById(String maVanChuyen) {
        return vanChuyenRepository.findById(maVanChuyen)
                .map(this::convertToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VanChuyenResponseDTO> getAllVanChuyens() {
        return vanChuyenRepository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public VanChuyenResponseDTO updateVanChuyen(String maVanChuyen, VanChuyenRequestDTO vanChuyenDTO) {
        VanChuyenEntity existing = vanChuyenRepository.findById(maVanChuyen)
                .orElseThrow(() -> new RuntimeException("Vận chuyển không tồn tại"));
        if (vanChuyenDTO.getThoiGianGiaoDuKien() != null && vanChuyenDTO.getThoiGianGiaoDuKien().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Thời gian giao dự kiến phải sau thời điểm hiện tại.");
        }
        existing.setDonViVanChuyen(vanChuyenDTO.getDonViVanChuyen());
        existing.setChiPhiVanChuyen(vanChuyenDTO.getChiPhiVanChuyen());
        existing.setThoiGianGiaoDuKien(vanChuyenDTO.getThoiGianGiaoDuKien());
        existing.setTrangThaiGiaoHang(vanChuyenDTO.getTrangThaiGiaoHang());
        existing.setDiaChiNhanHang(vanChuyenDTO.getDiaChiNhanHang());
        VanChuyenEntity updatedVanChuyen = vanChuyenRepository.save(existing);
        return convertToResponseDTO(updatedVanChuyen);
    }

    @Override
    @Transactional
    public void deleteVanChuyen(String maVanChuyen) {
        VanChuyenEntity existing = vanChuyenRepository.findById(maVanChuyen)
                .orElseThrow(() -> new RuntimeException("Vận chuyển không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        vanChuyenRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VanChuyenResponseDTO> getVanChuyenByDonHangId(String maDonHang) {
        return vanChuyenRepository.findByDonHang_MaDonHang(maDonHang).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public VanChuyenResponseDTO updateVanChuyenStatus(String maVanChuyen, String trangThaiGiaoHang) {
        VanChuyenEntity existing = vanChuyenRepository.findById(maVanChuyen)
                .orElseThrow(() -> new RuntimeException("Vận chuyển không tồn tại"));
        if (trangThaiGiaoHang == null || trangThaiGiaoHang.trim().isEmpty()) {
            throw new IllegalArgumentException("Trạng thái giao hàng không được để trống.");
        }
 
        existing.setTrangThaiGiaoHang(trangThaiGiaoHang);
        VanChuyenEntity updatedVanChuyen = vanChuyenRepository.save(existing);
        return convertToResponseDTO(updatedVanChuyen);
    }

    @Override
    public VanChuyenEntity convertToEntity(VanChuyenRequestDTO dto) {
        VanChuyenEntity vanChuyen = new VanChuyenEntity();
        DonHangEntity donHang = new DonHangEntity();
        donHang.setMaDonHang(dto.getMaDonHang());
        vanChuyen.setDonHang(donHang);
        vanChuyen.setDonViVanChuyen(dto.getDonViVanChuyen());
        vanChuyen.setChiPhiVanChuyen(dto.getChiPhiVanChuyen());
        vanChuyen.setThoiGianGiaoDuKien(dto.getThoiGianGiaoDuKien());
        vanChuyen.setTrangThaiGiaoHang(dto.getTrangThaiGiaoHang());
        vanChuyen.setDiaChiNhanHang(dto.getDiaChiNhanHang());
        return vanChuyen;
    }

    @Override
    public VanChuyenResponseDTO convertToResponseDTO(VanChuyenEntity entity) {
        VanChuyenResponseDTO dto = new VanChuyenResponseDTO();
        dto.setMaVanChuyen(entity.getMaVanChuyen());
        dto.setMaDonHang(entity.getDonHang() != null ? entity.getDonHang().getMaDonHang() : null);
        dto.setDonViVanChuyen(entity.getDonViVanChuyen());
        dto.setChiPhiVanChuyen(entity.getChiPhiVanChuyen());
        dto.setThoiGianGiaoDuKien(entity.getThoiGianGiaoDuKien());
        dto.setTrangThaiGiaoHang(entity.getTrangThaiGiaoHang());
        dto.setDiaChiNhanHang(entity.getDiaChiNhanHang());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        return dto;
    }
}