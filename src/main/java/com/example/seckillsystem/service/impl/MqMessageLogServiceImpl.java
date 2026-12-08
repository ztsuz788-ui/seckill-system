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

    @Override
    public boolean isProcessed(String messageId) {

        MqMessageLog messageLog =
                mqMessageLogMapper.findByMessageId(messageId);

        return messageLog != null
                && messageLog.getStatus() == 1;
    }

    @Override
    public MqMessageLog findByMessageId(String messageId) {
        return mqMessageLogMapper.findByMessageId(messageId);
    }
    @Override
    public MqMessageLog findByMessageIdAndUserId(String messageId, Long userId) {
        return mqMessageLogMapper.findByMessageIdAndUserId(messageId, userId);
    }
    @Override
    public void createMessageLog(String messageId, String messageType) {

        MqMessageLog messageLog = new MqMessageLog();

        messageLog.setMessageId(messageId);
        messageLog.setMessageType(messageType);
        messageLog.setStatus(0);

        mqMessageLogMapper.insert(messageLog);
    }

    @Override
    public void markAsProcessed(String messageId) {

        int rows = mqMessageLogMapper.markAsProcessed(messageId);

        if (rows == 0) {
            throw new RuntimeException("消息处理记录更新失败");
        }
    }
}