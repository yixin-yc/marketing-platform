package com.xinghan.coupon.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data // 使用Lombok的@Data注解，自动生成getter、setter、toString等方法
@TableName("coupon") // 指定该实体类对应的数据库表名为"coupon"
public class Coupon { // 定义优惠券实体类
    @TableId(type = IdType.AUTO) // 标记为主键，并设置主键生成策略为数据库自增
    private Long id; // 优惠券唯一标识ID

    private String couponName; // 优惠券名称
    private String couponCode; // 优惠券编码或兑换码
    private Integer couponType; // 优惠券类型（如满减券、折扣券等）
    private BigDecimal discountAmount; // 优惠金额（适用于满减券等固定金额优惠）
    private BigDecimal minAmount; // 最低消费金额或使用门槛
    private BigDecimal discountRate; // 折扣率（适用于折扣券等按比例优惠）
    private Integer totalStock; // 优惠券总库存数量
    private Integer remainingStock; // 优惠券剩余库存数量
    private Integer status; // 优惠券状态（如启用、禁用、已过期等）
    private Long activityId; // 关联的营销活动ID
    private Long tenantId; // 租户ID，用于多租户数据隔离

    private LocalDateTime validStart; // 优惠券有效期的开始时间
    private LocalDateTime validEnd; // 优惠券有效期的结束时间

    @TableLogic // MyBatis-Plus逻辑删除注解，标记该字段为逻辑删除字段
    private Integer deleted; // 逻辑删除状态（通常0表示未删除，1表示已删除）

    @TableField(fill = FieldFill.INSERT) // 字段自动填充注解，指定在插入数据时自动填充该字段
    private LocalDateTime createTime; // 数据的创建时间

    @TableField(fill = FieldFill.INSERT_UPDATE) // 字段自动填充注解，指定在插入和更新数据时自动填充该字段
    private LocalDateTime updateTime; // 数据的最后更新时间
}