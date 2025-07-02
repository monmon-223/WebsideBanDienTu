package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.SanPhamResponseDTO;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Service.SanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/san-pham")
public class SanPhamController {

    @Autowired
    private SanPhamService sanPhamService;

    @PostMapping
    public ResponseEntity<SanPhamResponseDTO> createSanPham(@RequestBody SanPhamEntity sanPham) {
        SanPhamEntity savedSanPham = sanPhamService.createSanPham(sanPham);
        return ResponseEntity.ok(convertToResponseDTO(savedSanPham));
    }

    @PutMapping("/{maSanPham}")
    public ResponseEntity<SanPhamResponseDTO> updateSanPham(@PathVariable String maSanPham, @RequestBody SanPhamEntity sanPham) {
        SanPhamEntity updatedSanPham = sanPhamService.updateSanPham(maSanPham, sanPham);
        return ResponseEntity.ok(convertToResponseDTO(updatedSanPham));
    }

    @DeleteMapping("/{maSanPham}")
    public ResponseEntity<Void> deleteSanPham(@PathVariable String maSanPham) {
        sanPhamService.deleteSanPham(maSanPham);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maSanPham}")
    public ResponseEntity<SanPhamResponseDTO> getSanPhamById(@PathVariable String maSanPham) {
        return sanPhamService.getSanPhamById(maSanPham)
                .map(this::convertToResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<SanPhamResponseDTO>> getAllSanPhams() {
        List<SanPhamEntity> sanPhams = sanPhamService.getAllSanPhams();
        List<SanPhamResponseDTO> responseDTOs = sanPhams.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @PutMapping("/activate/{maSanPham}")
    public ResponseEntity<Void> activateSanPham(@PathVariable String maSanPham) {
        sanPhamService.activateSanPham(maSanPham);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maSanPham}/media-form")
    public ResponseEntity<Void> getMediaUploadForm(@PathVariable String maSanPham) {
        return ResponseEntity.ok().build();
    }

    // Phương thức chuyển đổi SanPhamEntity sang DTO
    private SanPhamResponseDTO convertToResponseDTO(SanPhamEntity entity) {
        SanPhamResponseDTO dto = new SanPhamResponseDTO();
        dto.setMaSanPham(entity.getMaSanPham());
        dto.setTenSanPham(entity.getTenSanPham());
        dto.setGia(entity.getGia());
        dto.setGiaKhuyenMai(entity.getGiaKhuyenMai());
        dto.setSoLuong(entity.getSoLuong());
        dto.setMaThuongHieu(entity.getThuongHieu() != null ? entity.getThuongHieu().getMaThuongHieu() : null);
        dto.setMaDanhMuc(entity.getDanhMuc() != null ? entity.getDanhMuc().getMaDanhMuc() : null);
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        return dto;
    }
}