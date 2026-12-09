package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.SeckillActivity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SeckillActivityMapper {

    /**
     * 查询全部秒杀活动
     */
    @Select("""
            SELECT
                id,
                title,
                start_time AS startTime,
                end_time AS endTime,
                status,
                created_at AS createdAt
            FROM seckill_activity
            ORDER BY id DESC
            """)
    List<SeckillActivity> findAll();


    /**
     * 根据 ID 查询秒杀活动
     */
    @Select("""
            SELECT
                id,
                title,
                start_time AS startTime,
                end_time AS endTime,
                status,
                created_at AS createdAt
            FROM seckill_activity
            WHERE id = #{id}
            """)
    SeckillActivity findById(@Param("id") Long id);


    /**
     * 新增秒杀活动
     * 自动回填数据库生成的主键 ID
     */
    @Insert("""
            INSERT INTO seckill_activity (
                title,
                start_time,
                end_time,
                status
            )
            VALUES (
                #{title},
                #{startTime},
                #{endTime},
                #{status}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SeckillActivity seckillActivity);


    /**
     * 修改秒杀活动
     */
    @Update("""
            UPDATE seckill_activity
            SET
                title = #{title},
                start_time = #{startTime},
                end_time = #{endTime},
                status = #{status}
            WHERE id = #{id}
            """)
    int update(SeckillActivity seckillActivity);


    /**
     * 停用秒杀活动
     *
     * 不物理删除记录，保留历史活动数据。
     */
    @Update("""
            UPDATE seckill_activity
            SET status = 0
            WHERE id = #{id}
            """)
    int deleteById(@Param("id") Long id);
}