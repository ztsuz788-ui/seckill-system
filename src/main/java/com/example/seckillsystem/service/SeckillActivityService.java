package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.SeckillActivity;

import java.util.List;

public interface SeckillActivityService {
    List<SeckillActivity> findAll();

    SeckillActivity findById(Long id);

    int insert(SeckillActivity seckillActivity);

    int update(SeckillActivity seckillActivity);

    int deleteById(Long id);
}

