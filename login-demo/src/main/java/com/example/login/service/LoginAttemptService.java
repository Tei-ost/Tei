package com.example.login.service;

import com.example.login.model.User;
import com.example.login.model.Admin;
import com.example.login.repository.UserRepository;
import com.example.login.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private static final int MAX_ATTEMPT = 5;
    private static final int LOCK_TIME_DURATION = 15; // 15分

    /**
     * 統一ログイン処理
     * 戻り値：
     *   "USER:<表示名>" → ユーザー
     *   "ADMIN:<表示名>" → 管理者
     *   エラーメッセージ → ログイン失敗
     */
    public String login(String loginKey, String rawPassword) {
        // 1. ユーザーを検索
        User user = findUserByLoginKey(loginKey);
        if (user != null) {
            if (isAccountLocked(user)) return "アカウントがロックされています。しばらくしてからお試しください。";
            if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
                increaseFailedAttempt(user);
                return "パスワードが正しくありません。";
            }
            resetFailedAttempts(user);
            return "USER:" + user.getDisplayName();
        }

        // 2. 管理者を検索
        Admin admin = findAdminByLoginKey(loginKey);
        if (admin != null) {
            if (isAccountLocked(admin)) return "管理者アカウントがロックされています。";
            if (!passwordEncoder.matches(rawPassword, admin.getPassword())) {
                increaseFailedAttempt(admin);
                return "パスワードが正しくありません。";
            }
            resetFailedAttempts(admin);
            return "ADMIN:" + admin.getDisplayName();
        }

        return "該当するユーザーが見つかりません。";
    }

    private User findUserByLoginKey(String loginKey) {
        Optional<User> userOpt = userRepository.findByUsername(loginKey);
        if (userOpt.isEmpty()) userOpt = userRepository.findByEmail(loginKey);
        if (userOpt.isEmpty()) userOpt = userRepository.findByPhone(loginKey);
        return userOpt.orElse(null);
    }

    private Admin findAdminByLoginKey(String loginKey) {
        Optional<Admin> adminOpt = adminRepository.findByUsername(loginKey);
        if (adminOpt.isEmpty()) adminOpt = adminRepository.findByEmail(loginKey);
        if (adminOpt.isEmpty()) adminOpt = adminRepository.findByPhone(loginKey);
        return adminOpt.orElse(null);
    }

    private boolean isAccountLocked(User user) {
        if (!user.isAccountLocked()) return false;
        if (user.getLockTime().plusMinutes(LOCK_TIME_DURATION).isBefore(LocalDateTime.now())) {
            resetFailedAttempts(user);
            return false;
        }
        return true;
    }

    private boolean isAccountLocked(Admin admin) {
        if (!admin.isAccountLocked()) return false;
        if (admin.getLockTime().plusMinutes(LOCK_TIME_DURATION).isBefore(LocalDateTime.now())) {
            resetFailedAttempts(admin);
            return false;
        }
        return true;
    }

    private void increaseFailedAttempt(User user) {
        user.setFailedAttempt(user.getFailedAttempt() + 1);
        if (user.getFailedAttempt() >= MAX_ATTEMPT) {
            user.setAccountLocked(true);
            user.setLockTime(LocalDateTime.now());
        }
        userRepository.save(user);
    }

    private void increaseFailedAttempt(Admin admin) {
        admin.setFailedAttempt(admin.getFailedAttempt() + 1);
        if (admin.getFailedAttempt() >= MAX_ATTEMPT) {
            admin.setAccountLocked(true);
            admin.setLockTime(LocalDateTime.now());
        }
        adminRepository.save(admin);
    }

    private void resetFailedAttempts(User user) {
        user.setFailedAttempt(0);
        user.setAccountLocked(false);
        user.setLockTime(null);
        userRepository.save(user);
    }

    private void resetFailedAttempts(Admin admin) {
        admin.setFailedAttempt(0);
        admin.setAccountLocked(false);
        admin.setLockTime(null);
        adminRepository.save(admin);
    }
}
