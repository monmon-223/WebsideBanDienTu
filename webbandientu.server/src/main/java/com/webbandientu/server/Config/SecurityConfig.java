package com.webbandientu.server.Config;

import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Security.CustomAccessDeniedHandler;
import com.webbandientu.server.Security.CustomAuthenticationEntryPoint;
import com.webbandientu.server.Security.JwtAuthenticationFilter;
import com.webbandientu.server.Security.JwtTokenUtil;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	@Autowired
    private JwtTokenUtil jwtTokenUtil;
	@Autowired
    private TaiKhoanRepository taiKhoanRepository;
	@Autowired
	private CustomAuthenticationEntryPoint authenticationEntryPoint;
	@Autowired
	private CustomAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
        .cors() // ✅ Bật CORS (phần này quan trọng)
        .and()
        .csrf().disable()
        .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        .and()
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/auth/**").permitAll()
            .requestMatchers("/api/public/**").permitAll()
//            .requestMatchers("/**").permitAll()
            .requestMatchers("/uploads/**").permitAll()
            .requestMatchers("/api/don-hang/callback-thanh-toan").permitAll()
            
            // ✅ Thêm phần này để frontend không cần token
            .requestMatchers("/", "/index.html", "/favicon.ico", "/logo.png").permitAll()
            .requestMatchers("/assets/**").permitAll()

            // ✅ Cho phép frontend load các file Vue SPA tĩnh
            .requestMatchers("/*.js", "/*.css", "/*.woff2", "/*.ttf").permitAll()
            
            .requestMatchers("/api/admin/**").hasRole("QuanTri")
            .requestMatchers("/api/admin/**").hasRole("NhanVien")
            .anyRequest().authenticated()
        )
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
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
