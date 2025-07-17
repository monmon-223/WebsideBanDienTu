package com.webbandientu.server.Repository;

import com.webbandientu.server.Entity.DonHangEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DonHangRepository extends JpaRepository<DonHangEntity, String> {
    List<DonHangEntity> findByTrangThai(String trangThai);
    List<DonHangEntity> findByNguoiTao_MaTaiKhoan(String nguoiTaoId);
    List<DonHangEntity> findByTrangThaiAndNguoiTao_MaTaiKhoan(String trangThai, String nguoiTaoId);
    
    Optional<DonHangEntity> findByOrderCode(Long orderCode);
    
    List<DonHangEntity> findByNguoiTao_MaTaiKhoanOrderByNgayTaoDesc(String nguoiTaoId);

    List<DonHangEntity> findByTrangThaiAndNguoiTao_MaTaiKhoanOrderByNgayTaoDesc(String trangThai, String nguoiTaoId);



}