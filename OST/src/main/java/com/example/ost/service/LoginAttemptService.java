package com.example.ost.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    // 最大許容失敗回数
    private final int MAX_ATTEMPT = 3;

    // ユーザーごとの失敗回数を記録するキャッシュ
    private final Map<String, Integer> attemptsCache = new ConcurrentHashMap<>();

    // ロックされたユーザーのロック解除時刻を記録するマップ
    private final Map<String, LocalDateTime> lockTimeMap = new ConcurrentHashMap<>();

    /**
     * ログイン成功時の処理：失敗カウントとロック情報をクリア
     */
    public void loginSucceeded(String username) {
        System.out.println(" [ログイン成功] username = " + username + " → 失敗カウントをリセット");
        attemptsCache.remove(username);
        lockTimeMap.remove(username);
    }

    /**
     * ログイン失敗時の処理：失敗回数のカウントとロック条件の判定
     */
    public void loginFailed(String username) {
        int attempts = attemptsCache.getOrDefault(username, 0);
        attempts++;
        attemptsCache.put(username, attempts);

        System.out.println(" [ログイン失敗] username = " + username + " → 失敗回数 = " + attempts + "/" + MAX_ATTEMPT);

        // ロック条件に達した場合、10分間ロック
        if (attempts >= MAX_ATTEMPT) {
            LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(10);
            lockTimeMap.put(username, lockUntil);
            System.out.println(" [アカウントロック] username = " + username + " → ロック解除時刻: " + lockUntil);
        }
    }

    /**
     * ユーザーがロックされているかどうかを確認
     */
    public boolean isBlocked(String username) {
        LocalDateTime lockUntil = lockTimeMap.get(username);

        if (lockUntil == null) {
            System.out.println("[ロックなし] username = " + username);
            return false;
        }

        // ロック時間が経過した場合はロックを解除
        if (lockUntil.isBefore(LocalDateTime.now())) {
            System.out.println("[ロック解除] username = " + username + " → 自動的にロック解除されました");
            lockTimeMap.remove(username);
            attemptsCache.remove(username);
            return false;
        }

        System.out.println("[現在ロック中] username = " + username + " → ロック解除時刻: " + lockUntil);
        return true;
    }
}
