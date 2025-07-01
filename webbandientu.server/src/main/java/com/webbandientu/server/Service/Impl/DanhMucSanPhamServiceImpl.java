package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import com.webbandientu.server.Repository.DanhMucSanPhamRepository;
import com.webbandientu.server.Service.DanhMucSanPhamService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DanhMucSanPhamServiceImpl implements DanhMucSanPhamService {

    @Autowired
    private DanhMucSanPhamRepository danhMucSanPhamRepository;

    @Override
    public List<DanhMucSanPhamEntity> getAll() {
        return danhMucSanPhamRepository.findAll();
    }

    @Override
    public Optional<DanhMucSanPhamEntity> getById(String maDanhMuc) {
        return danhMucSanPhamRepository.findById(maDanhMuc);
    }

    @Override
    public DanhMucSanPhamEntity create(DanhMucSanPhamEntity danhMuc) {
        return danhMucSanPhamRepository.save(danhMuc);
    }

    @Override
    public DanhMucSanPhamEntity update(DanhMucSanPhamEntity danhMuc) {
        return danhMucSanPhamRepository.save(danhMuc);
    }

    @Override
    public void delete(String maDanhMuc) {
        danhMucSanPhamRepository.deleteById(maDanhMuc);
    }
}
