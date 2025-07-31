/**
 * 投稿関連を制御するコントローラー
 * トップページ表示、新規投稿、いいね、削除機能を担当
 */
package com.example.ost.controller;

import com.example.ost.model.Post;
import com.example.ost.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    //トップページ表示
    @GetMapping("/top")
    public String showTopPage(@AuthenticationPrincipal(expression = "username") String username,
                              Model model) {
        List<Post> posts = postService.getAllPostsWithOwner(username);
        model.addAttribute("username", username);
        model.addAttribute("posts", posts);
        return "top";
    }

    //トップページ表示
    @PostMapping("/post")
    public String createPost(@AuthenticationPrincipal(expression = "username") String username,
                             String content) {
        postService.createPost(username, content);
        return "redirect:/top";
    }

    //投稿削除（論理削除）
    @GetMapping("/post/delete/{id}")
    public String deletePost(@AuthenticationPrincipal(expression = "username") String username,
                             @PathVariable String id) {
        postService.deletePost(username, id);
        return "redirect:/top";
    }

    // ✅ いいねトグル（1回目:追加、2回目:削除）
    @GetMapping("/post/like/{id}")
    public String toggleLike(@AuthenticationPrincipal(expression = "username") String username,
                             @PathVariable String id) {
        postService.toggleLike(username, id);
        return "redirect:/top";
    }
}
