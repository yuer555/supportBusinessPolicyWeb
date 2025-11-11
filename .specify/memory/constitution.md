<!--
Sync Impact Report - Constitution Update
Version Change: N/A → 1.0.0
Modified Principles: N/A (initial version)
Added Sections: All sections (initial creation)
Removed Sections: N/A

Templates Status:
✅ plan-template.md - Aligned with constitution principles (TypeScript strict mode, testing framework)
✅ spec-template.md - Aligned with user-story driven approach and requirements structure
✅ tasks-template.md - Aligned with phase-based implementation and independent testing
✅ CLAUDE.md - Consistent with language requirements and development patterns

Follow-up TODOs: None
-->

# Support Business Policy Web 项目宪章

## 核心原则

### I. TypeScript优先与类型安全
所有新代码必须使用TypeScript编写;前端和后端均启用strict模式的类型检查;函数参数和返回值必须有明确的类型定义;避免使用any类型,除非有充分的技术理由。

**理由**: TypeScript的严格类型系统可以在编译时捕获大量错误,减少运行时bug,提高代码可维护性和重构安全性。对于企业级业务政策管理系统,数据准确性至关重要。

### II. 组合式API优先 (Vue 3)
所有Vue组件必须使用组合式API (`<script setup lang="ts">`);优先使用组合式函数(composables)实现逻辑复用;Props和Emits必须使用TypeScript类型定义;遵循Vue 3最佳实践和响应式系统规范。

**理由**: 组合式API提供更好的类型推断、逻辑复用和代码组织能力。对于复杂的业务表单和数据交互场景,组合式API能够更清晰地表达业务逻辑。

### III. RESTful API设计规范
所有API端点必须遵循RESTful设计原则;使用正确的HTTP方法(GET/POST/PUT/DELETE);所有API路由必须以 `/api/` 为前缀;返回适当的HTTP状态码和统一的错误响应格式。

**理由**: 统一的API设计规范降低前后端协作成本,提高API的可预测性和可维护性。RESTful设计是行业标准,便于团队协作和系统扩展。

### IV. 组件分层与职责分离
可复用组件放置在 `client/src/components/`;页面级组件放置在 `client/src/views/`;状态管理使用Pinia存储在 `client/src/stores/`;路由配置集中在 `client/src/router/`;严格区分展示组件和容器组件。

**理由**: 清晰的目录结构和职责分离使代码库易于导航和维护。随着业务政策类型的增加,良好的分层架构能够支持系统的可持续发展。

### V. 数据验证双重保障
前端必须进行表单验证,提供即时用户反馈;后端必须在保存前进行独立验证,不信任前端数据;使用Element Plus的验证规则与后端验证逻辑保持一致;关键业务逻辑(如重复检测、数据冲突)必须在后端实现。

**理由**: 双重验证确保数据完整性和安全性。前端验证提升用户体验,后端验证防止恶意请求和数据损坏,这对业务政策管理系统的数据准确性至关重要。

### VI. 测试可选但鼓励
测试不是强制要求,仅在明确需要时编写;如果编写测试,前端使用Vitest,后端使用适当的测试框架;关键业务逻辑(如价格计算、冲突检测)建议编写单元测试;复杂的用户流程建议编写集成测试。

**理由**: 平衡开发速度与代码质量。对于快速迭代的业务系统,不强制要求全面测试覆盖,但关键业务逻辑应有测试保护,防止回归问题。

### VII. 中文优先的用户体验
用户界面文本、提示信息、错误消息必须使用中文;代码注释和文档使用中文编写;使用Element Plus UI组件库(原生支持中文);API响应消息支持中文本地化。

**理由**: 项目面向中文用户,中文优先的设计减少用户认知负担,提高系统可用性。Element Plus作为国内主流UI库,提供更好的中文支持和本地化体验。

## 技术栈约束

