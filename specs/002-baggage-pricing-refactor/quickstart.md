# Quickstart: 行李计价系统重构

**Feature**: 002-baggage-pricing-refactor
**Date**: 2025-11-12
**Purpose**: 开发环境设置和快速开始指南

---

## 前提条件

确保已安装以下工具:

- **Node.js**: v20.19.0+ 或 v22.12.0+ ([安装指南](https://nodejs.org/))
- **npm**: 9.0.0+ (通常随 Node.js 一起安装)
- **Java**: JDK 11+ (推荐 JDK 17) ([安装指南](https://adoptium.net/))
- **Maven**: 3.8.0+ ([安装指南](https://maven.apache.org/install.html))
- **MySQL**: 8.0+ ([安装指南](https://dev.mysql.com/downloads/mysql/))
- **Git**: 2.0+ ([安装指南](https://git-scm.com/downloads))

验证安装:
```bash
node --version   # 应显示 v20.19.0+ 或 v22.12.0+
npm --version    # 应显示 9.0.0+
java --version   # 应显示 11+ 或 17+
mvn --version    # 应显示 3.8.0+
mysql --version  # 应显示 8.0+
```

---

## 项目结构

```
supportBusinessPolicyWeb/           # 本项目 (Vue + Node.js)
├── client/                         # Vue 3 前端
├── server/                         # Node.js 中间层
└── specs/002-baggage-pricing-refactor/  # 功能规范

[外部项目]
spring-boot-baggage-pricing/        # Spring Boot 后端 (需要单独克隆/创建)
```

---

## 第一步: 设置数据库

### 1. 启动 MySQL 服务

```bash
# macOS (Homebrew)
brew services start mysql

# Linux (systemd)
sudo systemctl start mysql

# Windows
# 使用 MySQL Workbench 或服务管理器启动
```

### 2. 创建数据库

```bash
mysql -u root -p
```

```sql
-- 创建数据库
CREATE DATABASE baggage_pricing CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户 (可选,推荐)
CREATE USER 'baggage_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON baggage_pricing.* TO 'baggage_user'@'localhost';
FLUSH PRIVILEGES;

-- 退出 MySQL
EXIT;
```

### 3. 验证连接

```bash
mysql -u baggage_user -p baggage_pricing
```

---

## 第二步: 设置 Spring Boot 后端

### 1. 克隆或创建 Spring Boot 项目

**如果项目已存在**:
```bash
# 克隆现有项目
git clone <spring-boot-baggage-pricing-repo-url>
cd spring-boot-baggage-pricing
```

**如果需要创建新项目**:
```bash
# 使用 Spring Initializr 创建项目
curl https://start.spring.io/starter.zip \
  -d dependencies=web,data-jpa,mysql,validation,flyway \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=2.7.18 \
  -d baseDir=spring-boot-baggage-pricing \
  -d groupId=com.example \
  -d artifactId=baggage-pricing \
  -d name=baggage-pricing \
  -d description="Baggage Pricing System" \
  -d packageName=com.example.baggagepricing \
  -d javaVersion=17 \
  -o spring-boot-baggage-pricing.zip

unzip spring-boot-baggage-pricing.zip
cd spring-boot-baggage-pricing
```

### 2. 配置 application.properties

编辑 `src/main/resources/application.properties`:

```properties
# 服务器配置
server.port=8080

# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/baggage_pricing?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=baggage_user
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA 配置
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

# Flyway 配置
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true

# 日志配置
logging.level.com.example.baggagepricing=DEBUG
logging.level.org.springframework.web=DEBUG
```

### 3. 创建 Flyway 迁移脚本

创建目录: `src/main/resources/db/migration/`

复制 `specs/002-baggage-pricing-refactor/data-model.md` 中的 SQL 脚本到:
- `V1__create_baggage_pricing_tables.sql`
- `V2__seed_sample_data.sql` (可选)

### 4. 实现 JPA 实体

根据 `data-model.md` 创建:
- `src/main/java/com/example/baggagepricing/entity/BaggagePricingRule.java`
- `src/main/java/com/example/baggagepricing/entity/BaggagePieceLimit.java`
- `src/main/java/com/example/baggagepricing/entity/BaggageWeightLimit.java`

### 5. 创建 Repository 接口

```java
// src/main/java/com/example/baggagepricing/repository/BaggagePricingRuleRepository.java
package com.example.baggagepricing.repository;

import com.example.baggagepricing.entity.BaggagePricingRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BaggagePricingRuleRepository extends JpaRepository<BaggagePricingRule, Long> {
    Page<BaggagePricingRule> findByRouteAndCabinClass(String route, String cabinClass, Pageable pageable);
}
```

### 6. 创建 Service 层

```java
// src/main/java/com/example/baggagepricing/service/BaggagePricingService.java
package com.example.baggagepricing.service;

import com.example.baggagepricing.entity.BaggagePricingRule;
import com.example.baggagepricing.repository.BaggagePricingRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;

@Service
@Transactional
public class BaggagePricingService {

    @Autowired
    private BaggagePricingRuleRepository repository;

    public Page<BaggagePricingRule> getAllRules(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public BaggagePricingRule getRuleById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("规则不存在: " + id));
    }

    public BaggagePricingRule createRule(BaggagePricingRule rule) {
        // 建立双向关联
        rule.getPieceLimits().forEach(limit -> limit.setRule(rule));
        rule.getWeightLimits().forEach(limit -> limit.setRule(rule));
        return repository.save(rule);
    }

    public BaggagePricingRule updateRule(Long id, BaggagePricingRule updatedRule) {
        BaggagePricingRule existingRule = getRuleById(id);

        // 更新字段
        existingRule.setRoute(updatedRule.getRoute());
        existingRule.setCabinClass(updatedRule.getCabinClass());
        existingRule.setBasePrice(updatedRule.getBasePrice());
        existingRule.setCurrency(updatedRule.getCurrency());
        existingRule.setEffectiveDate(updatedRule.getEffectiveDate());
        existingRule.setExpiryDate(updatedRule.getExpiryDate());
        existingRule.setDescription(updatedRule.getDescription());

        // 更新关联数据
        existingRule.getPieceLimits().clear();
        updatedRule.getPieceLimits().forEach(existingRule::addPieceLimit);

        existingRule.getWeightLimits().clear();
        updatedRule.getWeightLimits().forEach(existingRule::addWeightLimit);

        return repository.save(existingRule);
    }

    public void deleteRule(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("规则不存在: " + id);
        }
        repository.deleteById(id);
    }
}
```

### 7. 创建 Controller

参考 `contracts/openapi.yaml` 和 `contracts/README.md` 实现 REST API。

### 8. 启动 Spring Boot 服务

```bash
# 在 spring-boot-baggage-pricing 目录下
mvn clean install
mvn spring-boot:run

# 或使用 JAR 文件
mvn clean package
java -jar target/baggage-pricing-0.0.1-SNAPSHOT.jar
```

验证服务运行:
```bash
curl http://localhost:8080/api/baggage-pricing/rules
```

---

## 第三步: 设置 Node.js 中间层

### 1. 切换到项目根目录

```bash
cd /path/to/supportBusinessPolicyWeb
```

### 2. 安装依赖

```bash
# 安装根目录依赖
npm install

# 安装服务端依赖
cd server
npm install
cd ..
```

### 3. 配置环境变量

创建 `server/.env`:

```bash
# server/.env
PORT=3000
SPRING_BOOT_URL=http://localhost:8080
```

### 4. 创建代理路由

创建 `server/src/routes/baggagePricing.ts`,参考 `contracts/README.md` 中的实现。

### 5. 挂载路由

编辑 `server/src/index.ts`:

```typescript
import express from 'express';
import cors from 'cors';
import baggagePricingRoutes from './routes/baggagePricing';

const app = express();
const port = process.env.PORT || 3000;

// 中间件
app.use(cors());
app.use(express.json());

// 路由
app.use('/api/baggage-pricing', baggagePricingRoutes);

// 健康检查
app.get('/api/health', (req, res) => {
  res.json({ status: 'ok', timestamp: new Date().toISOString() });
});

app.listen(port, () => {
  console.log(`Server running on http://localhost:${port}`);
});

export default app;
```

### 6. 启动中间层服务

```bash
# 在项目根目录
npm run dev:server

# 或单独在 server 目录
cd server
npm run dev
```

验证服务运行:
```bash
curl http://localhost:3000/api/health
curl http://localhost:3000/api/baggage-pricing/rules
```

---

## 第四步: 设置 Vue 前端

### 1. 安装依赖

```bash
# 在项目根目录
cd client
npm install
cd ..
```

### 2. 创建 TypeScript 类型定义

创建 `client/src/types/baggagePricing.ts`,参考 `data-model.md` 中的 TypeScript 类型。

### 3. 创建 Pinia Store

创建 `client/src/stores/baggagePricing.ts`,参考 `contracts/README.md` 中的实现。

### 4. 创建 Vue 组件

根据 `spec.md` 的用户故事创建:
- `client/src/views/BaggagePricingList.vue` (规则列表页面)
- `client/src/views/BaggagePricingForm.vue` (创建/编辑表单页面)
- `client/src/components/PieceLimitInput.vue` (件数限制输入组件)
- `client/src/components/WeightLimitInput.vue` (重量限制输入组件)

### 5. 配置路由

编辑 `client/src/router/index.ts`:

```typescript
import { createRouter, createWebHistory } from 'vue-router';
import BaggagePricingList from '@/views/BaggagePricingList.vue';
import BaggagePricingForm from '@/views/BaggagePricingForm.vue';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // ... 其他路由
    {
      path: '/baggage-pricing',
      name: 'BaggagePricingList',
      component: BaggagePricingList
    },
    {
      path: '/baggage-pricing/new',
      name: 'BaggagePricingCreate',
      component: BaggagePricingForm
    },
    {
      path: '/baggage-pricing/:id/edit',
      name: 'BaggagePricingEdit',
      component: BaggagePricingForm
    }
  ]
});

export default router;
```

### 6. 启动前端服务

```bash
# 在项目根目录
npm run dev:client

# 或单独在 client 目录
cd client
npm run dev
```

访问: `http://localhost:5173`

---

## 第五步: 同时启动所有服务

### 使用 npm 脚本 (推荐)

在项目根目录:

```bash
# 同时启动前端和中间层
npm run dev
```

**注意**: Spring Boot 后端需要在另一个终端单独启动。

### 使用多个终端

**终端 1**: Spring Boot 后端
```bash
cd spring-boot-baggage-pricing
mvn spring-boot:run
```

**终端 2**: Node.js 中间层
```bash
cd supportBusinessPolicyWeb
npm run dev:server
```

**终端 3**: Vue 前端
```bash
cd supportBusinessPolicyWeb
npm run dev:client
```

---

## 验证完整调用链路

### 1. 检查服务状态

```bash
# Spring Boot 后端
curl http://localhost:8080/api/baggage-pricing/rules

# Node.js 中间层
curl http://localhost:3000/api/health
curl http://localhost:3000/api/baggage-pricing/rules

# Vue 前端
# 访问浏览器: http://localhost:5173
```

### 2. 测试 CRUD 操作

**创建规则** (通过 Node.js 中间层):
```bash
curl -X POST http://localhost:3000/api/baggage-pricing/rules \
  -H "Content-Type: application/json" \
  -d '{
    "route": "PEK-SHA",
    "cabinClass": "经济舱",
    "basePrice": 100.00,
    "currency": "CNY",
    "effectiveDate": "2025-01-01",
    "pieceLimits": [
      { "pieceCount": 1, "chargeAmount": 0.00, "isFree": true }
    ],
    "weightLimits": [
      { "weightLimitKg": 23.00, "chargeAmount": 0.00, "excessChargePerKg": 10.00 }
    ]
  }'
```

**查询规则**:
```bash
curl http://localhost:3000/api/baggage-pricing/rules
```

**更新规则**:
```bash
curl -X PUT http://localhost:3000/api/baggage-pricing/rules/1 \
  -H "Content-Type: application/json" \
  -d '{ ... }'
```

**删除规则**:
```bash
curl -X DELETE http://localhost:3000/api/baggage-pricing/rules/1
```

### 3. 使用浏览器测试前端

1. 访问 `http://localhost:5173/baggage-pricing`
2. 查看规则列表
3. 点击"创建规则"按钮
4. 填写表单并提交
5. 验证规则出现在列表中
6. 编辑和删除规则

---

## 常见问题排查

### Spring Boot 启动失败

**问题**: 数据库连接失败
```
com.mysql.cj.jdbc.exceptions.CommunicationsException: Communications link failure
```

**解决**:
- 检查 MySQL 服务是否运行: `mysql -u root -p`
- 检查 `application.properties` 中的数据库配置
- 验证用户名和密码是否正确

---

### Flyway 迁移失败

**问题**: 表已存在或迁移脚本错误
```
org.flywaydb.core.api.FlywayException: Found non-empty schema
```

**解决**:
```sql
-- 清空数据库 (谨慎!)
DROP DATABASE baggage_pricing;
CREATE DATABASE baggage_pricing CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 或者重置 Flyway 历史
DELETE FROM flyway_schema_history;
```

---

### Node.js 中间层连接 Spring Boot 失败

**问题**: 502 Bad Gateway 或超时
```
Error: connect ECONNREFUSED 127.0.0.1:8080
```

**解决**:
- 确认 Spring Boot 服务正在运行: `curl http://localhost:8080/api/baggage-pricing/rules`
- 检查 `server/.env` 中的 `SPRING_BOOT_URL`
- 检查防火墙设置

---

### Vue 前端 CORS 错误

**问题**: CORS policy 阻止请求
```
Access to XMLHttpRequest has been blocked by CORS policy
```

**解决**:
- 确认 Node.js 中间层已启用 CORS: `app.use(cors())`
- 检查 Spring Boot 的 CORS 配置 (如果直接访问)
- 使用浏览器开发者工具检查请求头

---

### 端口已被占用

**问题**: 端口冲突
```
Error: listen EADDRINUSE: address already in use :::3000
```

**解决**:
```bash
# macOS/Linux - 查找并杀死占用端口的进程
lsof -ti:3000 | xargs kill -9
lsof -ti:5173 | xargs kill -9
lsof -ti:8080 | xargs kill -9

# Windows (PowerShell)
Get-Process -Id (Get-NetTCPConnection -LocalPort 3000).OwningProcess | Stop-Process
```

---

## 下一步

1. **阅读规范文档**:
   - `spec.md`: 功能规格说明
   - `data-model.md`: 数据模型设计
   - `contracts/openapi.yaml`: API 契约
   - `research.md`: 技术决策

2. **开始实施**:
   - 运行 `/speckit.tasks` 生成详细的任务清单
   - 按照任务清单逐步实现功能

3. **编写测试** (可选):
   - Spring Boot: JUnit 5 单元测试和集成测试
   - Node.js: Jest + Supertest 集成测试
   - Vue: Vitest 组件测试

4. **集成测试**:
   - 验证完整的前端 → 中间层 → 后端调用链路
   - 测试所有 CRUD 操作
   - 验证错误处理

---

## 参考资源

- **Spring Boot 文档**: https://spring.io/projects/spring-boot
- **Vue 3 文档**: https://vuejs.org/
- **Element Plus 文档**: https://element-plus.org/
- **Express 文档**: https://expressjs.com/
- **Flyway 文档**: https://flywaydb.org/documentation/

---

**快速开始完成!** 🎉

如有问题,请参考各个规范文档或联系开发团队。
