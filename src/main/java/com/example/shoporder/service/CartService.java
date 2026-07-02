package com.example.shoporder.service;

import com.example.shoporder.dto.CartItemRequest;
import com.example.shoporder.dto.CartItemResponse;
import com.example.shoporder.entity.CartItem;
import com.example.shoporder.entity.Product;
import com.example.shoporder.entity.User;
import com.example.shoporder.repository.CartItemRepository;
import com.example.shoporder.repository.ProductRepository;
import com.example.shoporder.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       UserRepository userRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // 查詢目前登入者的購物車
    public List<CartItemResponse> getCart(String email) {
        User user = findUser(email);
        return cartItemRepository.findByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 加入購物車（如果這個商品已經在車裡，就疊加數量；沒有才新增）
    @Transactional
    public CartItemResponse addToCart(String email, CartItemRequest request) {
        User user = findUser(email);
        Product product = findProduct(request.getProductId());

        // 檢查庫存夠不夠
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("庫存不足，目前庫存：" + product.getStock());
        }

        // 查這個商品是否已經在購物車裡
        Optional<CartItem> existing =
                cartItemRepository.findByUserIdAndProductId(user.getId(), product.getId());

        if (existing.isPresent()) {
            // 已在購物車 → 數量疊加
            CartItem item = existing.get();
            int newQty = item.getQuantity() + request.getQuantity();
            if (product.getStock() < newQty) {
                throw new RuntimeException("庫存不足，目前庫存：" + product.getStock());
            }
            item.setQuantity(newQty);
            return toResponse(cartItemRepository.save(item));
        } else {
            // 不在購物車 → 新增一筆
            CartItem item = new CartItem(user, product, request.getQuantity());
            return toResponse(cartItemRepository.save(item));
        }
    }

    // 修改購物車某一項的數量
    @Transactional
    public CartItemResponse updateQuantity(String email, Long cartItemId, CartItemRequest request) {
        User user = findUser(email);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("找不到此購物車項目"));

        // 確認這筆資料是「目前登入者」的，防止使用者 A 去改使用者 B 的購物車
        if (!item.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("無權限修改此購物車項目");
        }

        if (item.getProduct().getStock() < request.getQuantity()) {
            throw new RuntimeException("庫存不足，目前庫存：" + item.getProduct().getStock());
        }

        item.setQuantity(request.getQuantity());
        return toResponse(cartItemRepository.save(item));
    }

    // 刪除購物車某一項
    @Transactional
    public void removeItem(String email, Long cartItemId) {
        User user = findUser(email);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("找不到此購物車項目"));

        if (!item.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("無權限刪除此購物車項目");
        }

        cartItemRepository.delete(item);
    }

    // 清空整個購物車
    @Transactional
    public void clearCart(String email) {
        User user = findUser(email);
        cartItemRepository.deleteByUserId(user.getId());
    }

    // ---------- 私有輔助方法 ----------
    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("找不到使用者"));
    }

    private Product findProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("找不到商品，id：" + productId));
    }

    private CartItemResponse toResponse(CartItem item) {
        Product p = item.getProduct();
        return new CartItemResponse(
                item.getId(),
                p.getId(),
                p.getName(),
                p.getImageUrl(),
                p.getPrice(),
                item.getQuantity()
        );
    }
}
