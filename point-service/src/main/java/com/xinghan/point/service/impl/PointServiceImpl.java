package com.xinghan.point.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinghan.common.feign.UserFeignClient;
import com.xinghan.common.result.Result;
import com.xinghan.point.entity.PointRecord;
import com.xinghan.point.mapper.PointRecordMapper;
import com.xinghan.common.message.CouponReceiveMessage;
import com.xinghan.point.service.PointService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class PointServiceImpl extends ServiceImpl<PointRecordMapper, PointRecord> implements PointService {

    private static final String POINT_LOCK_KEY = "point:lock:";

    @Autowired
    private PointRecordMapper pointRecordMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private UserFeignClient userFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> addPoints(Long userId, Integer points, String businessType, Long businessId) {
        String lockKey = POINT_LOCK_KEY + userId;
        Boolean lock = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(lock)) {
            return Result.error("操作过于频繁，请稍后重试");
        }

        try {
            // 调用用户服务增加积分
            Result<Void> result = userFeignClient.addPoints(userId, points);
            if (result.getCode() != 200) {
                return result;
            }

            PointRecord record = new PointRecord();
            record.setUserId(userId);
            record.setPoints(points);
            record.setBeforePoints(0);
            record.setAfterPoints(points);
            record.setPointType("INCOME");
            record.setBusinessType(businessType);
            record.setBusinessId(businessId);
            record.setDescription(getBusinessDescription(businessType));

            save(record);

            log.info("增加积分成功: userId={}, points={}, businessType={}", userId, points, businessType);
            return Result.success();

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deductPoints(Long userId, Integer points, String businessType, Long businessId) {
        String lockKey = POINT_LOCK_KEY + userId;
        Boolean lock = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(lock)) {
            return Result.error("操作过于频繁，请稍后重试");
        }

        try {
            Result<Void> result = userFeignClient.deductPoints(userId, points);
            if (result.getCode() != 200) {
                return result;
            }

            PointRecord record = new PointRecord();
            record.setUserId(userId);
            record.setPoints(-points);
            record.setBeforePoints(0);
            record.setAfterPoints(-points);
            record.setPointType("EXPENSE");
            record.setBusinessType(businessType);
            record.setBusinessId(businessId);
            record.setDescription(getBusinessDescription(businessType));

            save(record);

            log.info("扣减积分成功: userId={}, points={}, businessType={}", userId, points, businessType);
            return Result.success();

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    public Result<Page<PointRecord>> getPointRecords(Long userId, String pointType, Page<PointRecord> page) {
        LambdaQueryWrapper<PointRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointRecord::getUserId, userId);
        if (pointType != null) {
            wrapper.eq(PointRecord::getPointType, pointType);
        }
        wrapper.orderByDesc(PointRecord::getCreateTime);

        Page<PointRecord> result = page(page, wrapper);
        return Result.success(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleCouponReceive(CouponReceiveMessage message) {
        try {
            Integer rewardPoints = message.getRewardPoints();
            if (rewardPoints != null && rewardPoints > 0) {
                addPoints(message.getUserId(), rewardPoints, "COUPON_RECEIVE", message.getUserCouponId());
                log.info("处理领券积分奖励成功: userId={}, points={}", message.getUserId(), rewardPoints);
            }
        } catch (Exception e) {
            log.error("处理领券积分奖励失败: {}", e.getMessage(), e);
        }
    }

    private String getBusinessDescription(String businessType) {
        return switch (businessType) {
            case "COUPON_RECEIVE" -> "领取优惠券奖励";
            case "ORDER_REWARD" -> "下单奖励";
            case "ACTIVITY_PARTICIPATE" -> "参与活动奖励";
            default -> "积分变动";
        };
    }
}