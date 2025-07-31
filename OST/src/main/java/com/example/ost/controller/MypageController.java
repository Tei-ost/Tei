/**
 * マイページ表示用コントローラー
 * 自分の投稿履歴やユーザー情報を表示
 */
package com.example.ost.controller;

import com.example.ost.model.User;
import com.example.ost.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MypageController {

    private final UserService userService;

    public MypageController(UserService userService) {
        this.userService = userService;
    }

    /**
     *  マイページ表示
     * ログイン中のユーザー情報を表示する
     */
    @GetMapping("/mypage")
    public String showMypage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        // ログイン中のユーザー情報を取得
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("user", user);

        return "mypage";  // templates/mypage.html を表示
    }

}
