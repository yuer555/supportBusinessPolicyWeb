# Project Context

## Purpose
商业政策管理系统(Support Business Policy Web)是一个全栈Web应用,用于管理和维护企业业务政策。系统提供完整的CRUD功能,支持政策的创建、查询、更新和删除操作,并提供友好的用户界面进行政策管理。

**核心目标**:
- 集中管理企业业务政策
- 提供直观的Web界面进行政策操作
- 支持行李计价等业务规则管理
- 确保数据一致性和系统可维护性

## Tech Stack

### 前端 (Client)
- **框架**: Vue.js 3 (Composition API)
- **语言**: TypeScript
- **构建工具**: Vite 7.1.11+
- **路由**: Vue Router
- **状态管理**: Pinia
- **UI框架**: Element UI
- **测试**: Vitest (单元测试)
- **代码规范**: ESLint (Vue 3 + TypeScript 配置)

### 后端 (Server)
- **运行时**: Node.js (^20.19.0 || >=22.12.0)
- **框架**: Express.js
- **语言**: TypeScript
- **开发工具**: nodemon + ts-node (热重载)
- **编译目标**: ES2020, CommonJS

### 开发工具链
- **包管理器**: npm
- **并发运行**: concurrently (同时启动前后端)
- **类型检查**: TypeScript strict mode

## Project Conventions

### Code Style

**TypeScript规范**:
- 所有新代码必须使用 TypeScript
- 启用严格类型检查(strict mode)
- 显式定义函数参数和返回值类型
- 避免使用 `any` 类型,优先使用具体类型或泛型

**Vue组件规范**:
- 使用 Composition API (`<script setup lang="ts">`)
- Props 和 Emits 必须有 TypeScript 类型定义
- 组件文件使用 `.vue` 扩展名
- 使用单文件组件(SFC)结构

**命名约定**:
- 组件文件: PascalCase (例如: `UserProfile.vue`)
- 工具函数: camelCase
- 常量: UPPER_SNAKE_CASE
- 类型/接口: PascalCase (例如: `UserData`, `ApiResponse`)

**异步操作**:
- 使用 `async/await` 而不是 Promise 链
- 适当处理错误(try-catch)

**代码组织**:
- 复用组件: `client/src/components/`
- 页面组件: `client/src/views/`
- Pinia stores: `client/src/stores/`
- 路由配置: `client/src/router/`
- 静态资源: `client/src/assets/`

### Architecture Patterns

**前后端分离架构**:
- 前端: 运行在 `http://localhost:5173` (Vite开发服务器)
- 后端: 运行在 `http://localhost:3000` (Express API服务器)
- 通信: RESTful API (JSON格式)
- CORS: 已配置支持跨域请求

**API设计规范**:
- 所有API端点使用 `/api/` 前缀
- 遵循 RESTful 约定:
  - GET: 查询资源
  - POST: 创建资源
  - PUT: 更新资源
  - DELETE: 删除资源
- 健康检查端点: `GET /api/health`

**状态管理模式**:
- 使用 Pinia 进行全局状态管理
- Store 使用 Composition API 风格(`defineStore`)
- 导出 state, getters, actions
- 组件中通过 `useStoreName()` 使用

**目录结构**:
```
.
├── client/              # Vue.js 前端
│   ├── src/
│   │   ├── App.vue     # 根组件
│   │   ├── main.ts     # 应用入口
│   │   ├── assets/     # 静态资源
│   │   ├── components/ # 可复用组件
│   │   ├── router/     # 路由配置
│   │   ├── stores/     # Pinia状态管理
│   │   └── views/      # 页面级组件
│   ├── package.json
│   └── vite.config.ts
│
├── server/              # Node.js/Express 后端
│   ├── src/
│   │   └── index.ts    # 服务器入口
│   ├── package.json
│   └── tsconfig.json
│
└── package.json         # 根工作区脚本
```

### Testing Strategy

**单元测试**:
- 前端: 使用 Vitest 进行单元测试
- 测试文件位置: 与被测试组件同目录
- 运行命令: `npm run test:unit` (watch模式)

**类型检查**:
- 前端类型检查: `npm run type-check` (client目录)
- 构建时自动进行类型检查
- 使用 TypeScript 编译器进行严格类型检查

**测试覆盖目标**:
- 关键业务逻辑必须有单元测试
- 复用组件应有测试覆盖
- API端点应进行集成测试

### Git Workflow

**分支策略**:
- 主分支: `001-startup-scripts` (主开发分支)
- 功能分支: 按功能编号命名,例如 `002-baggage-pricing-refactor`
- 分支命名格式: `{编号}-{功能描述-kebab-case}`

**当前活跃分支**:
- `002-baggage-pricing-refactor` (行李计价系统重构)

**提交约定**:
- 使用常规提交格式(Conventional Commits)
- 类型: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`
- 格式: `<type>: <description>`
- 示例:
  - `feat: 完成行李计价系统重构 (MVP)`
  - `fix: 修复编译和运行时错误,成功启动所有服务`
  - `docs: 添加字符集修复总结文档`

**提交消息语言**: 中文

## Domain Context

**业务领域**: 商业政策管理

**核心业务实体**:
- **政策(Policy)**: 企业业务规则和策略定义
- **行李计价(Baggage Pricing)**: 航空行李计费规则系统

**业务场景**:
- 政策的全生命周期管理(创建、查询、更新、删除)
- 行李计价规则的配置和计算
- 政策版本管理和历史记录

**数据特点**:
- 需要处理数据库字符集问题(已修复UTF-8编码)
- 涉及复杂的业务规则计算
- 需要保证数据一致性

## Important Constraints

**技术约束**:
- Node.js 版本: 必须使用 ^20.19.0 或 >=22.12.0
- TypeScript strict mode 必须启用
- 前端必须使用 Vue 3 Composition API,不使用 Options API

**开发约束**:
- 全程使用中文进行沟通和文档编写
- 不允许使用 emoji 除非明确要求
- 新代码必须使用 TypeScript
- 必须遵循 ESLint 规则

**数据约束**:
- 数据库字符集已统一为 UTF-8
- 需要处理字符编码问题
- 数据迁移需要特别注意字符集兼容性

**性能约束**:
- 前端 HMR(热模块替换)应在 3 秒内完成
- 后端自动重启应在 5 秒内完成
- 构建产物应优化打包体积

## External Dependencies

**前端依赖**:
- Vue 3 生态系统(Vue Router, Pinia)
- Element UI 组件库
- Vite 构建工具链
- Vitest 测试框架

**后端依赖**:
- Express.js Web框架
- CORS 中间件(跨域支持)
- 环境变量管理(.env配置)

**开发依赖**:
- TypeScript 编译器
- ESLint (代码检查)
- nodemon (后端热重载)
- ts-node (TypeScript运行时)
- concurrently (并发任务运行)

**端口分配**:
- 前端开发服务器: 5173 (Vite默认)
- 后端API服务器: 3000 (可通过 SERVER_PORT 配置)

**配置文件**:
- 环境变量: `server/.env` (从 `server/.env.example` 复制)
- TypeScript: 前后端各自的 `tsconfig.json`
- Vite: `client/vite.config.ts`
- ESLint: 客户端ESLint配置

**数据库**:
- 类型: mysql
- 字符集: UTF-8 (已修复字符集问题)
