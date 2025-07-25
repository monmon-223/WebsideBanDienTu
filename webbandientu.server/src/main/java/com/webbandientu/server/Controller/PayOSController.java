package com.webbandientu.server.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.webbandientu.server.Config.PayOSConfig;
import com.webbandientu.server.Entity.DonHangEntity;
import com.webbandientu.server.Service.DonHangService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payos")
public class PayOSController {

    @Autowired
    private DonHangService donHangService;

    @Autowired
    private PayOSConfig payOSConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * ✅ Hiển thị kết quả cho người dùng sau khi thanh toán (trên trình duyệt)
     */
    @GetMapping("/return")
    public ResponseEntity<String> handleReturnUrl(
            @RequestParam("orderCode") String orderCode,
            @RequestParam("status") String status) {

        String message;
        if ("PAID".equalsIgnoreCase(status)) {
            message = "✅ Thanh toán thành công cho đơn hàng #" + orderCode;
        } else if ("CANCELLED".equalsIgnoreCase(status)) {
            message = "❌ Đơn hàng #" + orderCode + " đã bị hủy";
        } else {
            message = "⚠️ Trạng thái thanh toán không xác định: " + status;
        }

        return ResponseEntity.ok(message);
    }

    /**
     * ✅ Webhook chính thức từ PayOS (bảo mật bằng signature)
     */
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(HttpServletRequest request) {
        try {
            // Đọc raw body
            String rawBody = IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);

            // Lấy header chữ ký
            String signatureHeader = request.getHeader("x-signature");
            if (signatureHeader == null || signatureHeader.isEmpty()) {
                return ResponseEntity.status(401).body("Thiếu chữ ký (x-signature)");
            }

            // Kiểm tra chữ ký hợp lệ không
            String checksumKey = payOSConfig.getChecksumKey();
            if (!isValidSignature(rawBody, signatureHeader, checksumKey)) {
                return ResponseEntity.status(401).body("Chữ ký không hợp lệ");
            }

            // Parse JSON thành map
            Map<String, Object> payload = objectMapper.readValue(rawBody, Map.class);
            Map<String, Object> data = (Map<String, Object>) payload.get("data");

            String orderCode = String.valueOf(data.get("orderCode"));
            String code = String.valueOf(payload.get("code")); // "00" = thanh toán thành công

            Optional<DonHangEntity> optional = donHangService.findByOrderCode(Long.parseLong(orderCode));
            if (optional.isEmpty()) {
                return ResponseEntity.badRequest().body("Không tìm thấy đơn hàng #" + orderCode);
            }

            DonHangEntity donHang = optional.get();

            // Cập nhật trạng thái dựa vào mã code
            if ("00".equals(code)) {
                donHang.setTrangThai("DangVanChuyen");
            } else {
                donHang.setTrangThai("DaHuy");
            }

            donHang.setNgayCapNhat(LocalDateTime.now());
            donHangService.updateDonHang(donHang.getMaDonHang(), donHang);

            return ResponseEntity.ok("✅ Cập nhật trạng thái đơn hàng thành công");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("❌ Lỗi xử lý webhook: " + e.getMessage());
        }
    }

    /**
     * ✅ Hàm kiểm tra chữ ký HMAC-SHA256
     */
    private boolean isValidSignature(String rawBody, String signature, String secretKey) {
        try {
            Mac hmacSha256 = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            hmacSha256.init(keySpec);
            byte[] hashBytes = hmacSha256.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
            String computedSignature = Base64.getEncoder().encodeToString(hashBytes);
            return computedSignature.equals(signature);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
