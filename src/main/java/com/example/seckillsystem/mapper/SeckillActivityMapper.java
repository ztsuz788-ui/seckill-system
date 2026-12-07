package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.SeckillActivity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SeckillActivityMapper {

    @Select("""
            SELECT
                id,
                title,
                start_time as startTime,
                end_time as endTime,
                status,
                created_at as createdAt
                FROM seckill_activity 
            order by id desc
            """)
    List<SeckillActivity> findAll();

    @Select("""
            select
                id,
                title,
                start_time as startTime,
                end_time as endTime,
                status,
                created_at as createdAt
                FROM seckill_activity 
                where id = #{id}
                """
    )
    SeckillActivity findById(@Param("id") Long id);

    @Insert("""
        insert into seckill_activity
        (title, start_time, end_time, status)
        values
        (#{title}, #{startTime}, #{endTime}, #{status})
        """)
    int insert(SeckillActivity seckillActivity);

    @Update("""
        update seckill_activity
        set
        title = #{title},
        start_time = #{startTime},
        end_time = #{endTime},
        status = #{status}
        where id = #{id}
        """)
    int update(SeckillActivity seckillActivity);

    @Delete("""
        delete from seckill_activity
        where id = #{id}
        """)
    int deleteById(@Param("id") Long id);
}
