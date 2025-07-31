package com.example.ost.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println(encoder.encode("ostA"));  // 平文　ostA
        System.out.println(encoder.encode("ostB"));  //平文　ostB
        System.out.println(encoder.encode("adminpass"));  //平文　adminpass
    }
}
