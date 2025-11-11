# 行李价格管理系统

基于Spring Boot的行李价格管理系统，支持按重量、尺寸、件数等多种方式计算行李费用。

## 功能特性

1. **多维度计费**
   - 按重量计费
   - 按尺寸计费
   - 按件数计费
   - 阶梯价格设置

2. **特殊物品附加费**
   - 易碎品附加费
   - 超大件附加费
   - 液体附加费
   - 电子产品附加费

3. **路线差异化定价**
   - 不同路线不同价格倍数
   - 灵活的路线配置

4. **价格规则管理**
   - 价格规则的增删改查
   - 规则启用/禁用
   - 详细的规则配置

## 技术栈

- **后端框架**: Spring Boot 3.1
- **数据库**: MySQL 8.0
- **ORM**: Spring Data JPA
- **构建工具**: Maven
- **Java版本**: Java 17

## 数据库设计

系统包含以下核心表：

1. `baggage_pricing_rules` - 行李价格规则表
2. `weight_range_prices` - 重量区间价格表
3. `size_range_prices` - 尺寸区间价格表
4. `special_item_fees` - 特殊物品附加费表
5. `route_pricing` - 路线差异化定价表
6. `baggage_price_records` - 行李价格计算记录表

## API接口

### 价格计算
```
GET /api/baggage-pricing/calculate
```
参数：
- `weight`: 重量(kg)
- `length`: 长度(cm)
- `width`: 宽度(cm)
- `height`: 高度(cm)
- `specialItemType`: 特殊物品类型
- `origin`: 起始地
- `destination`: 目的地

### 规则管理
```
GET /api/baggage-pricing/rules - 获取所有有效规则
GET /api/baggage-pricing/rules/{id} - 根据ID获取规则
POST /api/baggage-pricing/rules - 创建新规则
PUT /api/baggage-pricing/rules/{id} - 更新规则
DELETE /api/baggage-pricing/rules/{id} - 删除规则
```

### 特殊物品费用
```
GET /api/baggage-pricing/special-fees/{itemType} - 获取特殊物品附加费
```

### 路线定价
```
GET /api/baggage-pricing/routes - 获取路线价格倍数
```

## 配置说明

在 `application.properties` 中配置数据库连接：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/baggage_pricing
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## 部署运行

1. 创建MySQL数据库：
```sql
CREATE DATABASE baggage_pricing CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改 `application.properties` 中的数据库配置

3. 构建项目：
```bash
mvn clean package
```

4. 运行应用：
```bash
java -jar target/pricing-0.0.1-SNAPSHOT.jar
```

应用将启动在 `http://localhost:8080`