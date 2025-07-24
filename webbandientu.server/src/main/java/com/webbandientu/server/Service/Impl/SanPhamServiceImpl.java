package com.webbandientu.server.Service.Impl;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.NoiDungChiTietEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Entity.ThongTinSanPhamEntity;
import com.webbandientu.server.Repository.MediaSanPhamRepository;
import com.webbandientu.server.Repository.NoiDungChiTietRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.ThongSoSanPhamRepository;
import com.webbandientu.server.Repository.ThongTinNguoiDungRepository;
import com.webbandientu.server.Repository.ThongTinSanPhamRepository;
import com.webbandientu.server.Service.MediaSanPhamService;
import com.webbandientu.server.Service.SanPhamService;

import jakarta.persistence.EntityManager;

import com.webbandientu.server.DTO.MediaSanPhamResponseDTO;
import com.webbandientu.server.DTO.NoiDungChiTietResponseDTO;
import com.webbandientu.server.DTO.SanPhamChiTietDTO;
import com.webbandientu.server.DTO.ThongSoSanPhamResponseDTO;
import com.webbandientu.server.Entity.DanhGiaSanPhamEntity;
import com.webbandientu.server.Entity.DanhMucSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongSoSanPhamEntity;
import com.webbandientu.server.Entity.ThuongHieuSanPhamEntity;
import com.webbandientu.server.Repository.ChiTietDonHangRepository;
import com.webbandientu.server.Repository.DanhGiaRepository;
import com.webbandientu.server.Repository.DanhMucSanPhamRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.ThuongHieuSanPhamRepository;
import com.webbandientu.server.Service.SanPhamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SanPhamServiceImpl implements SanPhamService {

    
    
    @Autowired
    private MediaSanPhamService mediaSanPhamService;
    
    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private MediaSanPhamRepository mediaSanPhamRepository;

    @Autowired
    private ThuongHieuSanPhamRepository thuongHieuRepository;

    @Autowired
    private DanhMucSanPhamRepository danhMucRepository;

    @Autowired
    private ThongTinSanPhamRepository thongTinSanPhamRepository;

    @Autowired
    private NoiDungChiTietRepository noiDungChiTietRepository;

    @Autowired
    private ThongSoSanPhamRepository thongSoSanPhamRepository;
    
    @Autowired
    private DanhGiaRepository danhGiaRepository;


    @Override
    public List<SanPhamEntity> getAll() {
        List<SanPhamEntity> list = sanPhamRepository.findAll()
                .stream()
                .filter(sp -> !sp.isDaXoa())
                .toList();

        ganSoLuongDaBan(list);
        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) {
                sp.setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }

    @Override
    public List<SanPhamEntity> getByDanhMuc(String maDanhMuc) {
        List<SanPhamEntity> list = sanPhamRepository.findAll()
                .stream()
                .filter(sp -> !sp.isDaXoa() && sp.getDanhMuc() != null && sp.getDanhMuc().getMaDanhMuc().equals(maDanhMuc))
                .toList();
        
        ganSoLuongDaBan(list);

        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) {
                sp.setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }

    @Override
    public List<SanPhamEntity> getNewest(int limit) {
        List<SanPhamEntity> list = sanPhamRepository.findAll()
                .stream()
                .filter(sp -> !sp.isDaXoa())
                .sorted((a, b) -> b.getNgayTao().compareTo(a.getNgayTao()))
                .limit(limit)
                .toList();
        
        ganSoLuongDaBan(list);

        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) {
                sp.setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }
    
    @Override
    public List<SanPhamEntity> getSanPhamsCoKhuyenMai(int limit) {
        List<SanPhamEntity> list = sanPhamRepository.findAll()
            .stream()
            .filter(sp -> !sp.isDaXoa() && sp.getGiaKhuyenMai() != null)
            .sorted(Comparator.comparing(SanPhamEntity::getNgayTao).reversed())
            .limit(limit)
            .collect(Collectors.toList());

        ganSoLuongDaBan(list);

        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) {
                sp.setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }

    



    @Override
    public SanPhamEntity createSanPham(SanPhamEntity sanPham) {
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            sanPham.setNguoiTao(currentUser);
        }
        // Xử lý ThuongHieu
        if (sanPham.getThuongHieu() != null && sanPham.getThuongHieu().getMaThuongHieu() != null) {
            ThuongHieuSanPhamEntity thuongHieu = thuongHieuRepository.findById(sanPham.getThuongHieu().getMaThuongHieu())
                    .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại: " + sanPham.getThuongHieu().getMaThuongHieu()));
            sanPham.setThuongHieu(thuongHieu);
        } else {
            sanPham.setThuongHieu(null); // Đảm bảo không null pointer
        }
        // Xử lý DanhMuc
        if (sanPham.getDanhMuc() != null && sanPham.getDanhMuc().getMaDanhMuc() != null) {
            DanhMucSanPhamEntity danhMuc = danhMucRepository.findById(sanPham.getDanhMuc().getMaDanhMuc())
                    .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại: " + sanPham.getDanhMuc().getMaDanhMuc()));
            sanPham.setDanhMuc(danhMuc);
        } else {
            sanPham.setDanhMuc(null); // Đảm bảo không null pointer
        }
        sanPham.setNgayTao(LocalDateTime.now());
        sanPham.setDaXoa(false);
        SanPhamEntity savedSanPham = sanPhamRepository.save(sanPham);
        System.out.println("Saved SanPham: " + savedSanPham); // Log để debug
        return savedSanPham;
    }

    @Override
    public SanPhamEntity updateSanPham(String maSanPham, SanPhamEntity sanPham) {
        SanPhamEntity existing = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        existing.setTenSanPham(sanPham.getTenSanPham());
        existing.setGia(sanPham.getGia());
        existing.setGiaKhuyenMai(sanPham.getGiaKhuyenMai());
        existing.setSoLuong(sanPham.getSoLuong());
        // Cập nhật ThuongHieu
        if (sanPham.getThuongHieu() != null && sanPham.getThuongHieu().getMaThuongHieu() != null) {
            ThuongHieuSanPhamEntity thuongHieu = thuongHieuRepository.findById(sanPham.getThuongHieu().getMaThuongHieu())
                    .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại: " + sanPham.getThuongHieu().getMaThuongHieu()));
            existing.setThuongHieu(thuongHieu);
        }
        // Cập nhật DanhMuc
        if (sanPham.getDanhMuc() != null && sanPham.getDanhMuc().getMaDanhMuc() != null) {
            DanhMucSanPhamEntity danhMuc = danhMucRepository.findById(sanPham.getDanhMuc().getMaDanhMuc())
                    .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại: " + sanPham.getDanhMuc().getMaDanhMuc()));
            existing.setDanhMuc(danhMuc);
        }
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiCapNhat(currentUser);
        }
        existing.setNgayCapNhat(LocalDateTime.now());
        SanPhamEntity updatedSanPham = sanPhamRepository.save(existing);
        System.out.println("Updated SanPham: " + updatedSanPham); // Log để debug
        return updatedSanPham;
    }

    @Override
    public void deleteSanPham(String maSanPham) {
        SanPhamEntity existing = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        existing.setDaXoa(true);
        existing.setNgayXoa(LocalDateTime.now());
        TaiKhoanEntity currentUser = getCurrentUser();
        if (currentUser != null) {
            existing.setNguoiXoa(currentUser);
        }
        sanPhamRepository.save(existing);
    }

    @Override
    public Optional<SanPhamEntity> getSanPhamById(String maSanPham) {
        return sanPhamRepository.findById(maSanPham);
    }

    @Override
    public List<SanPhamEntity> getAllSanPhams() {
        return sanPhamRepository.findAll();
    }

    @Override
    public void activateSanPham(String maSanPham) {
        SanPhamEntity existing = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        if (existing.isDaXoa()) {
            existing.setDaXoa(false);
            TaiKhoanEntity currentUser = getCurrentUser();
            if (currentUser != null) {
                existing.setNguoiCapNhat(currentUser);
            }
            existing.setNgayCapNhat(LocalDateTime.now());
            sanPhamRepository.save(existing);
        }
    }

    private TaiKhoanEntity getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof TaiKhoanEntity) {
            return (TaiKhoanEntity) principal;
        }
        return null;
    }
    
    
    //chi tiết sản phẩm
 // 🚀 Phương thức chi tiết sản phẩm
    @Override
    public SanPhamChiTietDTO getChiTietSanPham(String maSanPham) {
        SanPhamEntity sp = sanPhamRepository.findById(maSanPham)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        SanPhamChiTietDTO dto = new SanPhamChiTietDTO();
        dto.setMaSanPham(sp.getMaSanPham());
        dto.setTenSanPham(sp.getTenSanPham());
        dto.setGia(sp.getGia());
        dto.setGiaKhuyenMai(sp.getGiaKhuyenMai());
        dto.setSoLuong(sp.getSoLuong());


        // Danh mục
        if (sp.getDanhMuc() != null) {
        	dto.setMaDanhMuc(sp.getDanhMuc().getMaDanhMuc());
            dto.setTenDanhMuc(sp.getDanhMuc().getTenDanhMuc());
            dto.setIconDanhMuc(sp.getDanhMuc().getIcon());
        }

        // Thương hiệu
        if (sp.getThuongHieu() != null) {
            dto.setTenThuongHieu(sp.getThuongHieu().getTenThuongHieu());
            dto.setQuocGia(sp.getThuongHieu().getQuocGia());
        }

        // Khuyến mãi
        if (sp.getKhuyenMai() != null) {
            dto.setTenKhuyenMai(sp.getKhuyenMai().getTenKhuyenMai());
            dto.setPhanTramGiam(sp.getKhuyenMai().getPhanTramGiam());
        }

        // Thông tin sản phẩm (moTa, dacTinh)
        List<ThongTinSanPhamEntity> thongTinList = thongTinSanPhamRepository.findBySanPham_MaSanPhamAndDaXoaFalse(maSanPham);
        if (!thongTinList.isEmpty()) {
            ThongTinSanPhamEntity thongTin = thongTinList.get(0);
            dto.setMoTaSanPham(thongTin.getMoTa());

            // Nội dung chi tiết
            List<NoiDungChiTietEntity> noiDungEntities = noiDungChiTietRepository.findAllByThongTinSanPham_MaThongTin(thongTin.getMaThongTin());
            List<NoiDungChiTietResponseDTO> noiDungDTOs = noiDungEntities.stream().map(n -> {
                NoiDungChiTietResponseDTO nd = new NoiDungChiTietResponseDTO();
                nd.setMaNoiDung(n.getMaNoiDung());
                nd.setTenPhan(n.getTenPhan());
                nd.setNoiDung(n.getNoiDung());
                nd.setThuTu(n.getThuTu());
                nd.setMaThongTin(n.getThongTinSanPham().getMaThongTin());
                nd.setNgayTao(n.getNgayTao());
                nd.setNgayCapNhat(n.getNgayCapNhat());
                nd.setDaXoa(n.isDaXoa());
                nd.setNgayXoa(n.getNgayXoa());
                return nd;
            }).toList();
            dto.setNoiDungChiTiets(noiDungDTOs);
        }

        // Thông số kỹ thuật
        List<ThongSoSanPhamEntity> thongSoEntities = thongSoSanPhamRepository.findBySanPham_MaSanPham(maSanPham);
        List<ThongSoSanPhamResponseDTO> thongSoDTOs = thongSoEntities.stream().map(ts -> {
            ThongSoSanPhamResponseDTO tsDto = new ThongSoSanPhamResponseDTO();
            tsDto.setMaThongSo(ts.getMaThongSo());
            tsDto.setMaSanPham(ts.getSanPham().getMaSanPham());
            tsDto.setMaDanhMucThongSo(ts.getDanhMucThongSo().getMaDanhMucThongSo());
            tsDto.setTenDanhMucThongSo(ts.getDanhMucThongSo().getTenDanhMuc());
            tsDto.setTenThongSo(ts.getTenThongSo());
            tsDto.setGiaTri(ts.getGiaTri());
            tsDto.setThuTu(ts.getThuTu());
            tsDto.setNgayTao(ts.getNgayTao());
            tsDto.setNguoiTao(ts.getNguoiTao() != null ? ts.getNguoiTao().getMaTaiKhoan() : null);
            tsDto.setNgayCapNhat(ts.getNgayCapNhat());
            tsDto.setNguoiCapNhat(ts.getNguoiCapNhat() != null ? ts.getNguoiCapNhat().getMaTaiKhoan() : null);
            tsDto.setDaXoa(ts.isDaXoa());
            tsDto.setNgayXoa(ts.getNgayXoa());
            tsDto.setNguoiXoa(ts.getNguoiXoa() != null ? ts.getNguoiXoa().getMaTaiKhoan() : null);
            return tsDto;
        }).toList();
        dto.setThongSos(thongSoDTOs);

     // Media
        List<MediaSanPhamEntity> mediaEntities = mediaSanPhamRepository.findBySanPham_MaSanPham(maSanPham);

        // Lọc bỏ media đã xóa
        List<MediaSanPhamEntity> filteredMedia = mediaEntities.stream()
            .filter(m -> !m.isDaXoa())
            .toList();

        List<MediaSanPhamResponseDTO> mediaDTOs = filteredMedia.stream().map(m -> {
            MediaSanPhamResponseDTO mDto = new MediaSanPhamResponseDTO();
            mDto.setMaMedia(m.getMaMedia());
            mDto.setMaSanPham(m.getSanPham().getMaSanPham());
            mDto.setTenMedia(m.getTenMedia());
            mDto.setDuongDan(m.getDuongDan());
            mDto.setLaChinh(m.isLaChinh());
            mDto.setMaNhomMedia(m.getNhomMedia() != null ? m.getNhomMedia().getMaNhomMedia() : null);
            mDto.setNgayTao(m.getNgayTao());
            mDto.setNgayCapNhat(m.getNgayCapNhat());
            mDto.setDaXoa(m.isDaXoa());
            mDto.setNgayXoa(m.getNgayXoa());
            return mDto;
        }).toList();
        dto.setMediaList(mediaDTOs);

        // Ảnh chính
        Optional<MediaSanPhamEntity> mediaChinh = filteredMedia.stream().filter(MediaSanPhamEntity::isLaChinh).findFirst();
        dto.setMediaChinh(mediaChinh.map(MediaSanPhamEntity::getDuongDan).orElse(null));


        

        // Đánh giá (phần này bạn chưa gửi repository nên có thể bổ sung sau)
        // Đánh giá
        List<DanhGiaSanPhamEntity> danhGias = danhGiaRepository.findBySanPham_MaSanPhamAndDaXoaFalse(maSanPham);
        dto.setTongSoDanhGia((long) danhGias.size());

        // Khởi tạo HashMap mặc định với các sao từ 1 → 5
        HashMap<Integer, Long> soSaoTheoDanhGia = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            soSaoTheoDanhGia.put(i, 0L);
        }

        // Đảm bảo đủ 5 mức sao
        for (DanhGiaSanPhamEntity dg : danhGias) {
            int sao = dg.getDiemDanhGia();
            soSaoTheoDanhGia.put(sao, soSaoTheoDanhGia.getOrDefault(sao, 0L) + 1);
        }
        dto.setSoSaoTheoDanhGia(soSaoTheoDanhGia);

        // Tính điểm trung bình
        double diemTrungBinh = danhGias.stream()
            .mapToInt(DanhGiaSanPhamEntity::getDiemDanhGia)
            .average()
            .orElse(0.0);
        dto.setDiemDanhGiaTrungBinh(diemTrungBinh);


        return dto;
    }
    
    public String removeDiacritics(String text) {
        String normalized = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                         .replaceAll("đ", "d")
                         .replaceAll("Đ", "D");
    }

    
    @Override
    public List<SanPhamEntity> searchByKeyword(String keyword, String maDanhMuc, String maThuongHieu, Double minPrice, Double maxPrice, String sort) {
        String keywordNoAccent = removeDiacritics(keyword).toLowerCase();

        List<SanPhamEntity> list = sanPhamRepository.findAll()
            .stream()
            .filter(sp -> !sp.isDaXoa())
            .filter(sp -> {
                String tenSpNoAccent = removeDiacritics(sp.getTenSanPham()).toLowerCase();
                return tenSpNoAccent.contains(keywordNoAccent);
            })
            .filter(sp -> {
                if (maDanhMuc != null && !maDanhMuc.isEmpty()) {
                    return sp.getDanhMuc() != null && sp.getDanhMuc().getMaDanhMuc().equalsIgnoreCase(maDanhMuc);
                }
                return true;
            })
            .filter(sp -> {
                if (maThuongHieu != null && !maThuongHieu.isEmpty()) {
                    return sp.getThuongHieu() != null && sp.getThuongHieu().getMaThuongHieu().equalsIgnoreCase(maThuongHieu);
                }
                return true;
            })
            .filter(sp -> {
                if (minPrice != null && maxPrice != null) {
                    BigDecimal min = BigDecimal.valueOf(minPrice);
                    BigDecimal max = BigDecimal.valueOf(maxPrice);
                    return sp.getGia() != null && sp.getGia().compareTo(min) >= 0 && sp.getGia().compareTo(max) <= 0;
                } else if (minPrice != null) {
                    BigDecimal min = BigDecimal.valueOf(minPrice);
                    return sp.getGia() != null && sp.getGia().compareTo(min) >= 0;
                } else if (maxPrice != null) {
                    BigDecimal max = BigDecimal.valueOf(maxPrice);
                    return sp.getGia() != null && sp.getGia().compareTo(max) <= 0;
                }
                return true;
            })
            .collect(Collectors.toList());

        // Sort theo tham số
        if (sort != null) {
            switch (sort) {
                case "price-low":
                    list.sort(Comparator.comparing(SanPhamEntity::getGia, Comparator.nullsLast(BigDecimal::compareTo)));
                    break;
                case "price-high":
                    list.sort(Comparator.comparing(SanPhamEntity::getGia, Comparator.nullsLast(BigDecimal::compareTo)).reversed());
                    break;
                case "newest":
                    list.sort(Comparator.comparing(SanPhamEntity::getNgayTao, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
                    break;
                default:
                    list.sort(Comparator.comparing(SanPhamEntity::getNgayTao, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
                    break;
            }
        } else {
            list.sort(Comparator.comparing(SanPhamEntity::getNgayTao, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        }


        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) {
                sp.setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }




    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;
    private void ganSoLuongDaBan(List<SanPhamEntity> list) {
        List<Object[]> daBanList = chiTietDonHangRepository.thongKeSoLuongSanPhamDaBan();
        Map<String, Long> map = daBanList.stream()
                .collect(Collectors.toMap(
                    row -> (String) row[0],
                    row -> (Long) row[1]
                ));

        list.forEach(sp -> {
            sp.setDaBan(map.getOrDefault(sp.getMaSanPham(), 0L)); // daBan là Long
        });
    }

    @Override
    public List<SanPhamEntity> getTopBanChay(int limit) {
        List<Object[]> rawList = sanPhamRepository.findTopBanChayRaw();

        // Lấy danh sách mã sản phẩm bán chạy
        List<String> maSanPhamList = rawList.stream()
            .map(row -> (String) row[0])
            .limit(limit)
            .collect(Collectors.toList());

        // Truy vấn chi tiết sản phẩm
        List<SanPhamEntity> spList = sanPhamRepository.findAllById(maSanPhamList);

        // Sắp xếp lại đúng thứ tự theo rawList
        List<SanPhamEntity> sorted = maSanPhamList.stream()
            .map(id -> spList.stream().filter(sp -> sp.getMaSanPham().equals(id)).findFirst().orElse(null))
            .filter(sp -> sp != null)
            .collect(Collectors.toList());

        // 🔧 Gán số lượng đã bán
        ganSoLuongDaBan(sorted);

        // Gán ảnh chính
        sorted.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) sp.setAnhChinh(mainImage.getDuongDan());
        });

        return sorted;
    }




    


}
