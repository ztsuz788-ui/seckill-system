package com.example.seckillsystem.mapper;

import com.example.seckillsystem.entity.SeckillUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SeckillUserMapper {

    @Select("SELECT id, username, password, nickname, status, " +
            "created_at AS createdAt " +
            "FROM seckill_user WHERE username = #{username}")
    SeckillUser findByUsername(@Param("username") String username);

    @Insert("INSERT INTO seckill_user " +
            "(username, password, nickname, status) " +
            "VALUES (#{username}, #{password}, #{nickname}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SeckillUser user);
}