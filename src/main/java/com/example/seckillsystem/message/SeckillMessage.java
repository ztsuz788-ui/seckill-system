package com.example.seckillsystem.message;

public class SeckillMessage {

    // 消息唯一ID
    private String messageId;

    // 秒杀用户ID
    private Long userId;

    // 活动商品ID
    private Long activityProductId;

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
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
}