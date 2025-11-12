# Research: 行李计价系统重构

**Feature**: 002-baggage-pricing-refactor
**Date**: 2025-11-12
**Purpose**: 解决技术上下文中的未明确项,为设计和实现提供技术决策依据

---

## 研究任务概览

从 Technical Context 中识别出以下需要明确的技术决策:

1. Spring Boot 版本选择
2. 数据库选型 (MySQL vs PostgreSQL)
3. 数据库迁移工具 (Flyway vs Liquibase)
4. 中间层测试框架
5. 后端测试框架
6. 集成测试策略
7. 现有数据迁移策略
8. 预期规则数量级

---

## 1. Spring Boot 版本选择

### 决策
**Spring Boot 3.2.x (最新 LTS)** 或 **Spring Boot 2.7.x (如果需要 Java 8 兼容)**

### 理由
- **Spring Boot 3.x**:
  - 需要 Java 17+
  - 支持 Jakarta EE 9+ (javax → jakarta 包名迁移)
  - 原生 GraalVM 支持
  - 最新的 Spring Data JPA 和安全更新
  - 推荐用于新项目

- **Spring Boot 2.7.x**:
  - 支持 Java 8-17
  - 使用传统的 javax 包名
  - 更广泛的第三方库兼容性
  - 适合需要向后兼容的项目

### 推荐
**Spring Boot 2.7.18** (2.7 系列最新版本),理由:
- 平衡了现代特性和兼容性
- 大部分企业环境支持 Java 11/17
- 避免 jakarta 包名迁移带来的额外工作
- 2.7.x 是稳定的 LTS 版本,安全更新持续到 2024 年底

### 考虑的替代方案
- Spring Boot 3.2.x: 需要确认现有环境支持 Java 17+,且所有依赖库已迁移到 jakarta 命名空间
- 如果团队已有 Spring Boot 3.x 经验,建议直接使用 3.2.x

---

## 2. 数据库选型

### 决策
**MySQL 8.0+** (推荐) 或 **PostgreSQL 14+** (备选)

### 理由

**MySQL 优势**:
- 更广泛的企业应用场景
- Spring Data JPA 与 MySQL 集成成熟
- 默认使用 InnoDB 引擎,支持事务和外键约束
- 性能优化工具丰富 (EXPLAIN, slow query log)
- 云服务支持广泛 (AWS RDS, Azure Database)

**PostgreSQL 优势**:
- 更严格的数据完整性和 ACID 支持
- 更强大的 JSON/JSONB 支持 (如果未来需要灵活字段)
- 开源社区活跃,扩展丰富
- 更好的并发控制 (MVCC)

### 推荐
**MySQL 8.0**,理由:
- 行李计价规则是结构化数据,关系型设计足够
- MySQL 在航空业和企业系统中应用广泛
- 性能满足需求 (50 并发用户,1000-10000 条规则)
- 团队可能已有 MySQL 经验和基础设施

### 数据库配置建议
```properties
# application.properties (Spring Boot)
spring.datasource.url=jdbc:mysql://localhost:3306/baggage_pricing?useUnicode=true&characterEncoding=utf8&useSSL=false
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
```

### 性能优化建议
- 为 `route`, `cabin_class`, `effective_date` 创建组合索引
- 为外键字段 `rule_id` 创建索引
- 启用查询缓存 (MySQL Query Cache 或应用层缓存)

---

## 3. 数据库迁移工具

### 决策
**Flyway** (推荐)

### 理由

**Flyway 优势**:
- 简单易用,学习曲线低
- SQL-based 迁移脚本,易于版本控制
- Spring Boot 原生集成,零配置即可使用
- 回滚支持 (通过编写回滚脚本)
- 社区版免费,功能完整

**Liquibase 优势**:
- XML/YAML/JSON 格式,跨数据库兼容性更好
- 内置回滚功能 (自动生成回滚语句)
- 更强大的变更集管理
- 支持条件执行和上下文

### 推荐
**Flyway**,理由:
- 数据库类型单一 (MySQL),不需要跨数据库支持
- SQL 脚本更直观,便于团队协作和审查
- Spring Boot 集成简单,添加依赖即可自动执行
- 对于 3 个表的迁移,Flyway 的简单性更合适

### 使用示例
```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>
```

