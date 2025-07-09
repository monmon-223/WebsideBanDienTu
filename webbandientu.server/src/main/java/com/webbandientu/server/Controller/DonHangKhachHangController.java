package com.webbandientu.server.Controller;

import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.TaoDonHangRequestDTO;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.GioHangEntity;
import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Repository.GioHangRepository;
import com.webbandientu.server.Repository.ChiTietGioHangRepository;
import com.webbandientu.server.Service.DonHangService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/don-hang")
public class DonHangKhachHangController {

    @Autowired
    private DonHangService donHangService;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private GioHangRepository gioHangRepository;

    @Autowired
    private ChiTietGioHangRepository chiTietGioHangRepository;

    // ✅ Chỉ dùng để xem thông tin QR (tổng tiền + nội dung) trước khi tạo đơn hàng
    @GetMapping("/tong-tien")
    public ResponseEntity<?> getThongTinThanhToanTamThoi() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        TaiKhoanEntity user = taiKhoanRepository.findByEmailAndDaXoaFalse(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        GioHangEntity gioHang = gioHangRepository.findByTaiKhoan(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));

        List<ChiTietGioHangEntity> list = chiTietGioHangRepository.findByGioHang(gioHang);
        if (list.isEmpty()) {
            return ResponseEntity.badRequest().body("Giỏ hàng trống");
        }

        BigDecimal tongTien = list.stream()
                .map(ct -> {
                    BigDecimal gia = ct.getSanPham().getGiaKhuyenMai() != null
                            ? ct.getSanPham().getGiaKhuyenMai()
                            : ct.getSanPham().getGia();
                    return gia.multiply(BigDecimal.valueOf(ct.getSoLuong()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String noiDung = "thanhtoan_" + user.getMaTaiKhoan() + "_tamthoi";

        Map<String, Object> result = new HashMap<>();
        result.put("tongTien", tongTien.longValue());
        result.put("noiDungChuyenKhoan", noiDung);

        return ResponseEntity.ok(result);
    }

    // ✅ Chỉ khi user xác nhận đã chuyển khoản mới tạo đơn hàng
    @PostMapping("/thanh-toan")
    public ResponseEntity<DonHangResponseDTO> thanhToan(@RequestBody TaoDonHangRequestDTO request) {
        DonHangEntity donHang = donHangService.taoDonHang(request);
        DonHangResponseDTO response = donHangService.convertToResponseDTO(donHang);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/xac-nhan-da-chuyen-khoan")
    public ResponseEntity<String> xacNhanDaChuyenKhoan(@RequestParam String maDonHang) {
        donHangService.xoaGioHangCuaNguoiDungHienTai();
        return ResponseEntity.ok("Xác nhận thành công, vui lòng chờ duyệt đơn hàng");
    }

    @PostMapping
    public ResponseEntity<DonHangEntity> createDonHang(@RequestBody DonHangEntity donHang) {
        DonHangEntity created = donHangService.createDonHang(donHang);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{maDonHang}")
    public ResponseEntity<DonHangEntity> updateDonHang(
            @PathVariable String maDonHang,
            @RequestBody DonHangEntity donHang
    ) {
        DonHangEntity updated = donHangService.updateDonHang(maDonHang, donHang);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{maDonHang}")
    public ResponseEntity<Void> deleteDonHang(@PathVariable String maDonHang) {
        donHangService.deleteDonHang(maDonHang);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{maDonHang}")
    public ResponseEntity<DonHangEntity> getById(@PathVariable String maDonHang) {
        Optional<DonHangEntity> result = donHangService.getDonHangById(maDonHang);
        return result.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/tat-ca")
    public ResponseEntity<List<DonHangEntity>> getAll() {
        return ResponseEntity.ok(donHangService.getAllDonHangs());
    }

    @GetMapping("/trang-thai/{trangThai}")
    public ResponseEntity<List<DonHangEntity>> getByTrangThai(@PathVariable String trangThai) {
        return ResponseEntity.ok(donHangService.getDonHangsByTrangThai(trangThai));
    }

    @GetMapping("/nguoi-tao/{nguoiTaoId}")
    public ResponseEntity<List<DonHangEntity>> getByNguoiTao(@PathVariable String nguoiTaoId) {
        return ResponseEntity.ok(donHangService.getDonHangsByNguoiTao(nguoiTaoId));
    }

    @GetMapping("/loc")
    public ResponseEntity<List<DonHangEntity>> getByTrangThaiAndNguoiTao(
            @RequestParam String trangThai,
            @RequestParam String nguoiTaoId
    ) {
        return ResponseEntity.ok(donHangService.getDonHangsByTrangThaiAndNguoiTao(trangThai, nguoiTaoId));
    }

    @GetMapping("/dto/{maDonHang}")
    public ResponseEntity<DonHangResponseDTO> getDTOById(@PathVariable String maDonHang) {
        Optional<DonHangEntity> entity = donHangService.getDonHangById(maDonHang);
        return entity.map(donHangService::convertToResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
