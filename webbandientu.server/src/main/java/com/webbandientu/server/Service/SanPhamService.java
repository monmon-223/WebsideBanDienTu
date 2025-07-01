package com.webbandientu.server.Service;

import java.util.List;

import com.webbandientu.server.Entity.MediaSanPhamEntity;
import com.webbandientu.server.Entity.SanPhamEntity;

public interface SanPhamService {
	
	List<SanPhamEntity> getAll();
    List<SanPhamEntity> getByDanhMuc(String maDanhMuc);
    List<SanPhamEntity> getNewest(int limit);
    
    

}