```sql
-- src/main/resources/db/migration/V1__create_baggage_pricing_tables.sql
CREATE TABLE baggage_pricing_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route VARCHAR(20) NOT NULL,
    cabin_class VARCHAR(20) NOT NULL,
    base_price DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'CNY',
    effective_date DATE NOT NULL,
    expiry_date DATE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_route_cabin (route, cabin_class),
    INDEX idx_effective_date (effective_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 更多表定义...
```

---

## 4. 中间层测试框架 (Node.js)

### 决策
**Jest** (推荐)

### 理由
- 零配置,开箱即用
- TypeScript 支持良好 (通过 ts-jest)
- 内置 mock、spy、断言库
- 快照测试支持
- 覆盖率报告内置
- 社区最活跃,资源丰富

### 推荐
**Jest + Supertest**,理由:
- Jest 处理单元测试和集成测试
- Supertest 用于测试 Express API 端点
- 组合使用是 Node.js 生态的标准实践

### 使用示例
```typescript
// server/tests/routes/baggagePricing.test.ts
import request from 'supertest';
import app from '../../src/index';

describe('Baggage Pricing API', () => {
  it('should proxy GET /api/baggage-pricing/rules to Spring Boot', async () => {
    const response = await request(app)
      .get('/api/baggage-pricing/rules')
      .expect(200);

    expect(Array.isArray(response.body)).toBe(true);
  });

  it('should handle Spring Boot service unavailable', async () => {
    // Mock Spring Boot 不可用
    const response = await request(app)
      .get('/api/baggage-pricing/rules')
      .expect(500);

    expect(response.body.message).toContain('后端服务不可用');
  });
});
```

### 依赖安装
```bash
npm install --save-dev jest ts-jest @types/jest supertest @types/supertest
```

---

## 5. 后端测试框架 (Spring Boot)

### 决策
**JUnit 5 + Spring Boot Test + Mockito**

### 理由
- JUnit 5 是 Java 测试的事实标准
- Spring Boot Test 提供完整的测试支持 (@SpringBootTest, @WebMvcTest)
- Mockito 用于 mock 依赖
- @DataJpaTest 用于数据库层测试
- 集成 H2 内存数据库进行测试隔离

### 推荐
**JUnit 5 + Spring Boot Test + H2 Database**,理由:
- 覆盖单元测试、集成测试、数据库测试
- Spring Boot 默认集成,无需额外配置
- H2 内存数据库快速,适合 CI/CD

### 使用示例
```java
// BaggagePricingServiceTest.java
@SpringBootTest
class BaggagePricingServiceTest {

    @Autowired
    private BaggagePricingService service;

    @Test
    @Transactional
    void testCreateRuleWithLimits() {
        // Given
        BaggagePricingRule rule = new BaggagePricingRule();
        rule.setRoute("PEK-SHA");
        rule.setCabinClass("经济舱");
        rule.setBasePrice(new BigDecimal("100.00"));

        // When
        BaggagePricingRule saved = service.createRule(rule);

        // Then
        assertNotNull(saved.getId());
        assertEquals("PEK-SHA", saved.getRoute());
    }
}

// BaggagePricingControllerTest.java
@WebMvcTest(BaggagePricingController.class)
class BaggagePricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BaggagePricingService service;

    @Test
    void testGetAllRules() throws Exception {
        mockMvc.perform(get("/api/baggage-pricing/rules"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}
```

---

## 6. 集成测试策略

### 决策
**端到端集成测试 + 组件级集成测试**

### 理由
根据 spec.md 中的用户故事,需要验证完整的调用链路:
- Vue 前端 → Node.js 中间层 → Spring Boot 后端 → 数据库

### 推荐策略

#### 1. 端到端 (E2E) 集成测试
- **工具**: 手动测试 + Postman/Newman (可选自动化)
- **范围**: 验证 US1-US5 的完整流程
- **执行**: 在本地开发环境,启动所有服务后执行

**测试流程**:
```bash
# 1. 启动所有服务
npm run dev  # 启动前端和中间层
# 启动 Spring Boot 后端 (在另一个终端)
cd spring-boot-baggage-pricing && ./mvnw spring-boot:run

# 2. 执行集成测试脚本
newman run postman-collection.json -e local-env.json
```

#### 2. 组件级集成测试
- **Node.js 中间层**: 使用 Jest + Supertest,mock Spring Boot 响应
- **Spring Boot 后端**: 使用 @SpringBootTest,测试 Controller → Service → Repository 链路

