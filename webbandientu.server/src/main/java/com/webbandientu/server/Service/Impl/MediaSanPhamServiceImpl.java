package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.NhomMediaSanPhamEntity;
import com.webbandientu.server.Entity.NoiDungChiTietEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinSanPhamEntity;
import com.webbandientu.server.Repository.MediaSanPhamRepository;
import com.webbandientu.server.Repository.NoiDungChiTietRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Service.MediaSanPhamService;
import com.webbandientu.server.Service.NhomMediaSanPhamService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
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
public class MediaSanPhamServiceImpl implements MediaSanPhamService {

    private static final Logger logger = LoggerFactory.getLogger(MediaSanPhamServiceImpl.class);

    private static final String CLIENT_UPLOAD_DIR = "webbandientu.client/public/uploads/spimg/";

    @Autowired
    private MediaSanPhamRepository mediaSanPhamRepository;

    @Autowired
    private NhomMediaSanPhamService nhomMediaSanPhamService;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private NoiDungChiTietRepository noiDungChiTietRepository;

    @Override
    public void save(MediaSanPhamEntity media) {
        mediaSanPhamRepository.save(media);
    }

    @Override
    public List<MediaSanPhamEntity> getBySanPhamId(String maSanPham) {
        return mediaSanPhamRepository.findAll().stream()
                .filter(m -> !m.isDaXoa() && m.getSanPham() != null && m.getSanPham().getMaSanPham().equals(maSanPham))
                .collect(Collectors.toList());
    }

    @Override
    public void delete(String mediaId) {
        mediaSanPhamRepository.deleteById(mediaId);
    }

    @Override
    public MediaSanPhamEntity getMainImageBySanPhamId(String maSanPham) {
        return mediaSanPhamRepository.findAll().stream()
                .filter(m -> !m.isDaXoa() && m.isLaChinh()
                        && m.getSanPham() != null
                        && m.getSanPham().getMaSanPham().equals(maSanPham))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<MediaSanPhamEntity> getMediaByNhomMediaId(String maNhomMedia) {
        return mediaSanPhamRepository.findByNhomMedia_MaNhomMedia(maNhomMedia);
    }

    @Override
    @Transactional
    public MediaSanPhamEntity uploadMedia(MultipartFile file, String maSanPham, String maNoiDung) throws IOException {
        if (file.isEmpty()) throw new IOException("File is empty");

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path uploadPath = Paths.get(System.getProperty("user.dir"), CLIENT_UPLOAD_DIR);
        Files.createDirectories(uploadPath);
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, file.getBytes());

        String publicPath = "/uploads/spimg/" + fileName;

        Optional<SanPhamEntity> sanPhamOpt = sanPhamRepository.findById(maSanPham);
        if (sanPhamOpt.isPresent()) {
            SanPhamEntity sanPham = sanPhamOpt.get();
            NhomMediaSanPhamEntity nhomMedia = nhomMediaSanPhamService.findOrCreateNhomMedia(sanPham);

            MediaSanPhamEntity media = new MediaSanPhamEntity();
            media.setSanPham(sanPham);
            media.setTenMedia(file.getOriginalFilename());
            media.setDuongDan(publicPath);
            media.setLaChinh(true);
            media.setNhomMedia(nhomMedia);
            media.setNgayTao(LocalDateTime.now());

            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) media.setNguoiTao(currentUser);

            media = createMedia(media);
            nhomMediaSanPhamService.updateNhomMediaDescription(nhomMedia);

            return media;
        }

        throw new RuntimeException("SanPham not found");
    }

    @Override
    @Transactional
    public MediaSanPhamEntity updateMedia(String maMedia, MultipartFile file, MediaSanPhamEntity media) throws IOException {
        MediaSanPhamEntity existing = mediaSanPhamRepository.findById(maMedia)
                .orElseThrow(() -> new RuntimeException("Media không tồn tại"));

        if (file != null && !file.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get(System.getProperty("user.dir"), CLIENT_UPLOAD_DIR);
            Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(fileName);
            Files.write(filePath, file.getBytes());

            existing.setDuongDan("/uploads/spimg/" + fileName);
            existing.setTenMedia(file.getOriginalFilename());
        }

        existing.setLaChinh(media.isLaChinh());
        existing.setNgayCapNhat(LocalDateTime.now());

        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) existing.setNguoiCapNhat(currentUser);

        return mediaSanPhamRepository.save(existing);
    }

    @Override
    @Transactional
    public MediaSanPhamEntity createMedia(MediaSanPhamEntity media) {
        media.setDaXoa(false);
        media.setNgayTao(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) media.setNguoiTao(currentUser);
        return mediaSanPhamRepository.save(media);
    }

    @Override
    public Optional<MediaSanPhamEntity> getMediaById(String maMedia) {
        return mediaSanPhamRepository.findById(maMedia);
    }

    @Override
    @Transactional
    public void deleteMedia(String maMedia) {
        MediaSanPhamEntity existing = mediaSanPhamRepository.findById(maMedia)
                .orElseThrow(() -> new RuntimeException("Media không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());

        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) existing.setNguoiXoa(currentUser);

        mediaSanPhamRepository.save(existing);
    }

    @Override
    @Transactional
    public MediaSanPhamEntity activateMedia(String maMedia) {
        MediaSanPhamEntity existing = mediaSanPhamRepository.findById(maMedia)
                .orElseThrow(() -> new RuntimeException("Media không tồn tại"));

        if (!existing.isDaXoa()) return existing;

        existing.setDaXoa(false);
        existing.setNgayCapNhat(LocalDateTime.now());

        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) existing.setNguoiCapNhat(currentUser);

        return mediaSanPhamRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaSanPhamEntity> getMediaByNoiDungId(String maNoiDung) {
        Optional<NoiDungChiTietEntity> noiDungOpt = noiDungChiTietRepository.findById(maNoiDung);
        if (noiDungOpt.isPresent()) {
            NoiDungChiTietEntity noiDung = noiDungOpt.get();
            ThongTinSanPhamEntity thongTin = noiDung.getThongTinSanPham();
            if (thongTin != null && thongTin.getSanPham() != null) {
                SanPhamEntity sanPham = thongTin.getSanPham();
                NhomMediaSanPhamEntity nhomMedia = nhomMediaSanPhamService.findOrCreateNhomMedia(sanPham);
                return mediaSanPhamRepository.findByNhomMedia_MaNhomMedia(nhomMedia.getMaNhomMedia())
                        .stream().filter(m -> !m.isDaXoa()).collect(Collectors.toList());
            }
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaSanPhamEntity> getMediaBySanPhamId(String maSanPham) {
        Optional<SanPhamEntity> sanPhamOpt = sanPhamRepository.findById(maSanPham);
        if (sanPhamOpt.isPresent()) {
            SanPhamEntity sanPham = sanPhamOpt.get();
            NhomMediaSanPhamEntity nhomMedia = nhomMediaSanPhamService.findOrCreateNhomMedia(sanPham);
            return mediaSanPhamRepository.findByNhomMedia_MaNhomMedia(nhomMedia.getMaNhomMedia())
                    .stream().filter(m -> !m.isDaXoa()).collect(Collectors.toList());
        }
        return List.of();
    }

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
}
