package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.MqMessageLog;
import com.example.seckillsystem.mapper.MqMessageLogMapper;
import com.example.seckillsystem.service.MqMessageLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MqMessageLogServiceImpl implements MqMessageLogService {

    @Autowired
    private MqMessageLogMapper mqMessageLogMapper;

    /**
     * 判断消息是否已经成功处理
     */
    @Override
    public boolean isProcessed(String messageId) {

        MqMessageLog messageLog =
                mqMessageLogMapper.findByMessageId(messageId);

        return messageLog != null
                && messageLog.getStatus() != null
                && messageLog.getStatus() == 1;
    }

    @Override
    public void markAsManualReview(String messageId, String failureReason) {

        if (messageId == null || messageId.isBlank()) {
            throw new IllegalArgumentException("消息ID不能为空");
        }

        if (failureReason == null || failureReason.isBlank()) {
            failureReason = "系统异常，消息已进入死信队列，等待人工核查";
        }

        if (failureReason.length() > 500) {
            failureReason = failureReason.substring(0, 500);
        }

        int rows = mqMessageLogMapper.markAsManualReview(
                messageId,
                failureReason
        );

        if (rows == 0) {
            MqMessageLog messageLog =
                    mqMessageLogMapper.findByMessageId(messageId);

            // 已经是待核查状态，视为重复处理
            if (messageLog != null
                    && messageLog.getStatus() != null
                    && messageLog.getStatus() == 3) {
                return;
            }

            throw new RuntimeException(
                    "更新消息待核查状态失败，消息ID：" + messageId
            );
        }
    }
    
    /**
     * 创建消息处理记录
     */
    @Override
    public void createMessageLog(
            String messageId,
            String messageType,
            Long userId
    ) {

        if (messageId == null || messageId.isBlank()) {
            throw new IllegalArgumentException("消息ID不能为空");
        }

        if (messageType == null || messageType.isBlank()) {
            throw new IllegalArgumentException("消息类型不能为空");
        }

        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        MqMessageLog messageLog = new MqMessageLog();

        messageLog.setMessageId(messageId);
        messageLog.setMessageType(messageType);
        messageLog.setUserId(userId);
        messageLog.setStatus(0);

        int rows = mqMessageLogMapper.insert(messageLog);

        if (rows != 1) {
            throw new RuntimeException("创建消息处理记录失败");
        }
    }

    /**
     * 将消息标记为处理成功
     */
    @Override
    public void markAsProcessed(String messageId) {

        int rows = mqMessageLogMapper.markAsProcessed(messageId);

        if (rows == 0) {
            throw new RuntimeException("消息处理记录更新成功状态失败");
        }
    }

    /**
     * 将消息标记为处理失败
     */
    @Override
    public void markAsFailed(
            String messageId,
            String failureReason
    ) {

        if (failureReason == null || failureReason.isBlank()) {
            failureReason = "秒杀处理失败";
        }

        // 数据库字段最大长度为500
        if (failureReason.length() > 500) {
            failureReason = failureReason.substring(0, 500);
        }

        int rows = mqMessageLogMapper.markAsFailed(
                messageId,
                failureReason
        );

        if (rows == 0) {
            throw new RuntimeException("消息处理记录更新失败状态失败");
        }
    }

    /**
     * 根据消息ID查询
     */
    @Override
    public MqMessageLog findByMessageId(String messageId) {

        return mqMessageLogMapper.findByMessageId(messageId);
    }

    /**
     * 根据消息ID和用户ID查询
     */
    @Override
    public MqMessageLog findByMessageIdAndUserId(
            String messageId,
            Long userId
    ) {

        return mqMessageLogMapper.findByMessageIdAndUserId(
                messageId,
                userId
        );
    }
}