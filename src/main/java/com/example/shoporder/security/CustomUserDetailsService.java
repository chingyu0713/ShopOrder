package com.example.shoporder.security;

import com.example.shoporder.entity.User;
import com.example.shoporder.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 讓 Spring Security 知道「怎麼用 Email 找到使用者」的橋接類別。
 * Spring Security 自己不知道我們的 User 存在哪裡、怎麼查，
 * 所以我們實作 UserDetailsService 這個介面，告訴它：
 * 「當你需要查使用者時，去 UserRepository 裡找。」
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("找不到使用者：" + email));

        // 把我們自己的 User 物件，轉換成 Spring Security 認識的 UserDetails 格式
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}
