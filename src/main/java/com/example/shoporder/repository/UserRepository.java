package com.example.shoporder.repository;

import com.example.shoporder.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 操作 users 表的「資料存取層」。
 * 我們完全沒寫任何 SQL，繼承 JpaRepository 之後，
 * 像「新增」「查全部」「依 id 查」「刪除」這些基本功能全部自動具備。
 */
public interface UserRepository extends JpaRepository<User, Long> {
    // JpaRepository<User, Long>
    //   第一個型別參數 User：這個 Repository 是給 User 這個 Entity 用的
    //   第二個型別參數 Long：User 的主鍵（@Id 那個欄位）的型別是 Long

    // 下面這個方法我們自己宣告，沒有寫任何實作（沒有方法主體 {}），
    // Spring Data JPA 會「看方法名字」自動生成對應的 SQL：
    //   findBy + Email  =>  SELECT * FROM users WHERE email = ?
    // 之後階段 3 做登入功能時，會用這個方法依 email 找出使用者來驗證密碼。
    Optional<User> findByEmail(String email);
    // 回傳型別用 Optional<User>，代表「可能找到、也可能找不到」，
    // 強迫呼叫的人必須處理「找不到使用者」的情況，不會因為忘記判斷 null 而讓程式當掉。
}
