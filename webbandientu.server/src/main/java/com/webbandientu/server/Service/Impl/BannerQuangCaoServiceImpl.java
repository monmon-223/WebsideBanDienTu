package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.DTO.BannerQuangCaoRequestDTO;
import com.webbandientu.server.DTO.BannerQuangCaoResponseDTO;
import com.webbandientu.server.Entity.BannerQuangCaoEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Repository.BannerQuangCaoRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Service.BannerQuangCaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BannerQuangCaoServiceImpl implements BannerQuangCaoService {

    @Autowired
    private BannerQuangCaoRepository bannerQuangCaoRepository;

    

    @Override
    @Transactional
    public BannerQuangCaoResponseDTO createBanner(BannerQuangCaoRequestDTO bannerDTO, MultipartFile image) throws IOException {
        if (bannerDTO.getNgayBatDau().isAfter(bannerDTO.getNgayKetThuc())) {
            throw new IllegalArgumentException("Ngày bắt đầu phải trước ngày kết thúc.");
        }

        BannerQuangCaoEntity banner = convertToEntity(bannerDTO);
        if (image != null && !image.isEmpty()) {
            // Tạo tên file duy nhất
            String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();

            // Tạo thư mục uploads/img/banner/
            String uploadPath = System.getProperty("user.dir") + "/uploads/img/banner/";
            java.io.File uploadDir = new java.io.File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            // Ghi file
            java.io.File destination = new java.io.File(uploadPath + fileName);
            image.transferTo(destination);

            // Đường dẫn public FE
            String publicPath = "uploads/img/banner/" + fileName;
            banner.setDuongDanHinhAnh(publicPath);
        } else {
            throw new IllegalArgumentException("Hình ảnh không được để trống.");
        }

        BannerQuangCaoEntity savedBanner = bannerQuangCaoRepository.save(banner);
        return convertToResponseDTO(savedBanner);
    }

    @Override
    @Transactional
    public BannerQuangCaoResponseDTO updateBanner(String maBanner, BannerQuangCaoRequestDTO bannerDTO, MultipartFile image) throws IOException {
        BannerQuangCaoEntity existing = bannerQuangCaoRepository.findById(maBanner)
                .orElseThrow(() -> new RuntimeException("Banner không tồn tại"));
        if (bannerDTO.getNgayBatDau().isAfter(bannerDTO.getNgayKetThuc())) {
            throw new IllegalArgumentException("Ngày bắt đầu phải trước ngày kết thúc.");
        }

        existing.setTenBanner(bannerDTO.getTenBanner());
        existing.setLienKet(bannerDTO.getLienKet());
        existing.setThuTu(bannerDTO.getThuTu());
        existing.setNgayBatDau(bannerDTO.getNgayBatDau());
        existing.setNgayKetThuc(bannerDTO.getNgayKetThuc());
        existing.setLaHoatDong(bannerDTO.isLaHoatDong());

        if (image != null && !image.isEmpty()) {
            // Tạo tên file duy nhất
            String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();

            // Tạo thư mục uploads/img/banner/
            String uploadPath = System.getProperty("user.dir") + "/uploads/img/banner/";
            java.io.File uploadDir = new java.io.File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            // Ghi file
            java.io.File destination = new java.io.File(uploadPath + fileName);
            image.transferTo(destination);

            // Đường dẫn public FE
            String publicPath = "uploads/img/banner/" + fileName;
            existing.setDuongDanHinhAnh(publicPath);
        }

        BannerQuangCaoEntity updatedBanner = bannerQuangCaoRepository.save(existing);
        return convertToResponseDTO(updatedBanner);
    }


    @Override
    @Transactional(readOnly = true)
    public Optional<BannerQuangCaoResponseDTO> getBannerById(String maBanner) {
        return bannerQuangCaoRepository.findById(maBanner)
                .map(this::convertToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BannerQuangCaoResponseDTO> getAllBanners() {
        return bannerQuangCaoRepository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

  

    @Override
    @Transactional
    public void deleteBanner(String maBanner) {
        BannerQuangCaoEntity existing = bannerQuangCaoRepository.findById(maBanner)
                .orElseThrow(() -> new RuntimeException("Banner không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        bannerQuangCaoRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BannerQuangCaoResponseDTO> getActiveBanners(LocalDateTime now) {
        return bannerQuangCaoRepository.findByLaHoatDongAndNgayKetThucAfter(true, now).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BannerQuangCaoResponseDTO activateBanner(String maBanner) {
        BannerQuangCaoEntity existing = bannerQuangCaoRepository.findById(maBanner)
                .orElseThrow(() -> new RuntimeException("Banner không tồn tại"));
        if (!existing.isDaXoa()) {
            throw new IllegalStateException("Banner đã được kích hoạt.");
        }
        existing.setDaXoa(false);
        existing.setNgayXoa(null);
        BannerQuangCaoEntity updatedBanner = bannerQuangCaoRepository.save(existing);
        return convertToResponseDTO(updatedBanner);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BannerQuangCaoResponseDTO> getBannersForClient(LocalDateTime now) {
        return bannerQuangCaoRepository
                .findByLaHoatDongTrueAndDaXoaFalseAndNgayKetThucAfter(now)
                .stream()
                .filter(banner -> banner.getNgayBatDau() != null && !banner.getNgayBatDau().isAfter(now)) // ✅ ngày bắt đầu <= now
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }


    @Autowired
    private SanPhamRepository sanPhamRepository;


    @Override
    public BannerQuangCaoEntity convertToEntity(BannerQuangCaoRequestDTO dto) {
        BannerQuangCaoEntity banner = new BannerQuangCaoEntity();
        banner.setTenBanner(dto.getTenBanner());
        banner.setDuongDanHinhAnh(dto.getDuongDanHinhAnh());
        // ✅ Nếu có ID sản phẩm thì gán, không thì bỏ qua
        if (dto.getSanPhamId() != null && !dto.getSanPhamId().isBlank()) {
            SanPhamEntity sanPham = sanPhamRepository.findById(dto.getSanPhamId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + dto.getSanPhamId()));
            banner.setSanPham(sanPham);
        } else {
            banner.setSanPham(null);
        }

        banner.setLienKet(dto.getLienKet());
        banner.setThuTu(dto.getThuTu());
        banner.setNgayBatDau(dto.getNgayBatDau());
        banner.setNgayKetThuc(dto.getNgayKetThuc());
        banner.setLaHoatDong(dto.isLaHoatDong());
        return banner;
    }

    @Override
    public BannerQuangCaoResponseDTO convertToResponseDTO(BannerQuangCaoEntity entity) {
        BannerQuangCaoResponseDTO dto = new BannerQuangCaoResponseDTO();
        dto.setMaBanner(entity.getMaBanner());
        dto.setTenBanner(entity.getTenBanner());
        dto.setDuongDanHinhAnh(entity.getDuongDanHinhAnh());
        dto.setSanPhamId(entity.getSanPham() != null ? entity.getSanPham().getMaSanPham() : null);
        dto.setLienKet(entity.getLienKet());
        dto.setThuTu(entity.getThuTu());
        dto.setNgayBatDau(entity.getNgayBatDau());
        dto.setNgayKetThuc(entity.getNgayKetThuc());
        dto.setLaHoatDong(entity.isLaHoatDong());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        return dto;
    }
}