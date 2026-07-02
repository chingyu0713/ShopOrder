package com.example.shoporder.repository;

import com.example.shoporder.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 查某個使用者的所有訂單（顯示「我的訂單」列表用）
    List<Order> findByUserId(Long userId);

    // 依訂單編號查詢（訂單成立後寄給使用者的那個編號）
    Optional<Order> findByOrderNo(String orderNo);
}
