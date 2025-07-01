package com.webbandientu.server.Service.Impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Repository.MediaSanPhamRepository;
import com.webbandientu.server.Repository.SanPhamRepository;
import com.webbandientu.server.Repository.ThongTinNguoiDungRepository;
import com.webbandientu.server.Service.MediaSanPhamService;
import com.webbandientu.server.Service.SanPhamService;

@Service
public class SanPhamServiceImpl implements SanPhamService {

    @Autowired
    private SanPhamRepository sanPhamRepository;
    
    @Autowired
    private MediaSanPhamService mediaSanPhamService;

    @Override
    public List<SanPhamEntity> getAll() {
        List<SanPhamEntity> list = sanPhamRepository.findAll()
                .stream()
                .filter(sp -> !sp.isDaXoa())
                .toList();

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

        list.forEach(sp -> {
            MediaSanPhamEntity mainImage = mediaSanPhamService.getMainImageBySanPhamId(sp.getMaSanPham());
            if (mainImage != null) {
                sp.setAnhChinh(mainImage.getDuongDan());
            }
        });

        return list;
    }
    
    
    
    
}
