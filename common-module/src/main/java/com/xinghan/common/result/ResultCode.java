package com.xinghan.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    BUSINESS_ERROR(1000, "业务异常"),
    COUPON_STOCK_EMPTY(1001, "优惠券库存不足"),
    COUPON_ALREADY_RECEIVED(1002, "已领取该优惠券"),
    ACTIVITY_NOT_STARTED(1003, "活动未开始"),
    ACTIVITY_ENDED(1004, "活动已结束"),
    USER_NOT_EXIST(1005, "用户不存在"),
    INSUFFICIENT_POINTS(1006, "积分不足");

    private final Integer code;
    private final String message;
}