package com.xinghan.common.context;

import lombok.Data;

@Data
public class UserContext {
    private Long userId;
    private String username;
    private Long tenantId;
    private String userType;
}