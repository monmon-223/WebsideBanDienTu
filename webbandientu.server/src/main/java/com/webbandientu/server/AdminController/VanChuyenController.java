package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.VanChuyenRequestDTO;
import com.webbandientu.server.DTO.VanChuyenResponseDTO;
import com.webbandientu.server.Service.VanChuyenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/van-chuyen")
public class VanChuyenController {

    @Autowired
    private VanChuyenService vanChuyenService;

    @PostMapping
    public ResponseEntity<VanChuyenResponseDTO> createVanChuyen(@RequestBody VanChuyenRequestDTO vanChuyenDTO) {
        VanChuyenResponseDTO createdVanChuyen = vanChuyenService.createVanChuyen(vanChuyenDTO);
        return ResponseEntity.ok(createdVanChuyen);
    }

    @GetMapping("/{maVanChuyen}")
    public ResponseEntity<VanChuyenResponseDTO> getVanChuyenById(@PathVariable String maVanChuyen) {
        return vanChuyenService.getVanChuyenById(maVanChuyen)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<VanChuyenResponseDTO>> getAllVanChuyens() {
        List<VanChuyenResponseDTO> vanChuyens = vanChuyenService.getAllVanChuyens();
        return ResponseEntity.ok(vanChuyens);
    }

    @PutMapping("/{maVanChuyen}")
    public ResponseEntity<VanChuyenResponseDTO> updateVanChuyen(@PathVariable String maVanChuyen, @RequestBody VanChuyenRequestDTO vanChuyenDTO) {
        VanChuyenResponseDTO updatedVanChuyen = vanChuyenService.updateVanChuyen(maVanChuyen, vanChuyenDTO);
        return ResponseEntity.ok(updatedVanChuyen);
    }

    @DeleteMapping("/{maVanChuyen}")
    public ResponseEntity<Void> deleteVanChuyen(@PathVariable String maVanChuyen) {
        vanChuyenService.deleteVanChuyen(maVanChuyen);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/don-hang/{maDonHang}")
    public ResponseEntity<List<VanChuyenResponseDTO>> getVanChuyenByDonHangId(@PathVariable String maDonHang) {
        List<VanChuyenResponseDTO> vanChuyens = vanChuyenService.getVanChuyenByDonHangId(maDonHang);
        return ResponseEntity.ok(vanChuyens);
    }

    @PutMapping("/{maVanChuyen}/status")
    public ResponseEntity<VanChuyenResponseDTO> updateVanChuyenStatus(@PathVariable String maVanChuyen, @RequestBody Map<String, String> request) {
        String trangThaiGiaoHang = request.get("trangThaiGiaoHang");
        VanChuyenResponseDTO updatedVanChuyen = vanChuyenService.updateVanChuyenStatus(maVanChuyen, trangThaiGiaoHang);
        return ResponseEntity.ok(updatedVanChuyen);
    }
}