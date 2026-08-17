package com.xinghan.common.message;

import lombok.Data;

import java.io.Serializable;

@Data
public class CouponReceiveMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private Long couponId;
    private Long userCouponId;
    private Integer rewardPoints;
    private Long tenantId;
    private Long timestamp;
}
