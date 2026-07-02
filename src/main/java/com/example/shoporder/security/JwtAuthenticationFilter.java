package com.example.shoporder.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 每一個 HTTP 請求進來時，這個「守門員」都會先攔截，
 * 檢查請求裡有沒有帶 JWT Token、Token 是否合法。
 * 合法 → 讓 Spring Security 知道「這個人已經通過驗證」。
 * 不合法或沒有 Token → 直接放行（但沒有身份），之後若碰到需要登入的 API 就會被擋。
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        // 從請求的 Header 裡取出 Authorization 欄位
        // 格式：Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
        final String authHeader = request.getHeader("Authorization");

        // 沒有 Token 或格式不對 → 不處理，直接讓請求繼續走
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 把「Bearer 」這 7 個字去掉，取出純粹的 Token 字串
        final String jwt = authHeader.substring(7);
        final String email = jwtUtil.extractEmail(jwt);

        // Email 取出成功 且 這個請求還沒有被驗證過
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            if (jwtUtil.isTokenValid(jwt, userDetails)) {
                // Token 合法 → 建立「已驗證」的身份物件，存進 Spring Security 的記憶體裡
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 不管有沒有 Token，最後都要讓請求繼續往下走（不能卡在這裡）
        filterChain.doFilter(request, response);
    }
}
