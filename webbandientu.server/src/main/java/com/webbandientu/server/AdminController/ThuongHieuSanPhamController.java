package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.ThuongHieuSanPhamDTO;
import com.webbandientu.server.Entity.ThuongHieuSanPhamEntity;
import com.webbandientu.server.Service.ThuongHieuSanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/thuong-hieu")
public class ThuongHieuSanPhamController {

    @Autowired
    private ThuongHieuSanPhamService thuongHieuService;

    @PostMapping
    public ResponseEntity<ThuongHieuSanPhamDTO> createThuongHieu(@RequestBody ThuongHieuSanPhamEntity thuongHieu) {
        ThuongHieuSanPhamEntity saved = thuongHieuService.createThuongHieu(thuongHieu);
        return ResponseEntity.ok(convertToDTO(saved));
    }

    @PutMapping("/{maThuongHieu}")
    public ResponseEntity<ThuongHieuSanPhamDTO> updateThuongHieu(@PathVariable String maThuongHieu, @RequestBody ThuongHieuSanPhamEntity thuongHieu) {
        ThuongHieuSanPhamEntity updated = thuongHieuService.updateThuongHieu(maThuongHieu, thuongHieu);
        return ResponseEntity.ok(convertToDTO(updated));
    }

    @DeleteMapping("/{maThuongHieu}")
    public ResponseEntity<Void> deleteThuongHieu(@PathVariable String maThuongHieu) {
        thuongHieuService.deleteThuongHieu(maThuongHieu);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maThuongHieu}")
    public ResponseEntity<ThuongHieuSanPhamDTO> getThuongHieuById(@PathVariable String maThuongHieu) {
        Optional<ThuongHieuSanPhamEntity> thuongHieu = thuongHieuService.getThuongHieuById(maThuongHieu);
        return thuongHieu.map(entity -> ResponseEntity.ok(convertToDTO(entity)))
                         .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ThuongHieuSanPhamDTO>> getAllThuongHieus() {
        List<ThuongHieuSanPhamEntity> entities = thuongHieuService.getAllThuongHieus();
        List<ThuongHieuSanPhamDTO> dtos = entities.stream()
                                                  .map(this::convertToDTO)
                                                  .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/activate/{maThuongHieu}")
    public ResponseEntity<Void> activateThuongHieu(@PathVariable String maThuongHieu) {
        thuongHieuService.activateThuongHieu(maThuongHieu);
        return ResponseEntity.ok().build();
    }

    private ThuongHieuSanPhamDTO convertToDTO(ThuongHieuSanPhamEntity entity) {
        ThuongHieuSanPhamDTO dto = new ThuongHieuSanPhamDTO();
        dto.setMaThuongHieu(entity.getMaThuongHieu());
        dto.setTenThuongHieu(entity.getTenThuongHieu());
        dto.setQuocGia(entity.getQuocGia());
        dto.setThoiHanBaoHanh(entity.getThoiHanBaoHanh());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        return dto;
    }
}
