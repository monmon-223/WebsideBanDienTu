package com.webbandientu.server.Security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.webbandientu.server.Request.ApiResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;


//**
//* Lớp này xử lý khi người dùng chưa đăng nhập hoặc JWT không hợp lệ.
//* Khi xảy ra lỗi, Spring Security sẽ gọi vào đây thay vì trả về HTML mặc định.
//* Mục đích: trả về JSON dạng ApiResponse với thông báo rõ ràng.
//*/


@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

   @Override
   public void commence(HttpServletRequest request,
                        HttpServletResponse response,
                        AuthenticationException authException) throws IOException, ServletException {
	   
	   response.setContentType("application/json; charset=UTF-8");
	    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
       // Tạo đối tượng phản hồi chuẩn ApiResponse
	    ApiResponse<Object> apiResponse = new ApiResponse<>(403, "Truy cập bị từ chối", null);


       // Thiết lập content-type là JSON
       response.setContentType("application/json");
       response.setStatus(HttpServletResponse.SC_FORBIDDEN);

       // Gửi JSON response
       ObjectMapper mapper = new ObjectMapper();
       response.getWriter().write(mapper.writeValueAsString(apiResponse));
   }
}
