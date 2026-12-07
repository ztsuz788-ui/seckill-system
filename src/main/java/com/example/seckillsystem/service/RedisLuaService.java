package com.example.seckillsystem.service;

public interface RedisLuaService {

    // 初始化测试库存
    void initTestStock(Integer stock);

    // 使用 Lua 脚本扣减测试库存
    Long deductStock();

    // 获取业务成功次数
    Long getSuccessCount();

    // 获取业务失败次数
    Long getFailCount();
}