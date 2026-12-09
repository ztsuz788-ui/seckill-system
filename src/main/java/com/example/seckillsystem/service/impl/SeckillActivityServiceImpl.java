package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.SeckillActivity;
import com.example.seckillsystem.mapper.SeckillActivityMapper;
import com.example.seckillsystem.service.SeckillActivityService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeckillActivityServiceImpl implements SeckillActivityService {

    @Autowired
    private SeckillActivityMapper seckillActivityMapper;

    /**
     * 查询全部活动
     */
    @Override
    public List<SeckillActivity> findAll() {

        List<SeckillActivity> activities =
                seckillActivityMapper.findAll();

        activities.forEach(this::calculateActualStatus);

        return activities;
    }

    /**
     * 根据ID查询活动
     */
    @Override
    public SeckillActivity findById(Long id) {

        SeckillActivity activity =
                seckillActivityMapper.findById(id);

        calculateActualStatus(activity);

        return activity;
    }

    /**
     * 新增活动
     */
    @Override
    public int insert(SeckillActivity seckillActivity) {

        // 参数校验
        validateActivity(seckillActivity);

        // 新活动默认启用
        if (seckillActivity.getStatus() == null) {
            seckillActivity.setStatus(1);
        }

        // 状态只能是0或1
        validateStatus(seckillActivity.getStatus());

        return seckillActivityMapper.insert(seckillActivity);
    }

    /**
     * 修改活动
     */
    @Override
    public int update(SeckillActivity seckillActivity) {

        if (seckillActivity.getId() == null) {
            throw new IllegalArgumentException("活动ID不能为空");
        }

        // 检查活动是否存在
        SeckillActivity existing =
                seckillActivityMapper.findById(seckillActivity.getId());

        if (existing == null) {
            throw new IllegalArgumentException("秒杀活动不存在");
        }

        // 参数校验
        validateActivity(seckillActivity);

        validateStatus(seckillActivity.getStatus());

        return seckillActivityMapper.update(seckillActivity);
    }

    /**
     * 删除活动
     *
     * 当前 Mapper 中 deleteById 已改为逻辑停用，
     * 不会真正删除数据库记录。
     */
    @Override
    public int deleteById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException("活动ID不能为空");
        }

        SeckillActivity existing =
                seckillActivityMapper.findById(id);

        if (existing == null) {
            throw new IllegalArgumentException("秒杀活动不存在");
        }

        return seckillActivityMapper.deleteById(id);
    }

    /**
     * 活动基本信息校验
     */
    private void validateActivity(SeckillActivity activity) {

        if (activity == null) {
            throw new IllegalArgumentException("活动信息不能为空");
        }

        if (activity.getTitle() == null ||
                activity.getTitle().trim().isEmpty()) {

            throw new IllegalArgumentException("活动名称不能为空");
        }

        activity.setTitle(activity.getTitle().trim());

        if (activity.getStartTime() == null) {
            throw new IllegalArgumentException("活动开始时间不能为空");
        }

        if (activity.getEndTime() == null) {
            throw new IllegalArgumentException("活动结束时间不能为空");
        }

        if (!activity.getEndTime().isAfter(activity.getStartTime())) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }
    }

    /**
     * 活动状态校验
     */
    private void validateStatus(Integer status) {

        if (status == null || (status != 0 && status != 1)) {
            throw new IllegalArgumentException("活动状态只能是0或1");
        }
    }

    /**
     * 计算动态活动状态
     *
     * 0：已停用
     * 1：未开始
     * 2：进行中
     * 3：已结束
     * 4：时间配置异常
     */
    private void calculateActualStatus(SeckillActivity activity) {

        if (activity == null) {
            return;
        }

        // 管理员停用
        if (activity.getStatus() == null ||
                activity.getStatus() != 1) {

            activity.setActualStatus(0);
            return;
        }

        // 时间配置异常
        if (activity.getStartTime() == null ||
                activity.getEndTime() == null ||
                !activity.getStartTime().isBefore(activity.getEndTime())) {

            activity.setActualStatus(4);
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // 活动尚未开始
        if (now.isBefore(activity.getStartTime())) {
            activity.setActualStatus(1);
            return;
        }

        // 活动已经结束
        if (!now.isBefore(activity.getEndTime())) {
            activity.setActualStatus(3);
            return;
        }

        // 活动正在进行
        activity.setActualStatus(2);
    }
}