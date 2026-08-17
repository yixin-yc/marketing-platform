package com.xinghan.point.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinghan.common.result.Result;
import com.xinghan.point.entity.PointRecord;
import com.xinghan.common.message.CouponReceiveMessage;

public interface PointService {

    Result<Void> addPoints(Long userId, Integer points, String businessType, Long businessId);

    Result<Void> deductPoints(Long userId, Integer points, String businessType, Long businessId);

    Result<Page<PointRecord>> getPointRecords(Long userId, String pointType, Page<PointRecord> page);

    void handleCouponReceive(CouponReceiveMessage message);
}