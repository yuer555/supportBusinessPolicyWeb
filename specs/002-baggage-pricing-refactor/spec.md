# Feature Specification: 行李计价系统重构

**Feature Branch**: `002-baggage-pricing-refactor`
**Created**: 2025-11-12
**Status**: Draft
**Input**: 用户描述: "1、库表结构设计不合理,请重新设计,遵循以下原则,行李价格规则表为主表,把件数和重量信息拆分为一个关联表,其他相关的表整合到主表 or 无用的表进行删除。2、重新实现后端服务及前端API交互。3、打通server api 跟spring-boot-baggage-pricing controller 接口交互,保证前后端真实服务调用"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - 查询行李计价规则 (Priority: P1) 🎯 MVP

用户(航空公司业务人员)需要能够查看和搜索行李计价规则,包括价格、件数限制和重量限制信息,以便了解当前的收费策略。

**Why this priority**: 这是系统的核心功能,是所有其他操作的基础。用户必须能够查看现有规则才能进行后续的管理操作。这是最小可用产品(MVP)的关键部分。

**Independent Test**:
- 启动前后端服务
- 访问行李计价规则列表页面
- 验证能够看到规则列表,包含价格、件数和重量限制
- 测试搜索和过滤功能
- 验证数据从 Spring Boot 后端正确获取并显示

**Acceptance Scenarios**:

1. **Given** 系统中存在多条行李计价规则, **When** 用户打开规则列表页面, **Then** 显示所有规则,每条规则显示完整的价格、件数限制和重量限制信息
2. **Given** 用户在列表页面, **When** 用户输入搜索条件(如航线、舱位等), **Then** 系统实时过滤并显示匹配的规则
3. **Given** 用户点击某条规则, **When** 查看规则详情, **Then** 显示该规则的完整信息,包括所有关联的件数和重量限制
4. **Given** 后端 Spring Boot 服务正常运行, **When** 前端发起查询请求, **Then** Node.js 中间层正确转发请求并返回数据

---

### User Story 2 - 创建新的行李计价规则 (Priority: P2)

用户需要能够创建新的行李计价规则,包括设置基础价格、配置件数限制和重量限制,以便应对新的业务需求。

**Why this priority**: 创建规则是管理功能的核心,但依赖于 US1 的查询能力。只有在能够查看规则的基础上,才有意义创建新规则。

**Independent Test**:
- 在 US1 完成的基础上
- 打开创建规则表单
- 填写规则基本信息(价格、航线、舱位等)
- 添加件数限制配置(如:1件免费,2件收费$50)
- 添加重量限制配置(如:23kg以内免费,每超1kg加收$10)
- 提交表单
- 验证新规则出现在列表中,且所有关联数据正确保存

**Acceptance Scenarios**:

1. **Given** 用户打开创建规则页面, **When** 填写完整的规则信息并提交, **Then** 系统成功保存规则及其关联的件数和重量限制,并显示成功消息
2. **Given** 用户填写规则表单, **When** 某些必填字段为空, **Then** 系统显示验证错误,阻止提交
3. **Given** 用户添加多条件数限制, **When** 提交表单, **Then** 所有件数限制正确保存并关联到主规则
4. **Given** 用户添加多条重量限制, **When** 提交表单, **Then** 所有重量限制正确保存并关联到主规则
5. **Given** Node.js 接收到创建请求, **When** 转发到 Spring Boot, **Then** 正确处理响应并返回给前端

---

### User Story 3 - 更新现有行李计价规则 (Priority: P2)

用户需要能够修改现有的行李计价规则,包括更新价格、调整件数限制和重量限制,以便适应政策变化。

**Why this priority**: 更新功能与创建功能同等重要,都是核心管理功能。但优先级略低于查询,因为需要先能看到和创建规则。

**Independent Test**:
- 在 US1 和 US2 完成的基础上
- 从列表中选择一条规则进入编辑模式
- 修改价格、件数限制或重量限制
- 保存更改
- 验证更改正确保存并反映在列表中

**Acceptance Scenarios**:

1. **Given** 用户选择一条规则编辑, **When** 修改规则价格并保存, **Then** 系统更新规则,列表显示新价格
2. **Given** 用户编辑规则的件数限制, **When** 添加、修改或删除件数限制项, **Then** 系统正确更新关联表数据
3. **Given** 用户编辑规则的重量限制, **When** 添加、修改或删除重量限制项, **Then** 系统正确更新关联表数据
4. **Given** 用户修改规则, **When** 违反验证规则(如负数价格), **Then** 系统显示错误,阻止保存
5. **Given** Node.js 接收到更新请求, **When** 转发到 Spring Boot, **Then** 正确处理响应并返回给前端

