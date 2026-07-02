package com.example.shoporder.controller;

import com.example.shoporder.dto.CartItemRequest;
import com.example.shoporder.dto.CartItemResponse;
import com.example.shoporder.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Authentication 是 Spring Security 自動傳進來的物件，裡面有「目前是誰登入」的資訊
    // authentication.getName() 會回傳我們設定的 username，也就是 Email

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> getCart(Authentication authentication) {
        return ResponseEntity.ok(cartService.getCart(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<CartItemResponse> addToCart(Authentication authentication,
                                                       @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartService.addToCart(authentication.getName(), request));
    }

    @PutMapping("/{cartItemId}")
    public ResponseEntity<CartItemResponse> updateQuantity(Authentication authentication,
                                                            @PathVariable Long cartItemId,
                                                            @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartService.updateQuantity(authentication.getName(), cartItemId, request));
    }

    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Void> removeItem(Authentication authentication,
                                           @PathVariable Long cartItemId) {
        cartService.removeItem(authentication.getName(), cartItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(Authentication authentication) {
        cartService.clearCart(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
