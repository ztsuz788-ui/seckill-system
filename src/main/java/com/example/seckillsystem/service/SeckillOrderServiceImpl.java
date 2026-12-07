package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.SeckillActivity;
import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.entity.SeckillOrder;
import com.example.seckillsystem.mapper.SeckillActivityProductMapper;
import com.example.seckillsystem.mapper.SeckillOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SeckillOrderServiceImpl implements SeckillOrderService {

    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Autowired
    private SeckillActivityProductMapper seckillActivityProductMapper;

    @Autowired
    private SeckillActivityProductService seckillActivityProductService;

    @Autowired
    private SeckillActivityService seckillActivityService;

    @Override
    public SeckillOrder findById(Long id) {
        return seckillOrderMapper.findById(id);
    }

    @Override
    public SeckillOrder findByOrderNo(String orderNo) {
        return seckillOrderMapper.findByOrderNo(orderNo);
    }

    /**
     * 创建秒杀订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeckillOrder createOrder(Long userId, Long activityProductId) {

        // 1. 校验参数
        if (userId == null || activityProductId == null) {
            throw new RuntimeException("用户ID和活动商品ID不能为空");
        }

        // 2. 查询活动商品
        SeckillActivityProduct activityProduct =
                seckillActivityProductService.findById(activityProductId);

        if (activityProduct == null) {
            throw new RuntimeException("活动商品不存在");
        }

        // 3. 查询秒杀活动
        SeckillActivity activity =
                seckillActivityService.findById(activityProduct.getActivityId());

        if (activity == null) {
            throw new RuntimeException("秒杀活动不存在");
        }

        // 4. 校验活动状态和时间
        LocalDateTime now = LocalDateTime.now();

        if (!Integer.valueOf(1).equals(activity.getStatus())) {
            throw new RuntimeException("秒杀活动当前未开放");
        }

        if (now.isBefore(activity.getStartTime())
                || !now.isBefore(activity.getEndTime())) {
            throw new RuntimeException("当前不在秒杀活动时间范围内");
        }

        // 5. 条件扣减活动库存
        int rows = seckillActivityProductMapper.deductStock(activityProductId);

        if (rows == 0) {
            throw new RuntimeException("秒杀库存不足");
        }

        // 6. 创建订单对象
        SeckillOrder order = new SeckillOrder();

        order.setOrderNo("SK" + UUID.randomUUID().toString().replace("-", ""));
        order.setUserId(userId);
        order.setActivityProductId(activityProductId);
        order.setSeckillPrice(activityProduct.getSeckillPrice());
        order.setQuantity(1);
        order.setStatus(0);

        // 7. 插入订单
        try {
            int insertRows = seckillOrderMapper.insert(order);

            if (insertRows != 1) {
                throw new RuntimeException("订单创建失败");
            }

        } catch (DuplicateKeyException e) {
            throw new RuntimeException("你已经参加过该商品的秒杀，不能重复下单");
        }

        // 8. 返回订单
        return seckillOrderMapper.findById(order.getId());
    }
}
