package com.example.shoporder.repository;

import com.example.shoporder.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // 查某張訂單裡的所有商品明細
    List<OrderItem> findByOrderId(Long orderId);
}