**Node.js 集成测试示例**:
```typescript
// 测试 Node.js → Spring Boot 代理
describe('Spring Boot Proxy Integration', () => {
  beforeAll(() => {
    // 启动 Mock Spring Boot 服务器
    mockSpringBoot.listen(8080);
  });

  it('should successfully proxy and transform response', async () => {
    const response = await request(app)
      .get('/api/baggage-pricing/rules')
      .expect(200);

    // 验证数据格式转换正确
    expect(response.body[0]).toHaveProperty('id');
    expect(response.body[0]).toHaveProperty('pieceLimits');
  });
});
```

**Spring Boot 集成测试示例**:
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(locations = "classpath:application-test.properties")
class BaggagePricingIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testCreateAndRetrieveRule() {
        // POST: 创建规则
        BaggagePricingRule rule = new BaggagePricingRule(/* ... */);
        ResponseEntity<BaggagePricingRule> createResponse =
            restTemplate.postForEntity("/api/baggage-pricing/rules", rule, BaggagePricingRule.class);
        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());

        // GET: 查询规则
        Long ruleId = createResponse.getBody().getId();
        ResponseEntity<BaggagePricingRule> getResponse =
            restTemplate.getForEntity("/api/baggage-pricing/rules/" + ruleId, BaggagePricingRule.class);
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
    }
}
```

#### 3. 前端集成测试 (可选)
- **工具**: Vitest + Mock Service Worker (MSW)
- **范围**: 测试前端组件与 API 交互
- **优先级**: 低 (可在 MVP 后添加)

### 集成测试清单
- [ ] US1: 查询规则列表 (前端 → Node.js → Spring Boot → DB)
- [ ] US2: 创建规则 (包括关联的件数和重量限制)
- [ ] US3: 更新规则 (验证关联数据正确更新)
- [ ] US4: 删除规则 (验证级联删除)
- [ ] US5: 错误处理 (Spring Boot 不可用时,Node.js 返回友好错误)
- [ ] 数据验证一致性 (前端和后端验证规则对齐)
- [ ] 事务完整性 (创建失败时,主表和关联表都回滚)

---

## 7. 现有数据迁移策略

### 决策
**分阶段迁移 + 回滚计划**

### 理由
根据 spec.md 的 Edge Cases 和 Assumptions,需要安全地从旧表结构迁移到新表结构。

### 推荐迁移策略

#### 阶段 1: 数据库备份
```bash
# 备份现有数据库
mysqldump -u root -p baggage_pricing > backup_$(date +%Y%m%d_%H%M%S).sql
```

#### 阶段 2: 创建新表结构 (不删除旧表)
```sql
-- V1__create_new_baggage_pricing_tables.sql
CREATE TABLE baggage_pricing_rule_new (
    -- 新表结构
);

CREATE TABLE baggage_piece_limit (
    -- 件数限制表
);

CREATE TABLE baggage_weight_limit (
    -- 重量限制表
);
```

#### 阶段 3: 数据迁移脚本
```sql
-- V2__migrate_data_to_new_structure.sql
-- 假设旧表为 old_baggage_pricing (包含 piece_count, weight_limit 字段)

-- 迁移主表数据
INSERT INTO baggage_pricing_rule_new (route, cabin_class, base_price, ...)
SELECT route, cabin_class, base_price, ...
FROM old_baggage_pricing;

-- 迁移件数限制数据 (假设旧表有 piece_count 字段)
INSERT INTO baggage_piece_limit (rule_id, piece_count, charge_amount, ...)
SELECT
    new_rule.id,
    old_rule.piece_count,
    old_rule.piece_charge,
    ...
FROM old_baggage_pricing old_rule
JOIN baggage_pricing_rule_new new_rule
    ON old_rule.route = new_rule.route
    AND old_rule.cabin_class = new_rule.cabin_class;

-- 类似地迁移重量限制数据
```

#### 阶段 4: 验证数据完整性
```sql
-- 验证记录数一致
SELECT COUNT(*) FROM old_baggage_pricing;
SELECT COUNT(*) FROM baggage_pricing_rule_new;

-- 验证关联数据完整
SELECT r.id, COUNT(pl.id) as piece_limits, COUNT(wl.id) as weight_limits
FROM baggage_pricing_rule_new r
LEFT JOIN baggage_piece_limit pl ON r.id = pl.rule_id
LEFT JOIN baggage_weight_limit wl ON r.id = wl.rule_id
GROUP BY r.id;
```

#### 阶段 5: 切换到新表 (重命名)
```sql
-- 重命名旧表为备份
RENAME TABLE old_baggage_pricing TO old_baggage_pricing_backup_20251112;

