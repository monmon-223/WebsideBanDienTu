package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.NoiDungChiTietRequestDTO;
import com.webbandientu.server.DTO.NoiDungChiTietResponseDTO;
import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.NoiDungChiTietEntity;
import com.webbandientu.server.Entity.ThongTinSanPhamEntity;
import com.webbandientu.server.Repository.MediaSanPhamRepository;
import com.webbandientu.server.Repository.ThongTinSanPhamRepository;
import com.webbandientu.server.Service.MediaSanPhamService;
import com.webbandientu.server.Service.NoiDungChiTietService;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/noi-dung-chi-tiet")
public class NoiDungChiTietController {

    @Autowired
    private NoiDungChiTietService noiDungChiTietService;

    @Autowired
    private MediaSanPhamService mediaSanPhamService;

    
    @PostMapping
    public ResponseEntity<NoiDungChiTietResponseDTO> createNoiDungChiTiet(@RequestBody NoiDungChiTietRequestDTO dto) {
        NoiDungChiTietEntity entity = convertToEntity(dto);
        NoiDungChiTietEntity savedEntity = noiDungChiTietService.createNoiDungChiTiet(entity);
        return ResponseEntity.ok(convertToDTO(savedEntity));
    }

    @PutMapping("/{maNoiDung}")
    public ResponseEntity<NoiDungChiTietResponseDTO> updateNoiDungChiTiet(@PathVariable String maNoiDung, @RequestBody NoiDungChiTietRequestDTO dto) {
        NoiDungChiTietEntity entity = convertToEntity(dto);
        NoiDungChiTietEntity updatedEntity = noiDungChiTietService.updateNoiDungChiTiet(maNoiDung, entity);
        return ResponseEntity.ok(convertToDTO(updatedEntity));
    }

    @Autowired
    private ThongTinSanPhamRepository thongTinSanPhamRepository;

    @Autowired
    private MediaSanPhamRepository mediaSanPhamRepository;

    public NoiDungChiTietEntity convertToEntity(NoiDungChiTietRequestDTO dto) {
        NoiDungChiTietEntity entity = new NoiDungChiTietEntity();
        entity.setTenPhan(dto.getTenPhan());
        entity.setNoiDung(dto.getNoiDung());
        entity.setThuTu(dto.getThuTu());

        ThongTinSanPhamEntity thongTin = thongTinSanPhamRepository.findById(dto.getMaThongTin())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy Thông Tin Sản Phẩm"));
        entity.setThongTinSanPham(thongTin);

        if (dto.getMaMedia() != null && !dto.getMaMedia().isEmpty()) {
            MediaSanPhamEntity media = mediaSanPhamRepository.findById(dto.getMaMedia())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Media"));
            entity.setMedia(media);
        }

        return entity;
    }


    @PutMapping("/by-ma-thong-tin/{maThongTin}")
    public ResponseEntity<NoiDungChiTietResponseDTO> updateNoiDungByThongTin(@PathVariable String maThongTin, @RequestBody NoiDungChiTietEntity noiDungChiTiet) {
        NoiDungChiTietEntity updatedEntity = noiDungChiTietService.updateNoiDungByThongTin(maThongTin, noiDungChiTiet);
        return ResponseEntity.ok(convertToDTO(updatedEntity));
    }

    @DeleteMapping("/{maNoiDung}")
    public ResponseEntity<Void> deleteNoiDungChiTiet(@PathVariable String maNoiDung) {
        noiDungChiTietService.deleteNoiDungChiTiet(maNoiDung);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maNoiDung}")
    @Transactional(readOnly = true)
    public ResponseEntity<NoiDungChiTietResponseDTO> getNoiDungChiTietById(@PathVariable String maNoiDung) {
        Optional<NoiDungChiTietEntity> noiDungChiTiet = noiDungChiTietService.getNoiDungChiTietById(maNoiDung);
        return noiDungChiTiet.map(entity -> {
            Hibernate.initialize(entity.getMedia());
            Hibernate.initialize(entity.getThongTinSanPham());
            return ResponseEntity.ok(convertToDTO(entity));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<NoiDungChiTietResponseDTO>> getAllNoiDungChiTiets() {
        List<NoiDungChiTietEntity> entities = noiDungChiTietService.getAllNoiDungChiTiets();
        List<NoiDungChiTietResponseDTO> dtos = entities.stream()
                .map(entity -> {
                    Hibernate.initialize(entity.getMedia());
                    Hibernate.initialize(entity.getThongTinSanPham());
                    return convertToDTO(entity);
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/activate/{maNoiDung}")
    public ResponseEntity<Void> activateNoiDungChiTiet(@PathVariable String maNoiDung) {
        noiDungChiTietService.activateNoiDungChiTiet(maNoiDung);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/by-thong-tin/{maThongTin}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<NoiDungChiTietResponseDTO>> getNoiDungChiTietsByThongTin(@PathVariable String maThongTin) {
        List<NoiDungChiTietEntity> entities = noiDungChiTietService.getNoiDungChiTietsByThongTin(maThongTin);
        List<NoiDungChiTietResponseDTO> dtos = entities.stream()
                .map(entity -> {
                    Hibernate.initialize(entity.getMedia());
                    Hibernate.initialize(entity.getThongTinSanPham());
                    return convertToDTO(entity);
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/{maNoiDung}/media")
    public ResponseEntity<MediaSanPhamEntity> uploadMediaForNoiDung(
            @PathVariable String maNoiDung,
            @RequestPart("file") MultipartFile file,
            @RequestPart("maSanPham") String maSanPham) throws IOException {
        NoiDungChiTietEntity noiDung = noiDungChiTietService.getNoiDungChiTietById(maNoiDung)
                .orElseThrow(() -> new RuntimeException("Nội dung chi tiết không tồn tại"));
        MediaSanPhamEntity media = mediaSanPhamService.uploadMedia(file, maSanPham, maNoiDung);
        noiDung.setMedia(media); // Liên kết media với nội dung chi tiết
        noiDungChiTietService.updateNoiDungChiTiet(maNoiDung, noiDung); // Cập nhật lại entity
        return ResponseEntity.ok(media);
    }

    // Phương thức ánh xạ thủ công từ Entity sang DTO
    private NoiDungChiTietResponseDTO convertToDTO(NoiDungChiTietEntity entity) {
        NoiDungChiTietResponseDTO dto = new NoiDungChiTietResponseDTO();
        dto.setMaNoiDung(entity.getMaNoiDung());
        dto.setTenPhan(entity.getTenPhan());
        dto.setNoiDung(entity.getNoiDung());
        dto.setThuTu(entity.getThuTu());
        dto.setMaMedia(entity.getMedia() != null ? entity.getMedia().getMaMedia() : null);
        dto.setMaThongTin(entity.getThongTinSanPham() != null ? entity.getThongTinSanPham().getMaThongTin() : null);
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        return dto;
    }
}