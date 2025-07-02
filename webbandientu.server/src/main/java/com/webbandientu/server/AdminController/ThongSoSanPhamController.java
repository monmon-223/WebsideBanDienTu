package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.ThongSoSanPhamRequestDTO;
import com.webbandientu.server.DTO.ThongSoSanPhamResponseDTO;
import com.webbandientu.server.Entity.DanhMucThongSoEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.ThongSoSanPhamEntity;
import com.webbandientu.server.Service.DanhMucThongSoService;
import com.webbandientu.server.Service.SanPhamService;
import com.webbandientu.server.Service.ThongSoSanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/thong-so-san-pham")
public class ThongSoSanPhamController {

    @Autowired
    private ThongSoSanPhamService thongSoSanPhamService;

    @Autowired
    private SanPhamService sanPhamService;

    @Autowired
    private DanhMucThongSoService danhMucThongSoService;

    @PostMapping
    public ResponseEntity<ThongSoSanPhamResponseDTO> createThongSoSanPham(@RequestBody ThongSoSanPhamRequestDTO requestDTO) {
        ThongSoSanPhamEntity entity = new ThongSoSanPhamEntity();
        entity.setMaThongSo(java.util.UUID.randomUUID().toString()); // Tự sinh maThongSo

        // Ánh xạ maSanPham
        SanPhamEntity sanPham = sanPhamService.getSanPhamById(requestDTO.getMaSanPham())
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        entity.setSanPham(sanPham);

        // Ánh xạ maDanhMucThongSo
        DanhMucThongSoEntity danhMucThongSo = danhMucThongSoService.getDanhMucThongSoById(requestDTO.getMaDanhMucThongSo())
                .orElseThrow(() -> new RuntimeException("Danh mục thông số không tồn tại"));
        entity.setDanhMucThongSo(danhMucThongSo);

        entity.setTenThongSo(requestDTO.getTenThongSo());
        entity.setGiaTri(requestDTO.getGiaTri());
        entity.setThuTu(requestDTO.getThuTu());

        ThongSoSanPhamEntity created = thongSoSanPhamService.createThongSoSanPham(entity);
        return ResponseEntity.ok(convertToResponseDTO(created));
    }

    @PutMapping("/{maThongSo}")
    public ResponseEntity<ThongSoSanPhamResponseDTO> updateThongSoSanPham(@PathVariable String maThongSo, @RequestBody ThongSoSanPhamRequestDTO requestDTO) {
        ThongSoSanPhamEntity existing = thongSoSanPhamService.getThongSoSanPhamById(maThongSo)
                .orElseThrow(() -> new RuntimeException("Thông số sản phẩm không tồn tại"));

        // Ánh xạ maSanPham (nếu cần cập nhật)
        if (requestDTO.getMaSanPham() != null) {
            SanPhamEntity sanPham = sanPhamService.getSanPhamById(requestDTO.getMaSanPham())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
            existing.setSanPham(sanPham);
        }

        // Ánh xạ maDanhMucThongSo (nếu cần cập nhật)
        if (requestDTO.getMaDanhMucThongSo() != null) {
            DanhMucThongSoEntity danhMucThongSo = danhMucThongSoService.getDanhMucThongSoById(requestDTO.getMaDanhMucThongSo())
                    .orElseThrow(() -> new RuntimeException("Danh mục thông số không tồn tại"));
            existing.setDanhMucThongSo(danhMucThongSo);
        }

        existing.setTenThongSo(requestDTO.getTenThongSo());
        existing.setGiaTri(requestDTO.getGiaTri());
        existing.setThuTu(requestDTO.getThuTu());

        ThongSoSanPhamEntity updated = thongSoSanPhamService.updateThongSoSanPham(maThongSo, existing);
        return ResponseEntity.ok(convertToResponseDTO(updated));
    }

    @DeleteMapping("/{maThongSo}")
    public ResponseEntity<Void> deleteThongSoSanPham(@PathVariable String maThongSo) {
        thongSoSanPhamService.deleteThongSoSanPham(maThongSo);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maThongSo}")
    public ResponseEntity<ThongSoSanPhamResponseDTO> getThongSoSanPhamById(@PathVariable String maThongSo) {
        Optional<ThongSoSanPhamEntity> thongSoSanPham = thongSoSanPhamService.getThongSoSanPhamById(maThongSo);
        return thongSoSanPham.map(this::convertToResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ThongSoSanPhamResponseDTO>> getAllThongSoSanPhams() {
        List<ThongSoSanPhamEntity> thongSoSanPhams = thongSoSanPhamService.getAllThongSoSanPhams();
        List<ThongSoSanPhamResponseDTO> responseDTOs = thongSoSanPhams.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/by-san-pham/{maSanPham}")
    public ResponseEntity<List<ThongSoSanPhamResponseDTO>> getThongSoBySanPhamId(@PathVariable String maSanPham) {
        List<ThongSoSanPhamEntity> thongSoSanPhams = thongSoSanPhamService.getThongSoBySanPhamId(maSanPham);
        List<ThongSoSanPhamResponseDTO> responseDTOs = thongSoSanPhams.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @PutMapping("/activate/{maThongSo}")
    public ResponseEntity<Void> activateThongSoSanPham(@PathVariable String maThongSo) {
        thongSoSanPhamService.activateThongSoSanPham(maThongSo);
        return ResponseEntity.ok().build();
    }

    private ThongSoSanPhamResponseDTO convertToResponseDTO(ThongSoSanPhamEntity entity) {
        ThongSoSanPhamResponseDTO dto = new ThongSoSanPhamResponseDTO();
        dto.setMaThongSo(entity.getMaThongSo());
        dto.setMaSanPham(entity.getSanPham() != null ? entity.getSanPham().getMaSanPham() : null);
        dto.setMaDanhMucThongSo(entity.getDanhMucThongSo() != null ? entity.getDanhMucThongSo().getMaDanhMucThongSo() : null);
        dto.setTenThongSo(entity.getTenThongSo());
        dto.setGiaTri(entity.getGiaTri());
        dto.setThuTu(entity.getThuTu());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        dto.setNguoiTao(entity.getNguoiTao() != null ? entity.getNguoiTao().getMaTaiKhoan() : null); // Giả sử có trường maTaiKhoan
        dto.setNguoiCapNhat(entity.getNguoiCapNhat() != null ? entity.getNguoiCapNhat().getMaTaiKhoan() : null);
        dto.setNguoiXoa(entity.getNguoiXoa() != null ? entity.getNguoiXoa().getMaTaiKhoan() : null);
        return dto;
    }
}