package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.KhuyenMaiDTO;
import com.webbandientu.server.Entity.KhuyenMaiEntity;
import com.webbandientu.server.Service.KhuyenMaiService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/khuyen-mai")
public class KhuyenMaiController {

    @Autowired
    private KhuyenMaiService khuyenMaiService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public ResponseEntity<KhuyenMaiDTO> createKhuyenMai(@RequestBody KhuyenMaiEntity khuyenMai) {
        KhuyenMaiEntity savedEntity = khuyenMaiService.createKhuyenMai(khuyenMai);
        return ResponseEntity.ok(modelMapper.map(savedEntity, KhuyenMaiDTO.class));
    }

    @PutMapping("/{maKhuyenMai}")
    public ResponseEntity<KhuyenMaiDTO> updateKhuyenMai(@PathVariable String maKhuyenMai, @RequestBody KhuyenMaiEntity khuyenMai) {
        KhuyenMaiEntity updatedEntity = khuyenMaiService.updateKhuyenMai(maKhuyenMai, khuyenMai);
        return ResponseEntity.ok(modelMapper.map(updatedEntity, KhuyenMaiDTO.class));
    }

    @DeleteMapping("/{maKhuyenMai}")
    public ResponseEntity<Void> deleteKhuyenMai(@PathVariable String maKhuyenMai) {
        khuyenMaiService.deleteKhuyenMai(maKhuyenMai);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maKhuyenMai}")
    public ResponseEntity<KhuyenMaiDTO> getKhuyenMaiById(@PathVariable String maKhuyenMai) {
        Optional<KhuyenMaiEntity> khuyenMai = khuyenMaiService.getKhuyenMaiById(maKhuyenMai);
        return khuyenMai.map(entity -> ResponseEntity.ok(modelMapper.map(entity, KhuyenMaiDTO.class)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<KhuyenMaiDTO>> getAllKhuyenMais() {
        List<KhuyenMaiEntity> entities = khuyenMaiService.getAllKhuyenMais();
        List<KhuyenMaiDTO> dtos = entities.stream()
                .map(entity -> modelMapper.map(entity, KhuyenMaiDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/activate/{maKhuyenMai}")
    public ResponseEntity<Void> activateKhuyenMai(@PathVariable String maKhuyenMai) {
        khuyenMaiService.activateKhuyenMai(maKhuyenMai);
        return ResponseEntity.ok().build();
    }
}
