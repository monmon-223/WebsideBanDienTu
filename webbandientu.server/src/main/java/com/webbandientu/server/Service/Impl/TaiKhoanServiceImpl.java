package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Repository.ThongTinNguoiDungRepository;
import com.webbandientu.server.Service.TaiKhoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TaiKhoanServiceImpl implements TaiKhoanService {

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ThongTinNguoiDungRepository thongTinNguoiDungRepository;

    @Override
    public List<TaiKhoanEntity> getAll() {
        return taiKhoanRepository.findAll();
    }

    @Override
    public Optional<TaiKhoanEntity> getById(String id) {
        return taiKhoanRepository.findById(id);
    }

    @Override
    public TaiKhoanEntity save(TaiKhoanEntity taiKhoan) {
        if (taiKhoan.getMatKhau() != null && !taiKhoan.getMatKhau().startsWith("$2a$")) {
            String encoded = passwordEncoder.encode(taiKhoan.getMatKhau());
            taiKhoan.setMatKhau(encoded);
        }
        return taiKhoanRepository.save(taiKhoan);
    }

    @Override
    public void delete(String id) {
        taiKhoanRepository.deleteById(id);
    }

    @Override
    public Optional<TaiKhoanEntity> getByEmail(String email) {
        return taiKhoanRepository.findByEmailAndDaXoaFalse(email);
    }

    @Override
    public ThongTinNguoiDungEntity saveThongTin(ThongTinNguoiDungEntity info) {
        return thongTinNguoiDungRepository.save(info);
    }

    @Override
    public Optional<ThongTinNguoiDungEntity> getThongTinByTaiKhoanId(String maTaiKhoan) {
        return thongTinNguoiDungRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan);
    }

    @Override
    public String uploadAvatar(MultipartFile file, String maTaiKhoan) {
        try {
            // Tạo tên file duy nhất
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

            // Ghi vào thư mục ngoài resources: uploads/img (trong root của project)
            String uploadPath = System.getProperty("user.dir") + "/uploads/img/avatar/";
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            File destination = new File(uploadPath + fileName);
            file.transferTo(destination);

            // Đường dẫn public để FE sử dụng
            String publicPath = "uploads/img/avatar/" + fileName;

            // Cập nhật vào DB
            TaiKhoanEntity taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

            ThongTinNguoiDungEntity thongTin = thongTinNguoiDungRepository
                    .findByTaiKhoan_MaTaiKhoan(maTaiKhoan)
                    .orElse(new ThongTinNguoiDungEntity());

            thongTin.setTaiKhoan(taiKhoan);
            thongTin.setAnhDaiDien(publicPath);

            // Nếu là bản ghi mới
            if (thongTin.getMaThongTin() == null) {
                thongTin.setHoTen(taiKhoan.getEmail());
                thongTin.setDienThoai("");
                thongTin.setGioiTinh("");
            }

            thongTinNguoiDungRepository.save(thongTin);

            return publicPath;

        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi upload ảnh đại diện", e);
        }
    }

}
