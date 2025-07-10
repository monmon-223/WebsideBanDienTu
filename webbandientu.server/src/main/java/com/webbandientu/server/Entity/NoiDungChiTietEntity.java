package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "NoiDungChiTiet")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "thongTinSanPham", "nguoiTao", "nguoiCapNhat", "nguoiXoa", "media"})
public class NoiDungChiTietEntity {

    @Id
    @Column(name = "maNoiDung", length = 255)
    private String maNoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maThongTin", nullable = false)
    @ToString.Exclude
    private ThongTinSanPhamEntity thongTinSanPham;

    @Column(name = "tenPhan", length = 100)
    private String tenPhan;

    @Column(name = "noiDung", length = 1000)
    private String noiDung;

    @Column(name = "thuTu")
    private Integer thuTu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maMedia")
    private MediaSanPhamEntity media;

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

    @Column(name = "daXoa")
    private boolean daXoa;

    @Column(name = "ngayXoa")
    private LocalDateTime ngayXoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXoa")
    private TaiKhoanEntity nguoiXoa;

    @PrePersist
    public void prePersist() {
        if (maNoiDung == null || maNoiDung.isEmpty()) {
            maNoiDung = java.util.UUID.randomUUID().toString();
        }
        ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    @PreUpdate
    public void preUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }
}
