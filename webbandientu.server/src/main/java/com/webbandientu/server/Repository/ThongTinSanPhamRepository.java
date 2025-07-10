package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.ThongTinSanPhamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ThongTinSanPhamRepository extends JpaRepository<ThongTinSanPhamEntity, String> {
    boolean existsBySanPham_MaSanPhamAndDaXoaFalse(String maSanPham);
    List<ThongTinSanPhamEntity> findBySanPham_MaSanPhamAndDaXoaFalse(String maSanPham); // Thêm phương thức này
    
}