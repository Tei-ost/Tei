package com.example.login.controller;

import com.example.login.service.UserService;
import com.example.login.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/register")
public class RegisterController {

    private final UserService userService;
    private final AdminService adminService;

    @PostMapping("/user")
    public String registerUser(@RequestParam String username,
                               @RequestParam String password,
                               @RequestParam String displayName,
                               @RequestParam(required = false) String email,
                               @RequestParam(required = false) String phone) {
        userService.registerUser(username, password, displayName, email, phone);
        return "普通用戶註冊成功：" + displayName;
    }

    @PostMapping("/admin")
    public String registerAdmin(@RequestParam String username,
                                @RequestParam String password,
                                @RequestParam String displayName,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String phone) {
        adminService.registerAdmin(username, password, displayName, email, phone);
        return "管理員註冊成功：" + displayName;
    }
}
