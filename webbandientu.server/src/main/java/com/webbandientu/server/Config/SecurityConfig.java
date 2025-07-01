package com.webbandientu.server.Config;


import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Security.CustomAccessDeniedHandler;
import com.webbandientu.server.Security.CustomAuthenticationEntryPoint;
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
    
    private final CustomAuthenticationEntryPoint authenticationEntryPoint; // ✅ Inject
    private final CustomAccessDeniedHandler accessDeniedHandler;           // ✅ Inject


    /**
     * Cấu hình bảo mật Spring Security
     * - Tắt CSRF (do dùng JWT, không dùng session)
     * - Cấu hình các URL được phép truy cập
     * - Gán custom entrypoint & access denied handler để trả JSON chuẩn
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll() // Không yêu cầu login
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("QuanTri") // Phải có role quản trị
                .anyRequest().authenticated() // Các request khác yêu cầu login
            )
            // Khi lỗi 401 hoặc 403, dùng class custom thay vì lỗi mặc định
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )
            .addFilterBefore(
                new JwtAuthenticationFilter(jwtTokenUtil, taiKhoanRepository),
                UsernamePasswordAuthenticationFilter.class
            );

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
