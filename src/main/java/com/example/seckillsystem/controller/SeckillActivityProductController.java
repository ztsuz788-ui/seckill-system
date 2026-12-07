package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.service.SeckillActivityProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activity-products")
public class SeckillActivityProductController {

    @Autowired
    private SeckillActivityProductService seckillActivityProductService;

    @GetMapping
    public Result findAll() {
        return Result.success(seckillActivityProductService.findAll());
    }

    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        SeckillActivityProduct seckillActivityProduct = seckillActivityProductService.findById(id);

        if (seckillActivityProduct == null) {
            return Result.fail("活动商品不存在");
        }

        return Result.success(seckillActivityProduct);
    }

    @PostMapping
    public Result insert(@RequestBody SeckillActivityProduct seckillActivityProduct) {
        int rows = seckillActivityProductService.insert(seckillActivityProduct);

        if (rows > 0) {
            return Result.success("活动商品关联新增成功");
        }
        return Result.fail("活动商品关联新增失败");
    }
}
