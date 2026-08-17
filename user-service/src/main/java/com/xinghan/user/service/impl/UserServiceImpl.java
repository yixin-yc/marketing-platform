package com.xinghan.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinghan.common.exception.BusinessException;
import com.xinghan.common.result.Result;
import com.xinghan.common.result.ResultCode;
import com.xinghan.common.utils.JwtUtils;
import com.xinghan.user.entity.User;
import com.xinghan.user.mapper.UserMapper;
import com.xinghan.user.model.LoginRequest;
import com.xinghan.user.model.RegisterRequest;
import com.xinghan.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final String USER_CACHE_KEY = "user:cache:";
    private static final String LOGIN_TOKEN_KEY = "user:token:";

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> register(RegisterRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User existUser = getOne(wrapper);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, request.getPhone());
        existUser = getOne(wrapper);
        if (existUser != null) {
            return Result.error("手机号已注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(DigestUtils.md5DigestAsHex(request.getPassword().getBytes(StandardCharsets.UTF_8)));
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setUserLevel(1);
        user.setTotalPoints(0);
        user.setStatus(1);
        user.setTenantId(request.getTenantId());

        save(user);

        log.info("用户注册成功: username={}, userId={}", user.getUsername(), user.getId());
        return Result.success();
    }

    @Override
    public Result<String> login(LoginRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = getOne(wrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (user.getStatus() == 0) {
            return Result.error("用户已被禁用");
        }

        String encryptedPassword = DigestUtils.md5DigestAsHex(request.getPassword().getBytes(StandardCharsets.UTF_8));
        if (!encryptedPassword.equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getTenantId());

        String tokenKey = LOGIN_TOKEN_KEY + user.getId();
        redisTemplate.opsForValue().set(tokenKey, token, 24, TimeUnit.HOURS);

        log.info("用户登录成功: username={}, userId={}", user.getUsername(), user.getId());
        return Result.success(token);
    }

    @Override
    public Result<User> getUserInfo(Long userId) {
        User user = null;
        try {
            String cacheKey = USER_CACHE_KEY + userId;
            user = (User) redisTemplate.opsForValue().get(cacheKey);
            if (user != null) {
                user.setPassword(null);
                return Result.success(user);
            }
        } catch (Exception e) {
            log.warn("Redis缓存读取失败，降级到数据库查询: {}", e.getMessage());
        }

        user = getById(userId);
        if (user == null) {
            return Result.error(ResultCode.USER_NOT_EXIST.getCode(),
                    ResultCode.USER_NOT_EXIST.getMessage());
        }

        try {
            String cacheKey = USER_CACHE_KEY + userId;
            redisTemplate.opsForValue().set(cacheKey, user, 1, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Redis缓存写入失败: {}", e.getMessage());
        }

        user.setPassword(null);
        return Result.success(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateUser(User user) {
        User existUser = getById(user.getId());
        if (existUser == null) {
            return Result.error("用户不存在");
        }

        updateById(user);
        redisTemplate.delete(USER_CACHE_KEY + user.getId());

        log.info("用户信息更新成功: userId={}", user.getId());
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> addPoints(Long userId, Integer points) {
        User user = getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        user.setTotalPoints(user.getTotalPoints() + points);
        updateById(user);
        redisTemplate.delete(USER_CACHE_KEY + userId);

        log.info("增加积分成功: userId={}, points={}", userId, points);
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deductPoints(Long userId, Integer points) {
        User user = getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (user.getTotalPoints() < points) {
            return Result.error(ResultCode.INSUFFICIENT_POINTS.getCode(),
                    ResultCode.INSUFFICIENT_POINTS.getMessage());
        }

        user.setTotalPoints(user.getTotalPoints() - points);
        updateById(user);
        redisTemplate.delete(USER_CACHE_KEY + userId);

        log.info("扣减积分成功: userId={}, points={}", userId, points);
        return Result.success();
    }

    @Override
    public Integer checkUserLevel(Long userId) {
        User user = getById(userId);
        if (user == null) {
            return null;
        }
        return user.getUserLevel();
    }

    @Override
    public Result<IPage<User>> listUsers(Page<User> page) {
        IPage<User> result = page(page);
        // 清除密码字段
        result.getRecords().forEach(user -> user.setPassword(null));
        return Result.success(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateUserStatus(Long userId, Integer status) {
        User user = getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setStatus(status);
        updateById(user);
        redisTemplate.delete(USER_CACHE_KEY + userId);
        log.info("用户状态更新: userId={}, status={}", userId, status);
        return Result.success();
    }
}