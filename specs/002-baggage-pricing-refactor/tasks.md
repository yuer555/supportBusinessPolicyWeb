# Implementation Tasks: 行李计价系统重构

**Feature**: `002-baggage-pricing-refactor`
**Date**: 2025-11-12
**Status**: Ready for Implementation
**Based On**: [spec.md](./spec.md), [plan.md](./plan.md)

---

## 实施策略

### 核心原则 (基于 Clarifications)

1. **使用 MyBatis-Plus** 实现数据持久化 (不使用 JPA/Hibernate)
2. **修改现有页面** (`client/src/views/luggage/`) 而非创建新页面
3. **简化表结构**: 单一的 `baggage_limit` 表合并件数和重量限制
4. **避免过度设计**: 保持实现简单直接

### MVP 范围 (P1)

**User Story 1 + User Story 5** 构成 MVP:
- US5: 完整的前后端集成链路 (技术基础)
- US1: 查询行李计价规则 (核心功能)

MVP 完成后,系统可以查看和搜索行李计价规则,验证完整的调用链路工作正常。

### 增量交付顺序

1. **Phase 1-2**: 环境和基础设施 (Setup + Foundational)
2. **Phase 3**: US5 + US1 (MVP) - 查询功能
3. **Phase 4**: US2 (创建功能)
4. **Phase 5**: US3 (更新功能)
5. **Phase 6**: US4 (删除功能)
6. **Phase 7**: 优化和完善

---

## Phase 1: 项目环境设置

**目标**: 配置开发环境,准备数据库和工具链

### 数据库设置

- [ ] T001 设计并创建数据库表结构 SQL 脚本 in `db/migration/V1__create_baggage_pricing_tables.sql`
- [ ] T002 编写示例测试数据插入脚本 in `db/migration/V2__seed_sample_data.sql`
- [ ] T003 [P] 创建数据库并执行迁移脚本 (手动执行 SQL)
- [ ] T004 验证数据库表结构和外键约束 (运行测试查询)

### Spring Boot 后端环境

- [ ] T005 [P] 添加 MyBatis-Plus 依赖到 `pom.xml` 或 `build.gradle`
- [ ] T006 [P] 配置 MyBatis-Plus 在 `application.properties` 或 `application.yml`
- [ ] T007 [P] 配置数据库连接 (MySQL/PostgreSQL) in `application.properties`
- [ ] T008 验证 Spring Boot 应用启动成功并连接数据库

### Node.js 中间层环境

- [ ] T009 [P] 配置 Spring Boot URL 环境变量 in `server/.env`
- [ ] T010 验证 Node.js 中间层启动成功并能访问 `/api/health` 端点

---

## Phase 2: 基础设施层 (Foundational)

**目标**: 实现跨用户故事的共享基础设施,为所有后续功能打基础

### 数据层 (Spring Boot + MyBatis-Plus)

- [ ] T011 创建 BaggagePricingRule 实体类 in `src/main/java/.../entity/BaggagePricingRule.java`
- [ ] T012 创建 BaggageLimit 实体类 in `src/main/java/.../entity/BaggageLimit.java`
- [ ] T013 创建 BaggagePricingRuleMapper 接口 in `src/main/java/.../mapper/BaggagePricingRuleMapper.java`
- [ ] T014 创建 BaggageLimitMapper 接口 in `src/main/java/.../mapper/BaggageLimitMapper.java`
- [ ] T015 配置 MyBatis-Plus Mapper 扫描 in Spring Boot 主类 `@MapperScan`

### 类型定义 (TypeScript)

- [ ] T016 [P] 创建前端类型定义 in `client/src/types/baggagePricing.ts`
- [ ] T017 [P] 创建中间层类型定义 in `server/src/types/baggagePricing.ts`

### API 代理基础 (Node.js)

- [ ] T018 创建 baggagePricing 路由文件 in `server/src/routes/baggagePricing.ts`
- [ ] T019 实现通用错误处理函数 in `server/src/routes/baggagePricing.ts`
- [ ] T020 挂载 baggagePricing 路由到主应用 in `server/src/index.ts`

---

## Phase 3: User Story 5 + User Story 1 (MVP) - 查询功能

**目标**: 建立完整的前后端集成链路,实现查询行李计价规则功能

