package com.example.seckillsystem.service;

import com.example.seckillsystem.message.SeckillMessage;

public interface SeckillOrderAsyncService {

    // 异步处理秒杀消息
    void processSeckillMessage(SeckillMessage message);
}