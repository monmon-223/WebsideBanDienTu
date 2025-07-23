package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.DanhGiaSanPhamDTO;
import com.webbandientu.server.Entity.DanhGiaSanPhamEntity;
import com.webbandientu.server.Repository.DanhGiaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/danh-gia")
public class DanhGiaController {

    @Autowired
    private DanhGiaRepository danhGiaRepo;

    // ✅ Xóa đánh giá
    @DeleteMapping("/{maDanhGia}")
    public ResponseEntity<Void> deleteDanhGia(@PathVariable String maDanhGia) {
        danhGiaRepo.deleteById(maDanhGia);
        return ResponseEntity.ok().build();
    }

    @GetMapping("")
    public ResponseEntity<List<DanhGiaSanPhamDTO>> getAll() {
        List<DanhGiaSanPhamDTO> list = danhGiaRepo.findAll().stream()
                .map(DanhGiaSanPhamDTO::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(list);
    }


    // ✅ Phản hồi đánh giá
    @PutMapping("/{maDanhGia}/reply")
    public ResponseEntity<?> replyToReview(@PathVariable String maDanhGia, @RequestBody Map<String, String> body) {
        Optional<DanhGiaSanPhamEntity> optional = danhGiaRepo.findById(maDanhGia);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        DanhGiaSanPhamEntity danhGia = optional.get();
        String reply = body.get("reply");
        if (reply != null && !reply.trim().isEmpty()) {
            danhGia.setReply(reply);
            danhGia.setNgayCapNhat(LocalDateTime.now());
            danhGiaRepo.save(danhGia);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().body("Reply không được để trống");
    }
}
