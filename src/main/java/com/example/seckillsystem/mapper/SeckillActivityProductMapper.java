package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.SeckillActivityProduct;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SeckillActivityProductMapper {

    /**
     * 查询全部活动商品关联
     * 同时关联商品表和活动表，获取展示信息
     */
    @Select("""
            SELECT
                ap.id,
                ap.activity_id AS activityId,
                ap.product_id AS productId,
                ap.seckill_price AS seckillPrice,
                ap.total_stock AS totalStock,
                ap.available_stock AS availableStock,
                ap.created_at AS createdAt,
                p.name AS productName,
                p.original_price AS productPrice,
                a.title AS activityTitle
            FROM seckill_activity_product ap
            LEFT JOIN product p ON ap.product_id = p.id
            LEFT JOIN seckill_activity a ON ap.activity_id = a.id
            ORDER BY ap.id DESC
            """)
    List<SeckillActivityProduct> findAll();


    /**
     * 根据ID查询活动商品关联详情
     */
    @Select("""
            SELECT
                ap.id,
                ap.activity_id AS activityId,
                ap.product_id AS productId,
                ap.seckill_price AS seckillPrice,
                ap.total_stock AS totalStock,
                ap.available_stock AS availableStock,
                ap.created_at AS createdAt,
                p.name AS productName,
                p.original_price AS productPrice,
                a.title AS activityTitle
            FROM seckill_activity_product ap
            LEFT JOIN product p ON ap.product_id = p.id
            LEFT JOIN seckill_activity a ON ap.activity_id = a.id
            WHERE ap.id = #{id}
            """)
    SeckillActivityProduct findById(@Param("id") Long id);


    /**
     * 检查商品是否已经关联到指定活动
     */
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


    /**
     * 恢复活动商品库存
     * available_stock 不能超过 total_stock
     */
    @Update("""
            UPDATE seckill_activity_product
            SET available_stock = available_stock + 1
            WHERE id = #{id}
            AND available_stock < total_stock
            """)
    int increaseStock(@Param("id") Long id);

    /**
     * 修改活动商品的秒杀价格
     * 不修改 total_stock 和 available_stock
     */
    @Update("""
        UPDATE seckill_activity_product
        SET seckill_price = #{seckillPrice}
        WHERE id = #{id}
        """)
    int updateSeckillPrice(
            @Param("id") Long id,
            @Param("seckillPrice") java.math.BigDecimal seckillPrice
    );
}

