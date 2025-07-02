package com.webbandientu.server.Config;


import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Security.JwtAuthenticationFilter;
import com.webbandientu.server.Security.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity; // ✅ THÊM DÒNG NÀY để Spring Boot biết đây là cấu hình bảo mật
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity; // vẫn cần import

@Configuration // ✅ Đánh dấu đây là một class cấu hình Spring
@EnableWebSecurity // ✅ Kích hoạt tính năng bảo mật cho Spring Security
@RequiredArgsConstructor // ✅ Tự động tạo constructor cho các field final
public class SecurityConfig {

    // ✅ Inject các class cần thiết
    private final JwtTokenUtil jwtTokenUtil; // Xử lý JWT
    private final TaiKhoanRepository taiKhoanRepository; // Truy vấn người dùng từ DB

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // ✅ Tắt CSRF vì không dùng cookie/session (dùng JWT)
        http.csrf().disable()

            // ✅ Không tạo session (stateless), vì sử dụng JWT
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()

            // ✅ Cấu hình quyền truy cập các đường dẫn
//            .authorizeHttpRequests(auth -> auth
//                .requestMatchers("/api/auth/**").permitAll() // Không cần login với auth API
//                .requestMatchers("/api/admin/**").hasRole("QuanTri") // Cần role ADMIN
//                .anyRequest().authenticated() // Tất cả route khác đều yêu cầu đăng nhập
//            )

            // ✅ Thêm filter để kiểm tra JWT trước khi xử lý Username/Password
            .addFilterBefore(
                new JwtAuthenticationFilter(jwtTokenUtil, taiKhoanRepository),
                UsernamePasswordAuthenticationFilter.class
            );

        // ✅ Trả về chuỗi filter đã cấu hình
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        // ✅ Cấu hình authentication manager dùng để xác thực login
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // ✅ Dùng BCrypt để mã hoá password
        return new BCryptPasswordEncoder();
    }
}
