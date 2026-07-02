package com.example.shoporder.controller;

import com.example.shoporder.dto.OrderResponse;
import com.example.shoporder.dto.PlaceOrderRequest;
import com.example.shoporder.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /api/orders — 下單（從購物車建立訂單）
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(Authentication authentication,
                                                     @RequestBody PlaceOrderRequest request) {
        OrderResponse response = orderService.placeOrder(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/orders — 查詢我的所有訂單
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders(Authentication authentication) {
        return ResponseEntity.ok(orderService.getMyOrders(authentication.getName()));
    }

    // GET /api/orders/{orderNo} — 依訂單編號查詢單筆訂單
    @GetMapping("/{orderNo}")
    public ResponseEntity<OrderResponse> getOrderByNo(Authentication authentication,
                                                       @PathVariable String orderNo) {
        return ResponseEntity.ok(orderService.getOrderByNo(authentication.getName(), orderNo));
    }

    // POST /api/orders/{orderNo}/cancel — 取消自己的待付款訂單
    @PostMapping("/{orderNo}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(Authentication authentication,
                                                      @PathVariable String orderNo) {
        return ResponseEntity.ok(orderService.cancelOrder(authentication.getName(), orderNo));
    }
}