---

### User Story 4 - 删除行李计价规则 (Priority: P3)

用户需要能够删除不再使用的行李计价规则,系统应级联删除相关的件数和重量限制数据,以保持数据库整洁。

**Why this priority**: 删除功能重要但不紧急,通常使用频率较低。可以在核心的查询、创建、更新功能完成后再实现。

**Independent Test**:
- 在 US1-3 完成的基础上
- 从列表中选择一条规则
- 点击删除按钮
- 确认删除操作
- 验证规则及其所有关联数据从数据库中删除
- 验证列表中不再显示该规则

**Acceptance Scenarios**:

1. **Given** 用户选择一条规则, **When** 点击删除并确认, **Then** 系统删除规则及其所有关联的件数和重量限制
2. **Given** 用户点击删除, **When** 在确认对话框中取消, **Then** 系统不删除规则,保持原状
3. **Given** 规则正在被其他系统使用, **When** 尝试删除, **Then** 系统显示警告或阻止删除(如果有业务约束)
4. **Given** Node.js 接收到删除请求, **When** 转发到 Spring Boot, **Then** 正确处理响应并返回给前端

---

### User Story 5 - 完整的前后端集成链路 (Priority: P1) 🎯 技术基础

建立 Vue 前端 → Node.js 中间层 → Spring Boot 后端的完整调用链路,确保所有 API 请求能够正确转发和响应。

**Why this priority**: 这是技术架构的基础,必须与 US1 同时完成。没有这个链路,前端无法获取任何数据。这是 MVP 的必要技术基础。

**Independent Test**:
- 启动 Spring Boot 后端服务(baggage-pricing controller)
- 启动 Node.js 中间层服务
- 启动 Vue 前端应用
- 使用浏览器开发者工具监控网络请求
- 验证前端请求 → Node.js → Spring Boot 的完整调用链
- 验证响应数据正确返回到前端

**Acceptance Scenarios**:

1. **Given** 所有服务正常运行, **When** 前端发起 GET /api/baggage-pricing/rules 请求, **Then** Node.js 转发到 Spring Boot,获取数据并返回给前端
2. **Given** 所有服务正常运行, **When** 前端发起 POST /api/baggage-pricing/rules 请求, **Then** Node.js 转发创建请求到 Spring Boot,返回创建结果
3. **Given** 所有服务正常运行, **When** 前端发起 PUT /api/baggage-pricing/rules/:id 请求, **Then** Node.js 转发更新请求到 Spring Boot,返回更新结果
4. **Given** 所有服务正常运行, **When** 前端发起 DELETE /api/baggage-pricing/rules/:id 请求, **Then** Node.js 转发删除请求到 Spring Boot,返回删除结果
5. **Given** Spring Boot 服务不可用, **When** 前端发起任何请求, **Then** Node.js 返回友好的错误信息给前端
6. **Given** Node.js 配置了正确的 CORS 策略, **When** 前端发起跨域请求, **Then** 请求成功,无 CORS 错误

---

### Edge Cases

