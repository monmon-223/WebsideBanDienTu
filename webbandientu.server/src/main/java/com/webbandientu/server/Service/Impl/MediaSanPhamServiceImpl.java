package com.webbandientu.server.Service.Impl;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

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

@Service
public class MediaSanPhamServiceImpl implements MediaSanPhamService {

    @Autowired
    private MediaSanPhamRepository mediaSanPhamRepository;

    @Override
    public void save(MediaSanPhamEntity media) {
        mediaSanPhamRepository.save(media);
    }

    @Override
    public List<MediaSanPhamEntity> getBySanPhamId(String maSanPham) {
        return mediaSanPhamRepository.findAll()
                .stream()
                .filter(m -> !m.isDaXoa() && m.getSanPham() != null && m.getSanPham().getMaSanPham().equals(maSanPham))
                .toList();
    }

    @Override
    public void delete(String mediaId) {
        mediaSanPhamRepository.deleteById(mediaId);
    }
    
    @Override
    public MediaSanPhamEntity getMainImageBySanPhamId(String maSanPham) {
        return mediaSanPhamRepository.findAll()
                .stream()
                .filter(m -> !m.isDaXoa() && m.isLaChinh() && m.getSanPham() != null && m.getSanPham().getMaSanPham().equals(maSanPham))
                .findFirst()
                .orElse(null);
    }


    private static final Logger logger = LoggerFactory.getLogger(MediaSanPhamServiceImpl.class);

    

    @Autowired
    private NhomMediaSanPhamService nhomMediaSanPhamService;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private NoiDungChiTietRepository noiDungChiTietRepository;

    
  
    @Override
    public List<MediaSanPhamEntity> getMediaByNhomMediaId(String maNhomMedia) {
        return mediaSanPhamRepository.findByNhomMedia_MaNhomMedia(maNhomMedia);
    }
    

