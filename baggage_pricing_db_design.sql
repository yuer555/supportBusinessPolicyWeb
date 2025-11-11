-- 行李价格管理系统数据库设计

-- 1. 行李价格规则表
CREATE TABLE baggage_pricing_rules (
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

-- 2. 重量区间价格表
CREATE TABLE weight_range_prices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_id BIGINT NOT NULL COMMENT '关联的规则ID',
    min_weight DECIMAL(8,2) NOT NULL COMMENT '最小重量(kg)',
    max_weight DECIMAL(8,2) NOT NULL COMMENT '最大重量(kg)',
    price DECIMAL(10,2) NOT NULL COMMENT '该区间的费用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (rule_id) REFERENCES baggage_pricing_rules(id) ON DELETE CASCADE
) COMMENT '重量区间价格表';

-- 3. 尺寸区间价格表
CREATE TABLE size_range_prices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_id BIGINT NOT NULL COMMENT '关联的规则ID',
    min_size DECIMAL(8,2) NOT NULL COMMENT '最小尺寸(cm³)',
    max_size DECIMAL(8,2) NOT NULL COMMENT '最大尺寸(cm³)',
    price DECIMAL(10,2) NOT NULL COMMENT '该区间的费用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (rule_id) REFERENCES baggage_pricing_rules(id) ON DELETE CASCADE
) COMMENT '尺寸区间价格表';

-- 4. 特殊物品附加费表
CREATE TABLE special_item_fees (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    item_type VARCHAR(50) NOT NULL COMMENT '物品类型：FRAGILE(易碎品), OVERSIZE(超大件), LIQUID(液体), ELECTRONIC(电子产品)',
    additional_fee DECIMAL(10,2) NOT NULL COMMENT '附加费用',
    description TEXT COMMENT '描述',
    is_active TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '特殊物品附加费表';

-- 5. 路线差异化定价表
CREATE TABLE route_pricing (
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

-- 6. 行李价格计算记录表
CREATE TABLE baggage_price_records (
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