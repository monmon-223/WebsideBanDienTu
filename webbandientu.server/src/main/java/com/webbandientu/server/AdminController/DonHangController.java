package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.ChiTietDonHangResponseDTO;
import com.webbandientu.server.DTO.ChiTietDonHangRequestDTO;
import com.webbandientu.server.Entity.ChiTietDonHangEntity;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Service.DonHangService;
import com.webbandientu.server.Service.ChiTietDonHangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/don-hang")
public class DonHangController {

    @Autowired
    private DonHangService donHangService;

    @Autowired
    private ChiTietDonHangService chiTietDonHangService;

    @GetMapping
    public ResponseEntity<List<DonHangResponseDTO>> getAllDonHangs(
            @RequestParam(required = false) String trangThai,
            @RequestParam(required = false) String nguoiTaoId,
            @RequestParam(required = false) String tenNguoiTao,
            @RequestParam(required = false) String ngayTao,
            @RequestParam(required = false) Integer giaTu,
            @RequestParam(required = false) Integer giaDen) {

        List<DonHangEntity> donHangs = donHangService.getAllDonHangs();

        if (trangThai != null) {
            donHangs = donHangs.stream()
                    .filter(d -> trangThai.equalsIgnoreCase(d.getTrangThai()))
                    .collect(Collectors.toList());
        }

//        if (nguoiTaoId != null) {
//            donHangs = donHangs.stream()
//                    .filter(d -> nguoiTaoId.equalsIgnoreCase(d.getNguoiTao()))
//                    .collect(Collectors.toList());
//        }
//
//        if (tenNguoiTao != null) {
//            donHangs = donHangs.stream()
//                    .filter(d -> d.getNguoiTao() != null && d.getNguoiTao().toLowerCase().contains(tenNguoiTao.toLowerCase()))
//                    .collect(Collectors.toList());
//        }

        if (ngayTao != null) {
            donHangs = donHangs.stream()
                    .filter(d -> d.getNgayTao().toLocalDate().toString().equals(ngayTao))
                    .collect(Collectors.toList());
        }

        if (giaTu != null || giaDen != null) {
            donHangs = donHangs.stream()
                    .filter(d -> {
                        double tong = d.getTongTienSauGiam(); // tuỳ cách tính
                        return (giaTu == null || tong >= giaTu) &&
                               (giaDen == null || tong <= giaDen);
                    })
                    .collect(Collectors.toList());
        }

        donHangs.sort(Comparator.comparing(DonHangEntity::getNgayTao).reversed());

        List<DonHangResponseDTO> responseDTOs = donHangs.stream()
                .map(donHangService::convertToResponseDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responseDTOs);
    }


    @GetMapping("/{maDonHang}")
    public ResponseEntity<DonHangResponseDTO> getDonHangById(@PathVariable String maDonHang) {
        return donHangService.getDonHangById(maDonHang)
                .map(donHangService::convertToResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{maDonHang}/chi-tiet")
    public ResponseEntity<List<ChiTietDonHangResponseDTO>> getChiTietDonHangsByDonHangId(@PathVariable String maDonHang) {
        List<ChiTietDonHangEntity> chiTietDonHangs = chiTietDonHangService.getChiTietDonHangsByDonHangId(maDonHang);
        List<ChiTietDonHangResponseDTO> responseDTOs = chiTietDonHangs.stream()
                .map(chiTietDonHangService::convertToResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @PostMapping("/{maDonHang}/chi-tiet")
    public ResponseEntity<ChiTietDonHangResponseDTO> createChiTietDonHang(
            @PathVariable String maDonHang,
            @RequestBody ChiTietDonHangRequestDTO requestDTO) {
        requestDTO.setMaDonHang(maDonHang);
        ChiTietDonHangEntity created = chiTietDonHangService.createChiTietDonHang(requestDTO);
        return ResponseEntity.ok(chiTietDonHangService.convertToResponseDTO(created));
    }

    @PutMapping("/chi-tiet/{maChiTiet}")
    public ResponseEntity<ChiTietDonHangResponseDTO> updateChiTietDonHang(
            @PathVariable String maChiTiet,
            @RequestBody ChiTietDonHangRequestDTO requestDTO) {
        ChiTietDonHangEntity updated = chiTietDonHangService.updateChiTietDonHang(maChiTiet, requestDTO);
        return ResponseEntity.ok(chiTietDonHangService.convertToResponseDTO(updated));
    }

    @DeleteMapping("/chi-tiet/{maChiTiet}")
    public ResponseEntity<Void> deleteChiTietDonHang(@PathVariable String maChiTiet) {
        chiTietDonHangService.deleteChiTietDonHang(maChiTiet);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{maDonHang}/trang-thai")
    public ResponseEntity<DonHangResponseDTO> updateDonHangStatus(
            @PathVariable String maDonHang,
            @RequestBody Map<String, String> request) {
        String newStatus = request.get("trangThai");
        if (newStatus == null || newStatus.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        DonHangEntity existing = donHangService.getDonHangById(maDonHang)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
        existing.setTrangThai(newStatus);
        DonHangEntity updated = donHangService.updateDonHang(maDonHang, existing);
        return ResponseEntity.ok(donHangService.convertToResponseDTO(updated));
    }
}