**Priority**: P1 🎯 MVP
**Dependencies**: Phase 1, Phase 2
**Independent Test**:
- 启动所有服务 (Spring Boot, Node.js, Vue)
- 访问 `/luggage` 页面
- 验证能够看到规则列表,包含价格和限制信息
- 测试搜索和过滤功能
- 使用浏览器开发者工具验证完整调用链路

### 后端服务层 (Spring Boot)

- [ ] T021 [US1] 创建 BaggagePricingService 服务类 in `src/main/java/.../service/BaggagePricingService.java`
- [ ] T022 [US1] 实现 getAllRules 方法 (支持分页和过滤) in BaggagePricingService
- [ ] T023 [US1] 实现 getRuleById 方法 (包含关联的 limits) in BaggagePricingService

### 后端控制器 (Spring Boot)

- [ ] T024 [US1] 创建或修改 BaggagePricingController in `src/main/java/.../controller/BaggagePricingController.java`
- [ ] T025 [US1] 实现 GET /api/baggage-pricing/rules 端点 (查询所有规则) in BaggagePricingController
- [ ] T026 [US1] 实现 GET /api/baggage-pricing/rules/{id} 端点 (查询单条规则) in BaggagePricingController
- [ ] T027 [US1] 添加请求参数验证和错误处理 in BaggagePricingController

### 中间层代理 (Node.js)

- [ ] T028 [US5] 实现 GET /api/baggage-pricing/rules 代理 in `server/src/routes/baggagePricing.ts`
- [ ] T029 [US5] 实现 GET /api/baggage-pricing/rules/:id 代理 in `server/src/routes/baggagePricing.ts`
- [ ] T030 [US5] 配置 CORS 和超时处理 in `server/src/routes/baggagePricing.ts`

### 前端状态管理 (Pinia)

- [ ] T031 [US1] 创建或修改 baggagePricing store in `client/src/stores/baggagePricing.ts`
- [ ] T032 [US1] 实现 fetchRules action (调用 API) in baggagePricing store
- [ ] T033 [US1] 实现 fetchRuleById action in baggagePricing store
- [ ] T034 [US1] 添加 loading 和 error 状态管理 in baggagePricing store

### 前端页面修改 (Vue)

- [ ] T035 [US1] 修改 LuggageListView 数据模型适配新的 limits 结构 in `client/src/views/luggage/LuggageListView.vue`
- [ ] T036 [US1] 更新列表表格列定义,显示 limits 信息 in LuggageListView.vue
- [ ] T037 [US1] 实现搜索和过滤功能 (航线、舱位) in LuggageListView.vue
- [ ] T038 [US1] 修改 LuggageDetailView 显示完整规则详情 in `client/src/views/luggage/LuggageDetailView.vue`
- [ ] T039 [US1] 更新路由配置 (如有需要) in `client/src/router/index.ts`

### 集成测试 (MVP 验收)

- [ ] T040 [US5] 启动所有服务并验证健康检查端点
- [ ] T041 [US5] 验证前端 → Node.js → Spring Boot 完整调用链路
- [ ] T042 [US1] 测试查询所有规则功能
- [ ] T043 [US1] 测试搜索和过滤功能
- [ ] T044 [US1] 测试查看规则详情功能
- [ ] T045 [US5] 测试错误处理 (Spring Boot 不可用场景)

**Parallel Execution Opportunities (Phase 3)**:
- T021-T023 (后端服务层) 可并行
- T024-T027 (后端控制器) 在 T021-T023 完成后可并行
- T028-T030 (中间层) 在 T024-T027 完成后可并行
- T031-T034 (Pinia store) 可与 T028-T030 并行
- T035-T039 (前端页面) 在 T031-T034 完成后可并行

---

## Phase 4: User Story 2 - 创建新规则

**目标**: 实现创建新的行李计价规则,包括同时保存主规则和关联的限制数据

**Priority**: P2
**Dependencies**: Phase 3 (需要 MVP 完成)
**Independent Test**:
- 在 MVP 基础上
- 打开创建规则表单 (可能在 LuggageDetailView 或单独的创建模式)
- 填写规则基本信息
- 动态添加件数限制 (PIECE) 和重量限制 (WEIGHT)
- 提交表单
- 验证新规则出现在列表中,且所有关联数据正确保存

### 后端服务层 (Spring Boot)

- [ ] T046 [US2] 实现 createRule 方法 (事务性保存主表和关联表) in BaggagePricingService
- [ ] T047 [US2] 实现数据验证逻辑 (价格、航线、舱位等) in BaggagePricingService

