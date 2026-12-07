package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    @Select("""
            select
            id,
            name,
            description,
            original_price as originalPrice,
            total_stock as totalStock,
            available_stock as availableStock,
            status,
            created_at as createdAt
            from product
            order by id desc
            """)

    List<Product> findAll();

    @Select("""
        select
        id,
        name,
        description,
        original_price as originalPrice,
        total_stock as totalStock,
        available_stock as availableStock,
        status,
        created_at as createdAt
        from product
        where id = #{id}
        """)
    Product findById(@Param("id") Long id);

    @Insert("""
        insert into product
        (name, description, original_price, total_stock, available_stock, status)
        values
        (#{name}, #{description}, #{originalPrice}, #{totalStock}, #{availableStock}, #{status})
        """)
    int insert(Product product);

    @Update("""
        update product
        set
        name = #{name},
        description = #{description},
        original_price = #{originalPrice},
        total_stock = #{totalStock},
        available_stock = #{availableStock},
        status = #{status}
        where id = #{id}
        """)
    int update(Product product);

    @Update("""
        UPDATE product
        SET available_stock = available_stock - #{stock}
        WHERE id = #{id}
        AND available_stock >= #{stock}
        """)
    int deductStock(@Param("id") Long id, @Param("stock") Integer stock);

    @Delete("""
        delete from product
        where id = #{id}
        """)
    int deleteById(@Param("id") Long id);
}

