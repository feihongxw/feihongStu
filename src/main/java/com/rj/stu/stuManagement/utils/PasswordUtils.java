package com.rj.stu.stuManagement.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtils {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // 加密密码（存储到数据库）
    public static String hashPassword(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    // 验证密码（登录时比对）
    public static boolean checkPassword(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}

