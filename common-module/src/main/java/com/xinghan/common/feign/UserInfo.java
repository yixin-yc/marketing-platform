package com.xinghan.common.feign;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String username;
    private String phone;
    private String email;
    private Integer userLevel;
    private Integer totalPoints;
    private Long tenantId;
}