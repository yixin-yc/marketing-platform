package com.xinghan.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinghan.common.result.Result;
import com.xinghan.user.entity.User;
import com.xinghan.user.model.LoginRequest;
import com.xinghan.user.model.RegisterRequest;
import com.xinghan.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<String> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "查询用户信息")
    public Result<User> getUserInfo(@PathVariable @NotNull Long userId) {
        return userService.getUserInfo(userId);
    }

    @GetMapping("/info")
    @Operation(summary = "查询用户信息（Feign调用）")
    public Result<User> getUserInfoForFeign(@RequestParam Long userId) {
        return userService.getUserInfo(userId);
    }

    @PostMapping("/list")
    @Operation(summary = "分页查询用户列表")
    public Result<IPage<User>> listUsers(@RequestBody Map<String, Object> params) {
        Integer current = params.get("current") != null ? Integer.valueOf(params.get("current").toString()) : 1;
        Integer size = params.get("size") != null ? Integer.valueOf(params.get("size").toString()) : 10;
        Page<User> page = new Page<>(current, size);
        return userService.listUsers(page);
    }

    @PutMapping("/status")
    @Operation(summary = "禁用/启用用户")
    public Result<Void> updateUserStatus(@RequestParam Long userId, @RequestParam Integer status) {
        return userService.updateUserStatus(userId, status);
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户信息")
    public Result<Void> updateUser(@Valid @RequestBody User user) {
        return userService.updateUser(user);
    }

    @PostMapping("/points/add")
    @Operation(summary = "增加积分")
    public Result<Void> addPoints(@RequestParam Long userId, @RequestParam Integer points) {
        return userService.addPoints(userId, points);
    }

    @PostMapping("/points/deduct")
    @Operation(summary = "扣减积分")
    public Result<Void> deductPoints(@RequestParam Long userId, @RequestParam Integer points) {
        return userService.deductPoints(userId, points);
    }
}