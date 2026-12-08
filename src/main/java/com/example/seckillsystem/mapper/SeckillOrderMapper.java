package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.SeckillOrder;
import org.apache.ibatis.annotations.*;

@Mapper
public interface SeckillOrderMapper {

    // 新增订单
    @Insert("""
            INSERT INTO seckill_order
            (
                order_no,
                user_id,
                activity_product_id,
                seckill_price,
                quantity,
                status
            )
            VALUES
            (
                #{orderNo},
                #{userId},
                #{activityProductId},
                #{seckillPrice},
                #{quantity},
                #{status}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SeckillOrder seckillOrder);

    // 根据订单 ID 查询
    @Select("""
            SELECT
                id,
                order_no AS orderNo,
                user_id AS userId,
                activity_product_id AS activityProductId,
                seckill_price AS seckillPrice,
                quantity,
                status,
                created_at AS createdAt,
                paid_at AS paidAt
            FROM seckill_order
            WHERE id = #{id}
            """)
    SeckillOrder findById(@Param("id") Long id);

    // 根据订单编号查询
    @Select("""
            SELECT
                id,
                order_no AS orderNo,
                user_id AS userId,
                activity_product_id AS activityProductId,
                seckill_price AS seckillPrice,
                quantity,
                status,
                created_at AS createdAt,
                paid_at AS paidAt
            FROM seckill_order
            WHERE order_no = #{orderNo}
            """)
    SeckillOrder findByOrderNo(@Param("orderNo") String orderNo);

    // 根据订单 ID 和用户 ID 查询（权限校验）
    @Select("""
            SELECT
                id,
                order_no AS orderNo,
                user_id AS userId,
                activity_product_id AS activityProductId,
                seckill_price AS seckillPrice,
                quantity,
                status,
                created_at AS createdAt,
                paid_at AS paidAt
            FROM seckill_order
            WHERE id = #{id}
            AND user_id = #{userId}
            """)
    SeckillOrder findByIdAndUserId(
            @Param("id") Long id,
            @Param("userId") Long userId
    );

    // 根据订单编号和用户 ID 查询（权限校验）
    @Select("""
            SELECT
                id,
                order_no AS orderNo,
                user_id AS userId,
                activity_product_id AS activityProductId,
                seckill_price AS seckillPrice,
                quantity,
                status,
                created_at AS createdAt,
                paid_at AS paidAt
            FROM seckill_order
            WHERE order_no = #{orderNo}
            AND user_id = #{userId}
            """)
    SeckillOrder findByOrderNoAndUserId(
            @Param("orderNo") String orderNo,
            @Param("userId") Long userId
    );

    // 条件扣减活动库存
    @Update("""
            UPDATE seckill_activity_product
            SET available_stock = available_stock - 1
            WHERE id = #{id}
            AND available_stock >= 1
            """)
    int deductStock(@Param("id") Long id);
}
