package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Entity.GioHangEntity;
import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.ChiTietGioHangRepository;
import com.webbandientu.server.Repository.GioHangRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Service.GioHangService;
import com.webbandientu.server.Service.MediaSanPhamService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GioHangServiceImpl implements GioHangService {

	@Autowired
    private GioHangRepository gioHangRepository;
	@Autowired
    private ChiTietGioHangRepository chiTietGioHangRepository;
	@Autowired
    private TaiKhoanRepository taiKhoanRepository;
	@Autowired
    private SanPhamRepository sanPhamRepository;
    @Autowired
    private MediaSanPhamService mediaSanPhamService;

    // private String getCurrentUserId() {
    //     String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    //     TaiKhoanEntity tk = taiKhoanRepository.findByEmailAndDaXoaFalse(email)
    //             .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
    //     return tk.getMaTaiKhoan();
    // }

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof TaiKhoanEntity taiKhoan) {
            return taiKhoan;
        } else if (principal instanceof String email) {
            return taiKhoanRepository.findByEmailAndDaXoaFalse(email)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với email: " + email));
        }
        throw new RuntimeException("Không xác định được tài khoản người dùng hiện tại");
    }


    @Override
    public GioHangEntity getOrCreateCart() {
        TaiKhoanEntity taiKhoan = getCurrentUser();

        return gioHangRepository.findByTaiKhoan(taiKhoan)
                .orElseGet(() -> {
                    GioHangEntity gioHang = new GioHangEntity();
                    gioHang.setTaiKhoan(taiKhoan);
                    // UUID sẽ được tự sinh trong @PrePersist nếu chưa có
                    return gioHangRepository.save(gioHang);
                });
    }


    @Override
    public List<ChiTietGioHangEntity> getCartDetails() {
        GioHangEntity gioHang = getOrCreateCart();
        List<ChiTietGioHangEntity> list = chiTietGioHangRepository.findByGioHang(gioHang);

        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getSanPham().getMaSanPham());
            if (mainImage != null) {
                sp.getSanPham().setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }

    @Override
    @Transactional
    public void addProductToCart(String maSanPham, int soLuong) {
        GioHangEntity gioHang = getOrCreateCart();
        SanPhamEntity sanPham = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        ChiTietGioHangEntity chiTiet = chiTietGioHangRepository.findByGioHangAndSanPham(gioHang, sanPham)
                .orElseGet(() -> {
                    ChiTietGioHangEntity newChiTiet = new ChiTietGioHangEntity();
                    newChiTiet.setGioHang(gioHang);
                    newChiTiet.setSanPham(sanPham);
                    newChiTiet.setSoLuong(0);
                    // UUID sẽ được sinh trong @PrePersist
                    return newChiTiet;
                });

        chiTiet.setSoLuong(chiTiet.getSoLuong() + soLuong);
        chiTietGioHangRepository.save(chiTiet);
    }


    @Override
    @Transactional
    public void removeProductFromCart(String maSanPham) {
        GioHangEntity gioHang = getOrCreateCart();
        SanPhamEntity sanPham = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        ChiTietGioHangEntity chiTiet = chiTietGioHangRepository.findByGioHangAndSanPham(gioHang, sanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không có trong giỏ"));

        chiTietGioHangRepository.delete(chiTiet);
    }

    @Override
    @Transactional
    public void updateProductQuantity(String maSanPham, int soLuong) {
        GioHangEntity gioHang = getOrCreateCart();
        SanPhamEntity sanPham = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        ChiTietGioHangEntity chiTiet = chiTietGioHangRepository.findByGioHangAndSanPham(gioHang, sanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không có trong giỏ"));

        if (soLuong <= 0) {
            chiTietGioHangRepository.delete(chiTiet);
        } else {
            chiTiet.setSoLuong(soLuong);
            chiTietGioHangRepository.save(chiTiet);
        }
    }

    @Override
    @Transactional
    public void clearCart() {
        GioHangEntity gioHang = getOrCreateCart();
        List<ChiTietGioHangEntity> chiTietList = chiTietGioHangRepository.findByGioHang(gioHang);
        chiTietGioHangRepository.deleteAll(chiTietList);
    }

    @Override
    public int getCartCount() {
        GioHangEntity gioHang = getOrCreateCart();
        List<ChiTietGioHangEntity> list = chiTietGioHangRepository.findByGioHang(gioHang);
        return list.size();
    }
}
