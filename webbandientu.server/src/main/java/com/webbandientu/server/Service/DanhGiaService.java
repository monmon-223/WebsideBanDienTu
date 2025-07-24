package com.webbandientu.server.Service;

import com.webbandientu.server.DTO.BannerQuangCaoRequestDTO;
import com.webbandientu.server.DTO.BannerQuangCaoResponseDTO;
import com.webbandientu.server.Entity.BannerQuangCaoEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DanhGiaService {
	boolean coTheDanhGia(String maTaiKhoan, String maSanPham);


}