    @Override
    @Transactional
    public MediaSanPhamEntity uploadMedia(MultipartFile file, String maSanPham, String maNoiDung) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("File is empty");
        }

        // Tạo tên file duy nhất
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

        // Ghi vào thư mục uploads/img/sanpham (trong root của project)
        String uploadPath = System.getProperty("user.dir") + "/uploads/img/sanpham/";
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        File destination = new File(uploadPath + fileName);
        file.transferTo(destination);

        // Đường dẫn public để lưu DB và FE sử dụng
        String publicPath = "uploads/img/sanpham/" + fileName;

        if (maNoiDung != null) {
            Optional<NoiDungChiTietEntity> noiDungOpt = noiDungChiTietRepository.findById(maNoiDung);
            if (noiDungOpt.isPresent()) {
                NoiDungChiTietEntity noiDung = noiDungOpt.get();
                SanPhamEntity sanPham = noiDung.getThongTinSanPham().getSanPham();
                if (sanPham != null) {
                    NhomMediaSanPhamEntity nhomMedia = nhomMediaSanPhamService.findOrCreateNhomMedia(sanPham);
                    MediaSanPhamEntity media = new MediaSanPhamEntity();
                    media.setSanPham(sanPham);
                    media.setTenMedia(file.getOriginalFilename());
                    media.setDuongDan(publicPath);
                    media.setLaChinh(false);
                    media.setNhomMedia(nhomMedia);

                    TaiKhoanEntity currentUser = getCurrentUser();
                    if (currentUser != null) {
                        media.setNguoiTao(currentUser);
                    }
                    media.setNgayTao(LocalDateTime.now());
                    media = createMedia(media);
                    noiDung.setMedia(media);
                    noiDungChiTietRepository.save(noiDung);
                    nhomMediaSanPhamService.updateNhomMediaDescription(nhomMedia);
                    return media;
                }
            }
            throw new RuntimeException("Nội dung chi tiết không tồn tại");
        } else {
            Optional<SanPhamEntity> sanPhamOpt = sanPhamRepository.findById(maSanPham);
            if (sanPhamOpt.isPresent()) {
                SanPhamEntity sanPham = sanPhamOpt.get();
                NhomMediaSanPhamEntity nhomMedia = nhomMediaSanPhamService.findOrCreateNhomMedia(sanPham);
                MediaSanPhamEntity media = new MediaSanPhamEntity();
                media.setSanPham(sanPham);
                media.setTenMedia(file.getOriginalFilename());
                media.setDuongDan(publicPath);  
                media.setNhomMedia(nhomMedia);

                TaiKhoanEntity currentUser = getCurrentUser();
                if (currentUser != null) {
                    media.setNguoiTao(currentUser);
                }
                media.setNgayTao(LocalDateTime.now());
                media = createMedia(media);
                nhomMediaSanPhamService.updateNhomMediaDescription(nhomMedia);
                return media;
            }
        }
        throw new RuntimeException("SanPham or NoiDungChiTiet not found");
    }


    @Override
    @Transactional
    public MediaSanPhamEntity createMedia(MediaSanPhamEntity media) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            media.setNguoiTao(currentUser);
        }
        media.setNgayTao(LocalDateTime.now());
        media.setDaXoa(false);
        return mediaSanPhamRepository.save(media);
    }

    @Override
    public Optional<MediaSanPhamEntity> getMediaById(String maMedia) {
        return mediaSanPhamRepository.findById(maMedia);
    }

    @Override
    @Transactional
    public MediaSanPhamEntity updateMedia(String maMedia, MultipartFile file, MediaSanPhamEntity media) throws IOException {
        MediaSanPhamEntity existing = mediaSanPhamRepository.findById(maMedia)
                .orElseThrow(() -> new RuntimeException("Media không tồn tại"));

        if (file != null && !file.isEmpty()) {
            // Tạo tên file duy nhất
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();

            // Tạo thư mục uploads/img/sanpham/ (ngoài root)
            String uploadPath = System.getProperty("user.dir") + "/uploads/img/sanpham/";
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            // Ghi file
            File destination = new File(uploadPath + fileName);
            file.transferTo(destination);

            // Đường dẫn public
            String publicPath = "uploads/img/sanpham/" + fileName;
            existing.setDuongDan(publicPath);
            existing.setTenMedia(file.getOriginalFilename()); // Cập nhật tên file mới
        }

        existing.setLaChinh(media.isLaChinh());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return mediaSanPhamRepository.save(existing);
    }


    @Override
    @Transactional
    public void deleteMedia(String maMedia) {
        MediaSanPhamEntity existing = mediaSanPhamRepository.findById(maMedia)
                .orElseThrow(() -> new RuntimeException("Media không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        mediaSanPhamRepository.save(existing);
    }

    @Override
    @Transactional
    public MediaSanPhamEntity activateMedia(String maMedia) {
        logger.info("Activating media with maMedia: {}", maMedia);
        MediaSanPhamEntity existing = mediaSanPhamRepository.findById(maMedia)
                .orElseThrow(() -> new RuntimeException("Media không tồn tại"));
        if (!existing.isDaXoa()) {
            logger.warn("Media with maMedia={} is already active", maMedia);
            return existing; // Hoặc throw exception nếu không muốn trả về
        }
        existing.setDaXoa(false);
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return mediaSanPhamRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaSanPhamEntity> getMediaByNoiDungId(String maNoiDung) {
        logger.info("Searching media for maNoiDung: {}", maNoiDung);
        Optional<NoiDungChiTietEntity> noiDungOpt = noiDungChiTietRepository.findById(maNoiDung);
        if (noiDungOpt.isPresent()) {
            NoiDungChiTietEntity noiDung = noiDungOpt.get();
            logger.info("Found NoiDungChiTiet: maNoiDung={}, maThongTin={}", noiDung.getMaNoiDung(), noiDung.getThongTinSanPham() != null ? noiDung.getThongTinSanPham().getMaThongTin() : null);
            ThongTinSanPhamEntity thongTin = noiDung.getThongTinSanPham();
            if (thongTin != null && thongTin.getSanPham() != null) {
                SanPhamEntity sanPham = thongTin.getSanPham();
                logger.info("Found SanPham: maSanPham={}", sanPham.getMaSanPham());
                NhomMediaSanPhamEntity nhomMedia = nhomMediaSanPhamService.findOrCreateNhomMedia(sanPham);
                logger.info("Found NhomMedia: maNhomMedia={}", nhomMedia.getMaNhomMedia());
                List<MediaSanPhamEntity> mediaList = mediaSanPhamRepository.findByNhomMedia_MaNhomMedia(nhomMedia.getMaNhomMedia());
                logger.info("Found {} media items: {}", mediaList.size(), mediaList.stream().map(MediaSanPhamEntity::getMaMedia).collect(Collectors.toList()));
                return mediaList.stream().filter(m -> !m.isDaXoa()).collect(Collectors.toList());
            } else {
                logger.warn("SanPham or ThongTinSanPham is null for maNoiDung={}", maNoiDung);
            }
        } else {
            logger.warn("No NoiDungChiTiet found for maNoiDung={}", maNoiDung);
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
                    .stream()
                    .filter(m -> !m.isDaXoa())
                    .collect(Collectors.toList());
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
    
    
    @Override
    @Transactional
    public void setLaChinh(String maMedia, boolean laChinh) {
        MediaSanPhamEntity targetMedia = mediaSanPhamRepository.findById(maMedia)
                .orElseThrow(() -> new RuntimeException("Media không tồn tại"));

        // Tìm tất cả media cùng sản phẩm và tắt laChinh
        List<MediaSanPhamEntity> mediaList = mediaSanPhamRepository.findAll()
                .stream()
                .filter(m -> !m.isDaXoa() 
                        && m.getSanPham() != null 
                        && m.getSanPham().getMaSanPham().equals(targetMedia.getSanPham().getMaSanPham()))
                .collect(Collectors.toList());

        for (MediaSanPhamEntity m : mediaList) {
            m.setLaChinh(false);
            mediaSanPhamRepository.save(m);
        }

        // Bật laChinh cho media được chọn
        targetMedia.setLaChinh(laChinh);
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            targetMedia.setNguoiCapNhat(currentUser);
        }
        targetMedia.setNgayCapNhat(LocalDateTime.now());
        mediaSanPhamRepository.save(targetMedia);
    }

}