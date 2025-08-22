package com.webbandientu.server.Service.Impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.webbandientu.server.DTO.DonHangChiTietKhachHangDTO;
import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.KiemTraTonKhoDTO;
import com.webbandientu.server.DTO.SanPhamDonHangDTO;
import com.webbandientu.server.DTO.TaoDonHangRequestDTO;
import com.webbandientu.server.Entity.ChiTietDonHangEntity;
import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Entity.GioHangEntity;
import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.ChiTietDonHangRepository;
import com.webbandientu.server.Repository.ChiTietGioHangRepository;
import com.webbandientu.server.Repository.DonHangRepository;
import com.webbandientu.server.Repository.GioHangRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Security.JwtTokenUtil;
import com.webbandientu.server.Service.DonHangService;
import com.webbandientu.server.Service.MediaSanPhamService;

import jakarta.servlet.http.HttpServletRequest;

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

    @Autowired
    private SanPhamRepository sanPhamRepository;
    
    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;

    @Override
    public DonHangEntity createDonHang(DonHangEntity donHang) {
        donHang.setNgayTao(LocalDateTime.now());
        return donHangRepository.save(donHang);
    }

    @Override
    @Transactional
    public DonHangEntity taoDonHang(TaoDonHangRequestDTO request) {
        TaiKhoanEntity currentUser = (TaiKhoanEntity) ((UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication()).getPrincipal();

        GioHangEntity gioHang = gioHangRepository.findByTaiKhoan(currentUser)
                .orElseThrow(() -> new RuntimeException("Giỏ hàng không tồn tại"));

        List<ChiTietGioHangEntity> chiTietTrongGio = chiTietGioHangRepository.findByGioHang(gioHang);

        List<String> maSanPhamDuocChon = request.getItems().stream()
                .map(KiemTraTonKhoDTO::getMaSanPham)
                .toList();

        List<ChiTietGioHangEntity> chiTietChon = chiTietTrongGio.stream()
                .filter(ct -> maSanPhamDuocChon.contains(ct.getSanPham().getMaSanPham()))
                .toList();

//        if (chiTietChon.isEmpty()) {
//            throw new RuntimeException("Không có sản phẩm nào được chọn");
//        }

        Long truocGiam = request.getTongTienTruocGiam() != null ? request.getTongTienTruocGiam() : 0L;
        Long sauGiam = request.getTongTienSauGiam() != null ? request.getTongTienSauGiam() : 0L;
        Long giam = request.getSoTienGiam() != null ? request.getSoTienGiam() : (truocGiam - sauGiam);



        DonHangEntity donHang = new DonHangEntity();
        donHang.setTaiKhoan(currentUser);
        donHang.setNguoiTao(currentUser);
        donHang.setNgayTao(LocalDateTime.now());
        donHang.setTrangThai(
            request.getPhuongThucThanhToan().equalsIgnoreCase("cod") 
                ? "ChoXuLy" 
                : "ChoThanhToan"
        );
        donHang.setDiaChiGiaoHang(request.getUserInfo().getDiaChiGiaoHang());
        donHang.setPhuongThucGiaoHang("NhanTaiNha");
        donHang.setPhuongThucThanhToan(request.getPhuongThucThanhToan());
        donHang.setTongTienTruocGiam(truocGiam);
        donHang.setSoTienGiam(giam);
        donHang.setTongTienSauGiam(sauGiam);





        DonHangEntity savedDonHang = donHangRepository.save(donHang);
        savedDonHang.setNoiDungChuyenKhoan("thanhtoan_" + currentUser.getMaTaiKhoan() + "_" + savedDonHang.getMaDonHang());
        donHangRepository.save(savedDonHang);

        for (ChiTietGioHangEntity chiTiet : chiTietChon) {
            SanPhamEntity sanPham = chiTiet.getSanPham();
            if (sanPham.getSoLuong() < chiTiet.getSoLuong()) {
                throw new RuntimeException("Sản phẩm " + sanPham.getTenSanPham() + " không đủ tồn kho!");
            }

            sanPham.setSoLuong(sanPham.getSoLuong() - chiTiet.getSoLuong());
            sanPhamRepository.save(sanPham);

            ChiTietDonHangEntity chiTietDonHang = new ChiTietDonHangEntity();
            chiTietDonHang.setDonHang(savedDonHang);
            chiTietDonHang.setSanPham(sanPham);
            chiTietDonHang.setSoLuong(chiTiet.getSoLuong());

            BigDecimal giaBan = sanPham.getGiaKhuyenMai() != null 
                ? sanPham.getGiaKhuyenMai() 
                : sanPham.getGia();

            chiTietDonHang.setGiaBan(giaBan);
            chiTietDonHang.setNguoiTao(currentUser);
            chiTietDonHang.setNgayTao(LocalDateTime.now());


            chiTietDonHangRepository.save(chiTietDonHang);
        }

        chiTietGioHangRepository.deleteAll(chiTietChon);

        return savedDonHang;
    }




    @Override
    @Transactional
    public void xoaChiTietGioHangTheoDanhSach(List<KiemTraTonKhoDTO> selectedItems) {
        TaiKhoanEntity user = (TaiKhoanEntity) ((UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication()).getPrincipal();

        GioHangEntity gioHang = gioHangRepository.findByTaiKhoan(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));

        List<ChiTietGioHangEntity> chiTietTrongGio = chiTietGioHangRepository.findByGioHang(gioHang);

        List<String> maSanPhamCanXoa = selectedItems.stream()
                .map(KiemTraTonKhoDTO::getMaSanPham)
                .toList();

        List<ChiTietGioHangEntity> chiTietCanXoa = chiTietTrongGio.stream()
                .filter(ct -> maSanPhamCanXoa.contains(ct.getSanPham().getMaSanPham()))
                .toList();

        chiTietGioHangRepository.deleteAll(chiTietCanXoa);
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
    public void kiemTraTonKho(List<KiemTraTonKhoDTO> listCheck) throws Exception {
        for (KiemTraTonKhoDTO dto : listCheck) {
            SanPhamEntity sp = sanPhamRepository.findById(dto.getMaSanPham())
                    .orElseThrow(() -> new Exception("Không tìm thấy sản phẩm ID: " + dto.getMaSanPham()));

            if (sp.getSoLuong() < dto.getSoLuong()) {
                throw new Exception("Sản phẩm " + sp.getTenSanPham() + " không đủ số lượng!");
            }
        }
    }

    @Override
    public String taoUrlThanhToanMomo(DonHangEntity donHang) {
        // ✅ Demo URL (sau này tích hợp SDK hoặc API Momo thực)
        return "https://momo.vn/pay?orderId=" + donHang.getMaDonHang();
    }

    @Override
    public String taoUrlThanhToanBank(DonHangEntity donHang) {
        // ✅ Demo URL (sau này tích hợp API ngân hàng)
        return "https://bank.vn/pay?orderId=" + donHang.getMaDonHang();
    }

    
//    @Override
//    public String taoUrlThanhToan(DonHangEntity donHang) {
//        String baseUrl;
//        if ("momo".equalsIgnoreCase(donHang.getPhuongThucThanhToan())) {
//            baseUrl = "https://momo.vn/pay";
//        } else if ("bank".equalsIgnoreCase(donHang.getPhuongThucThanhToan())) {
//            baseUrl = "https://bank.vn/pay";
//        } else {
//            baseUrl = "https://default-payment.vn/pay";
//        }
//        return baseUrl + "?orderId=" + donHang.getMaDonHang() + "&amount=" + donHang.getTongTien();
//    }

    
    @Override
    public void xuLyCallbackThanhToan(String maDonHang) {
        DonHangEntity donHang = donHangRepository.findById(maDonHang)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        if (!"ChoThanhToan".equalsIgnoreCase(donHang.getTrangThai())) {
            throw new RuntimeException("Trạng thái không hợp lệ để xác nhận thanh toán");
        }

        donHang.setTrangThai("DangVanChuyen"); // hoặc "DangVanChuyen"
        donHang.setNgayCapNhat(LocalDateTime.now());
        donHangRepository.save(donHang);
    }

    
    @Override
    public Optional<DonHangEntity> findByOrderCode(Long orderCode) {
        return donHangRepository.findByOrderCode(orderCode);
    }

    
    
    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Override
    public List<DonHangChiTietKhachHangDTO> layTatCaDonHangTheoKhachHang(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        } else {
            throw new RuntimeException("Không tìm thấy token");
        }

        String maTaiKhoan = jwtTokenUtil.getUserIdFromToken(token);

        List<DonHangEntity> donHangs = donHangRepository.findByNguoiTao_MaTaiKhoanOrderByNgayTaoDesc(maTaiKhoan);

        return donHangs.stream().map(donHang -> {
            List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHang_MaDonHang(donHang.getMaDonHang());
            return convertToDonHangChiTietDTO(donHang, chiTiets);
        }).toList();
    }

    @Override
    public List<DonHangChiTietKhachHangDTO> layDonHangTheoTrangThaiKhachHang(String trangThai, HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        } else {
            throw new RuntimeException("Không tìm thấy token");
        }

        String maTaiKhoan = jwtTokenUtil.getUserIdFromToken(token);

        List<DonHangEntity> donHangs = donHangRepository.findByTrangThaiAndNguoiTao_MaTaiKhoanOrderByNgayTaoDesc(trangThai, maTaiKhoan);

        return donHangs.stream().map(donHang -> {
            List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHang_MaDonHang(donHang.getMaDonHang());
            return convertToDonHangChiTietDTO(donHang, chiTiets);
        }).toList();
    }
    
    @Autowired
    private MediaSanPhamService mediaSanPhamService;
    
    
    /**
     * Cập nhật địa chỉ giao hàng cho KH.
     * - Chỉ cho phép khi trạng thái là ChoXuLy
     * - Chỉ chủ đơn mới được sửa
     */
    @Transactional
    public DonHangEntity capNhatDiaChiGiaoHangChoKhach(String maDonHang, TaiKhoanEntity user, String newAddress) {
        DonHangEntity donHang = getDonHangById(maDonHang)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        // Kiểm tra quyền sở hữu (tuỳ entity của bạn, check cả 2 khả năng)
        boolean isOwner = false;
        try {
            // Nếu có quan hệ tới tài khoản
        	if (!isOwner && donHang.getNguoiTao() != null && donHang.getNguoiTao().getMaTaiKhoan() != null) {
        	    isOwner = donHang.getNguoiTao().getMaTaiKhoan().equals(user.getMaTaiKhoan());
        	}
        } catch (Exception ignored) {}

        try {
            // Nếu lưu id người tạo dạng String
            if (!isOwner && donHang.getNguoiTao() != null) {
                isOwner = donHang.getNguoiTao().equals(user.getMaTaiKhoan());
            }
        } catch (Exception ignored) {}

        if (!isOwner) {
            throw new IllegalStateException("Bạn không có quyền sửa địa chỉ của đơn này");
        }

        // Chỉ cho sửa khi đang Chờ xử lý
        if (!"ChoXuLy".equalsIgnoreCase(donHang.getTrangThai())) {
            throw new IllegalStateException("Chỉ được thay đổi địa chỉ khi đơn đang ở trạng thái 'Chờ xử lý'");
        }

        if (newAddress == null || newAddress.isBlank()) {
            throw new IllegalArgumentException("Địa chỉ mới không hợp lệ");
        }

        // Cập nhật
        donHang.setDiaChiGiaoHang(newAddress);
        donHang.setNgayCapNhat(LocalDateTime.now());
        return updateDonHang(maDonHang, donHang);
    }


    /**
     * Hàm convert gộp
     */
    public DonHangChiTietKhachHangDTO convertToDonHangChiTietDTO(DonHangEntity donHang, List<ChiTietDonHangEntity> chiTiets) {
        DonHangChiTietKhachHangDTO dto = new DonHangChiTietKhachHangDTO();
        dto.setMaDonHang(donHang.getMaDonHang());
        dto.setNgayTao(donHang.getNgayTao());
        dto.setTrangThai(donHang.getTrangThai());
        dto.setDiaChiGiaoHang(donHang.getDiaChiGiaoHang());
        dto.setPhuongThucGiaoHang(donHang.getPhuongThucGiaoHang());
        dto.setPhuongThucThanhToan(donHang.getPhuongThucThanhToan());
        dto.setTongTienTruocGiam(donHang.getTongTienTruocGiam());
        dto.setSoTienGiam(donHang.getSoTienGiam());
        dto.setTongTienSauGiam(donHang.getTongTienSauGiam());
        dto.setNoiDungChuyenKhoan(donHang.getNoiDungChuyenKhoan());

        List<DonHangChiTietKhachHangDTO.SanPhamTrongDonDTO> spList = chiTiets.stream().map(ct -> {
            DonHangChiTietKhachHangDTO.SanPhamTrongDonDTO spDto = new DonHangChiTietKhachHangDTO.SanPhamTrongDonDTO();
            spDto.setMaSanPham(ct.getSanPham().getMaSanPham());
            spDto.setTenSanPham(ct.getSanPham().getTenSanPham());
            spDto.setSoLuong(ct.getSoLuong());
            spDto.setGiaBan(ct.getGiaBan());

            MediaSanPhamEntity anhChinh = mediaSanPhamService.getMainImageBySanPhamId(ct.getSanPham().getMaSanPham());
            if (anhChinh != null) {
                spDto.setDuongDanHinhAnh(anhChinh.getDuongDan());
            } else {
                spDto.setDuongDanHinhAnh(null);
            }


            return spDto;
        }).toList();
        
        
        

        dto.setDanhSachSanPham(spList);
        return dto;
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
        dto.setTongTienTruocGiam(entity.getTongTienTruocGiam());
        dto.setSoTienGiam(entity.getSoTienGiam());
        dto.setTongTienSauGiam(entity.getTongTienSauGiam());
        dto.setPhuongThucThanhToan(entity.getPhuongThucThanhToan());
        dto.setNoiDungChuyenKhoan(entity.getNoiDungChuyenKhoan());
     // Lấy chi tiết đơn hàng qua repository
        List<ChiTietDonHangEntity> cts = chiTietDonHangRepository.findByDonHang_MaDonHang(entity.getMaDonHang());

        List<SanPhamDonHangDTO> items = cts.stream().map(ct -> {
            SanPhamDonHangDTO i = new SanPhamDonHangDTO();
            i.setTenSanPham(ct.getSanPham() != null ? ct.getSanPham().getTenSanPham() : "Sản phẩm");
            i.setSoLuong(ct.getSoLuong()); // int => auto box thành Integer

            long donGia = (ct.getGiaBan() != null) ? ct.getGiaBan().longValue() : 0L;
            i.setGiaBan(donGia);

            // Lấy ảnh chính (dùng service bạn đang dùng ở chỗ khác)
            String anh = null;
            try {
                MediaSanPhamEntity main = mediaSanPhamService.getMainImageBySanPhamId(ct.getSanPham().getMaSanPham());
                if (main != null) anh = main.getDuongDan();
            } catch (Exception ignore) {}
            i.setDuongDanHinhAnh(anh);

            return i;
        }).toList();

        dto.setDanhSachSanPham(items);
        
    

        return dto;
    }
}
