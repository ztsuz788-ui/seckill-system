package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.Product;
import com.example.seckillsystem.entity.SeckillActivity;
import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.mapper.SeckillActivityProductMapper;
import com.example.seckillsystem.service.ProductService;
import com.example.seckillsystem.service.RedisService;
import com.example.seckillsystem.service.SeckillActivityProductService;
import com.example.seckillsystem.service.SeckillActivityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeckillActivityProductServiceImpl implements SeckillActivityProductService {

    private static final Logger log =
            LoggerFactory.getLogger(SeckillActivityProductServiceImpl.class);

    @Autowired
    private SeckillActivityProductMapper seckillActivityProductMapper;

    @Autowired
    private ProductService productService;

    @Autowired
    private SeckillActivityService seckillActivityService;

    @Autowired
    private RedisService redisService;

    @Override
    public List<SeckillActivityProduct> findAll() {
        return seckillActivityProductMapper.findAll();
    }

    @Override
    public SeckillActivityProduct findById(Long id) {
        return seckillActivityProductMapper.findById(id);
    }

    /**
     * 修改活动商品秒杀价格
     * 只修改价格，不修改任何库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSeckillPrice(Long id, java.math.BigDecimal seckillPrice) {

        // 1. 查询活动商品关联
        SeckillActivityProduct activityProduct =
                seckillActivityProductMapper.findById(id);

        if (activityProduct == null) {
            throw new RuntimeException("活动商品关联不存在");
        }

        // 2. 查询所属活动
        SeckillActivity activity =
                seckillActivityService.findById(
                        activityProduct.getActivityId()
                );

        if (activity == null) {
            throw new RuntimeException("秒杀活动不存在");
        }

        //3. 管理员必须启用活动
        if (!Integer.valueOf(1).equals(activity.getStatus())) {
            throw new RuntimeException("活动已停用，不能修改商品信息");
        }


        // 4. 活动开始后不能编辑
        if (!LocalDateTime.now().isBefore(activity.getStartTime())) {
            throw new RuntimeException("活动已经开始，不能修改商品信息");
        }

        // 5. 校验秒杀价格
        if (seckillPrice == null
                || seckillPrice.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("秒杀价格必须大于 0");
        }

        // 6. 校验秒杀价格低于商品原价
        Product product = productService.findById(
                activityProduct.getProductId()
        );

        if (product == null) {
            throw new RuntimeException("关联商品不存在");
        }

        if (seckillPrice.compareTo(product.getOriginalPrice()) >= 0) {
            throw new RuntimeException("秒杀价格必须低于商品原价");
        }

        // 7. 只更新秒杀价格
        return seckillActivityProductMapper.updateSeckillPrice(
                id,
                seckillPrice
        );
    }

    /**
     * 创建活动商品关联，并分配商品库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(SeckillActivityProduct seckillActivityProduct) {

        // 1. 查询商品和活动
        Product product = productService.findById(
                seckillActivityProduct.getProductId()
        );

        SeckillActivity activity = seckillActivityService.findById(
                seckillActivityProduct.getActivityId()
        );

        // 2. 校验商品和活动
        validateProduct(product);
        validateActivity(activity);

        // 3. 检查商品是否已经关联到该活动
        int count = seckillActivityProductMapper.countByActivityIdAndProductId(
                seckillActivityProduct.getActivityId(),
                seckillActivityProduct.getProductId()
        );

        if (count > 0) {
            throw new RuntimeException("该商品已经关联到此秒杀活动");
        }

        // 4. 校验分配库存
        validateStock(product, seckillActivityProduct);

        // 5. 扣减商品库存，并设置活动库存
        allocateStock(product, seckillActivityProduct);

        // 6. 保存活动商品关联记录
        int rows = seckillActivityProductMapper.insert(seckillActivityProduct);

        if (rows <= 0) {
            throw new RuntimeException("活动商品关联创建失败");
        }

        // 7. 获取活动商品ID和初始库存
        Long activityProductId = seckillActivityProduct.getId();
        Integer stock = seckillActivityProduct.getAvailableStock();

        // 8. 注册事务提交后的回调
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {
                            // 仅当 Redis Key 不存在时初始化库存
                            Boolean initialized = redisService.initializeSeckillStock(
                                    activityProductId,
                                    stock
                            );

                            if (Boolean.TRUE.equals(initialized)) {
                                log.info(
                                        "Redis秒杀库存初始化成功，activityProductId={}, stock={}",
                                        activityProductId,
                                        stock
                                );
                            } else {
                                log.warn(
                                        "Redis库存Key已存在，跳过初始化，activityProductId={}",
                                        activityProductId
                                );
                            }

                        } catch (Exception e) {
                            // MySQL 已经提交，Redis 初始化失败不能回滚数据库事务
                            log.error(
                                    "Redis秒杀库存初始化失败，activityProductId={}",
                                    activityProductId,
                                    e
                            );
                        }
                    }
                }
        );

        return rows;
    }

    /**
     * 校验商品
     */
    private void validateProduct(Product product) {

        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        if (!Integer.valueOf(1).equals(product.getStatus())) {
            throw new RuntimeException("商品未上架，不能参加秒杀活动");
        }
    }

    /**
     * 校验秒杀活动
     */
    private void validateActivity(SeckillActivity activity) {

        if (activity == null) {
            throw new RuntimeException("秒杀活动不存在");
        }

        if (!Integer.valueOf(1).equals(activity.getStatus())) {
            throw new RuntimeException("只有已启用的活动才能分配商品");
        }

        if (!LocalDateTime.now().isBefore(activity.getStartTime())) {
            throw new RuntimeException("活动已经开始，不能分配商品");
        }
    }

    /**
     * 校验库存数量
     */
    private void validateStock(
            Product product,
            SeckillActivityProduct seckillActivityProduct) {

        Integer stock = seckillActivityProduct.getTotalStock();

        // 校验秒杀价格
        if (seckillActivityProduct.getSeckillPrice() == null
                || seckillActivityProduct.getSeckillPrice()
                .compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("秒杀价格必须大于 0");
        }

        if (stock == null || stock <= 0) {
            throw new RuntimeException("分配库存数量必须大于 0");
        }

        if (product.getAvailableStock() < stock) {
            throw new RuntimeException("商品可分配库存不足");
        }
    }

    /**
     * 分配库存
     */
    private void allocateStock(
            Product product,
            SeckillActivityProduct seckillActivityProduct) {

        // 条件扣减商品可分配库存
        int rows = productService.deductStock(
                product.getId(),
                seckillActivityProduct.getTotalStock()
        );

        if (rows == 0) {
            throw new RuntimeException("商品库存不足，分配失败");
        }

        // 活动初始剩余库存等于分配库存
        seckillActivityProduct.setAvailableStock(
                seckillActivityProduct.getTotalStock()
        );
    }
}
