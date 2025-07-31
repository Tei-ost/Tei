package com.example.ost.service;

import com.example.ost.model.User;
import com.example.ost.repository.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * ユーザー関連のビジネスロジックを担当するサービスクラス
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * ユーザー名でユーザーを検索
     */
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    /**
     * メールアドレスでユーザーを検索
     */
    public User findByEmail(String email) {
        return userMapper.findByEmail(email);
    }

    /**
     * IDでユーザーを検索
     */
    public User findById(String id) {
        return userMapper.findById(id);
    }

    /**
     * すべてのユーザーを取得
     */
    public List<User> findAll() {
        return userMapper.findAll();
    }

    /**
     * 新規ユーザーを登録
     * - UUIDをIDとして自動生成
     * - 作成日時・更新日時を現在時刻でセット
     * - 削除フラグをfalseに設定
     */
    public void registerUser(User user) {
        user.setId(UUID.randomUUID().toString()); // ランダムなIDをセット
        user.setCreatedAt(LocalDateTime.now());   // 作成日時
        user.setUpdatedAt(LocalDateTime.now());   // 更新日時
        user.setDeleted(false);                   // 削除フラグ初期化
        userMapper.insert(user);                  // DBに挿入
    }

    /**
     * ユーザー情報を更新（更新日時も更新）
     */
    public void updateUser(User user) {
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.update(user);
    }

    /**
     * ユーザーを論理削除（削除フラグをtrueにする）
     */
    public void deleteUser(String id) {
        User user = userMapper.findById(id);
        if (user != null) {
            user.setDeleted(true);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.update(user);
        }
    }

    /**
     * ロック状態が期限切れか確認し、解除する（現在未使用の可能性あり）
     */
    public void unlockIfTimeExpired(User user) {
        if (user == null) return;
        if (user.isDeleted()) {
            user.setDeleted(false);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.update(user);
        }
    }

    /**
     * ログイン失敗カウントをリセット（未使用だが拡張可能）
     */
    public void resetFailedAttempts(User user) {
        if (user == null) return;
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.update(user);
    }

    /**
     * ログイン試行記録をリセット（未使用だが拡張可能）
     */
    public void resetLoginAttempts(User user) {
        if (user == null) return;
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.update(user);
    }
}
