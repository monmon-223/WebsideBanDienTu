package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.TaoDonHangRequestDTO;
import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Entity.GioHangEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.DonHangRepository;
import com.webbandientu.server.Repository.GioHangRepository;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Repository.ChiTietGioHangRepository;
import com.webbandientu.server.Service.DonHangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DonHangServiceImpl implements DonHangService {

    @Autowired
    private DonHangRepository donHangRepository;

    @Autowired
    private GioHangRepository gioHangRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private ChiTietGioHangRepository chiTietGioHangRepository;

    @Override
    public DonHangEntity createDonHang(DonHangEntity donHang) {
        donHang.setNgayTao(LocalDateTime.now());
        return donHangRepository.save(donHang);
    }

    @Override
    public DonHangEntity taoDonHang(TaoDonHangRequestDTO request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        TaiKhoanEntity currentUser = taiKhoanRepository.findByEmailAndDaXoaFalse(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        String maTaiKhoan = currentUser.getMaTaiKhoan();

        GioHangEntity gioHang = gioHangRepository.findByTaiKhoan(currentUser)
                .orElseThrow(() -> new RuntimeException("Giỏ hàng không tồn tại"));

        List<ChiTietGioHangEntity> chiTietList = chiTietGioHangRepository.findByGioHang(gioHang);

        if (chiTietList.isEmpty()) {
            throw new RuntimeException("Giỏ hàng trống, không thể tạo đơn hàng");
        }

        BigDecimal tongTien = chiTietList.stream()
                .map(ct -> {
                    BigDecimal gia = ct.getSanPham().getGiaKhuyenMai() != null
                            ? ct.getSanPham().getGiaKhuyenMai()
                            : ct.getSanPham().getGia();
                    return gia.multiply(BigDecimal.valueOf(ct.getSoLuong()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        DonHangEntity donHang = DonHangEntity.builder()
                .taiKhoan(currentUser)
                .nguoiTao(currentUser)
                .ngayTao(LocalDateTime.now())
                .trangThai("ChoXuLy")
                .diaChiGiaoHang(request.getDiaChiGiaoHang())
                .phuongThucGiaoHang("NhanTaiNha")
                .phuongThucThanhToan(request.getPhuongThucThanhToan())
                .tongTien(tongTien.longValue())
                .build();

        DonHangEntity saved = donHangRepository.save(donHang);
        saved.setNoiDungChuyenKhoan("thanhtoan_" + maTaiKhoan + "_" + saved.getMaDonHang());
        return donHangRepository.save(saved);
    }

    @Override
    @Transactional // ✅ Thêm dòng này
    public void xoaGioHangCuaNguoiDungHienTai() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        TaiKhoanEntity user = taiKhoanRepository.findByEmailAndDaXoaFalse(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        GioHangEntity gioHang = gioHangRepository.findByTaiKhoan(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));

        chiTietGioHangRepository.deleteAllByGioHang(gioHang); // cần transactional tại đây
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
        dto.setTongTien(entity.getTongTien());
        dto.setPhuongThucThanhToan(entity.getPhuongThucThanhToan());
        dto.setNoiDungChuyenKhoan(entity.getNoiDungChuyenKhoan());
        return dto;
    }
}
