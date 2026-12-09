package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.SeckillActivityProduct;

import java.math.BigDecimal;
import java.util.List;

public interface SeckillActivityProductService {

    List<SeckillActivityProduct> findAll();

    SeckillActivityProduct findById(Long id);

    int insert(SeckillActivityProduct seckillActivityProduct);

    /**
     * 修改活动商品秒杀价格
     */
    int updateSeckillPrice(Long id, BigDecimal seckillPrice);
}