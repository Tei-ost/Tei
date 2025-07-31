package com.example.login.service;

import com.example.login.model.Admin;
import com.example.login.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Admin registerAdmin(String username, String rawPassword, String displayName, String email, String phone) {
        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(rawPassword));
        admin.setDisplayName(displayName);
        admin.setEmail(email);
        admin.setPhone(phone);
        admin.setRole("ADMIN");
        return adminRepository.save(admin);
    }
}
