-- 创建数据库
CREATE DATABASE IF NOT EXISTS baggage_pricing CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE baggage_pricing;

-- 创建行李价格规则表
CREATE TABLE IF NOT EXISTS baggage_pricing_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    rule_type VARCHAR(50) NOT NULL COMMENT '规则类型：WEIGHT(重量), SIZE(尺寸), PIECE(件数)',
    base_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '基础价格',
    unit_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单位价格',
    is_active TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    description TEXT COMMENT '规则描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '行李价格规则表';

-- 创建重量区间价格表
CREATE TABLE IF NOT EXISTS weight_range_prices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_id BIGINT NOT NULL COMMENT '关联的规则ID',
    min_weight DECIMAL(8,2) NOT NULL COMMENT '最小重量(kg)',
    max_weight DECIMAL(8,2) NOT NULL COMMENT '最大重量(kg)',
    price DECIMAL(10,2) NOT NULL COMMENT '该区间的费用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (rule_id) REFERENCES baggage_pricing_rules(id) ON DELETE CASCADE
) COMMENT '重量区间价格表';

-- 创建尺寸区间价格表
CREATE TABLE IF NOT EXISTS size_range_prices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_id BIGINT NOT NULL COMMENT '关联的规则ID',
    min_size DECIMAL(8,2) NOT NULL COMMENT '最小尺寸(cm³)',
    max_size DECIMAL(8,2) NOT NULL COMMENT '最大尺寸(cm³)',
    price DECIMAL(10,2) NOT NULL COMMENT '该区间的费用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (rule_id) REFERENCES baggage_pricing_rules(id) ON DELETE CASCADE
) COMMENT '尺寸区间价格表';

-- 创建特殊物品附加费表
CREATE TABLE IF NOT EXISTS special_item_fees (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    item_type VARCHAR(50) NOT NULL COMMENT '物品类型：FRAGILE(易碎品), OVERSIZE(超大件), LIQUID(液体), ELECTRONIC(电子产品)',
    additional_fee DECIMAL(10,2) NOT NULL COMMENT '附加费用',
    description TEXT COMMENT '描述',
    is_active TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '特殊物品附加费表';

-- 创建路线差异化定价表
CREATE TABLE IF NOT EXISTS route_pricing (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    origin VARCHAR(100) NOT NULL COMMENT '起始地',
    destination VARCHAR(100) NOT NULL COMMENT '目的地',
    base_rule_id BIGINT NOT NULL COMMENT '基础规则ID',
    price_multiplier DECIMAL(5,2) NOT NULL DEFAULT 1.00 COMMENT '价格倍数',
    is_active TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (base_rule_id) REFERENCES baggage_pricing_rules(id) ON DELETE CASCADE
) COMMENT '路线差异化定价表';

-- 创建行李价格计算记录表
CREATE TABLE IF NOT EXISTS baggage_price_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    baggage_weight DECIMAL(8,2) COMMENT '行李重量(kg)',
    baggage_length DECIMAL(8,2) COMMENT '行李长度(cm)',
    baggage_width DECIMAL(8,2) COMMENT '行李宽度(cm)',
    baggage_height DECIMAL(8,2) COMMENT '行李高度(cm)',
    calculated_price DECIMAL(10,2) NOT NULL COMMENT '计算后的价格',
    applied_rule_id BIGINT COMMENT '应用的规则ID',
    special_item_type VARCHAR(50) COMMENT '特殊物品类型',
    route_id BIGINT COMMENT '路线ID',
    calculation_details TEXT COMMENT '计算详情(JSON格式)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (applied_rule_id) REFERENCES baggage_pricing_rules(id) ON DELETE SET NULL,
    FOREIGN KEY (route_id) REFERENCES route_pricing(id) ON DELETE SET NULL
) COMMENT '行李价格计算记录表';

-- 插入示例数据

-- 插入基础重量计费规则
INSERT INTO baggage_pricing_rules (rule_name, rule_type, base_price, unit_price, description) VALUES
('基础重量计费', 'WEIGHT', 10.00, 5.00, '基础重量计费规则：基础费用10元，每公斤5元'),
('超重附加费', 'WEIGHT', 0.00, 10.00, '超重附加费：超过20公斤部分每公斤10元');

-- 插入重量区间价格
INSERT INTO weight_range_prices (rule_id, min_weight, max_weight, price) VALUES
(1, 0.00, 5.00, 15.00),
(1, 5.01, 10.00, 25.00),
(1, 10.01, 15.00, 35.00),
(1, 15.01, 20.00, 45.00);

-- 插入特殊物品附加费
INSERT INTO special_item_fees (item_type, additional_fee, description) VALUES
('FRAGILE', 20.00, '易碎品附加费'),
('OVERSIZE', 30.00, '超大件附加费'),
('LIQUID', 25.00, '液体附加费'),
('ELECTRONIC', 15.00, '电子产品附加费');

-- 插入路线定价
INSERT INTO route_pricing (origin, destination, base_rule_id, price_multiplier) VALUES
('北京', '上海', 1, 1.2),
('北京', '广州', 1, 1.5),
('上海', '深圳', 1, 1.3);