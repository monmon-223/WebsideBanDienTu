package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.HanhViNguoiDungEntity;
import com.webbandientu.server.Repository.HanhViNguoiDungRepository;
import com.webbandientu.server.Service.HanhViNguoiDungService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HanhViNguoiDungServiceImpl implements HanhViNguoiDungService {

    private final HanhViNguoiDungRepository hanhViRepo;

    @Override
    public HanhViNguoiDungEntity save(HanhViNguoiDungEntity entity) {
        return hanhViRepo.save(entity);
    }

    @Override
    public List<HanhViNguoiDungEntity> getByUser(String maTaiKhoan) {
        return hanhViRepo.findByTaiKhoan_MaTaiKhoan(maTaiKhoan);
    }

    @Override
    public List<HanhViNguoiDungEntity> getByTimeRange(LocalDateTime start, LocalDateTime end) {
        return hanhViRepo.findByThoiGianBetween(start, end);
    }

    @Override
    public long countAddToCart(String maTaiKhoan) {
        return hanhViRepo.countAddToCartByUser(maTaiKhoan);
    }

    @Override
    public List<Object[]> getTopViewedProducts30Days() {
        return hanhViRepo.findTopViewedSanPham30Days();
    }
}
