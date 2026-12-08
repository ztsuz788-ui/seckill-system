package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.SeckillUser;
import com.example.seckillsystem.mapper.SeckillUserMapper;
import com.example.seckillsystem.service.SeckillUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SeckillUserServiceImpl implements SeckillUserService {

    @Autowired
    private SeckillUserMapper seckillUserMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public SeckillUser register(String username, String password, String nickname) {

        // 1. 检查用户名
        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }

        // 2. 检查密码
        if (password == null || password.length() < 8) {
            throw new RuntimeException("密码长度不能少于8位");
        }

        // 3. 检查用户名是否已经存在
        SeckillUser existingUser =
                seckillUserMapper.findByUsername(username);

        if (existingUser != null) {
            throw new RuntimeException("用户名已经存在");
        }

        // 4. 创建用户对象
        SeckillUser user = new SeckillUser();
        user.setUsername(username.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(
                nickname == null || nickname.trim().isEmpty()
                        ? username.trim()
                        : nickname.trim()
        );
        user.setStatus(1);

        // 5. 保存用户
        try {
            seckillUserMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 防止两个相同用户名的注册请求同时通过前面的检查
            throw new RuntimeException("用户名已经存在");
        }

        // 6. 返回注册成功的用户
        // 不返回密码哈希值
        user.setPassword(null);

        return user;
    }

    @Override
    public SeckillUser login(String username, String password) {

        // 1. 检查参数
        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }

        if (password == null || password.isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }

        // 2. 根据用户名查询用户
        SeckillUser user =
                seckillUserMapper.findByUsername(username.trim());

        // 3. 检查用户是否存在
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 4. 检查用户状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }

        // 5. 使用 BCrypt 验证密码
        boolean passwordMatches =
                passwordEncoder.matches(password, user.getPassword());

        if (!passwordMatches) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 6. 不向外返回密码哈希
        user.setPassword(null);

        return user;
    }
}