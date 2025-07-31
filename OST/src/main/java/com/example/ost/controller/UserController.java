// ユーザーのマイページなど、ユーザー専用画面への画面遷移を管理するコントローラークラス
package com.example.ost.controller;

import com.example.ost.model.User;
import com.example.ost.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user") // このクラスの全てのエンドポイントは /user から始まる
public class UserController {

    private final UserService userService;

    // コンストラクタインジェクションで UserService を注入
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * マイページを表示する。
     * - GETリクエスト /user/mypage に対して mypage.html を表示する。
     * - 認証済みユーザーの情報を取得し、Thymeleaf テンプレートに渡す。
     */
    @GetMapping("/mypage")
    public String showMyPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        // 認証されている場合のみユーザー情報を取得
        if (userDetails != null) {
            // ユーザー名を使って DB からユーザー情報を取得
            User user = userService.findByUsername(userDetails.getUsername());
            // テンプレートに渡すモデルにユーザー情報を追加
            model.addAttribute("user", user);
        }
        // mypage.html を表示（resources/templates/mypage.html に対応）
        return "mypage";
    }
}
