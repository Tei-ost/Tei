package com.example.sns.controller;

import com.example.sns.model.Admin;
import com.example.sns.model.User;
import com.example.sns.repository.AdminRepository;
import com.example.sns.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String showLoginForm() {
        return "login0"; // ログイン画面
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        // Admin チェック
        Optional<Admin> adminOpt = adminRepository.findByUsernameOrEmail(username, username);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            if (passwordEncoder.matches(password, admin.getPassword())) {
                session.setAttribute("username", admin.getUsername());
                session.setAttribute("role", "ADMIN");
                return "redirect:/post";
            }
        }

        // User チェック
        Optional<User> userOpt = userRepository.findByUsernameOrEmailAndIsDeletedFalse(username, username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(password, user.getPassword())) {
                session.setAttribute("username", user.getUsername());
                session.setAttribute("role", "USER");
                return "redirect:/post"; //
            }
        }

        // 認証失敗
        model.addAttribute("loginError", true);
        return "login0";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
