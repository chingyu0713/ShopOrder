package com.example.shoporder.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 的總設定檔：
 * 決定「哪些 API 不用登入就能用」「哪些 API 需要登入才能用」
 * 以及把 JWT 守門員加進每個請求的處理流程裡。
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // 啟用方法層級的權限控管，讓 @PreAuthorize 能在 Controller 上使用
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 關閉 CSRF 保護：因為我們用 JWT（無狀態），不需要這個傳統的網頁防護機制
            .csrf(csrf -> csrf.disable())

            // 設定為「無狀態」：每個請求都靠 JWT 自己驗證身份，伺服器不記住任何 Session
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 設定哪些路徑需要驗證、哪些不需要
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()               // 註冊、登入：不需要 Token
                .requestMatchers("/h2-console/**").permitAll()              // H2 管理介面：開發時開放
                .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll() // 瀏覽商品：不需要登入
                .anyRequest().authenticated()                               // 其他所有 API：都需要 Token
            )

            // 允許 H2 Console 使用 iframe（H2 網頁介面的技術需求）
            .headers(headers ->
                headers.frameOptions(frame -> frame.disable()))

            // 把 JWT 守門員插入到 Spring Security 的處理鏈裡
            // 每個請求都會先經過 JwtAuthenticationFilter，再繼續後面的流程
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 密碼加密器：使用 BCrypt 演算法（業界標準，同一個密碼每次加密結果都不同）
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 讓 AuthService 可以使用 Spring Security 的驗證管理器
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}
