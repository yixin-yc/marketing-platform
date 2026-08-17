package com.xinghan.common.feign;

import lombok.Data;

import java.io.Serializable;

@Data
public class ActivityInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String activityName;
    private String description;
    private Integer activityType;
    private Long couponId;
    private Integer totalStock;
    private Integer remainingStock;
    private Integer userLimit;
    private Integer status;
    private Long tenantId;
}