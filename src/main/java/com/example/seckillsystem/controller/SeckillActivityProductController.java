package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.service.SeckillActivityProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/activity-products")
public class SeckillActivityProductController {

    @Autowired
    private SeckillActivityProductService seckillActivityProductService;

    /**
     * 查询全部活动商品关联
     */
    @GetMapping
    public Result findAll() {
        return Result.success(seckillActivityProductService.findAll());
    }

    /**
     * 根据ID查询活动商品关联
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {

        SeckillActivityProduct activityProduct =
                seckillActivityProductService.findById(id);

        if (activityProduct == null) {
            return Result.fail("活动商品不存在");
        }

        return Result.success(activityProduct);
    }

    /**
     * 新增活动商品关联
     */
    @PostMapping
    public Result insert(
            @RequestBody SeckillActivityProduct seckillActivityProduct) {

        int rows = seckillActivityProductService.insert(
                seckillActivityProduct
        );

        if (rows > 0) {
            return Result.success("活动商品关联新增成功");
        }

        return Result.fail("活动商品关联新增失败");
    }

    /**
     * 修改活动商品秒杀价格
     */
    @PutMapping("/{id}")
    public Result updateSeckillPrice(
            @PathVariable Long id,
            @RequestBody SeckillActivityProduct seckillActivityProduct) {

        int rows = seckillActivityProductService.updateSeckillPrice(
                id,
                seckillActivityProduct.getSeckillPrice()
        );

        if (rows > 0) {
            return Result.success("秒杀价格修改成功");
        }

        return Result.fail("秒杀价格修改失败");
    }
}