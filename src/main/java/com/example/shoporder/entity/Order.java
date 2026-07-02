package com.example.shoporder.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 對外顯示的訂單編號（例：ORD-20260630-000001）
    // 跟 id 的差別：id 是資料庫內部用的流水號，orderNo 是給使用者看的編號
    // 由 Service 層在建立訂單時帶入，這裡只定義欄位
    @Column(name = "order_no", nullable = false, unique = true)
    private String orderNo;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(name = "shipping_address", nullable = false)
    private String shippingAddress;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 跟 createdAt 不同：這個欄位記錄「最後一次被修改的時間」
    // 每次訂單狀態改變（例如從 PENDING 變成 PAID），這個時間就會自動更新
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Order() {
    }

    public Order(User user, String orderNo, BigDecimal totalAmount, String shippingAddress) {
        this.user = user;
        this.orderNo = orderNo;
        this.totalAmount = totalAmount;
        this.shippingAddress = shippingAddress;
        this.status = OrderStatus.PENDING; // 訂單剛建立時，固定從「待付款」開始
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now(); // 第一次存入時，兩個時間一樣
    }

    @PreUpdate // 跟 @PrePersist 類似，但觸發時機是「資料被修改（UPDATE）的前一刻」
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now(); // 只更新「修改時間」，不動「建立時間」
    }

    public Long getId() { return id; }

    public User getUser() { return user; }

    public String getOrderNo() { return orderNo; }

    public BigDecimal getTotalAmount() { return totalAmount; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
