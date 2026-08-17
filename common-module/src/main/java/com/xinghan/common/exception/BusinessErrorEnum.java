package com.xinghan.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BusinessErrorEnum {

    SYSTEM_ERROR(500, "系统异常"),
    PARAM_ERROR(400, "参数错误"),

    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已禁用"),
    PASSWORD_ERROR(1003, "密码错误"),
    USER_EXISTS(1004, "用户已存在"),

    COUPON_NOT_FOUND(2001, "优惠券不存在"),
    COUPON_STOCK_EMPTY(2002, "优惠券库存不足"),
    COUPON_ALREADY_RECEIVED(2003, "已领取该优惠券"),
    COUPON_EXPIRED(2004, "优惠券已过期"),
    COUPON_USED(2005, "优惠券已使用"),

    ACTIVITY_NOT_FOUND(3001, "活动不存在"),
    ACTIVITY_NOT_STARTED(3002, "活动未开始"),
    ACTIVITY_ENDED(3003, "活动已结束"),
    ACTIVITY_STOCK_EMPTY(3004, "活动库存不足"),

    POINT_INSUFFICIENT(4001, "积分不足"),

    RATE_LIMIT(5001, "请求过于频繁"),

    TRANSACTION_ERROR(6001, "分布式事务异常");

    private final Integer code;
    private final String message;
}