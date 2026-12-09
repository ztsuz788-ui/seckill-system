package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.entity.SeckillOrder;
import com.example.seckillsystem.mapper.SeckillActivityProductMapper;
import com.example.seckillsystem.mapper.SeckillOrderMapper;
import com.example.seckillsystem.service.SeckillOrderDbService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SeckillOrderDbServiceImpl implements SeckillOrderDbService {

    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Autowired
    private SeckillActivityProductMapper seckillActivityProductMapper;

    /**
     * 在 MySQL 事务中完成库存扣减和订单创建
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeckillOrder createOrderInDb(Long userId, Long activityProductId) {

        // 1. 查询活动商品
        SeckillActivityProduct activityProduct =
                seckillActivityProductMapper.findById(activityProductId);

        if (activityProduct == null) {
            throw new RuntimeException("活动商品不存在");
        }

        // 2. 使用 MySQL 条件更新扣减库存
        int rows = seckillActivityProductMapper.deductStock(activityProductId);

        if (rows == 0) {
            throw new RuntimeException("MySQL 库存不足");
        }

        // 3. 创建订单对象
        SeckillOrder order = new SeckillOrder();

        // 4. 生成唯一订单号
        String orderNo = "SK" + UUID.randomUUID().toString().replace("-", "");

        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setActivityProductId(activityProductId);
        order.setSeckillPrice(activityProduct.getSeckillPrice());
        order.setQuantity(1);
        order.setStatus(0);

        // 5. 插入订单
        try {
            seckillOrderMapper.insert(order);
        } catch (DuplicateKeyException e) {
            throw new RuntimeException("你已经参加过该商品的秒杀，不能重复下单");
        }

        // 6. 查询并返回完整订单
        return seckillOrderMapper.findById(order.getId());
    }

    /**
     * 在 MySQL 事务中完成订单取消和活动商品库存恢复
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeckillOrder cancelOrderInDb(Long orderId, Long userId) {

        // 1. 查询订单，并验证订单属于当前用户
        SeckillOrder order =
                seckillOrderMapper.findByIdAndUserId(orderId, userId);

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 2. 只有待支付订单允许取消
        if (order.getStatus() == null || order.getStatus() != 0) {

            if (order.getStatus() != null && order.getStatus() == 2) {
                throw new RuntimeException("订单已经取消，请勿重复操作");
            }

            throw new RuntimeException("当前订单状态不允许取消");
        }

        // 3. 条件更新订单状态：待支付(0) -> 已取消(2)
        // SQL 同时校验 user_id 和 status，防止越权及并发重复取消
        int rows = seckillOrderMapper.cancelOrder(orderId, userId);

        if (rows == 0) {
            throw new RuntimeException("订单状态已发生变化，请刷新后重试");
        }

        // 4. 恢复 MySQL 活动商品库存
        int stockRows = seckillActivityProductMapper.increaseStock(
                order.getActivityProductId()
        );

        if (stockRows == 0) {
            // 抛出异常，订单状态更新也会随事务一起回滚
            throw new RuntimeException("活动商品库存恢复失败");
        }

        // 5. 更新返回对象的状态
        order.setStatus(2);

        return order;
    }
}