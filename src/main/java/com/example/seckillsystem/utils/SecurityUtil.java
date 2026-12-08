package com.example.seckillsystem.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {

    /**
     * 获取当前登录用户的 ID
     */
    public static Long getCurrentUserId() {

        // 从 Spring Security 上下文中获取认证信息
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // 判断用户是否已经登录
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("用户尚未登录");
        }

        // 获取登录时存入的用户 ID
        Object principal = authentication.getPrincipal();

        // 检查 principal 是否为 Long 类型
        if (!(principal instanceof Long)) {
            throw new RuntimeException("无法获取当前用户信息");
        }

        return (Long) principal;
    }
}
