package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.ChiTietDonHangEntity;
import com.webbandientu.server.DTO.ChiTietDonHangResponseDTO;
import com.webbandientu.server.DTO.ChiTietDonHangRequestDTO;

import java.util.List;
import java.util.Optional;

public interface ChiTietDonHangService {
    ChiTietDonHangEntity createChiTietDonHang(ChiTietDonHangRequestDTO requestDTO);
    ChiTietDonHangEntity updateChiTietDonHang(String maChiTiet, ChiTietDonHangRequestDTO requestDTO);
    void deleteChiTietDonHang(String maChiTiet);
    Optional<ChiTietDonHangEntity> getChiTietDonHangById(String maChiTiet);
    List<ChiTietDonHangEntity> getChiTietDonHangsByDonHangId(String maDonHang);
    ChiTietDonHangResponseDTO convertToResponseDTO(ChiTietDonHangEntity entity);
}