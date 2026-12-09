package com.example.seckillsystem.config;

import com.example.seckillsystem.filter.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * CORS 跨域配置
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(true);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    /**
     * 禁止 Spring Boot 将 JWT Filter 作为独立 Servlet Filter 注册。
     * JWT Filter 只由 Spring Security FilterChain 管理。
     */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter
    ) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }

    /**
     * Spring Security 核心配置
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // 开启 CORS
                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource())
                )

                // 关闭 CSRF，前后端分离项目使用 JWT
                .csrf(AbstractHttpConfigurer::disable)

                // 无状态认证，不使用 Session 保存登录状态
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // 统一处理 401 和 403
                .exceptionHandling(exception -> exception

                        // 未认证：401
                        .authenticationEntryPoint((request, response, e) -> {

                            response.setStatus(
                                    HttpServletResponse.SC_UNAUTHORIZED
                            );

                            response.setContentType(
                                    MediaType.APPLICATION_JSON_VALUE
                            );

                            response.setCharacterEncoding(
                                    StandardCharsets.UTF_8.name()
                            );

                            response.getWriter().write(
                                    "{\"code\":401,\"message\":\"未登录或登录已过期\",\"data\":null}"
                            );
                        })

                        // 无权限：403
                        .accessDeniedHandler((request, response, e) -> {

                            response.setStatus(
                                    HttpServletResponse.SC_FORBIDDEN
                            );

                            response.setContentType(
                                    MediaType.APPLICATION_JSON_VALUE
                            );

                            response.setCharacterEncoding(
                                    StandardCharsets.UTF_8.name()
                            );

                            response.getWriter().write(
                                    "{\"code\":403,\"message\":\"没有访问权限\",\"data\":null}"
                            );
                        })
                )

                // 请求权限配置
                .authorizeHttpRequests(auth -> auth

                        // 放行 CORS 预检请求
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // 商品图片允许公开访问
                        .requestMatchers("/uploads/**").permitAll()

                        // 注册接口允许未登录访问
                        .requestMatchers("/api/users/register").permitAll()

                        // 登录接口允许未登录访问
                        .requestMatchers("/api/users/login").permitAll()

                        // 其他接口必须携带有效 JWT
                        .anyRequest().authenticated()
                )

                // 将 JWT Filter 放在用户名密码认证 Filter 之前
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}