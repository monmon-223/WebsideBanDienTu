package com.webbandientu.server.Service.Impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Repository.MediaSanPhamRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.ThongTinNguoiDungRepository;
import com.webbandientu.server.Service.MediaSanPhamService;
import com.webbandientu.server.Service.SanPhamService;
import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThuongHieuSanPhamEntity;
import com.webbandientu.server.Repository.DanhMucSanPhamRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.ThuongHieuSanPhamRepository;
import com.webbandientu.server.Service.SanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SanPhamServiceImpl implements SanPhamService {

    @Autowired
    private SanPhamRepository sanPhamRepository;
    
    @Autowired
    private MediaSanPhamService mediaSanPhamService;

    @Override
    public List<SanPhamEntity> getAll() {
        List<SanPhamEntity> list = sanPhamRepository.findAll()
                .stream()
                .filter(sp -> !sp.isDaXoa())
                .toList();

        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) {
                sp.setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }

    @Override
    public List<SanPhamEntity> getByDanhMuc(String maDanhMuc) {
        List<SanPhamEntity> list = sanPhamRepository.findAll()
                .stream()
                .filter(sp -> !sp.isDaXoa() && sp.getDanhMuc() != null && sp.getDanhMuc().getMaDanhMuc().equals(maDanhMuc))
                .toList();

        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) {
                sp.setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }

    @Override
    public List<SanPhamEntity> getNewest(int limit) {
        List<SanPhamEntity> list = sanPhamRepository.findAll()
                .stream()
                .filter(sp -> !sp.isDaXoa())
                .sorted((a, b) -> b.getNgayTao().compareTo(a.getNgayTao()))
                .limit(limit)
                .toList();

        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) {
                sp.setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }
    
    

    @Autowired
    private ThuongHieuSanPhamRepository thuongHieuRepository;

    @Autowired
    private DanhMucSanPhamRepository danhMucRepository;

    @Override
    public SanPhamEntity createSanPham(SanPhamEntity sanPham) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            sanPham.setNguoiTao(currentUser);
        }
        // Xử lý ThuongHieu
        if (sanPham.getThuongHieu() != null && sanPham.getThuongHieu().getMaThuongHieu() != null) {
            ThuongHieuSanPhamEntity thuongHieu = thuongHieuRepository.findById(sanPham.getThuongHieu().getMaThuongHieu())
                    .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại: " + sanPham.getThuongHieu().getMaThuongHieu()));
            sanPham.setThuongHieu(thuongHieu);
        } else {
            sanPham.setThuongHieu(null); // Đảm bảo không null pointer
        }
        // Xử lý DanhMuc
        if (sanPham.getDanhMuc() != null && sanPham.getDanhMuc().getMaDanhMuc() != null) {
            DanhMucSanPhamEntity danhMuc = danhMucRepository.findById(sanPham.getDanhMuc().getMaDanhMuc())
                    .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại: " + sanPham.getDanhMuc().getMaDanhMuc()));
            sanPham.setDanhMuc(danhMuc);
        } else {
            sanPham.setDanhMuc(null); // Đảm bảo không null pointer
        }
        sanPham.setNgayTao(LocalDateTime.now());
        sanPham.setDaXoa(false);
        SanPhamEntity savedSanPham = sanPhamRepository.save(sanPham);
        System.out.println("Saved SanPham: " + savedSanPham); // Log để debug
        return savedSanPham;
    }

    @Override
    public SanPhamEntity updateSanPham(String maSanPham, SanPhamEntity sanPham) {
        SanPhamEntity existing = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        existing.setTenSanPham(sanPham.getTenSanPham());
        existing.setGia(sanPham.getGia());
        existing.setGiaKhuyenMai(sanPham.getGiaKhuyenMai());
        existing.setSoLuong(sanPham.getSoLuong());
        // Cập nhật ThuongHieu
        if (sanPham.getThuongHieu() != null && sanPham.getThuongHieu().getMaThuongHieu() != null) {
            ThuongHieuSanPhamEntity thuongHieu = thuongHieuRepository.findById(sanPham.getThuongHieu().getMaThuongHieu())
                    .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại: " + sanPham.getThuongHieu().getMaThuongHieu()));
            existing.setThuongHieu(thuongHieu);
        }
        // Cập nhật DanhMuc
        if (sanPham.getDanhMuc() != null && sanPham.getDanhMuc().getMaDanhMuc() != null) {
            DanhMucSanPhamEntity danhMuc = danhMucRepository.findById(sanPham.getDanhMuc().getMaDanhMuc())
                    .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại: " + sanPham.getDanhMuc().getMaDanhMuc()));
            existing.setDanhMuc(danhMuc);
        }
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        SanPhamEntity updatedSanPham = sanPhamRepository.save(existing);
        System.out.println("Updated SanPham: " + updatedSanPham); // Log để debug
        return updatedSanPham;
    }

    @Override
    public void deleteSanPham(String maSanPham) {
        SanPhamEntity existing = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        sanPhamRepository.save(existing);
    }

    @Override
    public Optional<SanPhamEntity> getSanPhamById(String maSanPham) {
        return sanPhamRepository.findById(maSanPham);
    }

    @Override
    public List<SanPhamEntity> getAllSanPhams() {
        return sanPhamRepository.findAll();
    }

    @Override
    public void activateSanPham(String maSanPham) {
        SanPhamEntity existing = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            sanPhamRepository.save(existing);
        }
    }

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
}
