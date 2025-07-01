package com.webbandientu.server.Service.Impl;


import com.webbandientu.server.Entity.ChiTietGioHangEntity;
import com.webbandientu.server.Entity.GioHangEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.ChiTietGioHangRepository;
import com.webbandientu.server.Repository.GioHangRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Service.GioHangService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GioHangServiceImpl implements GioHangService {

    private final GioHangRepository gioHangRepository;
    private final ChiTietGioHangRepository chiTietGioHangRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final SanPhamRepository sanPhamRepository;

    @Override
    public GioHangEntity getOrCreateCart(String maTaiKhoan) {
        TaiKhoanEntity taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

        return gioHangRepository.findByTaiKhoan(taiKhoan)
                .orElseGet(() -> {
                    GioHangEntity newCart = GioHangEntity.builder()
                            .taiKhoan(taiKhoan)
                            .build();
                    return gioHangRepository.save(newCart);
                });
    }

    @Override
    public List<ChiTietGioHangEntity> getCartDetails(String maTaiKhoan) {
        GioHangEntity gioHang = getOrCreateCart(maTaiKhoan);
        return chiTietGioHangRepository.findByGioHang(gioHang);
    }

    @Override
    @Transactional
    public void addProductToCart(String maTaiKhoan, String maSanPham, int soLuong) {
        GioHangEntity gioHang = getOrCreateCart(maTaiKhoan);
        SanPhamEntity sanPham = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        ChiTietGioHangEntity chiTiet = chiTietGioHangRepository.findByGioHangAndSanPham(gioHang, sanPham)
                .orElseGet(() -> ChiTietGioHangEntity.builder()
                        .gioHang(gioHang)
                        .sanPham(sanPham)
                        .soLuong(0)
                        .build()
                );

        chiTiet.setSoLuong(chiTiet.getSoLuong() + soLuong);
        chiTietGioHangRepository.save(chiTiet);
    }

    @Override
    @Transactional
    public void removeProductFromCart(String maTaiKhoan, String maSanPham) {
        GioHangEntity gioHang = getOrCreateCart(maTaiKhoan);
        SanPhamEntity sanPham = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        ChiTietGioHangEntity chiTiet = chiTietGioHangRepository.findByGioHangAndSanPham(gioHang, sanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không có trong giỏ"));

        chiTietGioHangRepository.delete(chiTiet);
    }

    @Override
    @Transactional
    public void updateProductQuantity(String maTaiKhoan, String maSanPham, int soLuong) {
        GioHangEntity gioHang = getOrCreateCart(maTaiKhoan);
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
    public void clearCart(String maTaiKhoan) {
        GioHangEntity gioHang = getOrCreateCart(maTaiKhoan);
        List<ChiTietGioHangEntity> chiTietList = chiTietGioHangRepository.findByGioHang(gioHang);
        chiTietGioHangRepository.deleteAll(chiTietList);
    }
}
