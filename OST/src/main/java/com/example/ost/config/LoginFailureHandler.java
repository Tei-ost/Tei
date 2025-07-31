// 認証失敗時のカスタム処理を提供するクラス
package com.example.ost.config;

import com.example.ost.service.LoginAttemptService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    // ログイン試行回数を管理するサービス（ロック処理用）
    private final LoginAttemptService loginAttemptService;

    // コンストラクタでサービスを注入
    public LoginFailureHandler(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    //ログイン失敗時の処理
    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception)
            throws IOException, ServletException {

        String username = request.getParameter("username");

        // 例外の種類を文字列で取得
        String exceptionClass = exception.getClass().getSimpleName();
        System.out.println(" 認証失敗: " + exceptionClass + " - " + exception.getMessage());

        if ("LockedException".equals(exceptionClass)) {
            //  アカウントロック時のリダイレクト
            System.out.println(" [アカウントロック] ユーザー名 = " + username);
            response.sendRedirect("/login?locked=true");

        } else if (exception instanceof BadCredentialsException) {
            //  パスワードやユーザー名が間違っている場合
            System.out.println(" [認証エラー] ユーザー名 = " + username);
            loginAttemptService.loginFailed(username); // 失敗カウント追加
            response.sendRedirect("/login?error=true");

        } else {
            // その他の例外
            System.out.println(" [その他の例外] " + exception.getMessage());
            response.sendRedirect("/login?error=true");
        }
    }
}
