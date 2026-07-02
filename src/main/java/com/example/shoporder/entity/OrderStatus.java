package com.example.shoporder.entity;

/**
 * 訂單的五個狀態，依照訂單生命週期的順序排列：
 *
 * PENDING（待付款）→ PAID（已付款）→ SHIPPED（已出貨）→ COMPLETED（已完成）
 *                                                      ↘
 *                       CANCELLED（已取消，任何階段都可能發生）
 */
public enum OrderStatus {
    PENDING,
    PAID,
    SHIPPED,
    COMPLETED,
    CANCELLED
}
