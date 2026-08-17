-- ============================================
-- 星瀚营销中台 - 建表SQL
-- ============================================

-- 1. 用户服务数据库
CREATE DATABASE IF NOT EXISTS xinghan_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE xinghan_user;

CREATE TABLE IF NOT EXISTS `user` (
                                      id BIGINT AUTO_INCREMENT COMMENT '用户ID',
                                      username VARCHAR(50) COMMENT '用户名',
    password VARCHAR(100) COMMENT '密码',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像',
    user_level INT DEFAULT 0 COMMENT '用户等级',
    total_points INT DEFAULT 0 COMMENT '总积分',
    status INT DEFAULT 1 COMMENT '状态',
    tenant_id BIGINT COMMENT '租户ID',
    last_login_time DATETIME COMMENT '最后登录时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除(0未删除 1已删除)',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    PRIMARY KEY (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 活动服务数据库
CREATE DATABASE IF NOT EXISTS xinghan_activity DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE xinghan_activity;

CREATE TABLE IF NOT EXISTS activity (
                                        id BIGINT AUTO_INCREMENT COMMENT '活动ID',
                                        activity_name VARCHAR(100) COMMENT '活动名称',
    description VARCHAR(500) COMMENT '活动描述',
    activity_type INT COMMENT '活动类型',
    coupon_id BIGINT COMMENT '关联优惠券ID',
    total_stock INT COMMENT '总库存',
    remaining_stock INT COMMENT '剩余库存',
    user_limit INT COMMENT '每人限领数量',
    status INT DEFAULT 1 COMMENT '活动状态',
    tenant_id BIGINT COMMENT '租户ID',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    PRIMARY KEY (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- 3. 优惠券服务数据库
CREATE DATABASE IF NOT EXISTS xinghan_coupon DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE xinghan_coupon;

CREATE TABLE IF NOT EXISTS coupon (
                                      id BIGINT AUTO_INCREMENT COMMENT '优惠券ID',
                                      coupon_name VARCHAR(100) COMMENT '优惠券名称',
    coupon_code VARCHAR(50) COMMENT '优惠券编码',
    coupon_type INT COMMENT '优惠券类型(1满减券 2折扣券)',
    discount_amount DECIMAL(10,2) COMMENT '优惠金额',
    min_amount DECIMAL(10,2) COMMENT '最低消费金额',
    discount_rate DECIMAL(3,2) COMMENT '折扣率',
    total_stock INT COMMENT '总库存',
    remaining_stock INT COMMENT '剩余库存',
    status INT DEFAULT 1 COMMENT '状态',
    activity_id BIGINT COMMENT '关联活动ID',
    tenant_id BIGINT COMMENT '租户ID',
    valid_start DATETIME COMMENT '有效期开始时间',
    valid_end DATETIME COMMENT '有效期结束时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除(0未删除 1已删除)',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    PRIMARY KEY (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

CREATE TABLE IF NOT EXISTS user_coupon (
                                           id BIGINT AUTO_INCREMENT COMMENT '主键ID',
                                           user_id BIGINT COMMENT '用户ID',
                                           coupon_id BIGINT COMMENT '优惠券ID',
                                           coupon_code VARCHAR(50) COMMENT '优惠券编码',
    status INT DEFAULT 0 COMMENT '状态(0未使用 1已使用 2已过期)',
    order_id BIGINT COMMENT '关联订单ID',
    tenant_id BIGINT COMMENT '租户ID',
    received_time DATETIME COMMENT '领取时间',
    used_time DATETIME COMMENT '使用时间',
    expire_time DATETIME COMMENT '过期时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除(0未删除 1已删除)',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    PRIMARY KEY (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- 4. 积分服务数据库
CREATE DATABASE IF NOT EXISTS xinghan_point DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE xinghan_point;

CREATE TABLE IF NOT EXISTS point_record (
                                            id BIGINT AUTO_INCREMENT COMMENT '主键ID',
                                            user_id BIGINT COMMENT '用户ID',
                                            points INT COMMENT '变动积分',
                                            before_points INT COMMENT '变动前积分',
                                            after_points INT COMMENT '变动后积分',
                                            point_type VARCHAR(20) COMMENT '积分类型',
    business_type VARCHAR(50) COMMENT '业务类型',
    description VARCHAR(255) COMMENT '描述',
    business_id BIGINT COMMENT '业务ID',
    tenant_id BIGINT COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    PRIMARY KEY (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';