package com.example.shoporder.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 回傳給前端的商品資料格式
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String imageUrl;
    private Long categoryId;
    private String categoryName;    // 把分類名稱一起帶出來，省得前端再發一次請求
    private LocalDateTime createdAt;

    public ProductResponse(Long id, String name, String description,
                           BigDecimal price, Integer stock, String imageUrl,
                           Long categoryId, String categoryName, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Integer getStock() { return stock; }
    public String getImageUrl() { return imageUrl; }
    public Long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
