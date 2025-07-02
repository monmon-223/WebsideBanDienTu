package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.ThongTinSanPhamDTO;
import com.webbandientu.server.Entity.ThongTinSanPhamEntity;
import com.webbandientu.server.Service.ThongTinSanPhamService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/thong-tin-san-pham")
public class ThongTinSanPhamController {

    @Autowired
    private ThongTinSanPhamService thongTinSanPhamService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public ResponseEntity<ThongTinSanPhamDTO> createThongTinSanPham(@RequestBody ThongTinSanPhamEntity thongTinSanPham) {
        ThongTinSanPhamEntity savedEntity = thongTinSanPhamService.createThongTinSanPham(thongTinSanPham);
        return ResponseEntity.ok(modelMapper.map(savedEntity, ThongTinSanPhamDTO.class));
    }

    @PutMapping("/{maThongTin}")
    public ResponseEntity<ThongTinSanPhamDTO> updateThongTinSanPham(@PathVariable String maThongTin, @RequestBody ThongTinSanPhamEntity thongTinSanPham) {
        ThongTinSanPhamEntity updatedEntity = thongTinSanPhamService.updateThongTinSanPham(maThongTin, thongTinSanPham);
        return ResponseEntity.ok(modelMapper.map(updatedEntity, ThongTinSanPhamDTO.class));
    }

    @DeleteMapping("/{maThongTin}")
    public ResponseEntity<Void> deleteThongTinSanPham(@PathVariable String maThongTin) {
        thongTinSanPhamService.deleteThongTinSanPham(maThongTin);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maThongTin}")
    public ResponseEntity<ThongTinSanPhamDTO> getThongTinSanPhamById(@PathVariable String maThongTin) {
        Optional<ThongTinSanPhamEntity> thongTinSanPham = thongTinSanPhamService.getThongTinSanPhamById(maThongTin);
        return thongTinSanPham.map(entity -> ResponseEntity.ok(modelMapper.map(entity, ThongTinSanPhamDTO.class)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ThongTinSanPhamDTO>> getAllThongTinSanPhams() {
        List<ThongTinSanPhamEntity> entities = thongTinSanPhamService.getAllThongTinSanPhams();
        List<ThongTinSanPhamDTO> dtos = entities.stream()
                .map(entity -> modelMapper.map(entity, ThongTinSanPhamDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/activate/{maThongTin}")
    public ResponseEntity<Void> activateThongTinSanPham(@PathVariable String maThongTin) {
        thongTinSanPhamService.activateThongTinSanPham(maThongTin);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/check/{maSanPham}")
    public ResponseEntity<Boolean> checkThongTinSanPham(@PathVariable String maSanPham) {
        boolean exists = thongTinSanPhamService.existsBySanPhamMaSanPham(maSanPham);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/by-ma-san-pham/{maSanPham}")
    public ResponseEntity<List<ThongTinSanPhamDTO>> getThongTinSanPhamByMaSanPham(@PathVariable String maSanPham) {
        List<ThongTinSanPhamEntity> entities = thongTinSanPhamService.getThongTinSanPhamByMaSanPham(maSanPham);
        List<ThongTinSanPhamDTO> dtos = entities.stream()
                .map(entity -> modelMapper.map(entity, ThongTinSanPhamDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
}