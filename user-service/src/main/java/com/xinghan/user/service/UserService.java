package com.xinghan.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinghan.common.result.Result;
import com.xinghan.user.entity.User;
import com.xinghan.user.model.LoginRequest;
import com.xinghan.user.model.RegisterRequest;

public interface UserService {

    Result<Void> register(RegisterRequest request);

    Result<String> login(LoginRequest request);

    Result<User> getUserInfo(Long userId);

    Result<Void> updateUser(User user);

    Result<Void> addPoints(Long userId, Integer points);

    Result<Void> deductPoints(Long userId, Integer points);

    Integer checkUserLevel(Long userId);

    Result<IPage<User>> listUsers(Page<User> page);

    Result<Void> updateUserStatus(Long userId, Integer status);
}