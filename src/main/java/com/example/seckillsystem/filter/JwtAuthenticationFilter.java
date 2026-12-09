package com.example.seckillsystem.filter;

import com.example.seckillsystem.utils.JwtUtil;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 诊断日志：确认 JWT 过滤器是否执行
        System.out.println("========== JWT FILTER ==========");
        System.out.println("Request URI: " + request.getRequestURI());
        System.out.println("Request Method: " + request.getMethod());

        String authorization = request.getHeader("Authorization");

        System.out.println("Authorization: " + authorization);

        // 没有 Token，直接放行，交给后续 Spring Security 规则处理
        if (authorization == null || !authorization.startsWith("Bearer ")) {

            System.out.println("No Token, continue filter chain");

            filterChain.doFilter(request, response);
            return;
        }

        // 提取 Token
        String token = authorization.substring(7);

        try {
            // 解析 Token，获取用户 ID
            Long userId = jwtUtil.getUserId(token);

            // 创建认证对象
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            Collections.emptyList()
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
            );

            // 将认证信息放入 SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);

            System.out.println("JWT authentication success, userId: " + userId);

        } catch (JwtException | IllegalArgumentException e) {

            System.out.println("JWT authentication failed: " + e.getMessage());

            SecurityContextHolder.clearContext();

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");

            response.getWriter().write(
                    "{\"code\":401,\"message\":\"Token无效或已过期\",\"data\":null}"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }
}