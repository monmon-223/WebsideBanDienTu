package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.NhomMediaSanPhamDTO;
import com.webbandientu.server.DTO.NhomMediaSanPhamResponseDTO;
import com.webbandientu.server.Entity.NhomMediaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Service.NhomMediaSanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/nhom-media-san-pham")
public class NhomMediaSanPhamController {

    @Autowired
    private NhomMediaSanPhamService nhomMediaSanPhamService;

    @GetMapping
    public ResponseEntity<List<NhomMediaSanPhamResponseDTO>> getAllNhomMedias() {
        List<NhomMediaSanPhamEntity> nhomMedias = nhomMediaSanPhamService.getAllNhomMedias();
        List<NhomMediaSanPhamResponseDTO> responseDTOs = nhomMedias.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/{maNhomMedia}")
    public ResponseEntity<NhomMediaSanPhamResponseDTO> getNhomMediaById(@PathVariable String maNhomMedia) {
        Optional<NhomMediaSanPhamEntity> nhomMedia = nhomMediaSanPhamService.getNhomMediaById(maNhomMedia);
        return nhomMedia.map(this::convertToResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<NhomMediaSanPhamResponseDTO> createNhomMedia(@RequestBody NhomMediaSanPhamDTO nhomMediaDTO) {
        NhomMediaSanPhamEntity nhomMediaEntity = convertToEntity(nhomMediaDTO);
        NhomMediaSanPhamEntity savedNhomMedia = nhomMediaSanPhamService.createNhomMedia(nhomMediaEntity);
        return ResponseEntity.ok(convertToResponseDTO(savedNhomMedia));
    }

    @PutMapping("/{maNhomMedia}")
    public ResponseEntity<NhomMediaSanPhamResponseDTO> updateNhomMedia(@PathVariable String maNhomMedia, @RequestBody NhomMediaSanPhamDTO nhomMediaDTO) {
        NhomMediaSanPhamEntity nhomMediaEntity = convertToEntity(nhomMediaDTO);
        nhomMediaEntity.setMaNhomMedia(maNhomMedia); // Đặt ID để cập nhật
        NhomMediaSanPhamEntity updatedNhomMedia = nhomMediaSanPhamService.updateNhomMedia(maNhomMedia, nhomMediaEntity);
        return ResponseEntity.ok(convertToResponseDTO(updatedNhomMedia));
    }

    @DeleteMapping("/{maNhomMedia}")
    public ResponseEntity<Void> deleteNhomMedia(@PathVariable String maNhomMedia) {
        nhomMediaSanPhamService.deleteNhomMedia(maNhomMedia);
        return ResponseEntity.ok().build();
    }

    // Phương thức chuyển đổi DTO sang Entity
    private NhomMediaSanPhamEntity convertToEntity(NhomMediaSanPhamDTO dto) {
        NhomMediaSanPhamEntity entity = new NhomMediaSanPhamEntity();
        entity.setMaNhomMedia(dto.getMaNhomMedia());
        entity.setTenNhom(dto.getTenNhom()); // Đảm bảo tenNhom không null
        entity.setMoTa(dto.getMoTa());
        entity.setNgayTao(dto.getNgayTao() != null ? dto.getNgayTao() : LocalDateTime.now());
        entity.setDaXoa(dto.isDaXoa());
        entity.setNgayXoa(dto.getNgayXoa());
        entity.setNgayCapNhat(dto.getNgayCapNhat());
        // Khởi tạo SanPhamEntity với maSanPham từ DTO
        if (dto.getMaSanPham() != null) {
            SanPhamEntity sanPham = new SanPhamEntity();
            sanPham.setMaSanPham(dto.getMaSanPham());
            entity.setSanPham(sanPham);
        }
        return entity;
    }

    // Phương thức chuyển đổi Entity sang ResponseDTO
    private NhomMediaSanPhamResponseDTO convertToResponseDTO(NhomMediaSanPhamEntity entity) {
        NhomMediaSanPhamResponseDTO dto = new NhomMediaSanPhamResponseDTO();
        dto.setMaNhomMedia(entity.getMaNhomMedia());
        dto.setMaSanPham(entity.getSanPham() != null ? entity.getSanPham().getMaSanPham() : null);
        dto.setTenNhom(entity.getTenNhom());
        dto.setMoTa(entity.getMoTa());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        // Xử lý mediaCount an toàn, tránh kích hoạt lazy loading không cần thiết
        dto.setMediaCount(getMediaCount(entity));
        return dto;
    }

    // Phương thức riêng để tính mediaCount, có thể di chuyển vào service nếu cần
    private long getMediaCount(NhomMediaSanPhamEntity entity) {
        if (entity.getMediaSanPhams() == null) {
            return 0;
        }
        // Kiểm tra nếu danh sách đã được khởi tạo, nếu không thì trả về 0 để tránh lazy loading
        return entity.getMediaSanPhams().isEmpty() ? 0 : entity.getMediaSanPhams().stream()
                .filter(m -> !m.isDaXoa())
                .count();
    }
}