package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.MqMessageLog;

public interface MqMessageLogService {

    /**
     * 判断消息是否已经成功处理
     */
    boolean isProcessed(String messageId);

    /**
     * 创建消息处理记录
     */
    void createMessageLog(
            String messageId,
            String messageType,
            Long userId
    );

    /**
     * 将消息标记为处理成功
     */
    void markAsProcessed(String messageId);

    /**
     * 将消息标记为处理失败
     */
    void markAsFailed(String messageId, String failureReason);

    /**
     * 根据消息ID查询
     */
    MqMessageLog findByMessageId(String messageId);

    /**
     * 根据消息ID和用户ID查询
     */
    MqMessageLog findByMessageIdAndUserId(
            String messageId,
            Long userId
    );

    void markAsManualReview(String messageId, String failureReason);
}