package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.BannerQuangCaoRequestDTO;
import com.webbandientu.server.DTO.BannerQuangCaoResponseDTO;
import com.webbandientu.server.Service.BannerQuangCaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/banner-quang-cao")
public class BannerQuangCaoController {

    @Autowired
    private BannerQuangCaoService bannerQuangCaoService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BannerQuangCaoResponseDTO> createBanner(
            @RequestPart("banner") BannerQuangCaoRequestDTO bannerDTO,
            @RequestPart("image") MultipartFile image) throws IOException {
        BannerQuangCaoResponseDTO createdBanner = bannerQuangCaoService.createBanner(bannerDTO, image);
        return ResponseEntity.ok(createdBanner);
    }

    @GetMapping("/{maBanner}")
    public ResponseEntity<BannerQuangCaoResponseDTO> getBannerById(@PathVariable String maBanner) {
        return bannerQuangCaoService.getBannerById(maBanner)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<BannerQuangCaoResponseDTO>> getAllBanners() {
        List<BannerQuangCaoResponseDTO> banners = bannerQuangCaoService.getAllBanners();
        return ResponseEntity.ok(banners);
    }

    @PutMapping(value = "/{maBanner}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BannerQuangCaoResponseDTO> updateBanner(
            @PathVariable String maBanner,
            @RequestPart("banner") BannerQuangCaoRequestDTO bannerDTO,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
        BannerQuangCaoResponseDTO updatedBanner = bannerQuangCaoService.updateBanner(maBanner, bannerDTO, image);
        return ResponseEntity.ok(updatedBanner);
    }

    @DeleteMapping("/{maBanner}")
    public ResponseEntity<Void> deleteBanner(@PathVariable String maBanner) {
        bannerQuangCaoService.deleteBanner(maBanner);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/active")
    public ResponseEntity<List<BannerQuangCaoResponseDTO>> getActiveBanners() {
        List<BannerQuangCaoResponseDTO> activeBanners = bannerQuangCaoService.getActiveBanners(LocalDateTime.now());
        return ResponseEntity.ok(activeBanners);
    }

    @PutMapping("/{maBanner}/activate")
    public ResponseEntity<BannerQuangCaoResponseDTO> activateBanner(@PathVariable String maBanner) {
        BannerQuangCaoResponseDTO activatedBanner = bannerQuangCaoService.activateBanner(maBanner);
        return ResponseEntity.ok(activatedBanner);
    }
}