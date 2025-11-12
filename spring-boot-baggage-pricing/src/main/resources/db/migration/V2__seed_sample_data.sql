-- ========================================
-- 行李计价系统重构 - 示例测试数据
-- Feature: 002-baggage-pricing-refactor
-- Date: 2025-11-12
-- ========================================

-- 清空现有数据(如果有)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE baggage_limit;
TRUNCATE TABLE baggage_pricing_rule;
SET FOREIGN_KEY_CHECKS = 1;

-- ========================================
-- 插入示例规则
-- ========================================
INSERT INTO baggage_pricing_rule (route, cabin_class, base_price, currency, effective_date, expiry_date, description)
VALUES
('PEK-SHA', '经济舱', 100.00, 'CNY', '2025-01-01', NULL, '北京-上海经济舱行李规则'),
('PEK-SHA', '商务舱', 0.00, 'CNY', '2025-01-01', NULL, '北京-上海商务舱行李规则(免费)'),
('PEK-SHA', '头等舱', 0.00, 'CNY', '2025-01-01', NULL, '北京-上海头等舱行李规则(免费)'),
('BJS-NYC', '经济舱', 50.00, 'USD', '2025-01-01', '2025-12-31', '北京-纽约经济舱行李规则'),
('BJS-NYC', '商务舱', 0.00, 'USD', '2025-01-01', NULL, '北京-纽约商务舱行李规则'),
('SHA-CAN', '经济舱', 80.00, 'CNY', '2025-01-01', NULL, '上海-广州经济舱行李规则');

-- ========================================
-- 插入示例限制 - PIECE 类型(件数限制)
-- ========================================
-- PEK-SHA 经济舱 (rule_id=1)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(1, 'PIECE', 1, 0.00, TRUE, NULL),    -- 1件免费
(1, 'PIECE', 2, 100.00, FALSE, NULL);  -- 2件收费100元

-- PEK-SHA 商务舱 (rule_id=2)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(2, 'PIECE', 2, 0.00, TRUE, NULL),    -- 2件免费
(2, 'PIECE', 3, 0.00, TRUE, NULL);    -- 3件也免费

-- PEK-SHA 头等舱 (rule_id=3)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(3, 'PIECE', 3, 0.00, TRUE, NULL);    -- 3件免费

-- BJS-NYC 经济舱 (rule_id=4)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(4, 'PIECE', 1, 0.00, TRUE, NULL),    -- 1件免费
(4, 'PIECE', 2, 50.00, FALSE, NULL);  -- 2件收费50美元

-- BJS-NYC 商务舱 (rule_id=5)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(5, 'PIECE', 3, 0.00, TRUE, NULL);    -- 3件免费

-- SHA-CAN 经济舱 (rule_id=6)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(6, 'PIECE', 1, 0.00, TRUE, NULL),    -- 1件免费
(6, 'PIECE', 2, 80.00, FALSE, NULL);  -- 2件收费80元

-- ========================================
-- 插入示例限制 - WEIGHT 类型(重量限制)
-- ========================================
-- PEK-SHA 经济舱 (rule_id=1)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(1, 'WEIGHT', 23.00, 0.00, FALSE, 10.00),  -- 23kg以内免费,超重每kg 10元
(1, 'WEIGHT', 32.00, 150.00, FALSE, 15.00); -- 23-32kg收费150元,超32kg每kg 15元

-- PEK-SHA 商务舱 (rule_id=2)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(2, 'WEIGHT', 32.00, 0.00, FALSE, 0.00);   -- 32kg免费

-- PEK-SHA 头等舱 (rule_id=3)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(3, 'WEIGHT', 40.00, 0.00, FALSE, 0.00);   -- 40kg免费

-- BJS-NYC 经济舱 (rule_id=4)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(4, 'WEIGHT', 23.00, 0.00, FALSE, 5.00);   -- 23kg免费,超重每kg 5美元

-- BJS-NYC 商务舱 (rule_id=5)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(5, 'WEIGHT', 32.00, 0.00, FALSE, 0.00);   -- 32kg免费

-- SHA-CAN 经济舱 (rule_id=6)
INSERT INTO baggage_limit (rule_id, limit_type, limit_value, charge_amount, is_free, excess_charge_per_kg)
VALUES
(6, 'WEIGHT', 20.00, 0.00, FALSE, 12.00);  -- 20kg免费,超重每kg 12元

-- ========================================
-- 数据验证查询
-- ========================================
-- 查询所有规则及其限制信息
-- SELECT
--     r.id AS rule_id,
--     r.route,
--     r.cabin_class,
--     r.base_price,
--     r.currency,
--     l.limit_type,
--     l.limit_value,
--     l.charge_amount,
--     l.is_free,
--     l.excess_charge_per_kg
-- FROM baggage_pricing_rule r
-- LEFT JOIN baggage_limit l ON r.id = l.rule_id
-- ORDER BY r.id, l.limit_type, l.limit_value;

-- ========================================
-- 测试数据说明
-- ========================================
-- 1. PEK-SHA 经济舱: 1件免费/2件收费, 23kg免费(超重10元/kg)
-- 2. PEK-SHA 商务舱: 2-3件免费, 32kg免费
-- 3. PEK-SHA 头等舱: 3件免费, 40kg免费
-- 4. BJS-NYC 经济舱: 1件免费/2件收费, 23kg免费(超重5美元/kg)
-- 5. BJS-NYC 商务舱: 3件免费, 32kg免费
-- 6. SHA-CAN 经济舱: 1件免费/2件收费, 20kg免费(超重12元/kg)
