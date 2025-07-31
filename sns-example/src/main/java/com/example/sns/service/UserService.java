package com.example.sns.service;

import com.example.sns.model.User;
import com.example.sns.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ログイン時にユーザー情報をロードする（username または email で検索）
    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        User user = userRepository
                .findByUsernameOrEmailAndIsDeletedFalse(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword()) // ハッシュ済みパスワード
                .roles(user.getRole())        // USER または ADMIN
                .build();
    }

    // ユーザー登録（パスワードをハッシュ化して保存）
    public void register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER"); // デフォルトロール
        user.setDeleted(false);
        userRepository.save(user);
    }

    // 退会処理（論理削除）
    public void withdraw(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        user.setDeleted(true);
        userRepository.save(user);
    }
}