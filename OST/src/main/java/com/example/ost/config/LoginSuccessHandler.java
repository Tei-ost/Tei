/**
 * ログイン成功時の処理クラス
 * 管理者と一般ユーザーで遷移先を分ける
 */
package com.example.ost.config;

import com.example.ost.model.Admin;
import com.example.ost.model.User;
import com.example.ost.repository.AdminMapper;
import com.example.ost.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final AdminMapper adminMapper;

    // コンストラクタで必要なサービスを注入
    public LoginSuccessHandler(UserService userService, AdminMapper adminMapper) {
        this.userService = userService;
        this.adminMapper = adminMapper;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String username = authentication.getName(); // 認証されたユーザー名を取得

        // 管理者の判定
        Admin admin = adminMapper.findByUsername(username);
        if (admin != null) {
            response.sendRedirect("/admin"); // 管理者画面へリダイレクト
            return;
        }

        // 一般ユーザーの場合の処理
        User user = userService.findByUsername(username);
        if (user != null) {
            userService.unlockIfTimeExpired(user); // ロック期限が過ぎていれば解除
            userService.resetFailedAttempts(user); // 失敗回数をリセット
            response.sendRedirect("/top"); // トップページへ遷移
        } else {
            response.sendRedirect("/login?error=true"); // エラー時の遷移
        }
    }
}
