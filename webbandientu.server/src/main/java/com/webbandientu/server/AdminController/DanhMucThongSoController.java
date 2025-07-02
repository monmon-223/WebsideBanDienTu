package com.webbandientu.server.AdminController;

import com.webbandientu.server.Entity.DanhMucThongSoEntity;
import com.webbandientu.server.Service.DanhMucThongSoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/danh-muc-thong-so")
public class DanhMucThongSoController {

    @Autowired
    private DanhMucThongSoService danhMucThongSoService;

    @PostMapping
    public ResponseEntity<DanhMucThongSoEntity> createDanhMucThongSo(@RequestBody DanhMucThongSoEntity danhMucThongSo) {
        return ResponseEntity.ok(danhMucThongSoService.createDanhMucThongSo(danhMucThongSo));
    }

    @PutMapping("/{maDanhMucThongSo}")
    public ResponseEntity<DanhMucThongSoEntity> updateDanhMucThongSo(@PathVariable String maDanhMucThongSo, @RequestBody DanhMucThongSoEntity danhMucThongSo) {
        return ResponseEntity.ok(danhMucThongSoService.updateDanhMucThongSo(maDanhMucThongSo, danhMucThongSo));
    }

    @DeleteMapping("/{maDanhMucThongSo}")
    public ResponseEntity<Void> deleteDanhMucThongSo(@PathVariable String maDanhMucThongSo) {
        danhMucThongSoService.deleteDanhMucThongSo(maDanhMucThongSo);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{maDanhMucThongSo}")
    public ResponseEntity<DanhMucThongSoEntity> getDanhMucThongSoById(@PathVariable String maDanhMucThongSo) {
        Optional<DanhMucThongSoEntity> danhMucThongSo = danhMucThongSoService.getDanhMucThongSoById(maDanhMucThongSo);
        return danhMucThongSo.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<DanhMucThongSoEntity>> getAllDanhMucThongSos() {
        return ResponseEntity.ok(danhMucThongSoService.getAllDanhMucThongSos());
    }

    @PutMapping("/activate/{maDanhMucThongSo}")
    public ResponseEntity<Void> activateDanhMucThongSo(@PathVariable String maDanhMucThongSo) {
        danhMucThongSoService.activateDanhMucThongSo(maDanhMucThongSo);
        return ResponseEntity.ok().build();
    }
}
