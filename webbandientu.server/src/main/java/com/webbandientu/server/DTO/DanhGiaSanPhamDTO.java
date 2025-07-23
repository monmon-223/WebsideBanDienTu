package com.webbandientu.server.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import com.webbandientu.server.Entity.DanhGiaSanPhamEntity;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DanhGiaSanPhamDTO {
	private String maDanhGia;
    private String maSanPham;
    private String maTaiKhoan;
    private String tenSanPham;
    private String hoTenNguoiDanhGia;
    private String emailNguoiDanhGia;
    private String avatarNguoiDanhGia;
    private short diemDanhGia;
    private String noiDung;
    private String reply;
    private LocalDateTime ngayTao;
    
    
	public String getMaSanPham() {
		return maSanPham;
	}
	public void setMaSanPham(String maSanPham) {
		this.maSanPham = maSanPham;
	}
	public String getMaTaiKhoan() {
		return maTaiKhoan;
	}
	public void setMaTaiKhoan(String maTaiKhoan) {
		this.maTaiKhoan = maTaiKhoan;
	}
	public String getMaDanhGia() {
		return maDanhGia;
	}
	public void setMaDanhGia(String maDanhGia) {
		this.maDanhGia = maDanhGia;
	}
	public String getTenSanPham() {
		return tenSanPham;
	}
	public void setTenSanPham(String tenSanPham) {
		this.tenSanPham = tenSanPham;
	}
	public String getHoTenNguoiDanhGia() {
		return hoTenNguoiDanhGia;
	}
	public void setHoTenNguoiDanhGia(String hoTenNguoiDanhGia) {
		this.hoTenNguoiDanhGia = hoTenNguoiDanhGia;
	}
	public short getDiemDanhGia() {
		return diemDanhGia;
	}
	public void setDiemDanhGia(short diemDanhGia) {
		this.diemDanhGia = diemDanhGia;
	}
	public String getNoiDung() {
		return noiDung;
	}
	public void setNoiDung(String noiDung) {
		this.noiDung = noiDung;
	}
	public String getReply() {
		return reply;
	}
	public void setReply(String reply) {
		this.reply = reply;
	}
	public LocalDateTime getNgayTao() {
		return ngayTao;
	}
	public void setNgayTao(LocalDateTime ngayTao) {
		this.ngayTao = ngayTao;
	}
    
	public static DanhGiaSanPhamDTO fromEntity(DanhGiaSanPhamEntity entity) {
        DanhGiaSanPhamDTO dto = new DanhGiaSanPhamDTO();
        dto.setMaDanhGia(entity.getMaDanhGia());
        dto.setMaTaiKhoan(entity.getNguoiTao().getMaTaiKhoan());
        dto.setTenSanPham(entity.getSanPham() != null ? entity.getSanPham().getTenSanPham() : null);
        dto.setEmailNguoiDanhGia(entity.getTaiKhoan() != null ? entity.getTaiKhoan().getEmail() : null);
        dto.setDiemDanhGia(entity.getDiemDanhGia());
        dto.setNoiDung(entity.getNoiDung());
        dto.setReply(entity.getReply());
        dto.setNgayTao(entity.getNgayTao());
        return dto;
    }
	
//	public static DanhGiaSanPhamDTO fromEntity(DanhGiaSanPhamEntity entity) {
//	    DanhGiaSanPhamDTO dto = new DanhGiaSanPhamDTO();
//	    dto.setMaDanhGia(entity.getMaDanhGia());
//	    dto.setMaTaiKhoan(entity.getNguoiTao().getMaTaiKhoan());
//	    dto.setTenSanPham(entity.getSanPham() != null ? entity.getSanPham().getTenSanPham() : null);
//
//	    // ✅ Lấy từ bảng ThongTinNguoiDung liên kết với TaiKhoan
//	    if (entity.getTaiKhoan() != null && entity.getTaiKhoan().getThongTinNguoiDung() != null) {
//	        dto.setHoTenNguoiDanhGia(entity.getTaiKhoan().getThongTinNguoiDung().getHoTen());
//	    } else {
//	        dto.setHoTenNguoiDanhGia("Ẩn danh");
//	    }
//	    
//	    dto.setEmailNguoiDanhGia(entity.getTaiKhoan() != null ? entity.getTaiKhoan().getEmail() : null);
//	    dto.setDiemDanhGia(entity.getDiemDanhGia());
//	    dto.setNoiDung(entity.getNoiDung());
//	    dto.setReply(entity.getReply());
//	    dto.setNgayTao(entity.getNgayTao());
//
//	    return dto;
//	}

}
