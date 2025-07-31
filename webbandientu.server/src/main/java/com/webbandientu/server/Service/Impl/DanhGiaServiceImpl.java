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



@Service
public class DanhGiaServiceImpl implements DanhGiaService {

	@Autowired
	private DanhGiaRepository danhGiaRepository;

	@Autowired
	private ChiTietDonHangRepository chiTietDonHangRepository;

	@Override
	public boolean coTheDanhGia(String maTaiKhoan, String maSanPham) {
		int count = chiTietDonHangRepository.countUserPurchasedProduct(maTaiKhoan, maSanPham);
		boolean daMua = count > 0;

		boolean daDanhGia = danhGiaRepository.existsBySanPham_MaSanPhamAndTaiKhoan_MaTaiKhoanAndDaXoaFalse(maSanPham,
				maTaiKhoan);
		return daMua && !daDanhGia;
	}

}