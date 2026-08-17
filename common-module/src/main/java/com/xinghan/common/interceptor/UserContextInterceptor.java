package com.xinghan.common.interceptor;

import com.xinghan.common.context.UserContext;
import com.xinghan.common.context.UserContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class UserContextInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userId = request.getHeader("X-User-Id");
        String tenantId = request.getHeader("X-Tenant-Id");

        if (userId != null && tenantId != null) {
            UserContext userContext = new UserContext();
            userContext.setUserId(Long.parseLong(userId));
            userContext.setTenantId(Long.parseLong(tenantId));
            UserContextHolder.set(userContext);
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContextHolder.clear();
    }
}