package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.MqMessageLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MqMessageLogMapper {

    // 根据消息ID查询消息记录
    @Select("SELECT " +
            "id, " +
            "message_id AS messageId, " +
            "message_type AS messageType, " +
            "user_id AS userId, " +
            "status, " +
            "created_at AS createdAt, " +
            "processed_at AS processedAt " +
            "FROM mq_message_log " +
            "WHERE message_id = #{messageId}")
    MqMessageLog findByMessageId(@Param("messageId") String messageId);

    // 新增消息记录
    @Insert("INSERT INTO mq_message_log " +
            "(message_id, message_type, user_id, status) " +
            "VALUES (#{messageId}, #{messageType}, #{userId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MqMessageLog messageLog);

    // 更新消息处理状态
    @Update("UPDATE mq_message_log " +
            "SET status = 1, processed_at = NOW() " +
            "WHERE message_id = #{messageId}")
    int markAsProcessed(@Param("messageId") String messageId);

    // 根据消息ID和用户ID查询消息记录
    @Select("SELECT " +
            "id, " +
            "message_id AS messageId, " +
            "message_type AS messageType, " +
            "user_id AS userId, " +
            "status, " +
            "created_at AS createdAt, " +
            "processed_at AS processedAt " +
            "FROM mq_message_log " +
            "WHERE message_id = #{messageId} " +
            "AND user_id = #{userId}")
    MqMessageLog findByMessageIdAndUserId(
            @Param("messageId") String messageId,
            @Param("userId") Long userId
    );
}