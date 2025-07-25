package com.webbandientu.server.AdminController;

import com.webbandientu.server.DTO.DoanhThuTheoThangDTO;
import com.webbandientu.server.DTO.TrangThaiDonHangTheoThangDTO;
import com.webbandientu.server.Request.ApiResponse;
import com.webbandientu.server.Service.ThongKeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/thong-ke")
public class ThongKeController {

    @Autowired
    private ThongKeService thongKeService;

    // ✅ API: Thống kê doanh thu theo từng tháng
    @GetMapping("/doanh-thu-theo-thang")
    public ApiResponse<List<DoanhThuTheoThangDTO>> getDoanhThuTheoThang() {
        try {
            List<DoanhThuTheoThangDTO> result = thongKeService.getDoanhThuTheoThang();
            return new ApiResponse<>(200, "Thống kê doanh thu theo tháng", result);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi khi thống kê doanh thu theo tháng: " + e.getMessage(), null);
        }
    }
    
    @GetMapping("/doanh-thu-2-thang")
    public ApiResponse<Map<String, Long>> getDoanhThu2Thang(
            @RequestParam int nam,
            @RequestParam int thang
    ) {
        try {
            var result = thongKeService.getDoanhThu2ThangGanNhat(nam, thang);
            return new ApiResponse<>(200, "Doanh thu 2 tháng gần nhất", result);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi khi lấy doanh thu 2 tháng: " + e.getMessage(), null);
        }
    }



    // ✅ API: Tổng doanh thu toàn hệ thống
    @GetMapping("/doanh-thu-tong")
    public ApiResponse<Long> getTongDoanhThu() {
        try {
            Long total = thongKeService.getTongDoanhThu();
            return new ApiResponse<>(200, "Tổng doanh thu toàn hệ thống", total);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi khi lấy tổng doanh thu: " + e.getMessage(), null);
        }
    }

    // ✅ API: Tổng doanh thu của 1 tháng cụ thể
    @GetMapping("/doanh-thu-thang")
    public ApiResponse<Long> getDoanhThuThang(
            @RequestParam int nam,
            @RequestParam int thang
    ) {
        try {
            Long total = thongKeService.getTongDoanhThuThang(nam, thang);
            return new ApiResponse<>(200, "Tổng doanh thu tháng " + thang + "/" + nam, total);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi khi thống kê doanh thu tháng: " + e.getMessage(), null);
        }
    }

    // ✅ API: Doanh thu trong khoảng thời gian bất kỳ
    @GetMapping("/doanh-thu-khoangThoiGian")
    public ApiResponse<Long> getDoanhThuTrongKhoang(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        try {
            Long total = thongKeService.getTongDoanhThuTrongKhoang(from, to);
            return new ApiResponse<>(200, "Tổng doanh thu từ " + from.toLocalDate() + " đến " + to.toLocalDate(), total);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi khi thống kê doanh thu trong khoảng thời gian: " + e.getMessage(), null);
        }
    }
    
    @GetMapping("/don-hang/tong")
    public ApiResponse<Long> getTongSoDonHang() {
        try {
            Long count = thongKeService.getTongSoDonHang();
            return new ApiResponse<>(200, "Tổng số đơn hàng", count);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi thống kê đơn hàng: " + e.getMessage(), null);
        }
    }
    
    @GetMapping("/don-hang/trang-thai-theo-thang")
    public ApiResponse<List<TrangThaiDonHangTheoThangDTO>> getThongKeTrangThaiTheoThang(
            @RequestParam int nam,
            @RequestParam int thang) {
        try {
            List<TrangThaiDonHangTheoThangDTO> result = thongKeService.getThongKeTrangThaiTheoThang(nam, thang);

            // Gán lại giá trị năm và tháng cho từng DTO
            for (TrangThaiDonHangTheoThangDTO dto : result) {
                dto.setNam(nam);
                dto.setThang(thang);
            }

            return new ApiResponse<>(200, "Thống kê đơn theo trạng thái trong tháng " + thang + "/" + nam, result);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi khi thống kê trạng thái đơn hàng theo tháng: " + e.getMessage(), null);
        }
    }




    
    @GetMapping("/don-hang/thang")
    public ApiResponse<Long> getDonHangThang(
            @RequestParam int nam,
            @RequestParam int thang) {
        try {
            Long count = thongKeService.getSoDonHangThang(nam, thang);
            return new ApiResponse<>(200, "Tổng đơn hàng tháng " + thang + "/" + nam, count);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi thống kê đơn hàng theo tháng: " + e.getMessage(), null);
        }
    }
    
    @GetMapping("/don-hang-2-thang")
    public ApiResponse<Map<String, Long>> getDonHang2ThangGanNhat(
            @RequestParam int nam,
            @RequestParam int thang
    ) {
    	try {
    		Map<String, Long> result = thongKeService.getDonHang2ThangGanNhat(nam, thang);
            return new ApiResponse<>(200, "Số đơn hàng 2 tháng gần nhất", result);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi khi lấy đơn hàng 2 tháng: " + e.getMessage(), null);
        }
      
    }

    
   



}
