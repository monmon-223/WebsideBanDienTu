package com.webbandientu.server.Service;

import com.webbandientu.server.DTO.BannerQuangCaoRequestDTO;
import com.webbandientu.server.DTO.BannerQuangCaoResponseDTO;
import com.webbandientu.server.Entity.BannerQuangCaoEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BannerQuangCaoService {
    BannerQuangCaoResponseDTO createBanner(BannerQuangCaoRequestDTO bannerDTO, MultipartFile image) throws IOException;
    Optional<BannerQuangCaoResponseDTO> getBannerById(String maBanner);
    List<BannerQuangCaoResponseDTO> getAllBanners();
    BannerQuangCaoResponseDTO updateBanner(String maBanner, BannerQuangCaoRequestDTO bannerDTO, MultipartFile image) throws IOException;
    void deleteBanner(String maBanner);
    List<BannerQuangCaoResponseDTO> getActiveBanners(LocalDateTime now);
    BannerQuangCaoResponseDTO activateBanner(String maBanner);

    BannerQuangCaoEntity convertToEntity(BannerQuangCaoRequestDTO dto);
    BannerQuangCaoResponseDTO convertToResponseDTO(BannerQuangCaoEntity entity);
    
    List<BannerQuangCaoResponseDTO> getBannersForClient(LocalDateTime now);

}