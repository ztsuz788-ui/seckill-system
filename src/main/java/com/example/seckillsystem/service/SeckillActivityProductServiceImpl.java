package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.Product;
import com.example.seckillsystem.entity.SeckillActivity;
import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.mapper.SeckillActivityProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeckillActivityProductServiceImpl implements SeckillActivityProductService {

    @Autowired
    private SeckillActivityProductMapper seckillActivityProductMapper;

    @Autowired
    private ProductService productService;

    @Autowired
    private SeckillActivityService seckillActivityService;

    @Override
    public List<SeckillActivityProduct> findAll() {
        return seckillActivityProductMapper.findAll();
    }

    @Override
    public SeckillActivityProduct findById(Long id) {
        return seckillActivityProductMapper.findById(id);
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

        // 检查商品是否已经关联到该活动
        int count = seckillActivityProductMapper.countByActivityIdAndProductId(
                seckillActivityProduct.getActivityId(),
                seckillActivityProduct.getProductId()
        );

        if (count > 0) {
            throw new RuntimeException("该商品已经关联到此秒杀活动");
        }
        
        // 3. 校验分配库存
        validateStock(product, seckillActivityProduct);

        // 4. 扣减商品库存，并设置活动库存
        allocateStock(product, seckillActivityProduct);

        // 5. 保存活动商品关联记录
        return seckillActivityProductMapper.insert(seckillActivityProduct);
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

        if (!Integer.valueOf(0).equals(activity.getStatus())) {
            throw new RuntimeException("只有未开始的活动才能分配商品");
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
                || seckillActivityProduct.getSeckillPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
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