package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Dao.TaiKhoanDao;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Service.TaiKhoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaiKhoanServiceImpl implements TaiKhoanService {

    @Autowired
    private TaiKhoanDao taiKhoanDao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public List<TaiKhoanEntity> getAll() {
        return taiKhoanDao.findAll();
    }

    @Override
    public Optional<TaiKhoanEntity> getById(String id) {
        return taiKhoanDao.findById(id);
    }

    @Override
    public TaiKhoanEntity save(TaiKhoanEntity taiKhoan) {
        // Nếu mật khẩu chưa được mã hóa, thì mã hóa bằng BCrypt
        if (taiKhoan.getMatKhau() != null && !taiKhoan.getMatKhau().startsWith("$2a$")) {
            String encoded = passwordEncoder.encode(taiKhoan.getMatKhau());
            taiKhoan.setMatKhau(encoded);
        }

        return taiKhoanDao.save(taiKhoan);
    }

    @Override
    public void delete(String id) {
        taiKhoanDao.deleteById(id);
    }
    
    @Override
    public Optional<TaiKhoanEntity> getByEmail(String email) {
        return taiKhoanDao.findByEmailAndDaXoaFalse(email); // chỉ lấy nếu chưa bị xóa mềm
    }

}
