package com.webbandientu.server.Service;

import java.time.LocalDateTime;
import java.util.List;

import com.webbandientu.server.Entity.HanhViNguoiDungEntity;

public interface HanhViNguoiDungService {

    HanhViNguoiDungEntity save(HanhViNguoiDungEntity entity);

    List<HanhViNguoiDungEntity> getByUser(String maTaiKhoan);

    List<HanhViNguoiDungEntity> getByTimeRange(LocalDateTime start, LocalDateTime end);

    long countAddToCart(String maTaiKhoan);

    List<Object[]> getTopViewedProducts30Days();
}
