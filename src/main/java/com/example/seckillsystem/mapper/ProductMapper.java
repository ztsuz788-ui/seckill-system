package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    // 查询全部商品
    @Select("""
            select
            id,
            name,
            description,
            original_price as originalPrice,
            total_stock as totalStock,
            available_stock as availableStock,
            status,
            image,
            created_at as createdAt
            from product
            order by id desc
            """)
    List<Product> findAll();

    // 查询所有上架商品，供普通用户使用
    @Select("""
        select
            id,
            name,
            description,
            original_price as originalPrice,
            total_stock as totalStock,
            available_stock as availableStock,
            status,
            image,
            created_at as createdAt
        from product
        where status = 1
        order by id desc
        """)
    List<Product> findAvailableProducts();

    // 根据 ID 查询商品
    @Select("""
            select
            id,
            name,
            description,
            original_price as originalPrice,
            total_stock as totalStock,
            available_stock as availableStock,
            status,
            image,
            created_at as createdAt
            from product
            where id = #{id}
            """)
    Product findById(@Param("id") Long id);

    // 新增商品
    @Insert("""
            insert into product
            (
                name,
                description,
                original_price,
                total_stock,
                available_stock,
                status,
                image
            )
            values
            (
                #{name},
                #{description},
                #{originalPrice},
                #{totalStock},
                #{availableStock},
                #{status},
                #{image}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    // 修改商品基本信息，不修改库存
    @Update("""
        update product
        set
            name = #{name},
            description = #{description},
            original_price = #{originalPrice},
            status = #{status},
            image = #{image}
        where id = #{id}
        """)
    int update(Product product);

    /**
     * 修改商品上架/下架状态
     *
     * @param id 商品ID
     * @param status 商品状态：1上架，0下架
     */
    @Update("""
        update product
        set status = #{status}
        where id = #{id}
        """)
    int updateStatus(
            @Param("id") Long id,
            @Param("status") Integer status
    );

    // 扣减商品库存
    @Update("""
            UPDATE product
            SET available_stock = available_stock - #{stock}
            WHERE id = #{id}
            AND available_stock >= #{stock}
            """)
    int deductStock(
            @Param("id") Long id,
            @Param("stock") Integer stock
    );

    // 下架商品，不物理删除
    @Update("""
        update product
        set status = 0
        where id = #{id}
        """)
    int deleteById(@Param("id") Long id);
}