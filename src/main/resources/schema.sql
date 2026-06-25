-- rushcoupon 数据库初始化脚本
CREATE DATABASE IF NOT EXISTS rushcoupon DEFAULT CHARACTER SET utf8mb4;

USE rushcoupon;

-- 优惠券表
CREATE TABLE IF NOT EXISTS coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '优惠券名称（面额）',
    total_stock INT NOT NULL DEFAULT 0 COMMENT '总库存',
    remain_stock INT NOT NULL DEFAULT 0 COMMENT '剩余库存',
    start_time DATETIME NOT NULL COMMENT '秒杀开始时间',
    end_time DATETIME NOT NULL COMMENT '秒杀结束时间',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-未支付 1-已支付 2-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    expire_time DATETIME NOT NULL COMMENT '订单过期时间（15分钟）',
    pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
    UNIQUE KEY uk_user_coupon (user_id, coupon_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 测试数据
INSERT INTO coupon (name, total_stock, remain_stock, start_time, end_time, status) VALUES
('5', 100, 100, '2025-01-01 00:00:00', '2030-12-31 23:59:59', 1),
('10', 50, 50, '2025-01-01 00:00:00', '2030-12-31 23:59:59', 1),
('20', 30, 30, '2025-01-01 00:00:00', '2030-12-31 23:59:59', 1);
