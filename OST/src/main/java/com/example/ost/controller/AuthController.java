//認証関連の画面遷移を担当するコントローラークラス。
package com.example.ost.controller;

import com.example.ost.model.User;
import com.example.ost.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * ログイン画面を表示する。
     * - GETリクエスト: /login にアクセスされたときに login.html を返す。
     */
    @GetMapping("/login")
    public String showLoginPage() {
        return "login"; // 對應 templates/login.html
    }

    /**
     * 新規登録画面を表示する。
     * - GETリクエスト: /register にアクセスされたときに register.html を返す。
     */
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    /**
     * 【新規登録処理】
     * POSTリクエスト: /register にユーザー情報が送られてきたときの処理
     * - ユーザー名、メールの重複チェック
     * - パスワードのハッシュ化
     * - DBへの保存
     * @param user 画面から送信されたユーザー情報（バインドされたUserオブジェクト）
     * @param model エラーメッセージ等を返すためのモデル
     * @return 成功: ログイン画面へリダイレクト、失敗: 再び登録画面
     */
    @PostMapping("/register")
    public String register(@ModelAttribute("user") User user, Model model) {
        // ユーザー名がすでに存在するかチェック
        if (userService.findByUsername(user.getUsername()) != null) {
            model.addAttribute("error", "このユーザー名はすでに使用されています");
            return "register";
        }

        // メールアドレスがすでに存在するかチェック
        if (userService.findByEmail(user.getEmail()) != null) {
            model.addAttribute("error", "このメールアドレスはすでに使用されています");
            return "register";
        }

        // パスワードをハッシュ化して保存
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // ユーザーをデータベースに登録
        userService.registerUser(user);

        // 登録成功 → ログイン画面にリダイレクト + 登録完了パラメータ付き
        return "redirect:/login?registered=true";
    }
}
