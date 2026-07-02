package com.example.shoporder.service;

import com.example.shoporder.dto.ProductRequest;
import com.example.shoporder.dto.ProductResponse;
import com.example.shoporder.entity.Category;
import com.example.shoporder.entity.Product;
import com.example.shoporder.repository.CategoryRepository;
import com.example.shoporder.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // 查詢全部商品
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)  // 把每個 Product Entity 轉成 ProductResponse DTO
                .toList();
    }

    // 依 id 查單一商品
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到商品，id：" + id));
        return toResponse(product);
    }

    // 依分類查商品
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 新增商品
    @Transactional  // 這個操作會寫入資料庫，用 @Transactional 確保出錯時可以整個回滾
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("找不到分類，id：" + request.getCategoryId()));

        Product product = new Product(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getStock(),
                request.getImageUrl(),
                category
        );

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    // 修改商品
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到商品，id：" + id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("找不到分類，id：" + request.getCategoryId()));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);

        // 不需要再呼叫 save()：
        // @Transactional 範圍內，JPA 會追蹤 product 的變化，
        // 方法結束時自動把修改同步到資料庫（這個特性叫「髒讀偵測 Dirty Checking」）
        return toResponse(product);
    }

    // 刪除商品
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到商品，id：" + id));
        productRepository.delete(product);
    }

    // 把 Product Entity 轉成 ProductResponse DTO 的私有方法
    // 所有需要轉換的地方都呼叫這個，避免重複寫同樣的邏輯
    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getImageUrl(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getCreatedAt()
        );
    }
}
