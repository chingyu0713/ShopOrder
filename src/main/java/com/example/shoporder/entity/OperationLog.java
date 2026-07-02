package com.example.shoporder.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "operation_logs")
public class OperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 是哪個使用者做的操作（nullable=true：允許為空，某些系統自動執行的操作沒有對應使用者）
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @Column(nullable = false)
    private String action;      // 做了什麼動作，例如："CREATE"、"UPDATE"、"DELETE"

    @Column(name = "entity", nullable = false)
    private String entityName;  // 操作的是哪種資料，例如："Product"、"Order"

    @Column(name = "entity_id")
    private Long entityId;      // 操作的是哪一筆資料的 id

    @Column(columnDefinition = "TEXT")
    private String detail;      // 額外補充說明，例如記錄修改前後的值

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected OperationLog() {
    }

    public OperationLog(User user, String action, String entityName, Long entityId, String detail) {
        this.user = user;
        this.action = action;
        this.entityName = entityName;
        this.entityId = entityId;
        this.detail = detail;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public User getUser() { return user; }

    public String getAction() { return action; }

    public String getEntityName() { return entityName; }

    public Long getEntityId() { return entityId; }

    public String getDetail() { return detail; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
