# 数据库设置指南 - 行李计价系统重构

## 概述

本文档指导如何为行李计价系统重构项目设置数据库环境。

## 前置条件

选择以下任一方式:

### 选项 1: 本地 MySQL 安装 (推荐)
- MySQL 8.0+ 服务器运行中
- 具有数据库管理权限的用户(如 root)

### 选项 2: Docker MySQL (备选)
- Docker 已安装并运行
- 可以使用以下命令快速启动 MySQL 容器

```bash
docker run --name mysql-baggage-pricing \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=baggage_pricing \
  -p 3306:3306 \
  -d mysql:8.0
```

## 数据库迁移步骤

### 步骤 1: 创建数据库

```sql
CREATE DATABASE IF NOT EXISTS baggage_pricing
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

### 步骤 2: 执行表结构迁移

**位置**: `spring-boot-baggage-pricing/src/main/resources/db/migration/V1__create_baggage_pricing_tables.sql`

**内容概述**:
- 删除旧表(如果存在)
- 创建新表:
  - `baggage_pricing_rule` (主表)
  - `baggage_limit` (统一限制表,合并件数和重量)
- 创建外键约束和索引

**执行方式**:

```bash
# 方法 1: 从项目根目录使用 mysql 命令行
cd /Users/marty-mac-book/Documents/myWorkForClaudeCode/supportBusinessPolicyWeb
mysql -u root -p baggage_pricing < spring-boot-baggage-pricing/src/main/resources/db/migration/V1__create_baggage_pricing_tables.sql

# 方法 2: 使用 MySQL Workbench
# 打开 V1__create_baggage_pricing_tables.sql 文件并执行

# 方法 3: 使用 Spring Boot 应用自动执行(见下文)
```

### 步骤 3: 插入示例测试数据

**位置**: `spring-boot-baggage-pricing/src/main/resources/db/migration/V2__seed_sample_data.sql`

**内容概述**:
- 插入 6 条示例规则
- 插入 18 条限制数据(件数和重量)

**执行方式**:

```bash
# 从项目根目录执行
cd /Users/marty-mac-book/Documents/myWorkForClaudeCode/supportBusinessPolicyWeb
mysql -u root -p baggage_pricing < spring-boot-baggage-pricing/src/main/resources/db/migration/V2__seed_sample_data.sql
```

### 步骤 4: 验证迁移成功

执行以下 SQL 查询验证:

```sql
USE baggage_pricing;

-- 检查表是否创建
SHOW TABLES;

-- 应该看到:
-- - baggage_pricing_rule
-- - baggage_limit

-- 检查数据
SELECT COUNT(*) FROM baggage_pricing_rule;  -- 应该返回 6
SELECT COUNT(*) FROM baggage_limit;         -- 应该返回 18

-- 检查外键约束
SELECT
    CONSTRAINT_NAME,
    TABLE_NAME,
    REFERENCED_TABLE_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'baggage_pricing'
  AND REFERENCED_TABLE_NAME IS NOT NULL;

-- 应该看到: fk_baggage_limit_rule

-- 查看完整数据
SELECT
    r.id,
    r.route,
    r.cabin_class,
    r.base_price,
    COUNT(l.id) as limit_count
