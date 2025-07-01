package com.webbandientu.server.Service;

import java.util.List;

import com.webbandientu.server.Entity.MediaSanPhamEntity;

public interface MediaSanPhamService {
    void save(MediaSanPhamEntity media);
    List<MediaSanPhamEntity> getBySanPhamId(String maSanPham);
    void delete(String mediaId);
    public MediaSanPhamEntity getMainImageBySanPhamId(String maSanPham);

}

