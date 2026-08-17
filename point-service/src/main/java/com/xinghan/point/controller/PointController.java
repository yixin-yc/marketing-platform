package com.xinghan.point.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinghan.common.result.Result;
import com.xinghan.point.entity.PointRecord;
import com.xinghan.point.service.PointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/point")
@Tag(name = "积分管理")
public class PointController {

    @Autowired
    private PointService pointService;

    @PostMapping("/add")
    @Operation(summary = "增加积分")
    public Result<Void> addPoints(@RequestParam Long userId,
                                   @RequestParam Integer points,
                                   @RequestParam String businessType,
                                   @RequestParam(required = false) Long businessId) {
        return pointService.addPoints(userId, points, businessType, businessId);
    }

    @PostMapping("/deduct")
    @Operation(summary = "扣减积分")
    public Result<Void> deductPoints(@RequestParam Long userId,
                                      @RequestParam Integer points,
                                      @RequestParam String businessType,
                                      @RequestParam(required = false) Long businessId) {
        return pointService.deductPoints(userId, points, businessType, businessId);
    }

    @GetMapping("/records/{userId}")
    @Operation(summary = "查询积分流水")
    public Result<Page<PointRecord>> getPointRecords(@PathVariable Long userId,
                                                      @RequestParam(required = false) String pointType,
                                                      @RequestBody Page<PointRecord> page) {
        return pointService.getPointRecords(userId, pointType, page);
    }
}