package com.example.seckillsystem.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product {
    private Long id;
    private String name;
    private String description;
    private BigDecimal originalPrice;
    private Integer totalStock;
    private Integer availableStock;
    private Integer status;
    private LocalDateTime createdAt;
    private String image;


    public Product() {
    }

    public Product(Long id, String name, String description, BigDecimal originalPrice, Integer totalStock, Integer availableStock, Integer status, LocalDateTime createdAt, String image) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.originalPrice = originalPrice;
        this.totalStock = totalStock;
        this.availableStock = availableStock;
        this.status = status;
        this.createdAt = createdAt;
        this.image = image;

    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice){
        this.originalPrice = originalPrice;
    }

    public Integer getTotalStock() {
        return totalStock;
    }
    public void setTotalStock(Integer totalStock) {
        this.totalStock = totalStock;
    }
    public Integer getAvailableStock() {
        return availableStock;
    }
    public void setAvailableStock(Integer availableStock) {
        this.availableStock = availableStock;
    }
    public Integer getStatus() {
        return status;
    }
    public void setStatus(Integer status) {
        this.status = status;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}