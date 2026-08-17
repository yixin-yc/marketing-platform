package com.xinghan.coupon.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinghan.common.result.Result;
import com.xinghan.coupon.entity.Coupon;
import com.xinghan.coupon.entity.UserCoupon;
import jakarta.validation.constraints.NotNull;

public interface CouponService {

    Result<Void> generateCoupon(Coupon coupon);

    Result<Void> receiveCoupon(Long couponId, Long userId);

    Result<Void> useCoupon(Long userCouponId, Long orderId);

    Result<Page<UserCoupon>> getUserCoupons(Long userId, Integer status, Page<UserCoupon> page);

    Result<IPage<Coupon>> listCoupons(Page<Coupon> page);

    Result<Void> updateCouponStatus(Long id, Integer status);

    boolean deductCouponStock(Long couponId, Integer count);

    boolean restoreCouponStock(Long couponId, Integer count);

    Coupon getById(@NotNull Long id);
}