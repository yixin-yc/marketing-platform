package com.xinghan.coupon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinghan.common.context.UserContextHolder;
import com.xinghan.common.feign.UserFeignClient;
import com.xinghan.common.feign.UserInfo;
import com.xinghan.common.result.Result;
import com.xinghan.common.result.ResultCode;
import com.xinghan.coupon.entity.Coupon;
import com.xinghan.coupon.entity.UserCoupon;
import com.xinghan.coupon.mapper.CouponMapper;
import com.xinghan.coupon.mapper.UserCouponMapper;
import com.xinghan.coupon.producer.CouponMessageProducer;
import com.xinghan.coupon.service.CouponService;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    private static final String COUPON_STOCK_KEY = "coupon:stock:";
    private static final String COUPON_RECEIVE_LOCK_KEY = "coupon:lock:";
    private static final String COUPON_USER_RECEIVED_KEY = "coupon:user:";

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private CouponMessageProducer couponMessageProducer;

    @Autowired
    private UserFeignClient userFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> generateCoupon(Coupon coupon) {
        Long tenantId = UserContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.error("租户信息不存在");
        }

        coupon.setCouponCode(generateCouponCode());
        coupon.setTenantId(tenantId);
        coupon.setStatus(0);
        coupon.setRemainingStock(coupon.getTotalStock());
        save(coupon);

        redisTemplate.opsForValue().set(
                COUPON_STOCK_KEY + coupon.getId(),
                coupon.getTotalStock().toString(),
                30, TimeUnit.DAYS
        );

        log.info("生成优惠券成功: {}", coupon.getId());
        return Result.success();
    }

    @Override
    @GlobalTransactional(name = "receive-coupon", rollbackFor = Exception.class)
    public Result<Void> receiveCoupon(Long couponId, Long userId) {
        Coupon coupon = getById(couponId);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }

        if (coupon.getStatus() != 1) {
            return Result.error("优惠券未开始或已结束");
        }

        if (LocalDateTime.now().isBefore(coupon.getValidStart()) ||
                LocalDateTime.now().isAfter(coupon.getValidEnd())) {
            return Result.error("优惠券不在有效期内");
        }

        String lockKey = COUPON_RECEIVE_LOCK_KEY + couponId + ":" + userId;
        Boolean lock = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(lock)) {
            return Result.error("请求过于频繁，请稍后重试");
        }

        try {
            String userReceivedKey = COUPON_USER_RECEIVED_KEY + couponId + ":" + userId;
            if (redisTemplate.hasKey(userReceivedKey)) {
                return Result.error(ResultCode.COUPON_ALREADY_RECEIVED.getCode(),
                        ResultCode.COUPON_ALREADY_RECEIVED.getMessage());
            }

            boolean stockResult = deductCouponStock(couponId, 1);
            if (!stockResult) {
                return Result.error(ResultCode.COUPON_STOCK_EMPTY.getCode(),
                        ResultCode.COUPON_STOCK_EMPTY.getMessage());
            }

            UserCoupon userCoupon = new UserCoupon();
            userCoupon.setUserId(userId);
            userCoupon.setCouponId(couponId);
            userCoupon.setCouponCode(generateCouponCode());
            userCoupon.setStatus(0);
            userCoupon.setTenantId(coupon.getTenantId());
            userCoupon.setReceivedTime(LocalDateTime.now());
            userCoupon.setExpireTime(coupon.getValidEnd());

            userCouponMapper.insert(userCoupon);

            redisTemplate.opsForValue().set(userReceivedKey, "1", 7, TimeUnit.DAYS);

            // 计算并发送积分奖励消息
            Integer rewardPoints = calculateRewardPoints(userId);
            couponMessageProducer.sendCouponReceiveMessage(
                    userId,
                    couponId,
                    userCoupon.getId(),
                    rewardPoints,
                    coupon.getTenantId()
            );

            log.info("用户领取优惠券成功: userId={}, couponId={}, userCouponId={}",
                    userId, couponId, userCoupon.getId());
            return Result.success();

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> useCoupon(Long userCouponId, Long orderId) {
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null) {
            return Result.error("用户优惠券不存在");
        }

        if (userCoupon.getStatus() != 0) {
            return Result.error("优惠券已使用或已过期");
        }

        if (LocalDateTime.now().isAfter(userCoupon.getExpireTime())) {
            return Result.error("优惠券已过期");
        }

        userCoupon.setStatus(1);
        userCoupon.setUsedTime(LocalDateTime.now());
        userCoupon.setOrderId(orderId);
        userCouponMapper.updateById(userCoupon);

        log.info("用户核销优惠券成功: userCouponId={}, orderId={}", userCouponId, orderId);
        return Result.success();
    }

    @Override
    public Result<Page<UserCoupon>> getUserCoupons(Long userId, Integer status, Page<UserCoupon> page) {
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId);
        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        wrapper.orderByDesc(UserCoupon::getCreateTime);

        Page<UserCoupon> result = userCouponMapper.selectPage(page, wrapper);
        return Result.success(result);
    }

    @Override
    public Result<IPage<Coupon>> listCoupons(Page<Coupon> page) {
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Coupon::getCreateTime);
        IPage<Coupon> result = page(page, wrapper);
        return Result.success(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateCouponStatus(Long id, Integer status) {
        Coupon coupon = getById(id);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        coupon.setStatus(status);
        updateById(coupon);
        log.info("更新优惠券状态成功: id={}, status={}", id, status);
        return Result.success();
    }

    @Override
    public boolean deductCouponStock(Long couponId, Integer count) {
        String stockKey = COUPON_STOCK_KEY + couponId;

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

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(luaScript);
        redisScript.setResultType(Long.class);

        long result = stringRedisTemplate.execute(redisScript, List.of(stockKey), count);

        if (result == -1) {
            Coupon coupon = getById(couponId);
            if (coupon == null) {
                return false;
            }
            stringRedisTemplate.opsForValue().set(stockKey, coupon.getRemainingStock().toString(), 30, TimeUnit.DAYS);
            return deductCouponStock(couponId, count);
        }

        if (result == 1) {
            couponMapper.deductStock(couponId, count);
        }

        return result == 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean restoreCouponStock(Long couponId, Integer count) {
        String stockKey = COUPON_STOCK_KEY + couponId;
        redisTemplate.opsForValue().increment(stockKey, count);
        couponMapper.restoreStock(couponId, count);
        return true;
    }

    @Override
    public Coupon getById(Long id) {
        return super.getById(id);
    }

    private String generateCouponCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private Integer calculateRewardPoints(Long userId) {
        try {
            Result<UserInfo> userInfoResult = userFeignClient.getUserInfo(userId);
            if (userInfoResult.getData() == null) {
                return 10;
            }

            UserInfo userInfo = userInfoResult.getData();
            Integer basePoints = 10;
            Integer levelBonus = switch (userInfo.getUserLevel()) {
                case 1 -> 0;
                case 2 -> 5;
                case 3 -> 10;
                case 4 -> 20;
                default -> 0;
            };

            return basePoints + levelBonus;
        } catch (Exception e) {
            log.error("计算奖励积分失败: {}", e.getMessage());
            return 10;
        }
    }
}