package com.webbandientu.server.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SanPhamResponseDTO {
    private String maSanPham;
    private String tenSanPham;
    private BigDecimal gia;
    private BigDecimal giaKhuyenMai;
    private Integer soLuong;
    private String maThuongHieu; // Chỉ lấy maThuongHieu thay vì toàn bộ ThuongHieuSanPhamEntity
    private String maDanhMuc;    // Chỉ lấy maDanhMuc thay vì toàn bộ DanhMucSanPhamEntity
    private String anhChinh;     // ✅ Thêm trường ảnh chính
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;
    private boolean daXoa;
    private LocalDateTime ngayXoa;
}
