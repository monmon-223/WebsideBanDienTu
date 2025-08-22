package com.webbandientu.server.Service;

import com.webbandientu.server.DTO.DonHangChiTietKhachHangDTO;
import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.KiemTraTonKhoDTO;
import com.webbandientu.server.DTO.TaoDonHangRequestDTO;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;

import jakarta.servlet.http.HttpServletRequest;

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
    void xoaChiTietGioHangTheoDanhSach(List<KiemTraTonKhoDTO> selectedItems);

    // ✅ Kiểm tra tồn kho trước khi tạo đơn
    void kiemTraTonKho(List<KiemTraTonKhoDTO> listCheck) throws Exception;

    // ✅ Tạo URL thanh toán Momo
    String taoUrlThanhToanMomo(DonHangEntity donHang);

    // ✅ Tạo URL thanh toán Ngân hàng
    String taoUrlThanhToanBank(DonHangEntity donHang);
//    String taoUrlThanhToan(DonHangEntity donHang);
    // ✅ (Tuỳ chọn) Xử lý callback thanh toán nếu dùng webhook
    void xuLyCallbackThanhToan(String maDonHang);
    
    
    List<DonHangChiTietKhachHangDTO> layTatCaDonHangTheoKhachHang(HttpServletRequest request);
    List<DonHangChiTietKhachHangDTO> layDonHangTheoTrangThaiKhachHang(String trangThai, HttpServletRequest request);
    
    Optional<DonHangEntity> findByOrderCode(Long orderCode);
    
    
    DonHangEntity capNhatDiaChiGiaoHangChoKhach(String maDonHang, TaiKhoanEntity user, String newAddress);


    
    
}
