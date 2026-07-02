package com.example.shoporder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 整個應用程式的進入點（main 方法所在）。
 *
 * @SpringBootApplication 是三個 annotation 的組合：
 *   - @Configuration       ：標示這是一個設定類別，可以定義 Bean。
 *   - @EnableAutoConfiguration：根據 classpath 上有哪些套件，自動幫你做設定
 *     （例如偵測到 H2 + JPA，就自動設定好資料來源）。
 *   - @ComponentScan       ：自動掃描「這個類別所在的套件以及它底下的子套件」，
 *     把標了 @Controller / @Service / @Repository / @Component 的類別註冊成 Bean。
 *
 * 因為掃描是以這個類別的所在位置為起點，所以它必須放在最外層的套件
 * （com.example.shoporder），底下的 controller、service 等子套件才會被掃到。
 */
@SpringBootApplication
public class ShopOrderApplication {

    public static void main(String[] args) {
        // 啟動 Spring 容器：建立所有 Bean、啟動內嵌的 Tomcat 伺服器
        SpringApplication.run(ShopOrderApplication.class, args);
    }
}
