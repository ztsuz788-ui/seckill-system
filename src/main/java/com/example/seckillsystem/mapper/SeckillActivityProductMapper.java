package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.SeckillActivityProduct;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SeckillActivityProductMapper {

    @Select("""
            SELECT
                id,
                activity_id AS activityId,
                product_id AS productId,
                seckill_price AS seckillPrice,
                total_stock AS totalStock,
                available_stock AS availableStock,
                created_at AS createdAt
            FROM
                seckill_activity_product
            ORDER BY id DESC
            """)
    List<SeckillActivityProduct> findAll();

    @Select("""
            SELECT
                id,
                activity_id AS activityId,
                product_id AS productId,
                seckill_price AS seckillPrice,
                total_stock AS totalStock,
                available_stock AS availableStock,
                created_at AS createdAt
            FROM
                seckill_activity_product
            WHERE
                id = #{id}
            """)
    SeckillActivityProduct findById(@Param("id") Long id);

    @Select("""
            SELECT COUNT(*)
            FROM seckill_activity_product
            WHERE activity_id = #{activityId}
            AND product_id = #{productId}
            """)
    int countByActivityIdAndProductId(
            @Param("activityId") Long activityId,
            @Param("productId") Long productId
    );

    /**
     * 条件扣减活动库存
     */
    @Update("""
            UPDATE seckill_activity_product
            SET available_stock = available_stock - 1
            WHERE id = #{id}
            AND available_stock >= 1
            """)
    int deductStock(@Param("id") Long id);

    /**
     * 创建活动商品关联，并回填数据库生成的主键ID
     */
    @Insert("""
            INSERT INTO seckill_activity_product (
                activity_id,
                product_id,
                seckill_price,
                total_stock,
                available_stock
            )
            VALUES (
                #{activityId},
                #{productId},
                #{seckillPrice},
                #{totalStock},
                #{availableStock}
            )
            """)
    @Options(
            useGeneratedKeys = true,
            keyProperty = "id"
    )
    int insert(SeckillActivityProduct seckillActivityProduct);
}
