package com.xinghan.common.feign;

import com.xinghan.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service", path = "/api/user")
public interface UserFeignClient {

    @GetMapping("/info")
    Result<UserInfo> getUserInfo(@RequestParam("userId") Long userId);

    @PostMapping("/points/add")
    Result<Void> addPoints(@RequestParam("userId") Long userId,
                           @RequestParam("points") Integer points);

    @PostMapping("/points/deduct")
    Result<Void> deductPoints(@RequestParam("userId") Long userId,
                              @RequestParam("points") Integer points);
}