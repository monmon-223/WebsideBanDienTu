package com.webbandientu.server.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.webbandientu.server.Entity.DeXuatSanPhamAIEntity;

public interface DeXuatSanPhamAIRepository extends JpaRepository<DeXuatSanPhamAIEntity, String> {

    // Lấy danh sách sản phẩm AI gợi ý theo user
    List<DeXuatSanPhamAIEntity> findByTaiKhoan_MaTaiKhoanOrderByDiemTinCayDesc(String maTaiKhoan);

    // Xóa toàn bộ gợi ý của 1 user (trước khi cập nhật mới)
    void deleteByTaiKhoan_MaTaiKhoan(String maTaiKhoan);

    // Lấy top N gợi ý mới nhất cho user
    @Query("""
        SELECT d FROM DeXuatSanPhamAIEntity d
        WHERE d.taiKhoan.maTaiKhoan = :maTaiKhoan
        ORDER BY d.thoiGian DESC
        """)
    List<DeXuatSanPhamAIEntity> findLatestByUser(@Param("maTaiKhoan") String maTaiKhoan);

    // Lấy tất cả gợi ý mới nhất (cho dashboard)
    @Query("""
        SELECT d FROM DeXuatSanPhamAIEntity d
        WHERE d.thoiGian >= CURRENT_DATE
        """)
    List<DeXuatSanPhamAIEntity> findTodayRecommendations();
}
