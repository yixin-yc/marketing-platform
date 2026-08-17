package com.xinghan.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinghan.activity.entity.Activity;
import com.xinghan.activity.service.ActivityService;
import com.xinghan.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Validated
@RestController
@RequestMapping("/api/activity")
@Tag(name = "活动管理")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @PostMapping("/create")
    @Operation(summary = "创建活动")
    public Result<Void> createActivity(@Valid @RequestBody Activity activity) {
        return activityService.createActivity(activity);
    }

    @PutMapping("/update")
    @Operation(summary = "修改活动")
    public Result<Void> updateActivity(@Valid @RequestBody Activity activity) {
        return activityService.updateActivity(activity);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询活动详情")
    public Result<Activity> getActivity(@PathVariable @NotNull Long id) {
        return activityService.getActivity(id);
    }

    @PostMapping("/list")
    @Operation(summary = "分页查询活动列表")
    public Result<Page<Activity>> listActivities(@RequestBody Page<Activity> page,
                                                  @RequestBody(required = false) Activity activity) {
        return activityService.listActivities(page, activity);
    }

    @PutMapping("/status")
    @Operation(summary = "更新活动状态")
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        return activityService.updateStatus(id, status);
    }

    @PostMapping("/deductStock")
    @Operation(summary = "扣减活动库存")
    public Result<Boolean> deductStock(@RequestParam Long activityId, @RequestParam Integer count) {
        boolean result = activityService.deductStock(activityId, count);
        return Result.success(result);
    }
}