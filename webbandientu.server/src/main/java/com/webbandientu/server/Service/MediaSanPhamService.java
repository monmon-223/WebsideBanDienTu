package com.webbandientu.server.Service;

import com.webbandientu.server.Entity.MediaSanPhamEntity;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

public interface MediaSanPhamService {
    List<MediaSanPhamEntity> getMediaByNhomMediaId(String maNhomMedia);
    MediaSanPhamEntity uploadMedia(MultipartFile file, String maSanPham, String maNoiDung) throws IOException;
    MediaSanPhamEntity createMedia(MediaSanPhamEntity media);
    Optional<MediaSanPhamEntity> getMediaById(String maMedia);
    MediaSanPhamEntity updateMedia(String maMedia, MultipartFile file, MediaSanPhamEntity media) throws IOException;
    void deleteMedia(String maMedia);
    List<MediaSanPhamEntity> getMediaByNoiDungId(String maNoiDung);
    MediaSanPhamEntity activateMedia(String maMedia);
    List<MediaSanPhamEntity> getMediaBySanPhamId(String maSanPham); // Thêm mới
}