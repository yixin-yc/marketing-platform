package com.xinghan.common.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinghan.common.annotation.OperationLog;
import com.xinghan.common.context.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final ObjectMapper objectMapper;

    @Around("@annotation(com.xinghan.common.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog operationLog = method.getAnnotation(OperationLog.class);

        Object[] args = joinPoint.getArgs();
        String params = objectMapper.writeValueAsString(args);
        Long userId = UserContextHolder.getUserId();
        Long tenantId = UserContextHolder.getTenantId();

        long startTime = System.currentTimeMillis();
        Object result = null;
        try {
            result = joinPoint.proceed();
            log.info("操作日志: module={}, operation={}, description={}, userId={}, tenantId={}, params={}, cost={}ms",
                    operationLog.module(), operationLog.operation(), operationLog.description(),
                    userId, tenantId, params, System.currentTimeMillis() - startTime);
        } catch (Exception e) {
            log.error("操作日志异常: module={}, operation={}, userId={}, tenantId={}, params={}, error={}",
                    operationLog.module(), operationLog.operation(), userId, tenantId, params, e.getMessage(), e);
            throw e;
        }
        return result;
    }
}