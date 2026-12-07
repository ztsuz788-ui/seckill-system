package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.service.RedisStockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/redis/stock")
public class RedisStockController {

    @Autowired
    private RedisStockService redisStockService;

    // 库存预热
    @PostMapping("/init")
    public Result initStock(@RequestParam Long activityProductId) {

        redisStockService.initStock(activityProductId);

        return Result.success("库存预热成功");
    }
}
