package com.example.seckillsystem.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SeckillActivityProduct {

    private Long id;

    private Long activityId;

    private Long productId;

    private BigDecimal seckillPrice;

    private Integer totalStock;

    private Integer availableStock;

    private LocalDateTime createdAt;

    // 查询展示字段，不对应关联表中的实际字段
    private String productName;

    private BigDecimal productPrice;

    private String activityTitle;

    public SeckillActivityProduct() {
    }

    public SeckillActivityProduct(Long id, Long activityId, Long productId,
                                  BigDecimal seckillPrice, Integer totalStock,
                                  Integer availableStock, LocalDateTime createdAt) {
        this.id = id;
        this.activityId = activityId;
        this.productId = productId;
        this.seckillPrice = seckillPrice;
        this.totalStock = totalStock;
        this.availableStock = availableStock;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public BigDecimal getSeckillPrice() {
        return seckillPrice;
    }

    public void setSeckillPrice(BigDecimal seckillPrice) {
        this.seckillPrice = seckillPrice;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }

    public String getActivityTitle() {
        return activityTitle;
    }

    public void setActivityTitle(String activityTitle) {
        this.activityTitle = activityTitle;
    }
}