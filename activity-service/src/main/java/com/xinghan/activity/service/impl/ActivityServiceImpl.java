package com.xinghan.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinghan.activity.entity.Activity;
import com.xinghan.activity.mapper.ActivityMapper;
import com.xinghan.activity.service.ActivityService;
import com.xinghan.common.context.UserContextHolder;
import com.xinghan.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.ReturnType;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    private static final String ACTIVITY_STOCK_KEY = "activity:stock:";
    private static final String ACTIVITY_CACHE_KEY = "activity:cache:";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> createActivity(Activity activity) {
        Long tenantId = UserContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.error("租户信息不存在");
        }

        if (activity.getStartTime().isAfter(activity.getEndTime())) {
            return Result.error("开始时间不能晚于结束时间");
        }

        activity.setTenantId(tenantId);
        activity.setStatus(0);
        activity.setRemainingStock(activity.getTotalStock());
        save(activity);

        redisTemplate.opsForValue().set(
                ACTIVITY_STOCK_KEY + activity.getId(),
                activity.getTotalStock().toString(),
                7, TimeUnit.DAYS
        );

        log.info("创建活动成功: {}", activity.getId());
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateActivity(Activity activity) {
        Activity existActivity = getById(activity.getId());
        if (existActivity == null) {
            return Result.error("活动不存在");
        }

        if (existActivity.getStatus() != 0) {
            return Result.error("只有草稿状态的活动可以修改");
        }

        updateById(activity);
        redisTemplate.delete(ACTIVITY_CACHE_KEY + activity.getId());

        log.info("更新活动成功: {}", activity.getId());
        return Result.success();
    }

    @Override
    public Result<Activity> getActivity(Long id) {
        Activity activity = null;
        String cacheKey = ACTIVITY_CACHE_KEY + id;

        // 尝试从 Redis 读取缓存，失败时降级到数据库
        try {
            activity = (Activity) redisTemplate.opsForValue().get(cacheKey);
            if (activity != null) {
                return Result.success(activity);
            }
        } catch (Exception e) {
            log.warn("Redis缓存读取失败，降级到数据库查询: {}", e.getMessage());
        }

        activity = getById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }

        // 缓存写入失败不影响正常返回
        try {
            redisTemplate.opsForValue().set(cacheKey, activity, 30, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis缓存写入失败: {}", e.getMessage());
        }

        return Result.success(activity);
    }

    @Override
    public Result<Page<Activity>> listActivities(Page<Activity> page, Activity activity) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        if (activity != null) {
            if (StringUtils.hasText(activity.getActivityName())) {
                wrapper.like(Activity::getActivityName, activity.getActivityName());
            }
            if (activity.getStatus() != null) {
                wrapper.eq(Activity::getStatus, activity.getStatus());
            }
            if (activity.getTenantId() != null) {
                wrapper.eq(Activity::getTenantId, activity.getTenantId());
            }
        }

        wrapper.orderByDesc(Activity::getCreateTime);

        Page<Activity> result = page(page, wrapper);
        return Result.success(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateStatus(Long id, Integer status) {
        Activity activity = getById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }

        if (activity.getStatus() == 2) {
            return Result.error("已结束的活动不能修改状态");
        }

        if (status == 1) {
            if (LocalDateTime.now().isBefore(activity.getStartTime())) {
                return Result.error("活动未到开始时间");
            }
            if (LocalDateTime.now().isAfter(activity.getEndTime())) {
                return Result.error("活动已结束");
            }
        }

        activity.setStatus(status);
        updateById(activity);
        redisTemplate.delete(ACTIVITY_CACHE_KEY + id);

        log.info("更新活动状态成功: {}, status: {}", id, status);
        return Result.success();
    }

    @Override
    public boolean deductStock(Long activityId, Integer count) {
        String stockKey = ACTIVITY_STOCK_KEY + activityId;

        String luaScript =
                "local stock = redis.call('get', KEYS[1]) " +
                        "if not stock then return -1 end " +
                        "local remain = tonumber(stock) " +
                        "if remain >= tonumber(ARGV[1]) then " +
                        "    redis.call('decrby', KEYS[1], ARGV[1]) " +
                        "    return 1 " +
                        "else " +
                        "    return 0 " +
                        "end";

        Long result = redisTemplate.execute(
                (RedisCallback<Long>) (connection) -> connection.eval(
                        luaScript.getBytes(),
                        ReturnType.INTEGER,
                        1,
                        stockKey.getBytes(),
                        count.toString().getBytes()
                )
        );

        if (result == null || result == -1) {
            Activity activity = getById(activityId);
            if (activity == null) {
                return false;
            }
            redisTemplate.opsForValue().set(stockKey, activity.getRemainingStock().toString(), 7, TimeUnit.DAYS);
            return deductStock(activityId, count);
        }

        if (result == 1) {
            baseMapper.deductStock(activityId, count);
        }

        return result == 1;
    }

    @Override
    public boolean restoreStock(Long activityId, Integer count) {
        String stockKey = ACTIVITY_STOCK_KEY + activityId;
        redisTemplate.opsForValue().increment(stockKey, count);
        baseMapper.restoreStock(activityId, count);
        return true;
    }
}