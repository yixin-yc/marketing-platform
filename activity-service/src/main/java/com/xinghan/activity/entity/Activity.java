package com.xinghan.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.xinghan.common.validation.ValidationGroups;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

@Data
@TableName("activity")
public class Activity {

    @NotNull(groups = {ValidationGroups.Update.class, ValidationGroups.Delete.class},
            message = "活动ID不能为空")
    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(groups = {ValidationGroups.Create.class, ValidationGroups.Update.class},
            message = "活动名称不能为空")
    private String activityName;

    private String description;

    @NotNull(groups = {ValidationGroups.Create.class}, message = "活动类型不能为空")
    private Integer activityType;

    private Long couponId;

    @Positive(groups = {ValidationGroups.Create.class}, message = "总库存必须大于0")
    private Integer totalStock;

    private Integer remainingStock;

    @Positive(groups = {ValidationGroups.Create.class}, message = "每人限领数量必须大于0")
    private Integer userLimit;

    private Integer status;

    private Long tenantId;

    @NotNull(groups = {ValidationGroups.Create.class}, message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(groups = {ValidationGroups.Create.class}, message = "结束时间不能为空")
    private LocalDateTime endTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}