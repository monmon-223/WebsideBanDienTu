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

        // Lấy header Authorization
        String header = request.getHeader("Authorization");
        


        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7); // Bỏ "Bearer "

            if (jwtTokenUtil.validateToken(token)) {
                String maTaiKhoan = jwtTokenUtil.getUserIdFromToken(token);

                TaiKhoanEntity tk = taiKhoanRepository.findById(maTaiKhoan).orElse(null);

                // Kiểm tra: tài khoản tồn tại, chưa bị xoá, token đúng
                if (tk != null && !tk.isDaXoa() && token.equals(tk.getToken())) {

                    // Gán vai trò vào context để dùng phân quyền
                    List<SimpleGrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + tk.getVaiTro())
                    );

                    UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(tk, null, authorities);

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
                
                System.out.println("✅ User ID: " + tk.getMaTaiKhoan());
                System.out.println("✅ Vai trò: " + tk.getVaiTro());

                // Nếu muốn xem full authority
                SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                    .forEach(a -> System.out.println("✅ Authority: " + a.getAuthority()));

            }
        }

        // Cho phép request tiếp tục đi đến controller
        filterChain.doFilter(request, response);
    }
}
