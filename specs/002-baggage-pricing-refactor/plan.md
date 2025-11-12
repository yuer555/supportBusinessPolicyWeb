# Implementation Plan: 行李计价系统重构

**Branch**: `002-baggage-pricing-refactor` | **Date**: 2025-11-12 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/002-baggage-pricing-refactor/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/commands/plan.md` for the execution workflow.

## Summary

重构行李计价系统的数据库表结构,将行李价格规则作为主表,件数和重量限制拆分为关联表。重新实现前端(Vue 3)、中间层(Node.js/Express)和后端(Spring Boot)的完整调用链路,实现 CRUD 操作。技术方案采用 TypeScript 全栈开发,使用 JPA 管理数据库关系,Element Plus 构建用户界面。

## Technical Context

**Language/Version**:
- 前端: TypeScript (strict mode) / Vue 3 Composition API
- 中间层: TypeScript (strict mode, ES2020) / Node.js v20.19.0+ or v22.12.0+
- 后端: Java (Spring Boot版本 NEEDS CLARIFICATION)

**Primary Dependencies**:
- 前端: Vue 3, Vue Router, Pinia, Element Plus, Axios, Vite
- 中间层: Express, Axios, CORS, dotenv
- 后端: Spring Boot Starter Web, Spring Data JPA, NEEDS CLARIFICATION (数据库迁移工具 Flyway/Liquibase)

**Storage**:
- 数据库类型: NEEDS CLARIFICATION (MySQL 或 PostgreSQL)
- 数据库版本: NEEDS CLARIFICATION
- 现有数据迁移策略: NEEDS CLARIFICATION

**Testing**:
- 前端: Vitest (可选)
- 中间层: NEEDS CLARIFICATION (推荐 Jest 或 Mocha)
- 后端: NEEDS CLARIFICATION (推荐 JUnit + Spring Test)
- 集成测试策略: NEEDS CLARIFICATION

**Target Platform**:
- 前端: 现代浏览器 (桌面端, 1920x1080 和 1366x768)
- 中间层: Node.js 服务器 (http://localhost:3000)
- 后端: Spring Boot 服务器 (http://localhost:8080)

**Project Type**: Web application (三层架构: Vue前端 + Node.js中间层 + Spring Boot后端)

**Performance Goals**:
- 查询单条规则响应时间 < 200ms
- 列表查询响应时间 < 500ms (1000条数据)
- 创建/更新操作响应时间 < 1秒
- 支持至少 50 个并发用户

**Constraints**:
- 前端表单验证与后端验证规则必须 100% 一致
- 数据库事务必须保证原子性 (主表+关联表)
- API 调用链路成功率 > 99.5%
- 孤立数据为 0 (外键约束保证)

**Scale/Scope**:
- 预期规则数量: NEEDS CLARIFICATION (初步估计 1000-10000 条)
- 用户数量: 航空公司业务人员 (预计 10-100 用户)
- 3 个核心实体 (主表 + 2个关联表)
- 4 个主要用户故事 (CRUD 操作)
- 1 个技术基础用户故事 (完整调用链路)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### ✅ TypeScript优先与类型安全
- **状态**: 通过
- **验证**: 前端和中间层使用 TypeScript strict mode,所有新代码遵循类型安全原则
- **行动**: 确保后端 Spring Boot 与前端的接口契约清晰定义

### ✅ 组合式API优先 (Vue 3)
- **状态**: 通过
- **验证**: 所有 Vue 组件将使用 `<script setup lang="ts">`,Props 和 Emits 使用 TypeScript 类型定义
- **行动**: 创建组件时严格遵循组合式 API 规范

### ✅ RESTful API设计规范
- **状态**: 通过
- **验证**: 所有 API 端点遵循 RESTful 设计,使用 `/api/baggage-pricing/` 前缀
- **行动**:
  - GET /api/baggage-pricing/rules (查询)
  - POST /api/baggage-pricing/rules (创建)
  - PUT /api/baggage-pricing/rules/:id (更新)
  - DELETE /api/baggage-pricing/rules/:id (删除)

### ✅ 组件分层与职责分离
- **状态**: 通过
- **验证**:
  - 页面组件: `client/src/views/BaggagePricingList.vue`, `client/src/views/BaggagePricingForm.vue`
  - 可复用组件: `client/src/components/PieceLimitInput.vue`, `client/src/components/WeightLimitInput.vue`
  - 状态管理: `client/src/stores/baggagePricing.ts`
  - 中间层路由: `server/src/routes/baggagePricing.ts`
- **行动**: 严格按照分层架构组织代码

### ✅ 数据验证双重保障
- **状态**: 通过
- **验证**: 前端使用 Element Plus 验证规则,后端在 Spring Boot 实现独立验证
- **行动**:
  - 前端: 实时表单验证,即时用户反馈
  - 后端: 使用 Spring Validation 注解,事务前验证
  - 确保验证规则 100% 一致

### ⚠️ 测试可选但鼓励
- **状态**: 部分实施
- **验证**: 关键业务逻辑(数据库事务、级联删除、API 代理)建议编写测试
- **行动**:
  - 集成测试: 验证完整调用链路(前端 → Node.js → Spring Boot)
  - 单元测试: 可选,根据开发进度决定

### ✅ 中文优先的用户体验
- **状态**: 通过
- **验证**: 所有 UI 文本、错误消息、代码注释使用中文,使用 Element Plus UI 组件库
- **行动**: 代码注释、文档、用户提示信息全部使用中文

### 📋 Constitution Gate 总结
**通过状态**: ✅ 通过 (7/7 原则符合,1个可选原则部分实施)

**需要特别关注**:
- 前后端验证规则一致性 (FR-010, SC-006)
- 数据库事务完整性 (FR-012)
- API 调用链路可靠性 (SC-003)

## Project Structure

### Documentation (this feature)

```text
specs/[###-feature]/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
client/                              # Vue 3 前端应用
├── src/
│   ├── views/
│   │   ├── BaggagePricingList.vue  # 规则列表页面 (新增)
│   │   └── BaggagePricingForm.vue  # 规则创建/编辑页面 (新增)
│   ├── components/
│   │   ├── PieceLimitInput.vue     # 件数限制输入组件 (新增)
│   │   └── WeightLimitInput.vue    # 重量限制输入组件 (新增)
│   ├── stores/
│   │   └── baggagePricing.ts       # Pinia 状态管理 (新增)
│   ├── router/
│   │   └── index.ts                # 添加新路由配置 (修改)
│   ├── types/
│   │   └── baggagePricing.ts       # TypeScript 类型定义 (新增)
│   └── assets/
└── tests/
    └── unit/                        # Vitest 单元测试 (可选)

server/                              # Node.js 中间层
├── src/
│   ├── routes/
│   │   └── baggagePricing.ts       # API 代理路由 (新增)
│   ├── types/
│   │   └── baggagePricing.ts       # TypeScript 类型定义 (新增)
│   ├── middleware/
│   │   └── errorHandler.ts         # 错误处理中间件 (可能需要增强)
│   └── index.ts                     # 挂载新路由 (修改)
└── tests/
    └── integration/                 # 集成测试 (可选)

[外部依赖 - Spring Boot 后端]
spring-boot-baggage-pricing/         # Spring Boot 后端 (假设存在)
├── src/main/java/.../controller/
│   └── BaggagePricingController.java   # 重新实现 CRUD API (修改)
├── src/main/java/.../entity/
│   ├── BaggagePricingRule.java         # 主表实体 (重新设计)
│   ├── BaggagePieceLimit.java          # 件数限制实体 (新增)
│   └── BaggageWeightLimit.java         # 重量限制实体 (新增)
├── src/main/java/.../repository/
│   ├── BaggagePricingRuleRepository.java   # JPA Repository (修改)
│   ├── BaggagePieceLimitRepository.java    # JPA Repository (新增)
│   └── BaggageWeightLimitRepository.java   # JPA Repository (新增)
├── src/main/java/.../service/
│   └── BaggagePricingService.java      # 业务逻辑服务 (重新实现)
└── src/main/resources/
    └── db/migration/
        ├── V1__create_baggage_pricing_tables.sql  # Flyway/Liquibase 迁移脚本 (新增)
        └── V2__migrate_existing_data.sql          # 数据迁移脚本 (新增)
```

**Structure Decision**:
此项目采用 **Web 应用三层架构**:
1. **前端层** (`client/`): Vue 3 + TypeScript + Element Plus,负责用户界面和交互
2. **中间层** (`server/`): Node.js + Express + TypeScript,作为 API 代理和 CORS 处理
3. **后端层** (外部 Spring Boot 项目): Java + Spring Boot + JPA,负责业务逻辑和数据持久化

这种架构分离了关注点,中间层提供了灵活性,可以在不修改后端的情况下进行请求转换、缓存、认证等操作。前端和中间层在同一代码库中,便于统一管理和部署。

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

**无违规项** - 所有设计决策符合项目宪章原则,无需复杂度豁免。

---

## Phase 1 完成后的 Constitution Check 重新评估

**评估日期**: 2025-11-12
**评估阶段**: Phase 1 设计完成后

### ✅ 重新评估结果

经过详细的设计阶段(data-model.md, API contracts, quickstart.md),所有宪章原则得到进一步验证和强化:

1. **TypeScript优先与类型安全** ✅
   - data-model.md 中定义了完整的 TypeScript 类型
   - 前端、中间层和后端的接口契约清晰定义
   - 验证规则在前后端保持一致

2. **组合式API优先** ✅
   - quickstart.md 中的 Vue 组件示例使用 `<script setup lang="ts">`
   - Pinia store 使用组合式 API 风格

3. **RESTful API设计规范** ✅
   - openapi.yaml 完整定义了所有 RESTful 端点
   - 所有端点使用 `/api/baggage-pricing/` 前缀
   - HTTP 方法正确使用 (GET/POST/PUT/DELETE)

4. **组件分层与职责分离** ✅
   - plan.md 中的项目结构清晰分层
   - 前端、中间层、后端职责明确
   - 组件、页面、存储、路由分离

5. **数据验证双重保障** ✅
   - data-model.md 中详细定义了前端和后端的验证规则
   - Element Plus 验证规则与 Spring Validation 注解对应
   - 验证规则 100% 一致

6. **测试可选但鼓励** ✅
   - research.md 中定义了完整的测试策略
   - quickstart.md 提供了测试框架选择和实现示例
   - 集成测试策略覆盖完整调用链路

7. **中文优先的用户体验** ✅
   - 所有文档、注释、错误消息使用中文
   - API 响应消息本地化
   - Element Plus UI 组件库提供中文支持

### 📋 设计决策验证

- **数据库设计**: 主表 + 2个关联表,外键约束保证数据完整性 ✅
- **API 契约**: OpenAPI 3.0 规范完整定义所有端点 ✅
- **技术栈**: 完全符合宪章要求 (Vue 3, TypeScript, Express, Spring Boot, MySQL) ✅
- **性能目标**: 查询 < 200ms, 列表 < 500ms, 创建/更新 < 1秒 ✅

### 🎯 准备就绪状态

**Phase 1 设计阶段通过所有宪章检查,准备进入 Phase 2 (任务分解)**

**下一步**:
- 运行 `/speckit.tasks` 生成详细的任务清单
- 按照任务清单开始实施
- 在实施过程中持续验证宪章合规性
