package com.webbandientu.server.Repository;

import com.webbandientu.server.DTO.DoanhThuTheoThangDTO;

import com.webbandientu.server.DTO.TrangThaiDonHangTheoThangDTO;
import com.webbandientu.server.Entity.DonHangEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DonHangRepository extends JpaRepository<DonHangEntity, String> {

    List<DonHangEntity> findByTrangThai(String trangThai);

    List<DonHangEntity> findByNguoiTao_MaTaiKhoan(String nguoiTaoId);

    List<DonHangEntity> findByTrangThaiAndNguoiTao_MaTaiKhoan(String trangThai, String nguoiTaoId);

    Optional<DonHangEntity> findByOrderCode(Long orderCode);

    List<DonHangEntity> findByNguoiTao_MaTaiKhoanOrderByNgayTaoDesc(String nguoiTaoId);

    List<DonHangEntity> findByTrangThaiAndNguoiTao_MaTaiKhoanOrderByNgayTaoDesc(String trangThai, String nguoiTaoId);

    // ✅ Thống kê doanh thu theo tháng
    @Query("SELECT YEAR(d.ngayTao) AS nam, MONTH(d.ngayTao) AS thang, SUM(d.tongTienSauGiam) AS tongDoanhThu " +
           "FROM DonHangEntity d " +
           "WHERE d.daXoa = false AND d.trangThai = 'DaGiao' " +
           "GROUP BY YEAR(d.ngayTao), MONTH(d.ngayTao) " +
           "ORDER BY nam DESC, thang DESC")
    List<DoanhThuTheoThangDTO> thongKeDoanhThuTheoThang();
    

    // ✅ Tổng doanh thu của 1 tháng cụ thể
    @Query("SELECT SUM(d.tongTienSauGiam) FROM DonHangEntity d " +
           "WHERE d.daXoa = false AND d.trangThai = 'DaGiao' " +
           "AND YEAR(d.ngayTao) = :nam AND MONTH(d.ngayTao) = :thang")
    Long tinhTongDoanhThuThang(int nam, int thang);

    // ✅ Tổng doanh thu toàn hệ thống
    @Query("SELECT SUM(d.tongTienSauGiam) FROM DonHangEntity d " +
           "WHERE d.daXoa = false AND d.trangThai = 'DaGiao'")
    Long tinhTongDoanhThu();

    // ✅ Thống kê doanh thu trong khoảng thời gian
    @Query("SELECT SUM(d.tongTienSauGiam) FROM DonHangEntity d " +
           "WHERE d.daXoa = false AND d.trangThai = 'DaGiao' " +
           "AND d.ngayTao BETWEEN :start AND :end")
    Long tinhDoanhThuTrongKhoang(LocalDateTime start, LocalDateTime end);
    
    
    @Query("SELECT COUNT(d) FROM DonHangEntity d WHERE d.daXoa = false")
    Long demTongDonHang();

    @Query("SELECT new com.webbandientu.server.DTO.TrangThaiDonHangTheoThangDTO(d.trangThai, COUNT(d)) " +
    	       "FROM DonHangEntity d " +
    	       "WHERE d.daXoa = false AND FUNCTION('YEAR', d.ngayTao) = :nam AND FUNCTION('MONTH', d.ngayTao) = :thang " +
    	       "GROUP BY d.trangThai")
    	List<TrangThaiDonHangTheoThangDTO> thongKeTrangThaiTheoThang(@Param("nam") int nam, @Param("thang") int thang);



    @Query("SELECT COUNT(d) FROM DonHangEntity d " +
    	       "WHERE d.daXoa = false AND d.trangThai = 'DaGiao' " +
    	       "AND YEAR(d.ngayTao) = :nam AND MONTH(d.ngayTao) = :thang")
    	Long demDonHangThang(int nam, int thang);

}