-- 重命名新表为正式表名
RENAME TABLE baggage_pricing_rule_new TO baggage_pricing_rule;
```

#### 阶段 6: 回滚计划
如果迁移失败或新系统出现问题:
```sql
-- 回滚步骤
RENAME TABLE baggage_pricing_rule TO baggage_pricing_rule_failed;
RENAME TABLE old_baggage_pricing_backup_20251112 TO old_baggage_pricing;

-- 删除部分迁移的数据
DROP TABLE IF EXISTS baggage_piece_limit;
DROP TABLE IF EXISTS baggage_weight_limit;
```

### 迁移检查清单
- [ ] 数据库完整备份
- [ ] 迁移脚本在测试环境验证
- [ ] 数据完整性验证 (记录数、关联关系)
- [ ] 业务逻辑验证 (查询、创建、更新、删除)
- [ ] 性能测试 (查询响应时间 < 200ms)
- [ ] 回滚计划测试
- [ ] 保留旧表至少 30 天,确认无问题后删除

---

## 8. 预期规则数量级

### 决策
**初步规模: 1000-5000 条规则,未来扩展到 10000+ 条**

### 理由
基于航空业行李计价规则的典型场景:

**规模估算**:
- 航线数量: 100-500 条 (国内+国际)
- 舱位类型: 3-5 种 (经济舱、商务舱、头等舱等)
- 季节/时段: 2-4 种 (旺季、淡季、特殊时段)
- 历史版本: 每条规则可能有 2-3 个版本

**计算**: 500 航线 × 4 舱位 × 2 季节 = 4000 条规则

### 性能优化建议

#### 数据库层
- 创建组合索引: `INDEX idx_route_cabin_date (route, cabin_class, effective_date)`
- 分页查询: 每页 20-50 条
- 查询缓存: 缓存常用航线的规则

#### 应用层
```java
// Spring Boot - 分页查询
@GetMapping("/rules")
public Page<BaggagePricingRule> getRules(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size,
    @RequestParam(required = false) String route,
    @RequestParam(required = false) String cabinClass
) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("effectiveDate").descending());

    if (route != null && cabinClass != null) {
        return repository.findByRouteAndCabinClass(route, cabinClass, pageable);
    }
    return repository.findAll(pageable);
}
```

#### 前端层
```typescript
// Vue 3 - 虚拟滚动 (如果规则数量很大)
import { ElTable } from 'element-plus';

// 或使用分页
<el-pagination
  v-model:current-page="currentPage"
  v-model:page-size="pageSize"
  :total="totalRules"
  @current-change="handlePageChange"
/>
```

### 扩展计划
如果规则数量超过 10000 条:
- 考虑引入 Redis 缓存热点数据
- 实施数据归档策略 (历史失效规则)
- 优化数据库查询 (覆盖索引、查询优化)
- 前端实施虚拟滚动或懒加载

---

## 研究总结

### 关键技术决策

| 技术领域 | 决策 | 状态 |
|---------|------|------|
| Spring Boot 版本 | 2.7.18 | ✅ 确定 |
| 数据库 | MySQL 8.0+ | ✅ 确定 |
| 数据库迁移工具 | Flyway | ✅ 确定 |
| Node.js 测试框架 | Jest + Supertest | ✅ 确定 |
| Spring Boot 测试框架 | JUnit 5 + Spring Boot Test | ✅ 确定 |
| 集成测试策略 | E2E + 组件级集成测试 | ✅ 确定 |
| 数据迁移策略 | 分阶段迁移 + 回滚计划 | ✅ 确定 |
| 预期数据规模 | 1000-5000 条,扩展到 10000+ | ✅ 确定 |

### 下一步行动

1. **Phase 1: 设计**
   - 生成 data-model.md (详细的数据库表设计和 JPA 实体映射)
   - 生成 API contracts (OpenAPI 规范)
   - 生成 quickstart.md (开发环境设置指南)

2. **技术验证** (可选)
   - 在测试环境搭建 Spring Boot + MySQL
   - 验证 Flyway 迁移脚本
   - 测试 Node.js → Spring Boot 代理基本功能

3. **风险缓解**
   - 确认现有 Spring Boot 项目的位置和结构
   - 确认数据库访问权限
   - 确认是否有现有数据需要迁移

---

**研究完成日期**: 2025-11-12
**下一阶段**: Phase 1 - Design & Contracts
