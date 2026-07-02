package com.example.shoporder.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 的工具類別：負責「產生 Token」和「驗證 Token」。
 * Token 就是一串加密字串，使用者登入成功後拿到它，
 * 之後每次發請求都帶著它，伺服器用這裡的方法驗證它是否合法。
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;        // 從 application.yml 讀入密鑰

    @Value("${jwt.expiration}")
    private long expiration;      // 從 application.yml 讀入有效期（毫秒）

    // 把密鑰字串轉成 JwtUtil 使用的加密金鑰物件
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // 產生 Token：把使用者的 Email 放進 Token 裡，用密鑰簽名後產出一串加密字串
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())              // 把 Email 存進 Token
                .issuedAt(new Date())                            // 發行時間：現在
                .expiration(new Date(System.currentTimeMillis() + expiration)) // 到期時間
                .signWith(getSigningKey())                       // 用密鑰簽名
                .compact();                                      // 產出最終的字串
    }

    // 從 Token 裡取出 Email
    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // 驗證 Token：Email 吻合 且 尚未過期 → 合法
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String email = extractEmail(token);
        return email.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        Date expirationDate = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration();
        return expirationDate.before(new Date());
    }
}
