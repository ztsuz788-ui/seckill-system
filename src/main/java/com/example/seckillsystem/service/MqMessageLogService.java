package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.MqMessageLog;

public interface MqMessageLogService {

    // 判断消息是否已经处理成功
    boolean isProcessed(String messageId);

    // 创建消息处理记录
    void createMessageLog(String messageId, String messageType);

    // 将消息标记为处理成功
    void markAsProcessed(String messageId);

    MqMessageLog findByMessageId(String messageId);

    MqMessageLog findByMessageIdAndUserId(String messageId, Long userId);
}