package com.webbandientu.server.Service.Impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Repository.MediaSanPhamRepository;
import com.webbandientu.server.Service.MediaSanPhamService;

@Service
public class MediaSanPhamServiceImpl implements MediaSanPhamService {

    @Autowired
    private MediaSanPhamRepository mediaSanPhamRepository;

    @Override
    public void save(MediaSanPhamEntity media) {
        mediaSanPhamRepository.save(media);
    }

    @Override
    public List<MediaSanPhamEntity> getBySanPhamId(String maSanPham) {
        return mediaSanPhamRepository.findAll()
                .stream()
                .filter(m -> !m.isDaXoa() && m.getSanPham() != null && m.getSanPham().getMaSanPham().equals(maSanPham))
                .toList();
    }

    @Override
    public void delete(String mediaId) {
        mediaSanPhamRepository.deleteById(mediaId);
    }
    
    @Override
    public MediaSanPhamEntity getMainImageBySanPhamId(String maSanPham) {
        return mediaSanPhamRepository.findAll()
                .stream()
                .filter(m -> !m.isDaXoa() && m.isLaChinh() && m.getSanPham() != null && m.getSanPham().getMaSanPham().equals(maSanPham))
                .findFirst()
                .orElse(null);
    }

}
