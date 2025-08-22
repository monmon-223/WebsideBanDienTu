package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.KhuyenMaiDTO;
import com.webbandientu.server.Entity.KhuyenMaiEntity;
import com.webbandientu.server.Repository.KhuyenMaiRepository;
import com.webbandientu.server.Service.KhuyenMaiService;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/khuyen-mai")
public class KhuyenMaiController {

	@Autowired
    private KhuyenMaiService khuyenMaiService;
    
    @GetMapping("/kiem-tra/{maGiamGia}")
    public ResponseEntity<KhuyenMaiDTO> kiemTraMa(@PathVariable String maGiamGia) {
        Optional<KhuyenMaiEntity> opt = khuyenMaiService.getAllKhuyenMais()
            .stream()
            .filter(k -> k.getMaGiamGia().equalsIgnoreCase(maGiamGia) && !k.isDaXoa() && k.isLaHoatDong())
            .findFirst();

        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertToKhuyenMaiDTO(opt.get()));
    }


    @PostMapping
    public ResponseEntity<KhuyenMaiDTO> createKhuyenMai(@RequestBody KhuyenMaiEntity khuyenMai) {
        KhuyenMaiEntity savedEntity = khuyenMaiService.createKhuyenMai(khuyenMai);
        return ResponseEntity.ok(convertToKhuyenMaiDTO(savedEntity));
    }

    @PutMapping("/{maKhuyenMai}")
    public ResponseEntity<KhuyenMaiDTO> updateKhuyenMai(@PathVariable String maKhuyenMai, @RequestBody KhuyenMaiEntity khuyenMai) {
        KhuyenMaiEntity updatedEntity = khuyenMaiService.updateKhuyenMai(maKhuyenMai, khuyenMai);
        return ResponseEntity.ok(convertToKhuyenMaiDTO(updatedEntity));
    }

    @DeleteMapping("/{maKhuyenMai}")
    public ResponseEntity<Void> deleteKhuyenMai(@PathVariable String maKhuyenMai) {
        khuyenMaiService.deleteKhuyenMai(maKhuyenMai);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maKhuyenMai}")
    public ResponseEntity<KhuyenMaiDTO> getKhuyenMaiById(@PathVariable String maKhuyenMai) {
        Optional<KhuyenMaiEntity> khuyenMai = khuyenMaiService.getKhuyenMaiById(maKhuyenMai);
        return khuyenMai.map(entity -> ResponseEntity.ok(convertToKhuyenMaiDTO(entity)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<KhuyenMaiDTO>> getAllKhuyenMais() {
        List<KhuyenMaiEntity> entities = khuyenMaiService.getAllKhuyenMais();
        List<KhuyenMaiDTO> dtos = entities.stream()
                .map(this::convertToKhuyenMaiDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/activate/{maKhuyenMai}")
    public ResponseEntity<Void> activateKhuyenMai(@PathVariable String maKhuyenMai) {
        khuyenMaiService.activateKhuyenMai(maKhuyenMai);
        return ResponseEntity.ok().build();
    }
    
    
    @Autowired
    private KhuyenMaiRepository repo;
    
 // PUT /api/admin/khuyen-mai/{id}/status?active=true|false
    @PutMapping("/{id}/status")
    @Transactional
    public ResponseEntity<?> updateStatus(@PathVariable String id,
                                          @RequestParam boolean active) {
        KhuyenMaiEntity km = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khuyến mãi."));
        if (km.isDaXoa()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Khuyến mãi đã bị xoá (soft-delete).");
        }
        km.setLaHoatDong(active);
        km.setNgayCapNhat(LocalDateTime.now());
        repo.save(km);
        return ResponseEntity.ok(Map.of(
                "maKhuyenMai", km.getMaKhuyenMai(),
                "laHoatDong", km.isLaHoatDong()
        ));
    }

    // Tuỳ chọn: PUT /api/admin/khuyen-mai/toggle/{id} để flip nhanh
    @PutMapping("/toggle/{id}")
    @Transactional
    public ResponseEntity<?> toggle(@PathVariable String id) {
        KhuyenMaiEntity km = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khuyến mãi."));
        if (km.isDaXoa()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Khuyến mãi đã bị xoá (soft-delete).");
        }
        km.setLaHoatDong(!km.isLaHoatDong());
        km.setNgayCapNhat(LocalDateTime.now());
        repo.save(km);
        return ResponseEntity.ok(Map.of(
                "maKhuyenMai", km.getMaKhuyenMai(),
                "laHoatDong", km.isLaHoatDong()
        ));
    }

    private KhuyenMaiDTO convertToKhuyenMaiDTO(KhuyenMaiEntity entity) {
        if (entity == null) return null;
        KhuyenMaiDTO dto = new KhuyenMaiDTO();
        dto.setMaKhuyenMai(entity.getMaKhuyenMai());
        dto.setMaGiamGia(entity.getMaGiamGia());
        dto.setTenKhuyenMai(entity.getTenKhuyenMai());
        dto.setPhanTramGiam(entity.getPhanTramGiam());
        dto.setSoTienGiam(entity.getSoTienGiam()); // ✅ thêm dòng này
        dto.setNgayBatDau(entity.getNgayBatDau());
        dto.setNgayKetThuc(entity.getNgayKetThuc());
        dto.setGioiHanSuDung(entity.getGioiHanSuDung());
        dto.setLaHoatDong(entity.isLaHoatDong());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());

        return dto;
    }
}
