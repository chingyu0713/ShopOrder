package com.example.shoporder.controller;

import com.example.shoporder.dto.OrderResponse;
import com.example.shoporder.dto.UpdateOrderStatusRequest;
import com.example.shoporder.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")   // 這整個 Controller 都只有 ADMIN 才能進來
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // GET /api/admin/orders — 查詢所有使用者的訂單
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // PUT /api/admin/orders/{orderNo}/status — 更新訂單狀態
    @PutMapping("/{orderNo}/status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable String orderNo,
                                                       @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderNo, request.getStatus()));
    }
}
