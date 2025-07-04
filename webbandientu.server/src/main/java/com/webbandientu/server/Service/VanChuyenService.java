package com.webbandientu.server.Service;

import com.webbandientu.server.DTO.VanChuyenRequestDTO;
import com.webbandientu.server.DTO.VanChuyenResponseDTO;
import com.webbandientu.server.Entity.VanChuyenEntity;

import java.util.List;
import java.util.Optional;

public interface VanChuyenService {
    VanChuyenResponseDTO createVanChuyen(VanChuyenRequestDTO vanChuyenDTO);
    Optional<VanChuyenResponseDTO> getVanChuyenById(String maVanChuyen);
    List<VanChuyenResponseDTO> getAllVanChuyens();
    VanChuyenResponseDTO updateVanChuyen(String maVanChuyen, VanChuyenRequestDTO vanChuyenDTO);
    void deleteVanChuyen(String maVanChuyen);
    List<VanChuyenResponseDTO> getVanChuyenByDonHangId(String maDonHang);
    VanChuyenResponseDTO updateVanChuyenStatus(String maVanChuyen, String trangThaiGiaoHang);

    VanChuyenEntity convertToEntity(VanChuyenRequestDTO dto);
    VanChuyenResponseDTO convertToResponseDTO(VanChuyenEntity entity);
}