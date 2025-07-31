package com.example.ost.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    /**
     * 管理
     */
    @GetMapping("/admin")
    public String showAdminPage(Model model) {
        return "admin";
    }
}
