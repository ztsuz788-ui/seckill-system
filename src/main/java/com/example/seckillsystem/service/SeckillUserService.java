package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.SeckillUser;

public interface SeckillUserService {

    SeckillUser register(String username, String password, String nickname);

    SeckillUser login(String username, String password);

}