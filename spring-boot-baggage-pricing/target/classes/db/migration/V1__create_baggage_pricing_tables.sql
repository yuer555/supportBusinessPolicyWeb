-- ========================================
-- 行李计价系统重构 - 数据库表结构
-- Feature: 002-baggage-pricing-refactor
-- Date: 2025-11-12
-- ========================================

-- 删除旧表(如果存在)
DROP TABLE IF EXISTS baggage_limit;
DROP TABLE IF EXISTS baggage_pricing_rule;
DROP TABLE IF EXISTS baggage_piece_limit;
DROP TABLE IF EXISTS baggage_weight_limit;
DROP TABLE IF EXISTS weight_range_prices;
DROP TABLE IF EXISTS size_range_prices;
DROP TABLE IF EXISTS special_item_fees;
DROP TABLE IF EXISTS route_pricing;
DROP TABLE IF EXISTS baggage_price_records;
DROP TABLE IF EXISTS baggage_pricing_rules;

-- ========================================
-- 1. 主表: baggage_pricing_rule
-- ========================================
CREATE TABLE baggage_pricing_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '规则ID',
    route VARCHAR(50) NOT NULL COMMENT '航线 (如: PEK-SHA, BJS-NYC)',
    cabin_class VARCHAR(20) NOT NULL COMMENT '舱位 (如: 经济舱, 商务舱, 头等舱)',
    base_price DECIMAL(10,2) NOT NULL COMMENT '基础价格',
    currency VARCHAR(3) NOT NULL DEFAULT 'CNY' COMMENT '货币代码 (ISO 4217)',
    effective_date DATE NOT NULL COMMENT '生效日期',
    expiry_date DATE NULL COMMENT '失效日期 (NULL表示永久有效)',
    description TEXT NULL COMMENT '规则描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_route (route),
    INDEX idx_cabin_class (cabin_class),
    INDEX idx_effective_date (effective_date),
    INDEX idx_route_cabin_date (route, cabin_class, effective_date) COMMENT '组合查询索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='行李计价规则主表';

-- ========================================
-- 2. 统一限制表: baggage_limit (简化设计)
-- 合并件数限制和重量限制为一张表,通过 limit_type 字段区分
-- ========================================
CREATE TABLE baggage_limit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '限制ID',
    rule_id BIGINT NOT NULL COMMENT '规则ID (外键)',
    limit_type VARCHAR(10) NOT NULL COMMENT '限制类型: PIECE(件数) 或 WEIGHT(重量)',
    limit_value DECIMAL(10,2) NOT NULL COMMENT '限制值: PIECE类型表示件数, WEIGHT类型表示重量(kg)',
    charge_amount DECIMAL(10,2) NOT NULL COMMENT '收费金额',
    is_free BOOLEAN DEFAULT FALSE COMMENT '是否免费',
    excess_charge_per_kg DECIMAL(10,2) NULL COMMENT '超重单价(每kg), 仅WEIGHT类型使用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    CONSTRAINT fk_baggage_limit_rule
        FOREIGN KEY (rule_id) REFERENCES baggage_pricing_rule(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    INDEX idx_rule_id (rule_id),
    INDEX idx_limit_type (limit_type),
    INDEX idx_rule_type (rule_id, limit_type) COMMENT '规则和类型组合查询'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='行李限制表(统一件数和重量)';

-- ========================================
-- 3. 添加表注释和约束说明
-- ========================================
-- baggage_limit.limit_type 取值说明:
-- - 'PIECE': 件数限制, limit_value 表示件数 (如: 1, 2, 3)
-- - 'WEIGHT': 重量限制, limit_value 表示重量上限(kg) (如: 23.00, 32.00)
--
-- 设计优势:
-- 1. 简化表结构,避免过度设计
-- 2. 一个规则可以同时有多个 PIECE 和 WEIGHT 限制
-- 3. 级联删除保证数据完整性
-- 4. 外键约束防止孤立数据
