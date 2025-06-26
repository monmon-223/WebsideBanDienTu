package com.webbandientu.server.Util;

import io.jsonwebtoken.*;
import org.springframework.stereotype.Component;
import java.util.Date;

/**
 * Lớp tiện ích để tạo và xác minh JWT token
 */
@Component
public class JwtUtil {

    // Khóa bí mật để ký token (nên lưu trong biến môi trường thực tế)
    private final String SECRET_KEY = "your-secret-key";

    /**
     * Sinh JWT từ username
     */
    public String generateToken(String username) {
        return Jwts.builder()
            .setSubject(username) // gắn username vào token
            .setIssuedAt(new Date()) // thời điểm tạo
            .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // hết hạn sau 24h
            .signWith(SignatureAlgorithm.HS256, SECRET_KEY) // ký bằng thuật toán HS256
            .compact(); // trả về chuỗi token
    }

    /**
     * Trích xuất username từ JWT
     */
    public String extractUsername(String token) {
        return Jwts.parser()
            .setSigningKey(SECRET_KEY)
            .parseClaimsJws(token)
            .getBody()
            .getSubject(); // lấy subject = username
    }

    /**
     * Kiểm tra token có hợp lệ không
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false; // token không hợp lệ, hết hạn hoặc sai định dạng
        }
    }
}
