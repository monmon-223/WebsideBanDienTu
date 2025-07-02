package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DanhMucSanPhamRepository extends JpaRepository<DanhMucSanPhamEntity, String> {
}