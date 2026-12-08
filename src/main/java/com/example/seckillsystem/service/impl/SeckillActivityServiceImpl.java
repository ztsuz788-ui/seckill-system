package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.SeckillActivity;
import com.example.seckillsystem.mapper.SeckillActivityMapper;
import com.example.seckillsystem.service.SeckillActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeckillActivityServiceImpl implements SeckillActivityService {
    @Autowired
    private SeckillActivityMapper seckillActivityMapper;

    @Override
    public List<SeckillActivity> findAll(){
        return seckillActivityMapper.findAll();
    }

    @Override
    public SeckillActivity findById(Long id) {
        return seckillActivityMapper.findById(id);
    }

    @Override
    public int insert(SeckillActivity seckillActivity){
        return seckillActivityMapper.insert(seckillActivity);
    }

    @Override
    public int update(SeckillActivity seckillActivity){
        return seckillActivityMapper.update(seckillActivity );
    }

    @Override
    public int deleteById(Long id){
        return seckillActivityMapper.deleteById(id);
    }
}
