package com.example.shoporder.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * 對應資料庫的 users 表。這個類別本身不做任何商業邏輯，
 * 它只負責「描述一筆使用者資料長什麼樣子」。
 */
@Entity                 // 告訴 JPA：這個類別要對應到資料庫的一張表
@Table(name = "users")  // 指定對應到哪張表，叫 "users"（不寫的話預設會用類別名 "User"）
public class User {

    @Id // 標示這個欄位是主鍵（Primary Key），每一筆資料靠它來唯一識別
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 主鍵由資料庫自動產生（自動加 1），我們不用自己給值
    private Long id;

    @Column(nullable = false, unique = true) // nullable=false 不能是空值；unique=true 不能有兩筆一樣的 email
    private String email;

    @Column(name = "password_hash", nullable = false)
    // name="password_hash"：因為資料庫欄位習慣用蛇形命名(snake_case)，Java 變數用駝峰式(camelCase)，這裡手動對應起來
    private String passwordHash;

    @Column(nullable = false)
    private String name;

    private String phone; // 沒加 @Column 也沒關係，JPA 會自動用變數名 "phone" 當欄位名

    @Enumerated(EnumType.STRING)
    // 告訴 JPA：Role 這個列舉要存成「文字」("CUSTOMER"/"ADMIN")，
    // 如果不寫這行，JPA 預設會存數字(0/1)，之後別人很難看懂資料庫內容，所以一定要寫 STRING
    @Column(nullable = false)
    private Role role;

    @Column(name = "created_at", nullable = false, updatable = false)
    // updatable=false：這個欄位建立後就不能再被更新，因為「建立時間」理論上不該被改
    private LocalDateTime createdAt;

    // JPA 規定：Entity 一定要有一個「無參數建構子」，
    // 因為 JPA 從資料庫讀資料時，是先用這個空建構子生出一個空物件，再用 setter 把欄位值一個個塞進去。
    // 寫成 protected：外面一般程式碼不能呼叫它（避免有人不小心建立一個欄位全是空的 User），但 JPA 框架本身可以用。
    protected User() {
    }

    // 這是我們自己會用到的建構子：建立新使用者時，一次把必要欄位都帶進來
    public User(String email, String passwordHash, String name, String phone, Role role) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
        this.phone = phone;
        this.role = role;
    }

    @PrePersist // 這個方法會在「資料即將被存進資料庫前」自動被呼叫，不用我們手動呼叫它
    protected void onCreate() {
        this.createdAt = LocalDateTime.now(); // 自動填入「現在時間」，避免每次新增使用者都要手動帶 createdAt
    }

    // ---------- Getter / Setter ----------
    // JPA、Jackson(轉 JSON)等框架都是透過這些 getter/setter 來讀寫欄位值，而不是直接動 private 變數
    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
