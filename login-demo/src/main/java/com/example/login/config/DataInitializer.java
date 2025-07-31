package com.example.login.config;

import com.example.login.model.User;
import com.example.login.model.Admin;
import com.example.login.repository.UserRepository;
import com.example.login.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(UserRepository userRepository, AdminRepository adminRepository, BCryptPasswordEncoder encoder) {
        return args -> {
            if (userRepository.findByUsername("testuser").isEmpty()) {
                User user = new User();
                user.setUsername("testuser");
                user.setPassword(encoder.encode("123456"));
                user.setDisplayName("小明");
                user.setEmail("testuser@example.com");
                user.setPhone("09011112222");
                userRepository.save(user);
                System.out.println("✅ 初始普通用戶創建：小明 / testuser@example.com / 09011112222");
            }

            if (adminRepository.findByUsername("admin01").isEmpty()) {
                Admin admin = new Admin();
                admin.setUsername("admin01");
                admin.setPassword(encoder.encode("admin123"));
                admin.setDisplayName("管理員王");
                admin.setEmail("admin01@example.com");
                admin.setPhone("08033334444");
                adminRepository.save(admin);
                System.out.println("✅ 初始管理員創建：管理員王 / admin01@example.com / 08033334444");
            }
        };
    }
}