### 后端控制器 (Spring Boot)

- [ ] T048 [US2] 实现 POST /api/baggage-pricing/rules 端点 in BaggagePricingController
- [ ] T049 [US2] 添加 @Valid 注解和验证错误处理 in BaggagePricingController

### 中间层代理 (Node.js)

- [ ] T050 [US2] 实现 POST /api/baggage-pricing/rules 代理 in `server/src/routes/baggagePricing.ts`

### 前端状态管理 (Pinia)

- [ ] T051 [US2] 实现 createRule action in baggagePricing store

### 前端页面修改 (Vue)

- [ ] T052 [US2] 修改 LuggageDetailView 添加创建模式 (或在列表页添加创建按钮) in LuggageDetailView.vue
- [ ] T053 [US2] 实现动态添加/删除限制项的表单控件 in LuggageDetailView.vue
- [ ] T054 [US2] 添加 limit_type 下拉选择 (PIECE/WEIGHT) in LuggageDetailView.vue
- [ ] T055 [US2] 实现前端表单验证 (Element Plus rules) in LuggageDetailView.vue
- [ ] T056 [US2] 实现提交表单并显示成功/失败消息 in LuggageDetailView.vue

### 集成测试 (US2 验收)

- [ ] T057 [US2] 测试创建规则并验证数据正确保存
- [ ] T058 [US2] 测试表单验证 (必填字段、负数价格等)
- [ ] T059 [US2] 测试添加多条 PIECE 和 WEIGHT 限制
- [ ] T060 [US2] 测试事务回滚 (模拟保存失败场景)

**Parallel Execution Opportunities (Phase 4)**:
- T046-T047 (后端服务) 可并行
- T048-T049 (后端控制器) 在 T046-T047 完成后
- T050 (中间层) 在 T048-T049 完成后
- T051 (Pinia) 可与 T050 并行
- T052-T056 (前端) 在 T051 完成后可并行

---

## Phase 5: User Story 3 - 更新现有规则

**目标**: 实现修改现有行李计价规则,包括更新主表和关联表数据

**Priority**: P2
**Dependencies**: Phase 3, Phase 4
**Independent Test**:
- 从列表中选择一条规则进入编辑模式
- 修改价格、航线、舱位
- 添加、修改或删除限制项
- 保存更改
- 验证更改正确保存并反映在列表中

### 后端服务层 (Spring Boot)

- [ ] T061 [US3] 实现 updateRule 方法 (事务性更新,先清空后添加 limits) in BaggagePricingService
- [ ] T062 [US3] 实现级联更新逻辑 (删除旧 limits,插入新 limits) in BaggagePricingService

### 后端控制器 (Spring Boot)

- [ ] T063 [US3] 实现 PUT /api/baggage-pricing/rules/{id} 端点 in BaggagePricingController
- [ ] T064 [US3] 添加资源不存在 (404) 错误处理 in BaggagePricingController

### 中间层代理 (Node.js)

- [ ] T065 [US3] 实现 PUT /api/baggage-pricing/rules/:id 代理 in `server/src/routes/baggagePricing.ts`

### 前端状态管理 (Pinia)

- [ ] T066 [US3] 实现 updateRule action in baggagePricing store

### 前端页面修改 (Vue)

- [ ] T067 [US3] 修改 LuggageDetailView 添加编辑模式 in LuggageDetailView.vue
- [ ] T068 [US3] 实现编辑时加载现有数据并填充表单 in LuggageDetailView.vue
- [ ] T069 [US3] 实现编辑模式下动态修改 limits in LuggageDetailView.vue
- [ ] T070 [US3] 实现保存更改并更新列表 in LuggageDetailView.vue

### 集成测试 (US3 验收)

- [ ] T071 [US3] 测试更新规则基本信息
- [ ] T072 [US3] 测试修改 limits (添加、删除、修改)
- [ ] T073 [US3] 测试验证规则 (负数价格等)
- [ ] T074 [US3] 测试并发更新冲突 (如果实现乐观锁)

**Parallel Execution Opportunities (Phase 5)**:
- T061-T062 (后端服务) 可并行
- T063-T064 (后端控制器) 在 T061-T062 完成后
- T065 (中间层) 在 T063-T064 完成后
- T066 (Pinia) 可与 T065 并行
- T067-T070 (前端) 在 T066 完成后可并行

---

