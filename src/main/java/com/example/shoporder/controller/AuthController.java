package com.example.shoporder.controller;

import com.example.shoporder.dto.AuthResponse;
import com.example.shoporder.dto.LoginRequest;
import com.example.shoporder.dto.RegisterRequest;
import com.example.shoporder.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 接收「註冊」和「登入」HTTP 請求的入口。
 * 它自己不做任何邏輯，只負責接收請求、呼叫 AuthService、把結果回傳。
 */
@RestController
@RequestMapping("/api/auth")  // 這個 Controller 下的所有路徑都以 /api/auth 開頭
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/register
    // @RequestBody：把請求的 JSON 內容自動轉成 RegisterRequest 物件
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
