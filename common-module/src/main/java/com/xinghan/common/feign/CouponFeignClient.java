package com.xinghan.common.feign;

import com.xinghan.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "coupon-service", path = "/api/coupon")
public interface CouponFeignClient {

    @PostMapping("/receive")
    Result<Void> receiveCoupon(@RequestParam("couponId") Long couponId,
                               @RequestParam("userId") Long userId);

    @PostMapping("/use")
    Result<Void> useCoupon(@RequestParam("userCouponId") Long userCouponId,
                           @RequestParam("orderId") Long orderId);
}