package com.webbandientu.server.Security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.webbandientu.server.Request.ApiResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Lớp này xử lý khi người dùng đã đăng nhập nhưng không có quyền (ví dụ không đúng role).
 * Spring Security sẽ tự động gọi vào đây thay vì trả về trang lỗi mặc định.
 * Mục đích: trả về JSON chuẩn ApiResponse với thông báo rõ ràng.
 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
    	response.setContentType("application/json; charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        // Tạo phản hồi chuẩn
        ApiResponse<Object> apiResponse = new ApiResponse<>(403, "Bạn không có quyền truy cập tài nguyên này", null);

        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);

        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(apiResponse));
    }
}

