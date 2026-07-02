package com.example.shoporder;

import com.example.shoporder.entity.Category;
import com.example.shoporder.entity.Product;
import com.example.shoporder.entity.Role;
import com.example.shoporder.entity.User;
import com.example.shoporder.repository.CategoryRepository;
import com.example.shoporder.repository.ProductRepository;
import com.example.shoporder.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * CommandLineRunner：Spring Boot 啟動完成後，會自動執行 run() 方法。
 * 這裡用來建立開發測試用的初始資料（管理員帳號、商品分類、商品）。
 * 正式上線時這個檔案應該移除或加上 @Profile("dev") 限制。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 建立 ADMIN 帳號（登入資訊：admin@shop.com / admin123）
        if (userRepository.findByEmail("admin@shop.com").isEmpty()) {
            User admin = new User(
                    "admin@shop.com",
                    passwordEncoder.encode("admin123"),
                    "系統管理員",
                    "0911111111",
                    Role.ADMIN
            );
            userRepository.save(admin);
        }

        // 建立測試分類（如果還沒有的話）
        if (categoryRepository.count() == 0) {
            Category c1 = categoryRepository.save(new Category("3C 電器", "手機、筆電、平板"));
            Category c2 = categoryRepository.save(new Category("家電", "冰箱、洗衣機、冷氣"));

            // 建立測試商品
            productRepository.save(new Product("iPhone 15", "蘋果旗艦手機", new BigDecimal("29900"), 50, "iphone15.jpg", c1));
            productRepository.save(new Product("MacBook Air", "輕薄筆記型電腦", new BigDecimal("35900"), 20, "macbook.jpg", c1));
            productRepository.save(new Product("大同電鍋", "10 人份電鍋", new BigDecimal("1290"), 100, "ricecooker.jpg", c2));
        }
    }
}
