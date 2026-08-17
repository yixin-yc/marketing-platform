package com.xinghan.coupon.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinghan.common.result.Result;
import com.xinghan.coupon.entity.Coupon;
import com.xinghan.coupon.entity.UserCoupon;
import com.xinghan.coupon.service.CouponService;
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
@RequestMapping("/api/coupon")
@Tag(name = "优惠券管理")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @PostMapping("/generate")
    @Operation(summary = "生成优惠券")
    public Result<Void> generateCoupon(@Valid @RequestBody Coupon coupon) {
        return couponService.generateCoupon(coupon);
    }

    @PostMapping("/receive")
    @Operation(summary = "领取优惠券")
    public Result<Void> receiveCoupon(@RequestParam Long couponId, @RequestParam Long userId) {
        return couponService.receiveCoupon(couponId, userId);
    }

    @PostMapping("/use")
    @Operation(summary = "核销优惠券")
    public Result<Void> useCoupon(@RequestParam Long userCouponId, @RequestParam Long orderId) {
        return couponService.useCoupon(userCouponId, orderId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取优惠券详情")
    public Result<Coupon> getCoupon(@PathVariable @NotNull Long id) {
        Coupon coupon = couponService.getById(id);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        return Result.success(coupon);
    }

    @PostMapping("/list")
    @Operation(summary = "分页查询优惠券列表")
    public Result<IPage<Coupon>> listCoupons(@RequestBody Map<String, Object> params) {
        Integer current = params.get("current") != null ? Integer.valueOf(params.get("current").toString()) : 1;
        Integer size = params.get("size") != null ? Integer.valueOf(params.get("size").toString()) : 10;
        Page<Coupon> page = new Page<>(current, size);
        return couponService.listCoupons(page);
    }

    @PutMapping("/status")
    @Operation(summary = "更新优惠券状态")
    public Result<Void> updateCouponStatus(@RequestParam Long id, @RequestParam Integer status) {
        return couponService.updateCouponStatus(id, status);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "查询用户优惠券列表")
    public Result<Page<UserCoupon>> getUserCoupons(@PathVariable Long userId,
                                                    @RequestParam(required = false) Integer status,
                                                    @RequestParam(defaultValue = "1") Integer current,
                                                    @RequestParam(defaultValue = "10") Integer size) {
        Page<UserCoupon> page = new Page<>(current, size);
        return couponService.getUserCoupons(userId, status, page);
    }
}