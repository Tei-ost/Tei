package com.example.ost.service;

import com.example.ost.model.Admin;
import com.example.ost.model.User;
import com.example.ost.repository.AdminMapper;
import com.example.ost.repository.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AdminMapper adminMapper;

    /**
     * Spring Security によってログイン認証時に呼び出されるメソッド。
     * ユーザー名またはメールアドレスで、User または Admin を検索して認証情報を返す。
     * @param usernameOrEmail ユーザー名またはメールアドレス
     * @return UserDetails オブジェクト（内部クラス）
     * @throws UsernameNotFoundException 対象ユーザーが見つからない場合
     */
    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        // 一般ユーザーをユーザー名で検索
        User user = userMapper.findByUsername(usernameOrEmail);

        // ユーザーが見つからない場合は、メールアドレスでも検索
        if (user == null) {
            user = userMapper.findByEmail(usernameOrEmail);
        }

        if (user != null) {
            return new LocalCustomUserDetails(user); // 一般ユーザー認証成功
        }

        // 管理者ユーザーを検索
        Admin admin = adminMapper.findByUsername(usernameOrEmail);
        if (admin != null) {
            return new LocalCustomUserDetails(admin);
        }

        // 該当なしの場合は例外をスロー
        throw new UsernameNotFoundException("ユーザーまたは管理者が見つかりません: " + usernameOrEmail);
    }

    /**
     * 認証処理に必要なユーザー情報を保持する内部クラス。
     * UserDetails インターフェースを実装し、Spring Security が利用可能な形でデータを提供する。
     */
    private static class LocalCustomUserDetails implements UserDetails {

        private final String username;
        private final String password;
        private final String role;

        // 一般ユーザー用のコンストラクタ
        public LocalCustomUserDetails(User user) {
            this.username = user.getUsername(); // 内部的には username で保持
            this.password = user.getPassword();
            this.role = "ROLE_USER";
        }

        // 管理者用のコンストラクタ
        public LocalCustomUserDetails(Admin admin) {
            this.username = admin.getAdminName();
            this.password = admin.getPassword();
            this.role = "ROLE_ADMIN";
        }

        /**
         * ユーザーの権限（ロール）を返す
         */
        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            List<GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority(role)); // ROLE_USER または ROLE_ADMIN
            return authorities;
        }

        @Override
        public String getPassword() {
            return password;
        }

        @Override
        public String getUsername() {
            return username;  // Spring Security はこの値をセッションに保持する
        }

        // 以下の4つのメソッドは、アカウント状態を制御するために必要。
        @Override
        public boolean isAccountNonExpired() {
            return true; // 有効期限なし
        }

        @Override
        public boolean isAccountNonLocked() {
            return true; // ロックされていない
        }

        @Override
        public boolean isCredentialsNonExpired() {
            return true; // パスワード期限切れなし
        }

        @Override
        public boolean isEnabled() {
            return true; // アクティブ状態
        }
    }
}
