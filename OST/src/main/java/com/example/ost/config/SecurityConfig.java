package com.example.ost.config;

import com.example.ost.service.CustomUserDetailsService;
import com.example.ost.service.LoginAttemptService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Securityの設定クラス
 * - 認証・認可・ログイン・ログアウトなどの全体的なセキュリティルールを定義
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // ユーザー情報の取得サービス（ユーザー／管理者）
    private final CustomUserDetailsService customUserDetailsService;

    // ログイン失敗回数の管理サービス
    private final LoginAttemptService loginAttemptService;

    // ログイン成功時のハンドラー（役割に応じた画面遷移を制御）
    private final LoginSuccessHandler loginSuccessHandler;

    // ログイン失敗時のハンドラー（例外に応じたリダイレクトを制御）
    private final LoginFailureHandler loginFailureHandler; //

    // コンストラクタインジェクションで各種依存を注入
    public SecurityConfig(CustomUserDetailsService customUserDetailsService,
                          LoginAttemptService loginAttemptService,
                          LoginSuccessHandler loginSuccessHandler,
                          LoginFailureHandler loginFailureHandler) {
        this.customUserDetailsService = customUserDetailsService;
        this.loginAttemptService = loginAttemptService;
        this.loginSuccessHandler = loginSuccessHandler;
        this.loginFailureHandler = loginFailureHandler;
    }

    /**
     * パスワード暗号化エンコーダーの設定
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 認証プロバイダーの設定
     * - ログイン失敗回数に基づくアカウントロック処理を含む
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider() {
            @Override
            protected void additionalAuthenticationChecks(
                    UserDetails userDetails,
                    UsernamePasswordAuthenticationToken authentication
            ) throws AuthenticationException {
                String username = userDetails.getUsername();

                // ユーザーがロックされているか確認
                if (loginAttemptService.isBlocked(username)) {
                    throw new LockedException("アカウントがロックされています");
                }

                try {
                    // パスワード検証
                    super.additionalAuthenticationChecks(userDetails, authentication);
                    loginAttemptService.loginSucceeded(username); // 成功したら記録リセット
                } catch (AuthenticationException e) {
                    loginAttemptService.loginFailed(username); // 失敗回数を記録
                    throw e;
                }
            }
        };
        // ユーザー詳細サービスの設定
        provider.setUserDetailsService(customUserDetailsService);

        // パスワードエンコーダーの設定
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * 認証マネージャーの設定（Spring Securityの仕組みとして必要）
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * アクセスルールやログイン・ログアウト設定の中心部分
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // CSRF対策を一時的に無効（必要に応じて有効化）
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/css/**").permitAll() // ログイン・登録・CSSは誰でもアクセス可能
                        .anyRequest().authenticated() // その他は認証が必要
                )
                .formLogin(form -> form
                        .loginPage("/login") // カスタムログインページの指定
                        .loginProcessingUrl("/login") // フォーム送信先URL
                        .successHandler(loginSuccessHandler) // 成功時の処理（役割別に画面遷移）
                        .failureHandler(loginFailureHandler) // 失敗時の処理（例外ごとに遷移分岐）
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout") // ログアウトURL
                        .logoutSuccessUrl("/login?logout=true") // ログアウト後の遷移先
                        .permitAll()
                );
        return http.build();
    }
}
