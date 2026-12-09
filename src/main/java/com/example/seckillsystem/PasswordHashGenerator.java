package com.example.seckillsystem;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 旧普通测试用户的密码
        String normalPassword = encoder.encode("test_only_password");

        // 旧压力测试用户的密码
        String stressPassword = encoder.encode("test_password");

        System.out.println("普通测试用户密码哈希：");
        System.out.println(normalPassword);

        System.out.println("压力测试用户密码哈希：");
        System.out.println(stressPassword);
    }
}