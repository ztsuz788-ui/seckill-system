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
}