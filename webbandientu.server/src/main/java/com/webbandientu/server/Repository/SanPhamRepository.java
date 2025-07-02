package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.SanPhamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SanPhamRepository extends JpaRepository<SanPhamEntity, String> {
}