package com.webbandientu.server.AdminController;

import com.webbandientu.server.Entity.ThuongHieuSanPhamEntity;
import com.webbandientu.server.Service.ThuongHieuSanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/thuong-hieu")
public class ThuongHieuSanPhamController {

    @Autowired
    private ThuongHieuSanPhamService thuongHieuService;

    @PostMapping
    public ResponseEntity<ThuongHieuSanPhamEntity> createThuongHieu(@RequestBody ThuongHieuSanPhamEntity thuongHieu) {
        return ResponseEntity.ok(thuongHieuService.createThuongHieu(thuongHieu));
    }

    @PutMapping("/{maThuongHieu}")
    public ResponseEntity<ThuongHieuSanPhamEntity> updateThuongHieu(@PathVariable String maThuongHieu, @RequestBody ThuongHieuSanPhamEntity thuongHieu) {
        return ResponseEntity.ok(thuongHieuService.updateThuongHieu(maThuongHieu, thuongHieu));
    }

    @DeleteMapping("/{maThuongHieu}")
    public ResponseEntity<Void> deleteThuongHieu(@PathVariable String maThuongHieu) {
        thuongHieuService.deleteThuongHieu(maThuongHieu);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maThuongHieu}")
    public ResponseEntity<ThuongHieuSanPhamEntity> getThuongHieuById(@PathVariable String maThuongHieu) {
        Optional<ThuongHieuSanPhamEntity> thuongHieu = thuongHieuService.getThuongHieuById(maThuongHieu);
        return thuongHieu.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ThuongHieuSanPhamEntity>> getAllThuongHieus() {
        return ResponseEntity.ok(thuongHieuService.getAllThuongHieus());
    }

    @PutMapping("/activate/{maThuongHieu}")
    public ResponseEntity<Void> activateThuongHieu(@PathVariable String maThuongHieu) {
        thuongHieuService.activateThuongHieu(maThuongHieu);
        return ResponseEntity.ok().build();
    }
}