package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.SeckillActivityProduct;

import java.util.List;

public interface SeckillActivityProductService {
    List<SeckillActivityProduct> findAll();

    SeckillActivityProduct findById(Long id);

    int insert(SeckillActivityProduct seckillActivityProduct);
}
