package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "ThongTinSanPham")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"noiDungChiTiets", "hibernateLazyInitializer", "handler"})
public class ThongTinSanPhamEntity {

    @Id
    @Column(name = "maThongTin", length = 255)
    private String maThongTin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham", nullable = false)
    private SanPhamEntity sanPham;

    @Column(name = "moTa", length = 1000)
    private String moTa;

    @Column(name = "danhSachDacTinh", length = 1000)
    private String danhSachDacTinh;

    @Column(name = "ngayTao")
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiTao")
    private TaiKhoanEntity nguoiTao;

    @Column(name = "ngayCapNhat")
    private LocalDateTime ngayCapNhat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiCapNhat")
    private TaiKhoanEntity nguoiCapNhat;

    @Column(name = "daXoa", nullable = false)
    private boolean daXoa;

    @Column(name = "ngayXoa")
    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    private TaiKhoanEntity nguoiXoa;

    @OneToMany(mappedBy = "thongTinSanPham", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"thongTinSanPham", "hibernateLazyInitializer", "handler"})
    private List<NoiDungChiTietEntity> noiDungChiTiets;

    @PrePersist
    public void prePersist() {
        if (maThongTin == null || maThongTin.isEmpty()) {
            maThongTin = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
