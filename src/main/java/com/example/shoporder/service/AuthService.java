package com.example.shoporder.service;

import com.example.shoporder.dto.AuthResponse;
import com.example.shoporder.dto.LoginRequest;
import com.example.shoporder.dto.RegisterRequest;
import com.example.shoporder.entity.Role;
import com.example.shoporder.entity.User;
import com.example.shoporder.repository.UserRepository;
import com.example.shoporder.security.CustomUserDetailsService;
import com.example.shoporder.security.JwtUtil;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 處理「註冊」和「登入」的商業邏輯。
 * 這是第一個 Service 類別，負責協調 Repository（查資料庫）
 * 和 Security（加密密碼、產生 Token）之間的工作。
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    // 建構子注入（Constructor Injection）：
    // Spring 啟動時，看到這個類別需要這四個東西，會自動把它們「注入」進來。
    // 不需要我們自己 new 這些物件，Spring 幫我們管。
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       CustomUserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    public AuthResponse register(RegisterRequest request) {
        // 1. 檢查 Email 是否已被使用
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("此 Email 已被註冊");
        }

        // 2. 建立新使用者，密碼用 BCrypt 加密後才存進資料庫（絕對不能存明文密碼）
        User user = new User(
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getName(),
                request.getPhone(),
                Role.CUSTOMER
        );
        userRepository.save(user);

        // 3. 產生 JWT Token 並回傳
        String token = jwtUtil.generateToken(userDetailsService.loadUserByUsername(user.getEmail()));
        return new AuthResponse(token, user.getEmail(), user.getName(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        // 1. 用 Email 找使用者，找不到直接回錯誤（故意不說「Email 不存在」，避免洩露哪些帳號存在）
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email 或密碼錯誤"));

        // 2. 驗證密碼：拿輸入的明文密碼，跟資料庫裡的加密密碼做比對
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Email 或密碼錯誤");
        }

        // 3. 密碼正確 → 產生 JWT Token 並回傳
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);
        return new AuthResponse(token, user.getEmail(), user.getName(), user.getRole().name());
    }
}
