# 数据库迁移指南

## 概述

本目录包含行李计价系统重构的数据库迁移脚本。

## ⚠️ 重要: 字符集配置

### 问题说明

如果遇到中文乱码问题,通常是由于 MySQL 客户端连接时字符集不匹配导致。数据在数据库中实际是正确的 UTF-8 编码,但客户端读取时使用了错误的字符集。

### 解决方案

#### 方案 1: Spring Boot 连接配置 (已配置)

`application.properties` 已包含正确的字符集配置:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/baggage_pricing?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.hikari.connection-init-sql=SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci
```

**重启 Spring Boot 应用生效**

#### 方案 2: MySQL 命令行指定字符集

```bash
# 使用正确的字符集连接
mysql -u root -proot baggage_pricing --default-character-set=utf8mb4

# 查询数据验证
SELECT id, route, cabin_class, description FROM baggage_pricing_rule LIMIT 3;
```

#### 方案 3: Docker 容器执行

```bash
docker exec mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 -e "SELECT * FROM baggage_pricing_rule LIMIT 3;"
```

### 验证字符集

```sql
-- 查看数据库字符集
SHOW CREATE DATABASE baggage_pricing;

-- 查看表字符集
SHOW CREATE TABLE baggage_pricing_rule;

-- 查看当前连接字符集
SHOW VARIABLES LIKE 'character_set%';
```

**正确的配置应该是**:
- `character_set_client`: utf8mb4
- `character_set_connection`: utf8mb4
- `character_set_results`: utf8mb4
- `character_set_database`: utf8mb4

## 迁移脚本

- `V1__create_baggage_pricing_tables.sql` - 创建新表结构(简化设计)
- `V2__seed_sample_data.sql` - 插入示例测试数据

## 手动执行迁移

### 方法 1: 使用 MySQL 命令行

```bash
# 连接到 MySQL
mysql -u root -p

# 创建数据库(如果不存在)
CREATE DATABASE IF NOT EXISTS baggage_pricing CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 使用数据库
USE baggage_pricing;

# 执行迁移脚本
source /path/to/spring-boot-baggage-pricing/src/main/resources/db/migration/V1__create_baggage_pricing_tables.sql;
source /path/to/spring-boot-baggage-pricing/src/main/resources/db/migration/V2__seed_sample_data.sql;
```

### 方法 2: 使用 MySQL Workbench

1. 打开 MySQL Workbench
2. 连接到数据库服务器
3. 创建数据库 `baggage_pricing` (如果不存在)
4. 打开 `V1__create_baggage_pricing_tables.sql`
5. 执行脚本 (点击 ⚡ 图标或按 Ctrl+Shift+Enter)
6. 打开 `V2__seed_sample_data.sql`
7. 执行脚本

### 方法 3: 从项目根目录执行

```bash
cd /Users/marty-mac-book/Documents/myWorkForClaudeCode/supportBusinessPolicyWeb

# 执行表结构脚本
mysql -u root -p baggage_pricing < spring-boot-baggage-pricing/src/main/resources/db/migration/V1__create_baggage_pricing_tables.sql

# 执行测试数据脚本
mysql -u root -p baggage_pricing < spring-boot-baggage-pricing/src/main/resources/db/migration/V2__seed_sample_data.sql
```

## 验证迁移成功

执行以下 SQL 查询验证表结构和数据:

```sql
-- 1. 检查表是否创建成功
SHOW TABLES;

-- 2. 检查主表结构
DESCRIBE baggage_pricing_rule;

-- 3. 检查限制表结构
DESCRIBE baggage_limit;

-- 4. 验证外键约束
SELECT
    CONSTRAINT_NAME,
    TABLE_NAME,
    REFERENCED_TABLE_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'baggage_pricing'
  AND REFERENCED_TABLE_NAME IS NOT NULL;

-- 5. 查询测试数据
SELECT COUNT(*) AS rule_count FROM baggage_pricing_rule;
SELECT COUNT(*) AS limit_count FROM baggage_limit;

-- 6. 查询完整数据(带关联)
SELECT
    r.id AS rule_id,
    r.route,
    r.cabin_class,
    r.base_price,
    r.currency,
    l.limit_type,
    l.limit_value,
    l.charge_amount,
    l.is_free,
    l.excess_charge_per_kg
FROM baggage_pricing_rule r
LEFT JOIN baggage_limit l ON r.id = l.rule_id
ORDER BY r.id, l.limit_type, l.limit_value;
```

## 预期结果

成功执行迁移后,应该看到:

- ✅ 2 张表: `baggage_pricing_rule`, `baggage_limit`
- ✅ 6 条规则数据
- ✅ 18 条限制数据 (12个PIECE + 6个WEIGHT)
- ✅ 外键约束 `fk_baggage_limit_rule` 正确配置
- ✅ 级联删除 (ON DELETE CASCADE) 正确配置

## 回滚脚本(可选)

如果需要回滚到旧表结构,请执行:

```sql
-- 删除新表
DROP TABLE IF EXISTS baggage_limit;
DROP TABLE IF EXISTS baggage_pricing_rule;

-- 可选: 恢复旧表结构 (如果有备份)
-- ...
```

## 注意事项

1. **备份现有数据**: 执行迁移前,请备份现有数据库
2. **检查连接配置**: 确保 `application.properties` 中的数据库配置正确
3. **权限检查**: 确保数据库用户有 CREATE, DROP, ALTER 权限
4. **字符集**: 数据库使用 UTF-8 (utf8mb4) 字符集,支持中文和特殊字符