FROM baggage_pricing_rule r
LEFT JOIN baggage_limit l ON r.id = l.rule_id
GROUP BY r.id;
```

## 使用 Spring Boot 自动执行迁移(可选)

如果不想手动执行 SQL,可以配置 Spring Boot 自动执行迁移脚本。

### 方法 1: 使用 Spring Boot 内置支持

在 `application.properties` 中添加:

```properties
# 开发环境下自动执行 SQL 脚本
spring.sql.init.mode=always
spring.sql.init.schema-locations=classpath:db/migration/V1__create_baggage_pricing_tables.sql
spring.sql.init.data-locations=classpath:db/migration/V2__seed_sample_data.sql
```

⚠️ **注意**: 这种方式每次启动都会执行,可能导致数据重复。仅建议在开发初期使用。

### 方法 2: 使用 Flyway (推荐,但需要添加依赖)

1. 在 `pom.xml` 中添加 Flyway 依赖:

```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>
```

2. 在 `application.properties` 中配置:

```properties
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
spring.flyway.locations=classpath:db/migration
```

3. 启动 Spring Boot 应用,Flyway 会自动执行迁移

## 配置验证

### 检查 application.properties

确保以下配置正确:

```properties
# 数据库连接配置
spring.datasource.url=jdbc:mysql://localhost:3306/baggage_pricing?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root  # 请根据实际情况修改
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# MyBatis-Plus 配置
mybatis-plus.mapper-locations=classpath*:mapper/**/*.xml
mybatis-plus.type-aliases-package=com.baggage.pricing.entity
mybatis-plus.configuration.map-underscore-to-camel-case=true
mybatis-plus.global-config.db-config.id-type=auto
```

### 测试数据库连接

启动 Spring Boot 应用并检查日志:

```bash
cd spring-boot-baggage-pricing
mvn spring-boot:run
```

成功日志应包含:
- `HikariPool-1 - Starting...`
- `HikariPool-1 - Start completed.`
- `Started BaggagePricingApplication in X seconds`

## 新表结构说明

### baggage_pricing_rule (主表)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键,自增 |
| route | VARCHAR(50) | 航线(如: PEK-SHA) |
| cabin_class | VARCHAR(20) | 舱位(经济舱/商务舱/头等舱) |
| base_price | DECIMAL(10,2) | 基础价格 |
| currency | VARCHAR(3) | 货币代码(CNY/USD等) |
| effective_date | DATE | 生效日期 |
| expiry_date | DATE | 失效日期(NULL表示永久) |
| description | TEXT | 规则描述 |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

### baggage_limit (统一限制表)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键,自增 |
| rule_id | BIGINT | 外键,关联规则表 |
| limit_type | VARCHAR(10) | 限制类型(PIECE/WEIGHT) |
| limit_value | DECIMAL(10,2) | 限制值(件数或重量kg) |
| charge_amount | DECIMAL(10,2) | 收费金额 |
| is_free | BOOLEAN | 是否免费 |
| excess_charge_per_kg | DECIMAL(10,2) | 超重单价(仅WEIGHT类型) |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

**设计特点**:
- 通过 `limit_type` 字段区分件数限制(PIECE)和重量限制(WEIGHT)
- 简化设计,避免过度拆分表
- 支持级联删除 (ON DELETE CASCADE)

## 示例数据说明

迁移脚本包含 6 条示例规则:

1. **PEK-SHA 经济舱**: 1件免费,2件收费100元; 23kg免费,超重10元/kg
2. **PEK-SHA 商务舱**: 2-3件免费; 32kg免费
3. **PEK-SHA 头等舱**: 3件免费; 40kg免费
4. **BJS-NYC 经济舱**: 1件免费,2件收费50美元; 23kg免费,超重5美元/kg
5. **BJS-NYC 商务舱**: 3件免费; 32kg免费
6. **SHA-CAN 经济舱**: 1件免费,2件收费80元; 20kg免费,超重12元/kg

## 常见问题

### Q1: 数据库连接失败

**错误**: `Communications link failure`

**解决**:
1. 确认 MySQL 服务正在运行
2. 检查端口 3306 是否可访问
3. 验证用户名和密码是否正确
4. 检查防火墙设置

### Q2: 字符编码问题

**错误**: 中文显示为乱码

**解决**:
1. 确认数据库字符集为 `utf8mb4`
2. 确认连接字符串包含 `characterEncoding=UTF-8`
3. 重新执行迁移脚本

### Q3: 外键约束失败

**错误**: `Cannot add foreign key constraint`

**解决**:
1. 确保按顺序执行脚本(先 V1, 后 V2)
2. 检查主表是否已创建
3. 验证外键字段类型是否匹配

## 下一步

数据库设置完成后,继续执行:
1. Phase 1: Spring Boot 后端环境验证 (T005-T008)
2. Phase 2: 实现 MyBatis-Plus 实体和 Mapper (T011-T015)
3. Phase 3: 实现完整的 MVP 功能

## 参考资料

- 详细迁移脚本: `spring-boot-baggage-pricing/src/main/resources/db/migration/README.md`
- 实施任务清单: `specs/002-baggage-pricing-refactor/tasks.md`
- 技术规范: `specs/002-baggage-pricing-refactor/spec.md`
