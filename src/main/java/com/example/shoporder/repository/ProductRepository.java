package com.example.shoporder.repository;

import com.example.shoporder.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // 依分類 id 查出該分類底下的所有商品
    // findBy + Category + Id → SELECT * FROM products WHERE category_id = ?
    List<Product> findByCategoryId(Long categoryId);
}