## Phase 6: User Story 4 - 删除规则

**目标**: 实现删除行李计价规则,级联删除所有关联的限制数据

**Priority**: P3
**Dependencies**: Phase 3, Phase 4, Phase 5
**Independent Test**:
- 从列表中选择一条规则
- 点击删除按钮
- 确认删除操作
- 验证规则及其所有关联数据从数据库中删除
- 验证列表中不再显示该规则

### 后端服务层 (Spring Boot)

- [ ] T075 [US4] 实现 deleteRule 方法 (级联删除 limits) in BaggagePricingService
- [ ] T076 [US4] 验证外键约束是否正确配置 (ON DELETE CASCADE)

### 后端控制器 (Spring Boot)

- [ ] T077 [US4] 实现 DELETE /api/baggage-pricing/rules/{id} 端点 in BaggagePricingController

### 中间层代理 (Node.js)

- [ ] T078 [US4] 实现 DELETE /api/baggage-pricing/rules/:id 代理 in `server/src/routes/baggagePricing.ts`

### 前端状态管理 (Pinia)

- [ ] T079 [US4] 实现 deleteRule action in baggagePricing store

### 前端页面修改 (Vue)

- [ ] T080 [US4] 添加删除按钮到列表或详情页 in LuggageListView.vue 或 LuggageDetailView.vue
- [ ] T081 [US4] 实现删除确认对话框 in LuggageListView.vue
- [ ] T082 [US4] 实现删除成功后刷新列表 in LuggageListView.vue

### 集成测试 (US4 验收)

- [ ] T083 [US4] 测试删除规则并验证级联删除
- [ ] T084 [US4] 测试删除确认对话框取消操作
- [ ] T085 [US4] 测试删除不存在的规则 (404 错误)

**Parallel Execution Opportunities (Phase 6)**:
- T075-T076 (后端服务) 可并行
- T077 (后端控制器) 在 T075-T076 完成后
- T078 (中间层) 在 T077 完成后
- T079 (Pinia) 可与 T078 并行
- T080-T082 (前端) 在 T079 完成后可并行

---

## Phase 7: 完善与优化

**目标**: 处理跨功能关注点,优化性能和用户体验

### 性能优化

- [ ] T086 [P] 为数据库表添加索引 (route, cabin_class, effective_date)
- [ ] T087 [P] 实现查询分页功能 (如果数据量大)
- [ ] T088 [P] 优化查询语句 (MyBatis-Plus 多表关联查询)

### 错误处理增强

- [ ] T089 [P] 统一前端错误提示 (Element Plus Message)
- [ ] T090 [P] 添加后端日志记录 (关键操作和错误)
- [ ] T091 [P] 实现 Node.js 超时和重试机制

### 用户体验优化

- [ ] T092 [P] 添加加载状态指示器 (列表和表单)
- [ ] T093 [P] 实现表单数据本地缓存 (防止意外丢失)
- [ ] T094 [P] 优化表单布局和响应式设计

### 数据验证对齐

- [ ] T095 验证前端和后端验证规则 100% 一致
- [ ] T096 [P] 编写验证规则文档

### 文档更新

- [ ] T097 [P] 更新 API 文档 (Swagger 或 Markdown)
- [ ] T098 [P] 编写部署文档
- [ ] T099 [P] 更新 README.md

**Parallel Execution Opportunities (Phase 7)**:
- T086-T088 (性能优化) 可并行
- T089-T091 (错误处理) 可并行
- T092-T094 (用户体验) 可并行
- T097-T099 (文档) 可并行

---

## 任务统计

### 总任务数: 99

### 按 Phase 分布

| Phase | 任务数 | 描述 |
|-------|--------|------|
| Phase 1 | 10 | 项目环境设置 |
| Phase 2 | 10 | 基础设施层 |
| Phase 3 | 25 | US5 + US1 (MVP 查询功能) |
| Phase 4 | 15 | US2 (创建功能) |
| Phase 5 | 14 | US3 (更新功能) |
| Phase 6 | 11 | US4 (删除功能) |
| Phase 7 | 14 | 完善与优化 |

### 按 User Story 分布

| User Story | 任务数 | 优先级 |
|-----------|--------|--------|
| Setup & Foundational | 20 | - |
| US5 (集成链路) + US1 (查询) | 25 | P1 (MVP) |
| US2 (创建) | 15 | P2 |
| US3 (更新) | 14 | P2 |
| US4 (删除) | 11 | P3 |
| Polish | 14 | - |

