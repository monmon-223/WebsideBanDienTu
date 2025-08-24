package com.webbandientu.server.Controller;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.webbandientu.server.Config.PasswordConfig;
import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Entity.ThongTinNguoiDungEntity;
import com.webbandientu.server.Request.DangKyRequest;
import com.webbandientu.server.Request.OtpRequest.ResetPasswordRequest;
import com.webbandientu.server.Request.OtpRequest.SendOtpRequest;
import com.webbandientu.server.Request.OtpRequest.VerifyOtpRequest;
import com.webbandientu.server.Security.JwtTokenUtil;
import com.webbandientu.server.Service.OTPService;
import com.webbandientu.server.Service.TaiKhoanService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	@Autowired
    private TaiKhoanService taiKhoanService;
	@Autowired
    private JwtTokenUtil jwtTokenUtil;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private OTPService otpService;

    @Value("${google.client-id}")
    private String googleClientId;

    /**
     * 📌 Đăng nhập bằng Email và Mật khẩu
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email");
        String matKhau = loginData.get("matKhau");

        // ✅ Tìm tài khoản theo email
        TaiKhoanEntity tk = taiKhoanService.getByEmail(email).orElse(null);

        // ❌ Không tồn tại hoặc sai mật khẩu
        if (tk == null || !passwordEncoder.matches(matKhau, tk.getMatKhau())) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("status", "fail", "message", "Email hoặc mật khẩu không chính xác"));
        }

        // ❌ Tài khoản bị xoá hoặc vô hiệu hóa
        if (tk.isDaXoa()) {
            return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("status", "fail", "message", "Tài khoản đã bị xóa hoặc vô hiệu hóa"));
        }

        // ✅ Tạo JWT token và lưu
        String token = jwtTokenUtil.generateToken(tk.getMaTaiKhoan(), tk.getEmail(), tk.getVaiTro());
        tk.setToken(token);
        tk.setLastLoginAt(LocalDateTime.now());
        taiKhoanService.updateLoginInfo(tk.getMaTaiKhoan(), token, LocalDateTime.now());

        // ✅ Lấy thông tin người dùng kèm theo
        ThongTinNguoiDungEntity thongTin = taiKhoanService.getThongTinByTaiKhoanId(tk.getMaTaiKhoan()).orElse(null);

        Map<String, Object> res = new HashMap<>();
        res.put("status", "success");
        res.put("message", "Đăng nhập thành công");
        res.put("token", token);
        res.put("role", tk.getVaiTro());
        res.put("maTaiKhoan", tk.getMaTaiKhoan());
        res.put("email", tk.getEmail());
        res.put("hoTen", thongTin != null ? thongTin.getHoTen() : "");
        res.put("gioiTinh", thongTin != null ? thongTin.getGioiTinh() : "");
        res.put("anhDaiDien", thongTin != null ? thongTin.getAnhDaiDien() : "");
        res.put("soDienThoai", thongTin != null ? thongTin.getDienThoai() : "");

        return ResponseEntity.ok(res);
    }

    /**
     * 📌 Đăng nhập bằng Google OAuth2 (idToken)
     */
    @PostMapping("/google")
    public ResponseEntity<?> loginWithGoogle(@RequestBody Map<String, String> body) {
        String idTokenString = body.get("credential");
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), JacksonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "fail", "message", "Token không hợp lệ"));
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String name = (String) payload.get("name");
            String picture = (String) payload.get("picture");

            // ✅ Kiểm tra xem tài khoản đã tồn tại chưa
            TaiKhoanEntity tk = taiKhoanService.getByEmail(email).orElse(null);

            if (tk == null) {
                // Nếu chưa tồn tại -> tạo mới với vai trò Khách Hàng
                tk = new TaiKhoanEntity();
                tk.setEmail(email);
                // Google login không cần mật khẩu, nhưng để an toàn vẫn tạo password random
                String rawPassword = PasswordConfig.generateSecurePassword();
                tk.setMatKhau(passwordEncoder.encode(rawPassword));
                tk.setVaiTro("KhachHang");
                taiKhoanService.save(tk);

                ThongTinNguoiDungEntity info = new ThongTinNguoiDungEntity();
                info.setTaiKhoan(tk);
                info.setHoTen(name);
                info.setAnhDaiDien(picture);
                info.setGioiTinh("Khac");
                taiKhoanService.saveThongTin(info);
            }

            // Nếu tài khoản đã tồn tại (đăng ký thủ công), KHÔNG cần kiểm tra mật khẩu, chỉ cấp token
            String token = jwtTokenUtil.generateToken(tk.getMaTaiKhoan(), tk.getEmail(), tk.getVaiTro());
            tk.setToken(token);
            tk.setLastLoginAt(LocalDateTime.now());
            taiKhoanService.updateLoginInfo(tk.getMaTaiKhoan(), token, LocalDateTime.now());


            ThongTinNguoiDungEntity thongTin = taiKhoanService.getThongTinByTaiKhoanId(tk.getMaTaiKhoan()).orElse(null);

            Map<String, Object> res = new HashMap<>();
            res.put("status", "success");
            res.put("token", token != null ? token : "");
            res.put("email", tk.getEmail() != null ? tk.getEmail() : "");
            res.put("hoTen", thongTin != null && thongTin.getHoTen() != null ? thongTin.getHoTen() : name);
            res.put("anhDaiDien", thongTin != null && thongTin.getAnhDaiDien() != null ? thongTin.getAnhDaiDien() : picture);
            res.put("maTaiKhoan", tk.getMaTaiKhoan() != null ? tk.getMaTaiKhoan() : "");
            res.put("role", tk.getVaiTro() != null ? tk.getVaiTro() : "");

            return ResponseEntity.ok(res);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "fail", "message", "Lỗi xác minh token Google"));
        }
    }


    
    /**
     * 📌 Đăng nhập bằng Facebook OAuth2 (accessToken)
     */
    @PostMapping("/facebook")
    public ResponseEntity<?> loginWithFacebook(@RequestBody Map<String, String> body) {
        String accessToken = body.get("accessToken");
        if (accessToken == null || accessToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "fail", "message", "Access token không hợp lệ"));
        }

        try {
            // 📡 Gọi Facebook Graph API để lấy thông tin người dùng
            String url = "https://graph.facebook.com/me?fields=id,name,email,picture&access_token=" + accessToken;
            java.net.URL fbUrl = new java.net.URL(url);
            java.io.InputStream is = fbUrl.openStream();
            java.util.Scanner scanner = new java.util.Scanner(is).useDelimiter("\\A");
            String result = scanner.hasNext() ? scanner.next() : "";

            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> fbData = objectMapper.readValue(result, Map.class);

            String email = (String) fbData.get("email"); // Facebook có thể không trả email
            String name = (String) fbData.get("name");
            Map picture = (Map) fbData.get("picture");
            Map data = (Map) picture.get("data");
            String pictureUrl = (String) data.get("url");

            if (email == null || email.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "fail", "message", "Không thể lấy email từ tài khoản Facebook"));
            }

            // 🔍 Tìm hoặc tạo tài khoản
            TaiKhoanEntity tk = taiKhoanService.getByEmail(email).orElse(null);
            if (tk == null) {
                String randomPassword = PasswordConfig.generateSecurePassword();
                String encodedPassword = passwordEncoder.encode(randomPassword);
                
                tk.setEmail(email);
                tk.setMatKhau(encodedPassword);
                tk.setVaiTro("KhachHang");

                taiKhoanService.save(tk);

                ThongTinNguoiDungEntity thongTin = new ThongTinNguoiDungEntity();
                thongTin.setTaiKhoan(tk);
                thongTin.setHoTen(name);
                thongTin.setAnhDaiDien(pictureUrl);

                taiKhoanService.saveThongTin(thongTin);
            }

            // 🎫 Tạo token
            String token = jwtTokenUtil.generateToken(tk.getMaTaiKhoan(), tk.getEmail(), tk.getVaiTro());
            tk.setToken(token);
            tk.setLastLoginAt(LocalDateTime.now());
            taiKhoanService.updateLoginInfo(tk.getMaTaiKhoan(), token, LocalDateTime.now());


            ThongTinNguoiDungEntity thongTin = taiKhoanService.getThongTinByTaiKhoanId(tk.getMaTaiKhoan()).orElse(null);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("token", token);
            response.put("email", tk.getEmail());
            response.put("hoTen", thongTin != null && thongTin.getHoTen() != null ? thongTin.getHoTen() : name);
            response.put("anhDaiDien", thongTin != null && thongTin.getAnhDaiDien() != null ? thongTin.getAnhDaiDien() : picture);
            response.put("maTaiKhoan", tk.getMaTaiKhoan() != null ? tk.getMaTaiKhoan() : "");
            response.put("role", tk.getVaiTro() != null ? tk.getVaiTro() : "");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "fail", "message", "Lỗi xác minh Facebook token"));
        }
    }

    /**
     * 📌 Đăng ký tài khoản thông thường
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody DangKyRequest request) {
        if (taiKhoanService.getByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "fail", "message", "Email đã tồn tại trong hệ thống"));
        }

        String encodedPassword = passwordEncoder.encode(request.getMatKhau());

        TaiKhoanEntity taiKhoan = new TaiKhoanEntity();
        taiKhoan.setEmail(request.getEmail());
        taiKhoan.setMatKhau(encodedPassword);
        taiKhoan.setVaiTro("KhachHang");

        taiKhoanService.save(taiKhoan);


        ThongTinNguoiDungEntity thongTin = new ThongTinNguoiDungEntity();
        thongTin.setTaiKhoan(taiKhoan);
        thongTin.setHoTen(request.getHoTen());
        thongTin.setDienThoai(request.getDienThoai());
        thongTin.setGioiTinh(request.getGioiTinh());

        taiKhoanService.saveThongTin(thongTin);

        return ResponseEntity.ok(Map.of("status", "success", "message", "Đăng ký thành công"));
    }

    /**
     * 📌 Gửi mã OTP khi quên mật khẩu
     */
    @PostMapping("/send-otp-quen-mk")
    public ResponseEntity<?> sendOtp(@RequestBody SendOtpRequest request) {
        String message = request.getCustomMessage() != null && !request.getCustomMessage().isEmpty()
                ? request.getCustomMessage()
                : "Bạn đã yêu cầu đặt lại mật khẩu trên hệ thống";

        boolean sent = otpService.sendOTP(request.getEmail(), message);
        if (sent) {
            return ResponseEntity.ok(Map.of("status", "success", "message", "OTP đã được gửi đến email của bạn"));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "fail", "message", "Email không tồn tại hoặc bị vô hiệu hóa"));
        }
    }

    /**
     * 📌 Xác minh mã OTP
     */
    @PostMapping("/verify-otp-quen-mk")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest request) {
        boolean valid = otpService.verifyOTP(request.getEmail(), request.getOtp());
        if (valid) {
            return ResponseEntity.ok(Map.of("status", "success", "message", "OTP hợp lệ, bạn có thể đặt lại mật khẩu"));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "fail", "message", "OTP không đúng hoặc đã hết hạn"));
        }
    }

    /**
     * 📌 Đặt lại mật khẩu mới sau khi xác minh OTP
     */
    @PostMapping("/reset-password-quen-mk")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        boolean reset = otpService.resetPassword(request.getEmail(), request.getOtp(), request.getNewPassword());
        if (reset) {
            return ResponseEntity.ok(Map.of("status", "success", "message", "Mật khẩu đã được đặt lại thành công"));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "fail", "message", "Không thể đặt lại mật khẩu. Vui lòng kiểm tra OTP hoặc thử lại"));
        }
    }

}