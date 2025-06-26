package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.TaiKhoanEntity;

import java.util.List;
import java.util.Optional;

public interface TaiKhoanService {
    List<TaiKhoanEntity> getAll();

    Optional<TaiKhoanEntity> getById(String id);

    TaiKhoanEntity save(TaiKhoanEntity taiKhoan);

    void delete(String id);
    
    Optional<TaiKhoanEntity> getByEmail(String email);
}
