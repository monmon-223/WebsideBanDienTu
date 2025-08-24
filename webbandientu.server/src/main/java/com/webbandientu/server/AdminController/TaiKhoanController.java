package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.TaiKhoanDTO;
import com.webbandientu.server.DTO.ThongTinNguoiDungDTO;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Service.TaiKhoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/taikhoan")
public class TaiKhoanController {

    @Autowired
    private TaiKhoanService taiKhoanService;

    @GetMapping
    public List<TaiKhoanDTO> getAll() {
        return taiKhoanService.getAll();
    }
    
    
 // TaiKhoanController.java (bổ sung)
    @GetMapping("/new-today")
    public ResponseEntity<?> getNewUsersToday() {
        long count = taiKhoanService.countNewUsersToday();
        List<TaiKhoanDTO> users = taiKhoanService.getNewUsersToday();

        return ResponseEntity.ok(new java.util.HashMap<String, Object>() {{
            put("count", count);
            put("users", users);
        }});
    }


    @GetMapping("/{id}")
    public ResponseEntity<TaiKhoanDTO> getById(@PathVariable String id) {
        return taiKhoanService.getById(id)
                .map(taiKhoanService::convertToDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(null));
    }

    @PostMapping
    public TaiKhoanEntity create(@RequestBody TaiKhoanEntity tk) {
        return taiKhoanService.save(tk);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaiKhoanDTO> update(@PathVariable String id, @RequestBody TaiKhoanEntity taiKhoan) {
        TaiKhoanEntity updatedTaiKhoan = taiKhoanService.updateTaiKhoan(id, taiKhoan);
        return ResponseEntity.ok(taiKhoanService.convertToDTO(updatedTaiKhoan));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        taiKhoanService.delete(id);
    }

    @GetMapping("/{id}/thongtin")
    public ResponseEntity<ThongTinNguoiDungDTO> getThongTinByTaiKhoanId(@PathVariable String id) {
        // Lấy TaiKhoanEntity dựa trên maTaiKhoan
        TaiKhoanEntity tk = taiKhoanService.getById(id).orElse(null);
        if (tk == null) {
            return ResponseEntity.ok(null); // Trả về null nếu không tìm thấy tài khoản
        }

        // Lấy thông tin người dùng
        ThongTinNguoiDungEntity info = taiKhoanService.getThongTinByTaiKhoanId(id).orElse(null);

        // Tạo DTO và ánh xạ thủ công
        ThongTinNguoiDungDTO dto = new ThongTinNguoiDungDTO();
        dto.setEmail(tk.getEmail());

        if (info != null) {
            dto.setMaThongTin(info.getMaThongTin());
            dto.setHoTen(info.getHoTen());
            dto.setDienThoai(info.getDienThoai());
            dto.setGioiTinh(info.getGioiTinh());
            dto.setNgaySinh(info.getNgaySinh() != null ? info.getNgaySinh().toString() : null);
            dto.setAnhDaiDien(info.getAnhDaiDien());
        }

        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}/thongtin")
    public ResponseEntity<ThongTinNguoiDungEntity> updateThongTin(
            @PathVariable String id,
            @RequestBody ThongTinNguoiDungEntity thongTin) {
        ThongTinNguoiDungEntity updatedThongTin = taiKhoanService.updateThongTin(id, thongTin);
        return ResponseEntity.ok(updatedThongTin);
    }

    @PostMapping("/{id}/avatar")
    public ResponseEntity<String> uploadAvatar(
            @PathVariable String id,
            @RequestParam("file") MultipartFile file) {
        String publicPath = taiKhoanService.uploadAvatar(file, id);
        return ResponseEntity.ok(publicPath);
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<Void> activateAccount(@PathVariable String id) {
        taiKhoanService.activateAccount(id);
        return ResponseEntity.ok().build();
    }
}