- **数据库迁移失败**: 如果新表结构迁移失败,如何回滚到旧结构?需要提供迁移脚本和回滚脚本。
- **关联数据完整性**: 删除主规则时,如果关联的件数/重量限制数据未正确删除,会导致孤立数据。需要级联删除或外键约束。
- **并发更新冲突**: 如果两个用户同时编辑同一条规则,如何处理?需要乐观锁或版本控制。
- **大数据量查询**: 如果规则数量达到数千条,列表查询性能如何?需要分页和索引优化。
- **Spring Boot 服务超时**: 如果 Spring Boot 响应慢或超时,Node.js 应该如何处理?需要设置合理的超时时间和重试机制。
- **数据验证不一致**: 前端、Node.js 和 Spring Boot 三层的验证规则必须保持一致,否则会导致数据不一致。
- **空数据处理**: 当某个规则没有配置件数或重量限制时,前端应该如何显示?
- **特殊字符处理**: 规则名称或描述中包含特殊字符(如引号、换行符)时,数据库和 API 是否正确处理?

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: 系统必须重新设计数据库结构,将行李价格规则作为主表,件数和重量限制合并为统一的关联表 `baggage_limit` (通过 `limit_type` 字段区分 PIECE/WEIGHT)
- **FR-002**: 系统必须提供查询行李计价规则的 API,返回规则及其关联的限制信息
- **FR-003**: 系统必须提供创建新规则的 API,能够同时保存主规则和关联的限制数据
- **FR-004**: 系统必须提供更新现有规则的 API,能够修改主规则和关联数据
- **FR-005**: 系统必须提供删除规则的 API,级联删除所有关联的限制数据
- **FR-006**: Node.js 中间层必须作为代理,转发所有前端请求到 Spring Boot 后端
- **FR-007**: Node.js 必须处理 Spring Boot 的响应,并转换为前端期望的格式(如果需要)
- **FR-008**: Vue 前端必须在现有页面上修改,调整数据模型和API调用,不创建新页面
- **FR-009**: Vue 前端必须支持动态添加/删除限制项 (件数或重量)
- **FR-010**: 系统必须验证所有输入数据(前端和后端双重验证),确保数据完整性
- **FR-011**: 系统必须提供清晰的错误消息,当 API 调用失败时告知用户具体原因
- **FR-012**: 系统必须使用 MyBatis-Plus 实现数据持久化,支持事务操作,确保主规则和关联数据的创建/更新/删除是原子性的

### Key Entities

- **行李价格规则(主表 baggage_pricing_rule)**: 包含规则ID、航线信息、舱位、基础价格、货币、生效日期、失效日期、描述等核心属性。这是系统的主实体,所有其他信息关联到此表。

- **行李限制(统一关联表 baggage_limit)**: 包含限制ID、规则ID(外键)、限制类型(limit_type: PIECE/WEIGHT)、限制值(件数或重量kg)、收费金额、是否免费、超重单价等。通过 `limit_type` 字段区分件数限制和重量限制:
  - **PIECE 类型**: limit_value 表示件数 (如: 1件、2件)
  - **WEIGHT 类型**: limit_value 表示重量上限 (如: 23kg、32kg)
  - 一个规则可以有多条不同类型的限制记录

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 数据库重构完成后,查询单条规则(含所有关联数据)的响应时间 < 200ms
- **SC-002**: 用户能够在 3 次点击内完成创建一条新规则的操作
- **SC-003**: 前端到 Spring Boot 的完整 API 调用链路成功率 > 99.5%
- **SC-004**: 所有 CRUD 操作(创建、读取、更新、删除)都能通过集成测试验证
- **SC-005**: 数据库关联表的外键约束正确配置,孤立数据为 0
- **SC-006**: 前端表单验证和后端 API 验证规则 100% 一致
- **SC-007**: 用户在列表页面进行搜索和过滤时,响应时间 < 500ms(即使数据量达到 1000 条规则)
- **SC-008**: Node.js 中间层能够正确处理 Spring Boot 的所有错误响应(4xx, 5xx),并转换为用户友好的消息

## Scope *(recommended)*

### In Scope

- ✅ 重新设计数据库表结构(主表 + 统一限制表,通过 limit_type 字段区分)
- ✅ 编写数据库迁移脚本,从旧结构迁移到新结构
- ✅ Spring Boot 后端使用 MyBatis-Plus 实现所有 CRUD 操作(baggage-pricing controller)
- ✅ Node.js 中间层实现 API 代理转发功能
- ✅ Vue 前端在现有页面上修改,调整数据模型和 API 调用(不创建新页面)
- ✅ 前端动态表单支持添加/删除限制项(件数或重量)
- ✅ 实现完整的数据验证(前端和后端)
- ✅ 实现错误处理和用户友好的错误提示
- ✅ 编写集成测试,验证完整调用链路
- ✅ 更新 API 文档

### Out of Scope

- ❌ 创建新的 UI 页面或组件(仅修改现有页面)
- ❌ 复杂的架构模式和设计模式(避免过度设计)
- ❌ 使用 JPA/Hibernate (明确使用 MyBatis-Plus)
- ❌ 用户权限和认证系统(假设已有或暂不需要)
- ❌ 规则的审批流程(如果需要多级审批,属于未来功能)
- ❌ 规则版本历史记录(未来可以添加审计日志)
- ❌ 国际化支持(多语言界面,当前仅支持中文)
- ❌ 导入/导出功能(批量导入规则的 Excel 或 CSV 功能)
- ❌ 高级搜索和复杂过滤(如多条件组合搜索,当前仅支持简单搜索)
- ❌ 实时价格计算器(根据行李信息实时计算价格的工具)
- ❌ 移动端优化(当前仅考虑桌面浏览器)

