package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.DTO.TaiKhoanDTO;
import com.webbandientu.server.DTO.ThongTinNguoiDungDTO;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Repository.ThongTinNguoiDungRepository;
import com.webbandientu.server.Service.TaiKhoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TaiKhoanServiceImpl implements TaiKhoanService {

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private ThongTinNguoiDungRepository thongTinNguoiDungRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    
    @Override
    public long countNewUsersToday() {
        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDate today = LocalDate.now(zone);
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        return taiKhoanRepository.countByNgayTaoBetween(start, end);
    }
    
    @Override
    @Transactional
    public void updateLoginInfo(String maTaiKhoan, String token, LocalDateTime lastLoginAt) {
        taiKhoanRepository.updateLoginInfo(maTaiKhoan, token, lastLoginAt);
    }
    
    @Override
    public List<TaiKhoanDTO> getNewUsersToday() {
        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDate today = LocalDate.now(zone);
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        return taiKhoanRepository.findByNgayTaoBetween(start, end)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaiKhoanDTO> getAll() {
        return taiKhoanRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TaiKhoanEntity> getById(String id) {
        return taiKhoanRepository.findById(id);
    }

    @Override
    @Transactional
    public TaiKhoanEntity save(TaiKhoanEntity taiKhoan) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            taiKhoan.setNguoiTao(currentUser);
        }
        taiKhoan.setNgayTao(LocalDateTime.now());
        taiKhoan.setDaXoa(false);
        if (taiKhoan.getMatKhau() != null && !taiKhoan.getMatKhau().startsWith("$2a$")) {
            String encoded = passwordEncoder.encode(taiKhoan.getMatKhau());
            taiKhoan.setMatKhau(encoded);
        }
        return taiKhoanRepository.save(taiKhoan);
    }

    @Override
    @Transactional
    public void delete(String id) {
        TaiKhoanEntity existing = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        taiKhoanRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TaiKhoanEntity> getByEmail(String email) {
        return taiKhoanRepository.findByEmailAndDaXoaFalse(email);
    }

    @Override
    @Transactional
    public ThongTinNguoiDungEntity saveThongTin(ThongTinNguoiDungEntity info) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            info.setNguoiTao(currentUser);
        }
        info.setNgayTao(LocalDateTime.now());
        info.setDaXoa(false);
        return thongTinNguoiDungRepository.save(info);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ThongTinNguoiDungEntity> getThongTinByTaiKhoanId(String maTaiKhoan) {
        return thongTinNguoiDungRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan);
    }

    @Override
    @Transactional
    public String uploadAvatar(MultipartFile file, String maTaiKhoan) {
        try {
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            String uploadPath = System.getProperty("user.dir") + "/uploads/img/avatar/";
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            File destination = new File(uploadPath + fileName);
            file.transferTo(destination);

            String publicPath = "uploads/img/avatar/" + fileName;

            TaiKhoanEntity taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
            ThongTinNguoiDungEntity thongTin = thongTinNguoiDungRepository
                    .findByTaiKhoan_MaTaiKhoan(maTaiKhoan)
                    .orElseGet(() -> {
                        ThongTinNguoiDungEntity newInfo = new ThongTinNguoiDungEntity();
                        newInfo.setTaiKhoan(taiKhoan);
                        newInfo.setHoTen(taiKhoan.getEmail());
                        newInfo.setDienThoai("");
                        newInfo.setGioiTinh("");
                        return newInfo;
                    });

            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                thongTin.setNguoiCapNhat(currentUser);
            }
            thongTin.setNgayCapNhat(LocalDateTime.now());
            thongTin.setAnhDaiDien(publicPath);
            thongTinNguoiDungRepository.save(thongTin);

            return publicPath;

        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi upload ảnh đại diện", e);
        }
    }

    @Override
    @Transactional
    public ThongTinNguoiDungEntity updateThongTin(String maTaiKhoan, ThongTinNguoiDungEntity thongTin) {
        ThongTinNguoiDungEntity existing = thongTinNguoiDungRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan)
                .orElseThrow(() -> new RuntimeException("Thông tin người dùng không tồn tại"));
        
        existing.setHoTen(thongTin.getHoTen());
        existing.setDienThoai(thongTin.getDienThoai());
        existing.setNgaySinh(thongTin.getNgaySinh());
        existing.setGioiTinh(thongTin.getGioiTinh());

        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return thongTinNguoiDungRepository.save(existing);
    }

    @Override
    @Transactional
    public void activateAccount(String maTaiKhoan) {
        TaiKhoanEntity existing = taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));
        if (!existing.isDaXoa()) {
            throw new RuntimeException("Tài khoản đã được kích hoạt");
        }
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setDaXoa(false);
        existing.setNgayCapNhat(LocalDateTime.now());
        taiKhoanRepository.save(existing);
    }

    @Override
    @Transactional
    public TaiKhoanEntity updateTaiKhoan(String maTaiKhoan, TaiKhoanEntity taiKhoan) {
        TaiKhoanEntity existing = taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));
        
        if (taiKhoan.getMatKhau() != null && !taiKhoan.getMatKhau().isEmpty() && !taiKhoan.getMatKhau().equals(existing.getMatKhau())) {
            String encoded = passwordEncoder.encode(taiKhoan.getMatKhau());
            existing.setMatKhau(encoded);
        }
        existing.setVaiTro(taiKhoan.getVaiTro());
        existing.setEmail(taiKhoan.getEmail());
        existing.setToken(taiKhoan.getToken());
        existing.setOtpCode(taiKhoan.getOtpCode());
        existing.setOtpExpiration(taiKhoan.getOtpExpiration());
        existing.setOtpVerified(taiKhoan.getOtpVerified());

        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        return taiKhoanRepository.save(existing);
    }

    


    @Override
    public TaiKhoanDTO convertToDTO(TaiKhoanEntity entity) {
        TaiKhoanDTO dto = new TaiKhoanDTO();
        dto.setMaTaiKhoan(entity.getMaTaiKhoan());
        dto.setMatKhau(entity.getMatKhau());
        dto.setVaiTro(entity.getVaiTro());
        dto.setEmail(entity.getEmail());
        dto.setToken(entity.getToken());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNguoiTaoMaTaiKhoan(entity.getNguoiTao() != null ? entity.getNguoiTao().getMaTaiKhoan() : null);
        dto.setNgayCapNhat(entity.getNgayCapNhat());
        dto.setNguoiCapNhatMaTaiKhoan(entity.getNguoiCapNhat() != null ? entity.getNguoiCapNhat().getMaTaiKhoan() : null);
        dto.setDaXoa(entity.isDaXoa());
        dto.setNgayXoa(entity.getNgayXoa());
        dto.setNguoiXoaMaTaiKhoan(entity.getNguoiXoa() != null ? entity.getNguoiXoa().getMaTaiKhoan() : null);
        dto.setOtpCode(entity.getOtpCode());
        dto.setOtpExpiration(entity.getOtpExpiration());
        dto.setOtpVerified(entity.getOtpVerified());
        return dto;
    }

    @Override
    public ThongTinNguoiDungDTO convertToDTO(ThongTinNguoiDungEntity entity) {
        ThongTinNguoiDungDTO dto = new ThongTinNguoiDungDTO();
        if (entity != null) {
            dto.setMaThongTin(entity.getMaThongTin());
            dto.setEmail(entity.getTaiKhoan() != null ? entity.getTaiKhoan().getEmail() : null); // Lấy email từ TaiKhoanEntity
            dto.setHoTen(entity.getHoTen());
            dto.setDienThoai(entity.getDienThoai());
            dto.setGioiTinh(entity.getGioiTinh());
            dto.setNgaySinh(entity.getNgaySinh() != null ? entity.getNgaySinh().toString() : null);
            dto.setAnhDaiDien(entity.getAnhDaiDien());
        }
        return dto;
    }

    @Override
    public ThongTinNguoiDungEntity convertToEntity(ThongTinNguoiDungDTO dto, ThongTinNguoiDungEntity entity) {
        if (dto.getHoTen() != null) entity.setHoTen(dto.getHoTen());
        if (dto.getGioiTinh() != null) entity.setGioiTinh(dto.getGioiTinh());
        if (dto.getDienThoai() != null) entity.setDienThoai(dto.getDienThoai());

        if (dto.getNgaySinh() != null && !dto.getNgaySinh().isEmpty()) {
            try {
                entity.setNgaySinh(java.time.LocalDate.parse(dto.getNgaySinh())); // yyyy-MM-dd
            } catch (Exception e) {
                throw new RuntimeException("Định dạng ngày sinh không hợp lệ (yyyy-MM-dd)");
            }
        }

        return entity;
    }
    
    @Override
    public TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
}