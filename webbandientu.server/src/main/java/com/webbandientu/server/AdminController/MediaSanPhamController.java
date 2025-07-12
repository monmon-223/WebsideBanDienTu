package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.MediaSanPhamResponseDTO;
import com.webbandientu.server.DTO.NhomMediaSanPhamResponseDTO;
import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.NhomMediaSanPhamEntity;
import com.webbandientu.server.Service.MediaSanPhamService;
import com.webbandientu.server.Service.NhomMediaSanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/media-san-pham")
public class MediaSanPhamController {

    @Autowired
    private MediaSanPhamService mediaSanPhamService;

    @Autowired
    private NhomMediaSanPhamService nhomMediaSanPhamService;

    @GetMapping
    public ResponseEntity<List<NhomMediaSanPhamResponseDTO>> getAllNhomMedia() {
        List<NhomMediaSanPhamEntity> nhomMedias = nhomMediaSanPhamService.getAllNhomMedias();
        List<NhomMediaSanPhamResponseDTO> responseDTOs = nhomMedias.stream()
                .map(this::convertToNhomMediaResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/nhom/{maNhomMedia}")
    public ResponseEntity<List<MediaSanPhamResponseDTO>> getMediaByNhomMediaId(@PathVariable String maNhomMedia) {
        List<MediaSanPhamEntity> mediaList = mediaSanPhamService.getMediaByNhomMediaId(maNhomMedia);
        List<MediaSanPhamResponseDTO> responseDTOs = mediaList.stream()
                .map(this::convertToMediaResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/{maMedia}")
    public ResponseEntity<MediaSanPhamResponseDTO> getMediaById(@PathVariable String maMedia) {
        return mediaSanPhamService.getMediaById(maMedia)
                .map(this::convertToMediaResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/upload")
    public ResponseEntity<MediaSanPhamResponseDTO> uploadMedia(
            @RequestPart("file") MultipartFile file,
            @RequestPart("maSanPham") String maSanPham,
            @RequestPart(value = "maNoiDung", required = false) String maNoiDung) throws IOException {
        MediaSanPhamEntity media = mediaSanPhamService.uploadMedia(file, maSanPham, maNoiDung);
        return ResponseEntity.ok(convertToMediaResponseDTO(media));
    }

    @PutMapping(value = "/{maMedia}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaSanPhamResponseDTO> updateMedia(
            @PathVariable String maMedia,
            @RequestPart("file") MultipartFile file,
            @RequestPart("media") MediaSanPhamEntity media) throws IOException {
        MediaSanPhamEntity updatedMedia = mediaSanPhamService.updateMedia(maMedia, file, media);
        return ResponseEntity.ok(convertToMediaResponseDTO(updatedMedia));
    }

    @PutMapping("/activate/{maMedia}")
    @Transactional
    public ResponseEntity<MediaSanPhamResponseDTO> activateMedia(@PathVariable String maMedia) {
        MediaSanPhamEntity activatedMedia = mediaSanPhamService.activateMedia(maMedia);
        if (activatedMedia != null) {
            return ResponseEntity.ok(convertToMediaResponseDTO(activatedMedia));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{maMedia}")
    public ResponseEntity<Void> deleteMedia(@PathVariable String maMedia) {
        mediaSanPhamService.deleteMedia(maMedia);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/by-noi-dung/{maNoiDung}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<MediaSanPhamResponseDTO>> getMediaByNoiDungId(@PathVariable String maNoiDung) {
        List<MediaSanPhamEntity> mediaList = mediaSanPhamService.getMediaByNoiDungId(maNoiDung);
        List<MediaSanPhamResponseDTO> responseDTOs = mediaList.stream()
                .map(this::convertToMediaResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/chinh/{maSanPham}")
    @Transactional(readOnly = true)
    public ResponseEntity<MediaSanPhamResponseDTO> getMainImageBySanPhamId(@PathVariable String maSanPham) {
        List<MediaSanPhamEntity> mediaList = mediaSanPhamService.getMediaBySanPhamId(maSanPham);
        MediaSanPhamEntity mainImage = mediaList.stream()
                .filter(MediaSanPhamEntity::isLaChinh)
                .findFirst()
                .orElse(null); // Trả về null nếu không tìm thấy ảnh chính
        if (mainImage != null) {
            return ResponseEntity.ok(convertToMediaResponseDTO(mainImage));
        }
        return ResponseEntity.ok().body(null); // Trả về null trong body
    }
    
    @PutMapping("/set-la-chinh/{maMedia}")
    public ResponseEntity<?> setLaChinh(@PathVariable String maMedia, @RequestBody Map<String, Boolean> request) {
        boolean laChinh = request.get("laChinh");
        mediaSanPhamService.setLaChinh(maMedia, laChinh);
        return ResponseEntity.ok().build();
    }


    private NhomMediaSanPhamResponseDTO convertToNhomMediaResponseDTO(NhomMediaSanPhamEntity entity) {
        NhomMediaSanPhamResponseDTO dto = new NhomMediaSanPhamResponseDTO();
        dto.setMaNhomMedia(entity.getMaNhomMedia());
        dto.setMaSanPham(entity.getSanPham() != null ? entity.getSanPham().getMaSanPham() : null);
        dto.setTenNhom(entity.getTenNhom());
        dto.setMoTa(entity.getMoTa());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        dto.setMediaCount(entity.getMediaSanPhams() != null ? entity.getMediaSanPhams().stream().filter(m -> !m.isDaXoa()).count() : 0);
        return dto;
    }

    private MediaSanPhamResponseDTO convertToMediaResponseDTO(MediaSanPhamEntity entity) {
        MediaSanPhamResponseDTO dto = new MediaSanPhamResponseDTO();
        dto.setMaMedia(entity.getMaMedia());
        dto.setMaSanPham(entity.getSanPham() != null ? entity.getSanPham().getMaSanPham() : null);
        dto.setTenMedia(entity.getTenMedia());
        dto.setDuongDan(entity.getDuongDan());
        dto.setLaChinh(entity.isLaChinh());
        dto.setMaNhomMedia(entity.getNhomMedia() != null ? entity.getNhomMedia().getMaNhomMedia() : null);
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        return dto;
    }
}