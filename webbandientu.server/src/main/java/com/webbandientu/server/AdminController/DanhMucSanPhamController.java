package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.DanhMucSanPhamDTO;
import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import com.webbandientu.server.Service.DanhMucSanPhamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/danh-muc")
@RequiredArgsConstructor
public class DanhMucSanPhamController {

    private final DanhMucSanPhamService danhMucService;

    @PostMapping
    public ResponseEntity<DanhMucSanPhamDTO> createDanhMuc(
            @RequestPart("danhMuc") DanhMucSanPhamDTO danhMucDto,
            @RequestPart(value = "iconFile", required = false) MultipartFile iconFile) {

        DanhMucSanPhamEntity entity = new DanhMucSanPhamEntity();
        entity.setTenDanhMuc(danhMucDto.getTenDanhMuc());
        entity.setMoTa(danhMucDto.getMoTa());

        DanhMucSanPhamEntity savedEntity = danhMucService.createDanhMuc(entity, iconFile);
        return ResponseEntity.ok(convertToDTO(savedEntity));
    }

    @PutMapping("/{maDanhMuc}")
    public ResponseEntity<DanhMucSanPhamDTO> updateDanhMuc(
            @PathVariable String maDanhMuc,
            @RequestPart("danhMuc") DanhMucSanPhamDTO danhMucDto,
            @RequestPart(value = "iconFile", required = false) MultipartFile iconFile) {

        DanhMucSanPhamEntity entity = new DanhMucSanPhamEntity();
        entity.setTenDanhMuc(danhMucDto.getTenDanhMuc());
        entity.setMoTa(danhMucDto.getMoTa());

        DanhMucSanPhamEntity updatedEntity = danhMucService.updateDanhMuc(maDanhMuc, entity, iconFile);
        return ResponseEntity.ok(convertToDTO(updatedEntity));
    }

    @DeleteMapping("/{maDanhMuc}")
    public ResponseEntity<Void> deleteDanhMuc(@PathVariable String maDanhMuc) {
        danhMucService.deleteDanhMuc(maDanhMuc);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maDanhMuc}")
    public ResponseEntity<DanhMucSanPhamDTO> getDanhMucById(@PathVariable String maDanhMuc) {
        Optional<DanhMucSanPhamEntity> danhMuc = danhMucService.getDanhMucById(maDanhMuc);
        return danhMuc.map(entity -> ResponseEntity.ok(convertToDTO(entity)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<DanhMucSanPhamDTO>> getAllDanhMucs() {
        List<DanhMucSanPhamEntity> entities = danhMucService.getAllDanhMucs();
        List<DanhMucSanPhamDTO> dtos = entities.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/activate/{maDanhMuc}")
    public ResponseEntity<Void> activateDanhMuc(@PathVariable String maDanhMuc) {
        danhMucService.activateDanhMuc(maDanhMuc);
        return ResponseEntity.ok().build();
    }

    private DanhMucSanPhamDTO convertToDTO(DanhMucSanPhamEntity entity) {
        DanhMucSanPhamDTO dto = new DanhMucSanPhamDTO();
        dto.setMaDanhMuc(entity.getMaDanhMuc());
        dto.setTenDanhMuc(entity.getTenDanhMuc());
        dto.setIcon(entity.getIcon());
        dto.setMoTa(entity.getMoTa());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        return dto;
    }
}
