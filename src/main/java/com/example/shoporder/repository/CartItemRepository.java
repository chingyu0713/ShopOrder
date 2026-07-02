package com.example.shoporder.repository;

import com.example.shoporder.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // 查某個使用者購物車裡的所有項目
    // findBy + User + Id → SELECT * FROM cart_items WHERE user_id = ?
    List<CartItem> findByUserId(Long userId);

    // 查某個使用者購物車裡的某個特定商品（用來判斷這個商品是否已經在購物車裡了）
    // findBy + User + Id + And + Product + Id → WHERE user_id = ? AND product_id = ?
    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);

    // 清空某個使用者的整個購物車（下單成功後會用到）
    void deleteByUserId(Long userId);
}
