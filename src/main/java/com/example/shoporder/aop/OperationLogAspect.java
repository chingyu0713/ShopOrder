package com.example.shoporder.aop;

import com.example.shoporder.dto.OrderResponse;
import com.example.shoporder.dto.ProductResponse;
import com.example.shoporder.entity.OperationLog;
import com.example.shoporder.entity.User;
import com.example.shoporder.repository.OperationLogRepository;
import com.example.shoporder.repository.UserRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * AOP 操作日誌切面。
 *
 * 「切面」的比喻：想像一棟大樓的每間辦公室（ProductService、OrderService）都需要打卡記錄。
 * 你可以在每間辦公室門口各放一台打卡機（在每個方法裡寫紀錄程式碼），
 * 但這樣每次要改打卡格式就要進每間辦公室改。
 *
 * AOP 的做法是：在大樓入口裝一套感應系統（Aspect），
 * 任何人進出任何辦公室，入口感應器自動記錄，辦公室裡面什麼都不用加。
 */
@Aspect
@Component
public class OperationLogAspect {

    private final OperationLogRepository logRepository;
    private final UserRepository userRepository;

    public OperationLogAspect(OperationLogRepository logRepository,
                               UserRepository userRepository) {
        this.logRepository = logRepository;
        this.userRepository = userRepository;
    }

    // ── Product 操作 ──────────────────────────────────────────────────────────

    // @Around("execution(...)")：「當某個方法被呼叫時，先執行我這裡的程式碼」
    // execution 裡的 * 代表任意回傳型別，(..) 代表任意參數
    @Around("execution(* com.example.shoporder.service.ProductService.createProduct(..))")
    public Object logCreateProduct(ProceedingJoinPoint pjp) throws Throwable {
        // pjp.proceed()：「真正去執行 createProduct 這個方法」
        // 在 proceed() 之前的程式碼 = 方法執行前；之後的 = 方法執行後
        ProductResponse result = (ProductResponse) pjp.proceed();
        saveLog("CREATE_PRODUCT", "Product", result.getId(),
                "建立商品：" + result.getName() + "，售價：" + result.getPrice());
        return result;
    }

    @Around("execution(* com.example.shoporder.service.ProductService.updateProduct(..))")
    public Object logUpdateProduct(ProceedingJoinPoint pjp) throws Throwable {
        ProductResponse result = (ProductResponse) pjp.proceed();
        saveLog("UPDATE_PRODUCT", "Product", result.getId(),
                "更新商品：" + result.getName() + "，售價：" + result.getPrice());
        return result;
    }

    // deleteProduct 回傳 void，pjp.proceed() 的結果是 null，直接回傳就好
    @Around("execution(* com.example.shoporder.service.ProductService.deleteProduct(..))")
    public Object logDeleteProduct(ProceedingJoinPoint pjp) throws Throwable {
        // 方法執行前先記下 id（執行後商品已刪，無法再查）
        Long productId = (Long) pjp.getArgs()[0];   // 第一個參數就是 id
        Object result = pjp.proceed();
        saveLog("DELETE_PRODUCT", "Product", productId, "刪除商品 ID：" + productId);
        return result;
    }

    // ── Order 操作 ────────────────────────────────────────────────────────────

    @Around("execution(* com.example.shoporder.service.OrderService.placeOrder(..))")
    public Object logPlaceOrder(ProceedingJoinPoint pjp) throws Throwable {
        OrderResponse result = (OrderResponse) pjp.proceed();
        saveLog("PLACE_ORDER", "Order", result.getId(),
                "下單：" + result.getOrderNo() + "，金額：" + result.getTotalAmount());
        return result;
    }

    @Around("execution(* com.example.shoporder.service.OrderService.cancelOrder(..))")
    public Object logCancelOrder(ProceedingJoinPoint pjp) throws Throwable {
        OrderResponse result = (OrderResponse) pjp.proceed();
        saveLog("CANCEL_ORDER", "Order", result.getId(),
                "取消訂單：" + result.getOrderNo());
        return result;
    }

    @Around("execution(* com.example.shoporder.service.OrderService.updateOrderStatus(..))")
    public Object logUpdateOrderStatus(ProceedingJoinPoint pjp) throws Throwable {
        OrderResponse result = (OrderResponse) pjp.proceed();
        saveLog("UPDATE_ORDER_STATUS", "Order", result.getId(),
                "訂單 " + result.getOrderNo() + " 狀態更新為 " + result.getStatus());
        return result;
    }

    // ── 工具方法 ──────────────────────────────────────────────────────────────

    private void saveLog(String action, String entityName, Long entityId, String detail) {
        User currentUser = getCurrentUser();   // 可能是 null（系統自動執行的動作）
        OperationLog log = new OperationLog(currentUser, action, entityName, entityId, detail);
        logRepository.save(log);
    }

    /**
     * 從 Spring Security 的「當前執行緒」取出登入者資訊。
     * SecurityContextHolder 就像一個「執行緒的置物櫃」，
     * JwtAuthenticationFilter 在每個請求開始時把使用者身份放進去，
     * 這裡直接開這個置物櫃拿出來就好，不需要再傳 email 參數。
     */
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return null;
        }
        return userRepository.findByEmail(auth.getName()).orElse(null);
    }
}
