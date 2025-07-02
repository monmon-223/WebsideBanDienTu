package com.webbandientu.server.Request;
import lombok.Data;

@Data
public class ThuongHieuSanPhamRequest {
    private String tenThuongHieu;
    private String quocGia;
    private Integer thoiHanBaoHanh;
}
