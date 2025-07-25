package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.ThanhToanEntity;
import com.webbandientu.server.Entity.DonHangEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ThanhToanRepository extends JpaRepository<ThanhToanEntity, String> {
    Optional<ThanhToanEntity> findByDonHang(DonHangEntity donHang);
}
