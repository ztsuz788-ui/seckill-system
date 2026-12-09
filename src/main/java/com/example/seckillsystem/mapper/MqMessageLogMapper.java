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

    @Update("UPDATE mq_message_log " +
            "SET status = 3, processed_at = NOW(), " +
            "failure_reason = #{failureReason} " +
            "WHERE message_id = #{messageId} AND status = 0")
    int markAsManualReview(
            @Param("messageId") String messageId,
            @Param("failureReason") String failureReason
    );

    /**
     * 根据消息ID查询消息记录
     */
    @Select("SELECT " +
            "id, " +
            "message_id AS messageId, " +
            "message_type AS messageType, " +
            "user_id AS userId, " +
            "status, " +
            "created_at AS createdAt, " +
            "processed_at AS processedAt, " +
            "failure_reason AS failureReason " +
            "FROM mq_message_log " +
            "WHERE message_id = #{messageId}")
    MqMessageLog findByMessageId(
            @Param("messageId") String messageId
    );

    /**
     * 根据消息ID和用户ID查询消息记录
     */
    @Select("SELECT " +
            "id, " +
            "message_id AS messageId, " +
            "message_type AS messageType, " +
            "user_id AS userId, " +
            "status, " +
            "created_at AS createdAt, " +
            "processed_at AS processedAt, " +
            "failure_reason AS failureReason " +
            "FROM mq_message_log " +
            "WHERE message_id = #{messageId} " +
            "AND user_id = #{userId}")
    MqMessageLog findByMessageIdAndUserId(
            @Param("messageId") String messageId,
            @Param("userId") Long userId
    );

    /**
     * 创建消息记录
     */
    @Insert("INSERT INTO mq_message_log " +
            "(message_id, message_type, user_id, status) " +
            "VALUES (#{messageId}, #{messageType}, #{userId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MqMessageLog messageLog);

    /**
     * 标记消息处理成功
     * status = 1
     */
    @Update("UPDATE mq_message_log " +
            "SET status = 1, " +
            "processed_at = NOW(), " +
            "failure_reason = NULL " +
            "WHERE message_id = #{messageId}")
    int markAsProcessed(
            @Param("messageId") String messageId
    );

    /**
     * 标记消息处理失败
     * status = 2
     */
    @Update("UPDATE mq_message_log " +
            "SET status = 2, " +
            "processed_at = NOW(), " +
            "failure_reason = #{failureReason} " +
            "WHERE message_id = #{messageId}")
    int markAsFailed(
            @Param("messageId") String messageId,
            @Param("failureReason") String failureReason
    );
}