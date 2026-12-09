package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.dto.SeckillOrderDTO;
import com.example.seckillsystem.entity.MqMessageLog;
import com.example.seckillsystem.entity.SeckillOrder;
import com.example.seckillsystem.service.MqMessageLogService;
import com.example.seckillsystem.service.SeckillOrderService;
import com.example.seckillsystem.utils.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class SeckillOrderController {

    @Autowired
    private SeckillOrderService seckillOrderService;

    @Autowired
    private MqMessageLogService mqMessageLogService;

    /**
     * 发起同步秒杀
     */
    @PostMapping("/seckill")
    public Result createOrder(
            @RequestParam Long activityProductId) {

        Long userId = SecurityUtil.getCurrentUserId();

        SeckillOrder order =
                seckillOrderService.createOrder(userId, activityProductId);

        return Result.success(order);
    }

    /**
     * 发起异步秒杀
     */
    @PostMapping("/seckill/async")
    public Result submitSeckillOrder(
            @RequestParam Long activityProductId) {

        Long userId = SecurityUtil.getCurrentUserId();

        String messageId = seckillOrderService.submitSeckillOrder(
                userId, activityProductId);

        return Result.success(messageId);
    }

    /**
     * 根据订单 ID 查询当前用户自己的订单（包含商品名称）
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {

        Long userId = SecurityUtil.getCurrentUserId();

        SeckillOrderDTO order =
                seckillOrderService.findOrderDTOByIdAndUserId(id, userId);

        if (order == null) {
            return Result.fail("订单不存在");
        }

        return Result.success(order);
    }

    /**
     * 根据订单编号查询当前用户自己的订单
     */
    @GetMapping("/no/{orderNo}")
    public Result findByOrderNo(@PathVariable String orderNo) {

        Long userId = SecurityUtil.getCurrentUserId();

        SeckillOrder order =
                seckillOrderService.findByOrderNoAndUserId(orderNo, userId);

        if (order == null) {
            return Result.fail("订单不存在");
        }

        return Result.success(order);
    }

    /**
     * 查询当前登录用户的全部订单（包含商品名称）
     */
    @GetMapping("/my")
    public Result findMyOrders() {

        Long userId = SecurityUtil.getCurrentUserId();

        List<SeckillOrderDTO> orders =
                seckillOrderService.findOrderDTOListByUserId(userId);

        return Result.success(orders);
    }

    /**
     * 取消当前登录用户的待支付订单
     */
    @PostMapping("/{id}/cancel")
    public Result cancelOrder(@PathVariable Long id) {

        Long userId = SecurityUtil.getCurrentUserId();

        SeckillOrder order = seckillOrderService.cancelOrder(id, userId);

        return Result.success(order);
    }

    /**
     * 查询 MQ 消息处理状态
     */
    @GetMapping("/message/{messageId}")
    public Result getMessageStatus(@PathVariable String messageId) {

        Long userId = SecurityUtil.getCurrentUserId();

        MqMessageLog messageLog =
                mqMessageLogService.findByMessageIdAndUserId(
                        messageId,
                        userId
                );

        if (messageLog == null) {
            return Result.fail("消息记录不存在");
        }

        return Result.success(messageLog);
    }
}