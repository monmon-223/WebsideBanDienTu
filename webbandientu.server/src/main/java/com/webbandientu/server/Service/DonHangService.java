package com.webbandientu.server.Service;

import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.TaoDonHangRequestDTO;
import com.webbandientu.server.Entity.DonHangEntity;

import java.util.List;
import java.util.Optional;

public interface DonHangService {
    DonHangEntity createDonHang(DonHangEntity donHang);
    DonHangEntity updateDonHang(String maDonHang, DonHangEntity donHang);
    void deleteDonHang(String maDonHang);
    Optional<DonHangEntity> getDonHangById(String maDonHang);
    List<DonHangEntity> getAllDonHangs();
    List<DonHangEntity> getDonHangsByTrangThai(String trangThai);
    List<DonHangEntity> getDonHangsByNguoiTao(String nguoiTaoId);
    List<DonHangEntity> getDonHangsByTrangThaiAndNguoiTao(String trangThai, String nguoiTaoId);
    DonHangResponseDTO convertToResponseDTO(DonHangEntity entity);

    // ✅ Dùng để tạo đơn từ giỏ hàng và tính tổng tiền
    DonHangEntity taoDonHang(TaoDonHangRequestDTO request);

    // ✅ Dùng để xoá giỏ hàng sau khi khách xác nhận đã chuyển khoản
    void xoaGioHangCuaNguoiDungHienTai();
}
