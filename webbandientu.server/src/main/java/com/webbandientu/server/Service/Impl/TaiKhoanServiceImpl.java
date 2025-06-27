package com.webbandientu.server.Service.Impl;


import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Repository.ThongTinNguoiDungRepository;
import com.webbandientu.server.Service.TaiKhoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaiKhoanServiceImpl implements TaiKhoanService {

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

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
        // Nếu mật khẩu chưa được mã hóa, thì mã hóa bằng BCrypt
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
        return taiKhoanRepository.findByEmailAndDaXoaFalse(email); // chỉ lấy nếu chưa bị xóa mềm
    }
    
    

    
    
    @Autowired
    private ThongTinNguoiDungRepository thongTinRepo;

    @Override
    public void saveThongTin(ThongTinNguoiDungEntity thongTin) {
        thongTinRepo.save(thongTin);
    }
    
    @Override
    public Optional<ThongTinNguoiDungEntity> getThongTinByTaiKhoanId(String maTaiKhoan) {
        return thongTinRepo.findByTaiKhoan_MaTaiKhoan(maTaiKhoan);
    }


}
