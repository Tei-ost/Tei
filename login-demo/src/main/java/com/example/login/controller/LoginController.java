package com.example.login.controller;

import com.example.login.service.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final LoginAttemptService loginService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String loginKey, @RequestParam String password, Model model) {
        String result = loginService.login(loginKey, password);

        if (result.startsWith("USER:")) {
            model.addAttribute("displayName", result.replace("USER:", ""));
            return "user-home";
        } else if (result.startsWith("ADMIN:")) {
            model.addAttribute("displayName", result.replace("ADMIN:", ""));
            return "admin-home";
        } else {
            model.addAttribute("error", result);
            return "login";
        }
    }
}
