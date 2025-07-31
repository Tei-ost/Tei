package com.example.sns.controller;

import com.example.sns.model.Post;
import com.example.sns.service.PostService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PostController {

    @Autowired
    private PostService postService;

    // ✅ ユーザー用投稿画面: /posts → posts.html
    @GetMapping("/posts")
    public String userView(Model model, HttpSession session) {
        model.addAttribute("posts", postService.getAllPosts());
        return "posts";
    }

    // ✅ 管理者用投稿画面: /post → post.html
    @GetMapping("/post")
    public String adminView(Model model, HttpSession session) {
        model.addAttribute("posts", postService.getAllPosts());
        return "post";
    }

    // ✅ 一般ユーザー投稿追加: /posts/add
    @PostMapping("/posts/add")
    public String addPost(@RequestParam String content, HttpSession session) {
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");

        if (!"ADMIN".equals(role)) {
            Post post = new Post();
            post.setContent(content);
            post.setAuthorUsername(username);
            postService.save(post);
        }

        return "redirect:/posts";
    }

    // ✅ 管理者投稿編集: /post/edit/{id}
    @PostMapping("/post/edit/{id}")
    public String editPost(@PathVariable Long id, @RequestParam String content, HttpSession session) {
        String role = (String) session.getAttribute("role");

        if ("ADMIN".equals(role)) {
            postService.getById(id).ifPresent(post -> {
                post.setContent(content);
                postService.save(post);
            });
        }

        return "redirect:/post";
    }

    // ✅ 管理者投稿削除: /post/delete/{id}
    @GetMapping("/post/delete/{id}")
    public String deletePost(@PathVariable Long id, HttpSession session) {
        String role = (String) session.getAttribute("role");

        if ("ADMIN".equals(role)) {
            postService.delete(id);
        }

        return "redirect:/post";
    }
}
