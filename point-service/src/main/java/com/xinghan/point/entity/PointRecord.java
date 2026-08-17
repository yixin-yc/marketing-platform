package com.xinghan.point.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("point_record")
public class PointRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Integer points;
    private Integer beforePoints;
    private Integer afterPoints;
    private String pointType;
    private String businessType;
    private String description;
    private Long businessId;
    private Long tenantId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}