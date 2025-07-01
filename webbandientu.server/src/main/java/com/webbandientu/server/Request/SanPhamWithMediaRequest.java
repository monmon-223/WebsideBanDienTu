package com.webbandientu.server.Request;



import java.util.List;

import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SanPhamWithMediaRequest {
    private SanPhamEntity sanPham;
    private List<MediaSanPhamEntity> mediaList;
}
