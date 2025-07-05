package com.webbandientu.server.AdminController;


import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Service.TaiKhoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/taikhoan")
public class TaiKhoanController {

    @Autowired
    private TaiKhoanService taiKhoanService;

    @GetMapping
    public List<TaiKhoanEntity> getAll() {
        return taiKhoanService.getAll();
    }

    @GetMapping("/{id}")
    public TaiKhoanEntity getById(@PathVariable String id) {
        return taiKhoanService.getById(id).orElse(null);
    }

    @PostMapping
    public TaiKhoanEntity create(@RequestBody TaiKhoanEntity tk) {
        return taiKhoanService.save(tk);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        taiKhoanService.delete(id);
    }
}
