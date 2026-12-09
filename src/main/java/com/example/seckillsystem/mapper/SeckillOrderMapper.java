package com.example.seckillsystem.mapper;

import com.example.seckillsystem.dto.SeckillOrderDTO;
import com.example.seckillsystem.entity.SeckillOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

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

    // 查询当前用户的全部订单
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
        WHERE user_id = #{userId}
        ORDER BY created_at DESC
        """)
    List<SeckillOrder> findByUserId(@Param("userId") Long userId);

    // 条件扣减活动库存
    @Update("""
            UPDATE seckill_activity_product
            SET available_stock = available_stock - 1
            WHERE id = #{id}
            AND available_stock >= 1
            """)
    int deductStock(@Param("id") Long id);
    /**
     * 取消当前用户的待支付订单
     *
     * 只有订单属于当前用户，并且状态为待支付时才能取消
     */
    @Update("""
        UPDATE seckill_order
        SET status = 2
        WHERE id = #{id}
        AND user_id = #{userId}
        AND status = 0
        """)
    int cancelOrder(
            @Param("id") Long id,
            @Param("userId") Long userId
    );

    // 查询当前用户的订单列表（包含商品名称）
    @Select("""
        SELECT
            so.id AS id,
            so.order_no AS orderNo,
            so.user_id AS userId,
            so.activity_product_id AS activityProductId,
            p.name AS productName,
            so.seckill_price AS seckillPrice,
            so.quantity AS quantity,
            so.status AS status,
            so.created_at AS createdAt,
            so.paid_at AS paidAt
        FROM seckill_order so
        JOIN seckill_activity_product sap
            ON so.activity_product_id = sap.id
        JOIN product p
            ON sap.product_id = p.id
        WHERE so.user_id = #{userId}
        ORDER BY so.created_at DESC
        """)
    List<SeckillOrderDTO> findOrderDTOListByUserId(
            @Param("userId") Long userId
    );


    // 根据订单 ID 和用户 ID 查询订单详情（包含商品名称）
    @Select("""
        SELECT
            so.id AS id,
            so.order_no AS orderNo,
            so.user_id AS userId,
            so.activity_product_id AS activityProductId,
            p.name AS productName,
            so.seckill_price AS seckillPrice,
            so.quantity AS quantity,
            so.status AS status,
            so.created_at AS createdAt,
            so.paid_at AS paidAt
        FROM seckill_order so
        JOIN seckill_activity_product sap
            ON so.activity_product_id = sap.id
        JOIN product p
            ON sap.product_id = p.id
        WHERE so.id = #{id}
        AND so.user_id = #{userId}
        """)
    SeckillOrderDTO findOrderDTOByIdAndUserId(
            @Param("id") Long id,
            @Param("userId") Long userId
    );
}
