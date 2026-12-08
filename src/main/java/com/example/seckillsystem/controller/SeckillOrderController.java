package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.entity.MqMessageLog;
import com.example.seckillsystem.entity.SeckillOrder;
import com.example.seckillsystem.service.MqMessageLogService;
import com.example.seckillsystem.service.SeckillOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class SeckillOrderController {

    @Autowired
    private SeckillOrderService seckillOrderService;

    @Autowired
    private MqMessageLogService mqMessageLogService;

    /**
     * 发起秒杀
     */
    @PostMapping("/seckill")
    public Result createOrder(
            @RequestParam Long userId,
            @RequestParam Long activityProductId) {

        SeckillOrder order =
                seckillOrderService.createOrder(userId, activityProductId);

        return Result.success(order);
    }

    @PostMapping("/seckill/async")
    public Result submitSeckillOrder(
            @RequestParam Long userId,
            @RequestParam Long activityProductId) {

        String messageId = seckillOrderService.submitSeckillOrder(
                userId, activityProductId);

        return Result.success(messageId);
    }

    /**
     * 根据订单ID查询
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {

        SeckillOrder order = seckillOrderService.findById(id);

        if (order == null) {
            return Result.fail("订单不存在");
        }

        return Result.success(order);
    }

    /**
     * 根据订单编号查询
     */
    @GetMapping("/no/{orderNo}")
    public Result findByOrderNo(@PathVariable String orderNo) {

        SeckillOrder order = seckillOrderService.findByOrderNo(orderNo);

        if (order == null) {
            return Result.fail("订单不存在");
        }

        return Result.success(order);
    }

    @GetMapping("/message/{messageId}")
    public Result getMessageStatus(@PathVariable String messageId) {

        MqMessageLog messageLog =
                mqMessageLogService.findByMessageId(messageId);

        if (messageLog == null) {
            return Result.fail("消息记录不存在，可能尚未被消费者处理");
        }

        return Result.success(messageLog);
    }
}