### 并行执行机会

- **Phase 1**: 6 个可并行任务 (T003, T005-T007, T009)
- **Phase 2**: 4 个可并行任务 (T016-T017)
- **Phase 3**: 10+ 个可并行任务 (按层次分组)
- **Phase 4-6**: 每个 Phase 有 5-8 个可并行任务
- **Phase 7**: 12 个可并行任务

**总并行机会**: ~40 个任务可以并行执行

---

## 依赖关系图

```
Phase 1 (Setup)
    ↓
Phase 2 (Foundational)
    ↓
Phase 3 (MVP: US5 + US1)  ← 这是 MVP,完成后系统可用
    ↓
Phase 4 (US2: 创建)  ← 依赖 Phase 3
    ↓
Phase 5 (US3: 更新)  ← 依赖 Phase 3, Phase 4
    ↓
Phase 6 (US4: 删除)  ← 依赖 Phase 3, Phase 4, Phase 5
    ↓
Phase 7 (Polish)  ← 可以在任何阶段之后并行进行
```

### User Story 完成顺序

1. **US5 (技术基础)** + **US1 (查询)** → MVP 完成
2. **US2 (创建)** → 在 MVP 基础上添加
3. **US3 (更新)** → 在创建功能基础上添加
4. **US4 (删除)** → 最后添加

---

## 实施建议

### 第一周目标: MVP (Phase 1-3)

专注于完成 MVP (US5 + US1):
1. 设置环境和数据库 (1-2天)
2. 实现基础设施层 (1天)
3. 实现查询功能的完整链路 (2-3天)
4. 集成测试和修复问题 (1天)

**里程碑**: 用户能够查看和搜索行李计价规则

### 第二周目标: 创建和更新 (Phase 4-5)

1. 实现创建功能 (2-3天)
2. 实现更新功能 (2-3天)
3. 测试和优化 (1天)

**里程碑**: 用户能够完整管理规则 (CRUD 中的 CR 和 U)

### 第三周目标: 删除和完善 (Phase 6-7)

1. 实现删除功能 (1-2天)
2. 性能优化 (1天)
3. 用户体验优化 (1天)
4. 文档和部署 (1天)

**里程碑**: 系统完整,优化,文档齐全

---

## 验收标准

### MVP 验收 (Phase 3 完成)

- [ ] 所有服务启动无错误
- [ ] 前端 → Node.js → Spring Boot 调用链路成功率 > 99.5%
- [ ] 查询单条规则响应时间 < 200ms
- [ ] 列表查询响应时间 < 500ms
- [ ] 搜索和过滤功能正常工作
- [ ] 规则详情显示完整的 limits 信息

### 完整功能验收 (Phase 6 完成)

- [ ] 所有 CRUD 操作正常工作
- [ ] 前端表单验证与后端验证 100% 一致
- [ ] 数据库事务保证原子性
- [ ] 级联删除正确配置,孤立数据为 0
- [ ] 错误处理完善,用户友好的错误消息
- [ ] 现有 UI 页面成功修改,无需创建新页面

### 最终验收 (Phase 7 完成)

- [ ] 性能目标达成 (查询 < 200ms, 创建/更新 < 1s)
- [ ] 支持 50 个并发用户
- [ ] 文档完整 (API 文档, 部署文档, README)
- [ ] 代码符合项目宪章 (TypeScript strict, 组合式 API, RESTful)

---

## 风险和缓解

### 风险 1: 现有 UI 页面结构不适配

**影响**: 高
**缓解**: 在 Phase 3 开始前,先检查 LuggageListView 和 LuggageDetailView 的结构,确认是否需要调整

### 风险 2: MyBatis-Plus 配置问题

**影响**: 中
**缓解**: 在 Phase 1 早期验证 MyBatis-Plus 配置和 Mapper 扫描

### 风险 3: 数据迁移复杂性

**影响**: 中
**缓解**: 提前备份现有数据,编写回滚脚本

### 风险 4: 三层架构调试困难

**影响**: 低
**缓解**: 使用浏览器开发者工具和后端日志进行调试,每层独立验证

---

**任务清单生成完成!** 🎉

**下一步**: 开始实施 Phase 1 (项目环境设置)

```bash
# 建议的启动命令
npm run dev  # 启动前端和中间层
# 在另一个终端启动 Spring Boot 后端
```
