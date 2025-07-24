package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.DTO.BannerQuangCaoRequestDTO;
import com.webbandientu.server.DTO.BannerQuangCaoResponseDTO;
import com.webbandientu.server.Entity.BannerQuangCaoEntity;
import com.webbandientu.server.Entity.SanPhamEntity;
import com.webbandientu.server.Repository.BannerQuangCaoRepository;
import com.webbandientu.server.Repository.ChiTietDonHangRepository;
import com.webbandientu.server.Repository.DanhGiaRepository;
import com.webbandientu.server.Service.BannerQuangCaoService;
import com.webbandientu.server.Service.DanhGiaService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DanhGiaServiceImpl implements DanhGiaService{
	
	@Autowired
	private DanhGiaRepository danhGiaRepository;

	@Autowired
	private ChiTietDonHangRepository chiTietDonHangRepository;

	@Override
	public boolean coTheDanhGia(String maTaiKhoan, String maSanPham) {
		int count = chiTietDonHangRepository.countUserPurchasedProduct(maTaiKhoan, maSanPham);
		boolean daMua = count > 0;

	    boolean daDanhGia = danhGiaRepository.existsBySanPham_MaSanPhamAndTaiKhoan_MaTaiKhoanAndDaXoaFalse(maSanPham, maTaiKhoan);
	    return daMua && !daDanhGia;
	}
	
	

}