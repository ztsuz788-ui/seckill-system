package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.dto.LoginResponse;
import com.example.seckillsystem.dto.UserLoginRequest;
import com.example.seckillsystem.dto.UserRegisterRequest;
import com.example.seckillsystem.entity.SeckillUser;
import com.example.seckillsystem.service.SeckillUserService;
import com.example.seckillsystem.utils.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private SeckillUserService seckillUserService;

    @Autowired
    private JwtUtil jwtUtil;

    // 用户注册
    @PostMapping("/register")
    public Result register(@Valid @RequestBody UserRegisterRequest request) {

        SeckillUser user = seckillUserService.register(
                request.getUsername(),
                request.getPassword(),
                request.getNickname()
        );

        return Result.success(user);
    }

    // 用户登录
    @PostMapping("/login")
    public Result login(@Valid @RequestBody UserLoginRequest request) {

        // 1. 验证用户名和密码
        SeckillUser user = seckillUserService.login(
                request.getUsername(),
                request.getPassword()
        );

        // 2. 生成 JWT Token
        String token = jwtUtil.generateToken(
                user.getId(),
                user.getUsername()
        );

        // 3. 构建登录响应
        LoginResponse response = new LoginResponse();

        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());

        // 4. 返回登录结果
        return Result.success(response);
    }
}