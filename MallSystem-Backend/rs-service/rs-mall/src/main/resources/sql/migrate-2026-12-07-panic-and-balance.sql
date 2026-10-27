-- ============================================================
-- ClodRail 抢购系统改造 —— 增量迁移脚本
-- 执行时间：2026-12-07
-- 目标库：rs_mall
-- 说明：
--   1. 商品表 item 增加抢购字段
--   2. 新增用户余额账户表 user_balance
--   3. 新增余额明细表 balance_detail
--   4. 商城订单表 mall_order 增加支付方式字段
-- ============================================================

USE rs_mall;

-- 1. 商品表增加抢购字段
ALTER TABLE item
    ADD COLUMN is_panic         tinyint(1) default 0 null comment '是否抢购商品：0-否，1-是' AFTER status,
    ADD COLUMN panic_start_time datetime                 null comment '抢购开始时间（秒杀模式倒计时终点）' AFTER is_panic;

CREATE INDEX idx_is_panic ON item (is_panic);

-- 2. 用户余额账户表
CREATE TABLE IF NOT EXISTS user_balance
(
    id             bigint auto_increment comment '主键'
        primary key,
    user_id        bigint           not null comment '用户ID',
    balance        bigint default 0 not null comment '当前余额（分）',
    total_recharge bigint default 0 not null comment '累计充值（分）',
    total_spend    bigint default 0 not null comment '累计消费（分）',
    create_by      bigint           null comment '创建人',
    create_time    datetime         null comment '创建时间',
    update_by      bigint           null comment '更新人',
    update_time    datetime         null comment '更新时间',
    constraint uk_user_balance_user unique (user_id)
) comment '用户余额表' charset = utf8mb3;

-- 3. 余额明细表
CREATE TABLE IF NOT EXISTS balance_detail
(
    id            bigint auto_increment comment '主键'
        primary key,
    user_id       bigint        not null comment '用户ID',
    type          tinyint       not null comment '类型：1-充值，2-消费，3-退款，4-管理员调整',
    amount        bigint        not null comment '变动金额（分），正数增加、负数减少',
    balance_after bigint        null comment '变动后余额（分）',
    comment       varchar(100)  null comment '说明',
    order_no      varchar(50)   null comment '关联订单号',
    create_by     bigint        null comment '创建人',
    create_time   datetime      null comment '创建时间',
    update_by     bigint        null comment '更新人',
    update_time   datetime      null comment '更新时间'
) comment '余额明细表' charset = utf8mb3;

CREATE INDEX idx_balance_detail_user ON balance_detail (user_id, create_time);

-- 4. 商城订单表增加支付方式
ALTER TABLE mall_order
    ADD COLUMN pay_type tinyint default 1 null comment '支付方式：1-余额（模拟支付）' AFTER total_points;
