package com.xinghan.common.feign;

import com.xinghan.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "activity-service", path = "/api/activity")
public interface ActivityFeignClient {

    @GetMapping("/{id}")
    Result<ActivityInfo> getActivity(@RequestParam("id") Long id);

    @PostMapping("/deductStock")
    Result<Boolean> deductStock(@RequestParam("activityId") Long activityId,
                                @RequestParam("count") Integer count);
}