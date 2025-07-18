package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.ChiTietDonHangEntity;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.DTO.ChiTietDonHangRequestDTO;
import com.webbandientu.server.DTO.ChiTietDonHangResponseDTO;
import com.webbandientu.server.Repository.ChiTietDonHangRepository;
import com.webbandientu.server.Repository.ChiTietGioHangRepository;
import com.webbandientu.server.Repository.DonHangRepository;
import com.webbandientu.server.Repository.GioHangRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Service.ChiTietDonHangService;
import com.webbandientu.server.Service.MediaSanPhamService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChiTietDonHangServiceImpl implements ChiTietDonHangService {
	
	@Autowired
    private TaiKhoanRepository taiKhoanRepository;



    private String getCurrentUserId() {
        TaiKhoanEntity tk = (TaiKhoanEntity) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return tk.getMaTaiKhoan();
    }
    

    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;

    @Autowired
    private DonHangRepository donHangRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Override
    public ChiTietDonHangEntity createChiTietDonHang(ChiTietDonHangRequestDTO requestDTO) {
        DonHangEntity donHang = donHangRepository.findById(requestDTO.getMaDonHang())
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
        SanPhamEntity sanPham = sanPhamRepository.findById(requestDTO.getMaSanPham())
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        ChiTietDonHangEntity entity = new ChiTietDonHangEntity();
        entity.setDonHang(donHang);
        entity.setSanPham(sanPham);
        entity.setSoLuong(requestDTO.getSoLuong());
        entity.setGiaBan(requestDTO.getGiaBan());
        return chiTietDonHangRepository.save(entity);
    }

    @Override
    public ChiTietDonHangEntity updateChiTietDonHang(String maChiTiet, ChiTietDonHangRequestDTO requestDTO) {
        ChiTietDonHangEntity existing = chiTietDonHangRepository.findById(maChiTiet)
                .orElseThrow(() -> new RuntimeException("Chi tiết đơn hàng không tồn tại"));
        existing.setSoLuong(requestDTO.getSoLuong());
        existing.setGiaBan(requestDTO.getGiaBan());
        existing.setNgayCapNhat(LocalDateTime.now());
        return chiTietDonHangRepository.save(existing);
    }

    @Override
    public void deleteChiTietDonHang(String maChiTiet) {
        chiTietDonHangRepository.deleteById(maChiTiet); // Xóa cứng
    }

    @Override
    public Optional<ChiTietDonHangEntity> getChiTietDonHangById(String maChiTiet) {
        return chiTietDonHangRepository.findById(maChiTiet);
    }

    @Override
    public List<ChiTietDonHangEntity> getChiTietDonHangsByDonHangId(String maDonHang) {
        return chiTietDonHangRepository.findByDonHang_MaDonHang(maDonHang);
    }

    @Override
    public ChiTietDonHangResponseDTO convertToResponseDTO(ChiTietDonHangEntity entity) {
        ChiTietDonHangResponseDTO dto = new ChiTietDonHangResponseDTO();
        dto.setMaChiTiet(entity.getMaChiTiet());
        dto.setMaDonHang(entity.getDonHang() != null ? entity.getDonHang().getMaDonHang() : null);
        dto.setMaSanPham(entity.getSanPham() != null ? entity.getSanPham().getMaSanPham() : null);
        dto.setSoLuong(entity.getSoLuong());
        dto.setGiaBan(entity.getGiaBan());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNguoiTao(entity.getNguoiTao() != null ? entity.getNguoiTao().getMaTaiKhoan() : null);
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setNguoiCapNhat(entity.getNguoiCapNhat() != null ? entity.getNguoiCapNhat().getMaTaiKhoan() : null);
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        dto.setNguoiXoa(entity.getNguoiXoa() != null ? entity.getNguoiXoa().getMaTaiKhoan() : null);
        return dto;
    }
}