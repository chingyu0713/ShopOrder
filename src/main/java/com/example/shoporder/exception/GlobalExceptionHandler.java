package com.example.shoporder.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 全域例外處理器：攔截所有 Controller 拋出的例外，統一轉成 JSON 格式回傳給呼叫者。
 *
 * 沒有它之前：Service 拋出 RuntimeException → Spring 不知道怎麼處理 → 回 403 空白回應
 * 有了它之後：同樣的例外 → 這裡攔截 → 回 {"status":400,"message":"只有待付款..."}
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 攔截我們自己在 Service 層丟出的 RuntimeException（業務邏輯錯誤）
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)   // 400
                .body(errorBody(400, ex.getMessage()));
    }

    // 攔截 Spring Security 的權限不足例外（@PreAuthorize 擋下來的）
    // 讓它回 403 JSON，而不是 403 空白頁
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)      // 403
                .body(errorBody(403, "權限不足"));
    }

    // 兜底：攔截所有預料之外的例外，避免把系統內部的錯誤細節洩漏給外部
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)   // 500
                .body(errorBody(500, "系統發生未預期的錯誤，請聯絡管理員"));
    }

    private Map<String, Object> errorBody(int status, String message) {
        return Map.of(
                "status", status,
                "message", message,
                "timestamp", LocalDateTime.now().toString()
        );
    }
}
