package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.DTO.BannerQuangCaoRequestDTO;
import com.webbandientu.server.DTO.BannerQuangCaoResponseDTO;
import com.webbandientu.server.Entity.BannerQuangCaoEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Repository.BannerQuangCaoRepository;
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

    private static final String UPLOAD_DIR = "C:/Users/My Lenovo/git/WebBanDienTu/webbandientu.server/src/main/resources/static/uploads/img/";

    @Override
    @Transactional
    public BannerQuangCaoResponseDTO createBanner(BannerQuangCaoRequestDTO bannerDTO, MultipartFile image) throws IOException {
        if (bannerDTO.getNgayBatDau().isAfter(bannerDTO.getNgayKetThuc())) {
            throw new IllegalArgumentException("Ngày bắt đầu phải trước ngày kết thúc.");
        }

        BannerQuangCaoEntity banner = convertToEntity(bannerDTO);
        if (image != null && !image.isEmpty()) {
            String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, image.getBytes());
            banner.setDuongDanHinhAnh("/uploads/" + fileName);
        } else {
            throw new IllegalArgumentException("Hình ảnh không được để trống.");
        }

        BannerQuangCaoEntity savedBanner = bannerQuangCaoRepository.save(banner);
        return convertToResponseDTO(savedBanner);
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
            String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, image.getBytes());
            existing.setDuongDanHinhAnh("/uploads/" + fileName);
        }

        BannerQuangCaoEntity updatedBanner = bannerQuangCaoRepository.save(existing);
        return convertToResponseDTO(updatedBanner);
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
    public BannerQuangCaoEntity convertToEntity(BannerQuangCaoRequestDTO dto) {
        BannerQuangCaoEntity banner = new BannerQuangCaoEntity();
        banner.setTenBanner(dto.getTenBanner());
        banner.setDuongDanHinhAnh(dto.getDuongDanHinhAnh());
        SanPhamEntity sanPham = new SanPhamEntity();
        sanPham.setMaSanPham(dto.getSanPhamId());
        banner.setSanPham(sanPham);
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