package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.entity.SeckillActivity;
import com.example.seckillsystem.service.SeckillActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activities")
public class SeckillActivityController {
    @Autowired
    private SeckillActivityService seckillActivityService;

    @GetMapping
    public Result findAll() {
        return Result.success(seckillActivityService.findAll());
    }

    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        SeckillActivity seckillActivity = seckillActivityService.findById(id);

        if (seckillActivity == null) {
            return Result.fail("秒杀活动不存在");
        }

        return Result.success(seckillActivity);
    }

    @PostMapping
    public Result insert(@RequestBody SeckillActivity seckillActivity) {
        int rows = seckillActivityService.insert(seckillActivity);

        if (rows > 0) {
            return Result.success("秒杀活动新增成功");
        }

        return Result.fail("秒杀活动新增失败");
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Long id,
                         @RequestBody SeckillActivity seckillActivity) {
        seckillActivity.setId(id);
        int rows = seckillActivityService.update(seckillActivity);

        if (rows > 0) {
            return Result.success("秒杀活动修改成功");
        }

        return Result.fail("秒杀活动修改失败");
    }

    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        int rows = seckillActivityService.deleteById(id);

        if (rows > 0) {
            return Result.success("秒杀活动删除成功");
        }

        return Result.fail("秒杀活动删除失败");
    }
}