## Assumptions *(recommended)*

1. **Spring Boot 服务已存在**: 假设 baggage-pricing controller 已经有基本框架,需要重新实现 CRUD 接口
2. **现有 UI 页面存在**: 假设已有行李计价管理的列表和表单页面,只需调整数据结构和 API 调用
3. **数据库访问权限**: 开发团队有权限修改数据库表结构和执行迁移脚本
4. **现有数据可迁移**: 旧表结构中的数据能够通过脚本转换为新结构(如果有历史数据)
5. **网络连通性**: Vue 前端、Node.js 中间层和 Spring Boot 后端三者之间网络可达
6. **技术栈调整**: 继续使用 Vue 3 + Element UI, Node.js + Express, Spring Boot + **MyBatis-Plus** (不使用 JPA)
7. **单一数据源**: Spring Boot 是唯一的数据源,Node.js 不维护自己的数据库
8. **同步操作**: 所有操作都是同步的,不需要消息队列或异步处理
9. **开发环境可用**: 本地开发环境已配置好所有必要的工具和依赖
10. **简单设计优先**: 避免引入复杂的设计模式,优先使用简单直接的实现方式

## Dependencies *(recommended)*

### External Dependencies

- **Spring Boot 后端服务**: 必须运行在可访问的地址(如 http://localhost:8080)
- **数据库系统**: MySQL 或 PostgreSQL,必须可访问且有足够权限
- **Node.js 运行环境**: v20.19.0+ 或 v22.12.0+
- **Element UI 组件库**: 前端 UI 组件
- **Axios**: 前端 HTTP 客户端
- **Spring Boot Starter Web**: 后端 REST API
- **MyBatis-Plus**: 数据库 ORM 和持久化框架 (不使用 JPA/Hibernate)

### Internal Dependencies

- **001-startup-scripts**: 依赖启动脚本功能,能够同时启动前后端服务进行集成测试
- **现有的 CORS 配置**: Node.js 必须已配置 CORS,允许前端跨域访问
- **现有的路由系统**: Vue Router 和 Express Router 必须可用

### Blocking Dependencies

- ⚠️ **数据库迁移脚本**: 必须先完成并测试通过,才能开始后端开发
- ⚠️ **Spring Boot API 接口定义**: 必须先确定接口规范,Node.js 才能实现代理转发
- ⚠️ **Node.js 代理层**: 必须先实现,前端才能进行集成测试

## Non-Functional Requirements *(recommended)*

### Performance

- **查询响应时间**: 单条规则查询 < 200ms,列表查询(含分页) < 500ms
- **创建/更新响应时间**: < 1 秒
- **并发支持**: 支持至少 50 个并发用户同时操作
- **数据库查询优化**: 为常用查询字段(如航线、舱位)创建索引

### Security

- **输入验证**: 所有用户输入必须经过验证和消毒,防止 SQL 注入和 XSS 攻击
- **API 认证**: (如果需要)Node.js 和 Spring Boot 之间的通信需要认证令牌
- **HTTPS**: 生产环境必须使用 HTTPS(开发环境可选)
- **敏感数据保护**: 如果规则包含敏感信息,需要加密存储

### Maintainability

- **代码注释**: 所有关键逻辑必须有中文注释
- **API 文档**: 使用 Swagger 或类似工具生成 Spring Boot API 文档 (可选,避免过度设计)
- **错误日志**: 所有错误必须记录到日志系统,便于排查问题
- **数据库迁移版本控制**: 使用简单的 SQL 脚本管理数据库版本 (优先简单方案,可选 Flyway)

### Usability

- **用户反馈**: 所有操作(成功或失败)必须有明确的用户提示
- **表单验证**: 实时验证用户输入,及时显示错误信息
- **加载状态**: 长时间操作显示加载指示器
- **响应式设计**: 界面适配不同屏幕尺寸(至少支持 1920x1080 和 1366x768)

### Reliability

- **事务完整性**: 使用数据库事务确保数据一致性
- **错误恢复**: API 调用失败时,前端能够优雅地处理并提示用户
- **数据备份**: 数据库迁移前必须完整备份
- **回滚计划**: 如果新系统出现重大问题,能够快速回滚到旧系统

## Technical Notes *(optional)*

### 数据库表结构 (简化设计)

**主表: baggage_pricing_rule**
- id (主键)
- route (航线,如 "PEK-SHA")
- cabin_class (舱位,如 "经济舱", "商务舱")
- base_price (基础价格)
- currency (货币代码,如 "CNY")
- effective_date (生效日期)
- expiry_date (失效日期)
- description (规则描述)
- created_at, updated_at

**统一关联表: baggage_limit** (合并件数和重量限制)
- id (主键)
- rule_id (外键 → baggage_pricing_rule.id)
- limit_type (限制类型: 'PIECE' 或 'WEIGHT')
- limit_value (限制值: 件数或重量kg)
- charge_amount (收费金额)
- is_free (是否免费)
- excess_charge_per_kg (超重单价, 仅 WEIGHT 类型使用)
- created_at, updated_at

**设计说明**:
- 通过 `limit_type` 字段区分件数限制 (PIECE) 和重量限制 (WEIGHT)
- `limit_value` 在 PIECE 类型时表示件数,在 WEIGHT 类型时表示重量(kg)
- 简化为单表设计,避免过度拆分

### Node.js 代理实现建议

```typescript
// server/src/routes/baggagePricing.ts
import express from 'express';
import axios from 'axios';

const router = express.Router();
const SPRING_BOOT_BASE_URL = process.env.SPRING_BOOT_URL || 'http://localhost:8080';

// 查询所有规则
router.get('/rules', async (req, res) => {
  try {
    const response = await axios.get(`${SPRING_BOOT_BASE_URL}/api/baggage-pricing/rules`, {
      params: req.query,
      timeout: 5000
    });
    res.json(response.data);
  } catch (error) {
    handleProxyError(error, res);
  }
});

// 创建规则
router.post('/rules', async (req, res) => {
  try {
    const response = await axios.post(`${SPRING_BOOT_BASE_URL}/api/baggage-pricing/rules`, req.body, {
      timeout: 5000
    });
    res.status(201).json(response.data);
  } catch (error) {
    handleProxyError(error, res);
  }
});

// 错误处理
function handleProxyError(error: any, res: express.Response) {
  if (error.response) {
    res.status(error.response.status).json(error.response.data);
  } else {
    res.status(500).json({ message: '后端服务不可用', error: error.message });
  }
}

export default router;
```

### Vue 前端实现建议 (修改现有页面)

**需要修改的内容**:
- 调整现有列表页面的数据模型,支持统一的 `limits` 数组 (包含 PIECE 和 WEIGHT 类型)
- 修改现有表单页面,使用单一的限制输入组件,通过下拉框选择类型
- 更新 Pinia store 的 API 调用,适配新的数据结构
- 不创建新的页面或组件,仅修改现有实现

## Clarifications

### Session 2025-11-12

**关键技术决策和约束 (明确指定)**:

- **Q1: UI实现方式** → A: 在现有页面修改,不创建新的UI页面。复用现有的列表和表单页面,仅调整数据模型和API调用。
- **Q2: 数据持久化技术** → A: 使用 MyBatis-Plus 实现数据库操作,不使用 JPA/Hibernate。
- **Q3: 限制表结构** → A: 件数限制和重量限制合并为一张表 `baggage_limit`,通过 `limit_type` 字段区分类型(PIECE/WEIGHT)。
- **Q4: 设计原则** → A: 避免过度设计,保持简单实用。优先满足核心功能需求,不引入不必要的复杂性。

---

## Open Questions *(optional)*

1. **历史数据迁移策略**: 现有数据库中是否有历史数据?如何迁移到新结构?是否需要保留旧表作为备份?
2. **现有UI页面路径**: 当前行李计价管理的页面文件路径是什么?需要修改哪些具体的 Vue 组件?
3. **认证授权**: 是否需要用户登录才能管理规则?如何集成现有的认证系统?
4. **规则冲突检测**: 如何处理多条规则适用于同一航线和舱位的情况?需要优先级机制吗?
5. **测试数据**: 开发和测试过程中使用真实数据还是模拟数据?

---

**Next Steps**:
1. 确认现有UI页面位置和需要修改的组件
2. 设计简化的数据库表结构 (主表 + 统一限制表)
3. 运行 `/speckit.plan` 生成实施计划 (基于 MyBatis-Plus)
4. 运行 `/speckit.tasks` 生成任务清单
5. 运行 `/speckit.implement` 开始实施
