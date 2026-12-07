package com.example.seckillsystem.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SeckillOrder {

        private Long id;
        private String orderNo;
        private Long userId;
        private Long activityProductId;
        private BigDecimal seckillPrice;
        private Integer quantity;
        private Integer status;
        private LocalDateTime createdAt;
        private LocalDateTime paidAt;

        public SeckillOrder() {
        }

        public SeckillOrder(Long id, String orderNo, Long userId,
                            Long activityProductId, BigDecimal seckillPrice,
                            Integer quantity, Integer status,
                            LocalDateTime createdAt, LocalDateTime paidAt) {
            this.id = id;
            this.orderNo = orderNo;
            this.userId = userId;
            this.activityProductId = activityProductId;
            this.seckillPrice = seckillPrice;
            this.quantity = quantity;
            this.status = status;
            this.createdAt = createdAt;
            this.paidAt = paidAt;
        }

        // Getter 和 Setter 可以使用 IDEA 自动生成
        public Long getId() {
            return id;
        }
        public void setId(Long id) {
            this.id = id;
        }
        public String getOrderNo() {
            return orderNo;
        }
        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }
        public Long getUserId() {
            return userId;
        }
        public void setUserId(Long userId) {
            this.userId = userId;
        }
        public Long getActivityProductId() {
            return activityProductId;
        }
        public void setActivityProductId(Long activityProductId) {
            this.activityProductId = activityProductId;
        }
        public BigDecimal getSeckillPrice() {
            return seckillPrice;
        }
        public void setSeckillPrice(BigDecimal seckillPrice) {
            this.seckillPrice = seckillPrice;
        }
        public Integer getQuantity() {
            return quantity;
        }
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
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
        public LocalDateTime getPaidAt() {
            return paidAt;
        }
        public void setPaidAt(LocalDateTime paidAt) {
            this.paidAt = paidAt;
        }
}
