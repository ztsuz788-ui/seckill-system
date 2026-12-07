package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.service.RedisLuaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/redis/lua")
public class RedisLuaController {

    @Autowired
    private RedisLuaService redisLuaService;

    // 初始化测试库存
    @PostMapping("/init")
    public Result initTestStock(@RequestParam Integer stock) {
        redisLuaService.initTestStock(stock);
        return Result.success("测试库存初始化成功");
    }

    // Lua 原子扣减库存
    @PostMapping("/deduct")
    public Result deductStock() {
        Long result = redisLuaService.deductStock();

        if (result != null && result == 1) {
            return Result.success("库存扣减成功");
        }

        return Result.fail("库存不足，扣减失败");
    }

    // 查询业务成功次数
    @GetMapping("/success")
    public Result getSuccessCount() {
        Long count = redisLuaService.getSuccessCount();
        return Result.success(count);
    }

    // 查询业务失败次数
    @GetMapping("/fail")
    public Result getFailCount() {
        Long count = redisLuaService.getFailCount();
        return Result.success(count);
    }
}