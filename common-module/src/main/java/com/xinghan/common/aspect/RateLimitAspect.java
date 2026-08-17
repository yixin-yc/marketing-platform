package com.xinghan.common.aspect;

import com.xinghan.common.annotation.RateLimit;
import com.xinghan.common.exception.BusinessException;
import com.xinghan.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
public class RateLimitAspect {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Around("@annotation(com.xinghan.common.annotation.RateLimit)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);

        String key = "rate_limit:" + rateLimit.key() + ":" + method.getName();
        int limit = rateLimit.limit();
        int window = rateLimit.window();

        Long count = redisTemplate.opsForValue().increment(key);
        if (count == 1) {
            redisTemplate.expire(key, window, TimeUnit.SECONDS);
        }

        if (count > limit) {
            log.warn("接口限流: {}, 当前请求数: {}, 限制: {}", method.getName(), count, limit);
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "请求过于频繁，请稍后重试");
        }

        return joinPoint.proceed();
    }
}