package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.Product;
import com.example.seckillsystem.mapper.ProductMapper;
import com.example.seckillsystem.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public List<Product> findAll(){
        return productMapper.findAll();
    }

    @Override
    public List<Product> findAvailableProducts() {
        return productMapper.findAvailableProducts();
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        return productMapper.updateStatus(id, status);
    }

    @Override
    public Product findById(Long id) {
        return productMapper.findById(id);
    }

    @Override
    public int insert(Product product){
        return productMapper.insert(product);
    }

    @Override
    public int update(Product product){
        return productMapper.update(product);
    }

    @Override
    public int deductStock(Long id, int stock){
        return productMapper.deductStock(id, stock);
    }
    @Override
    public int deleteById(Long id){
        return productMapper.deleteById(id);
    }
}