### 前端技术栈
- **框架**: Vue.js 3 (组合式API)
- **类型系统**: TypeScript (strict模式)
- **构建工具**: Vite (支持HMR热模块替换)
- **路由**: Vue Router
- **状态管理**: Pinia
- **UI组件库**: Element Plus
- **测试框架**: Vitest (可选)
- **代码质量**: ESLint

### 后端技术栈
- **运行时**: Node.js (v20.19.0+ 或 v22.12.0+)
- **框架**: Express
- **类型系统**: TypeScript (strict模式,target ES2020)
- **模块系统**: CommonJS
- **中间件**: CORS, body-parser (JSON)
- **环境配置**: dotenv

### 开发环境要求
- 前端开发服务器: `http://localhost:5173` (Vite默认)
- 后端API服务器: `http://localhost:3000` (可通过环境变量配置)
- CORS已配置支持前后端跨域通信
- 使用 `npm run dev` 同时启动前后端开发服务器

## 开发工作流

### 新功能开发流程
1. **规划阶段**: 在 `.specify/` 目录下创建功能规范文档
2. **前端实现**:
   - 在 `client/src/views/` 创建页面组件
   - 在 `client/src/components/` 创建可复用组件
   - 在 `client/src/stores/` 创建Pinia状态管理(如需要)
   - 在 `client/src/router/` 配置路由
3. **后端实现**:
   - 在 `server/src/` 添加API路由和处理逻辑
   - 使用TypeScript类型定义请求/响应
   - 实现数据验证和业务逻辑
4. **集成测试**: 前后端联调,确保API通信正常
5. **代码审查**: 使用ESLint检查代码质量

### API开发规范
- 所有API路由必须以 `/api/` 为前缀
- 使用明确的HTTP方法表达操作意图:
  - GET: 查询数据
  - POST: 创建新资源
  - PUT: 更新现有资源
  - DELETE: 删除资源
- 路径参数使用 `:id` 格式
- 查询参数用于过滤和分页
- 请求体和响应体使用JSON格式

### 组件开发规范
- 使用 `<script setup lang="ts">` 语法
- 使用 `defineProps` 和 `defineEmits` 定义组件接口
- 复杂逻辑抽取到组合式函数(composables)
- 样式使用 `<style scoped>` 避免污染
- 优先使用Element Plus组件,保持UI一致性

### 代码质量标准
- 运行 `npm run type-check` 确保类型检查通过
- 运行 `npm run lint` 修复代码风格问题
- 代码审查关注:
  - 类型安全性(避免any)
  - 错误处理完整性
  - API接口一致性
  - 中文文案准确性

## 治理规则

### 宪章优先级
本宪章定义的原则和规范优先于其他所有开发实践;如有冲突,以本宪章为准;修改本宪章需要经过团队讨论和文档化流程。

### 修订流程
1. **提案阶段**: 提出修订理由和具体内容
2. **讨论阶段**: 团队评审修订影响范围
3. **文档阶段**: 更新宪章版本号和修订记录
4. **同步阶段**: 更新相关模板和文档保持一致
5. **迁移阶段**: 如有必要,制定现有代码的迁移计划

### 版本控制
- **版本格式**: MAJOR.MINOR.PATCH (语义化版本)
- **MAJOR**: 向后不兼容的治理规则或原则移除/重新定义
- **MINOR**: 新增原则/章节或实质性扩展指导
- **PATCH**: 澄清说明、措辞优化、错别字修正等非语义变更

### 合规性审查
- 所有PR必须遵守本宪章定义的原则
- 复杂度增加(如引入新技术栈)必须提供充分理由
- 违反宪章的代码变更需要在PR中明确说明豁免理由
- 定期(每季度)审查宪章与实际开发实践的一致性

### 运行时开发指导
- 参考 `CLAUDE.md` 获取具体的开发命令和代码模式
- 参考 `README.md` 了解项目结构和快速开始指南
- 参考 `.specify/templates/` 下的模板进行功能规划和任务分解

**版本**: 1.0.0 | **批准日期**: 2025-11-10 | **最后修订**: 2025-11-10
