package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.Product;

import java.util.List;

public interface ProductService {

    List<Product> findAll();

    Product findById(Long id);

    int insert(Product product);

    int update(Product product);

    int deductStock(Long id, int stock);

    int deleteById(Long id);

    List<Product> findAvailableProducts();

    int updateStatus(Long id, Integer status);
}
