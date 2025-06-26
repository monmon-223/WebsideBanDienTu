package com.webbandientu.server.Config;


import com.webbandientu.server.Dao.TaiKhoanDao;
import com.webbandientu.server.Security.JwtAuthenticationFilter;
import com.webbandientu.server.Security.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenUtil jwtTokenUtil;
    private final TaiKhoanDao taiKhoanRepository;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS) // không dùng session
            .and()
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll() // cho phép không cần login
                .requestMatchers("/api/admin/**").hasRole("ADMIN") // yêu cầu role ADMIN
                .anyRequest().authenticated()
            )
            // chèn filter kiểm tra token trước khi xử lý xác thực
            .addFilterBefore(new JwtAuthenticationFilter(jwtTokenUtil, taiKhoanRepository),
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
