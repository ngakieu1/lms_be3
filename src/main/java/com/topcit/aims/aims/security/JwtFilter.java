package com.topcit.aims.aims.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final UserDetailsService userDetailsService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request){
        String path = request.getServletPath();
        return path.startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                Claims claims = jwtProvider.getClaims(token);
                String username = claims.getSubject();

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // 1. GỌI DATABASE: Kéo toàn bộ thông tin User (bao gồm Role và tất cả Permissions)
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // 2. Chuyển quyền từ DB sang một List có thể chỉnh sửa
                    List<GrantedAuthority> authorities = new ArrayList<>(userDetails.getAuthorities());

                    // 3. GIỮ LẠI LOGIC CŨ CỦA BẠN: Tự động cấp ROLE_TEACHER tổng quát nếu là giáo viên
                    boolean isTeacher = authorities.stream()
                            .anyMatch(a -> a.getAuthority().startsWith("ROLE_TEACHER_"));
                    if (isTeacher) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_TEACHER"));
                    }

                    //System.out.println("USER ĐANG REQUEST: " + username);
                    //System.out.println("AUTHORITIES ĐƯỢC NẠP VÀO: " + authorities);
                    // ^^^ Dòng log này bây giờ sẽ in ra: [ROLE_TEACHER_HOMEROOM, VIEW_DOC, DOC_UPLOAD, ROLE_TEACHER]

                    // 4. Set Authentication vào Context
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, // Truyền userDetails vào đây sẽ tốt hơn là chỉ truyền username string
                                    null,
                                    authorities  // Danh sách quyền đã có đầy đủ VIEW_DOC
                            );

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                // Đề phòng trường hợp Token hết hạn hoặc không hợp lệ
                System.out.println("Lỗi xác thực JWT: " + e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}
// ROLE_TEACHER_HOMEROOM, ROLE_TEACHER_ENGLISH