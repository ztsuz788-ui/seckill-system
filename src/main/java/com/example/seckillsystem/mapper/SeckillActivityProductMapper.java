package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.SeckillActivityProduct;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SeckillActivityProductMapper {


    @Select("""
            select
                id,
                activity_id as activityId,
                product_id as productId,
                seckill_price as seckillPrice,
                total_stock as totalStock,
                available_stock as availableStock,
                created_at as createdAt
            from
                seckill_activity_product
            order by id desc
""")
    List<SeckillActivityProduct> findAll();

    @Select("""
            select
                id,
                activity_id as activityId,
                product_id as productId,
                seckill_price as seckillPrice,
                total_stock as totalStock,
                available_stock as availableStock,
                created_at as createdAt
            from
                seckill_activity_product
            where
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
    
    @Insert("""
            insert into seckill_activity_product 
                (activity_id,
                 product_id, 
                 seckill_price, 
                 total_stock, 
                 available_stock
                 )
            values 
                (#{activityId}, 
                 #{productId}, 
                 #{seckillPrice}, 
                 #{totalStock}, 
                 #{availableStock}
                 )
                 """)
    int insert(SeckillActivityProduct seckillActivityProduct);
}
