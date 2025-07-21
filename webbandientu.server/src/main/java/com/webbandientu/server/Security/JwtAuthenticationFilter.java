package com.webbandientu.server.Security;

import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtTokenUtil;
    private final TaiKhoanRepository taiKhoanRepository;

    public JwtAuthenticationFilter(JwtTokenUtil jwtTokenUtil, TaiKhoanRepository taiKhoanRepository) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            if (jwtTokenUtil.validateToken(token)) {
                String maTaiKhoan = jwtTokenUtil.getUserIdFromToken(token);
                TaiKhoanEntity tk = taiKhoanRepository.findById(maTaiKhoan).orElse(null);

                if (tk != null && !tk.isDaXoa() && token.equals(tk.getToken())) {
                    List<SimpleGrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + tk.getVaiTro())
                    );
                    tk.setLastLoginAt(LocalDateTime.now());
                    taiKhoanRepository.save(tk);

                    // ✅ FIX: gán email làm principal để dùng principal.getName()
                    UsernamePasswordAuthenticationToken authentication =
                    	    new UsernamePasswordAuthenticationToken(tk, null, authorities);

                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    // 👉 Log để kiểm tra
                    System.out.println("✅ Đã xác thực: " + tk.getEmail());
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
