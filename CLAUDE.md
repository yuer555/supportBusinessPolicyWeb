<!-- OPENSPEC:START -->
# OpenSpec Instructions

These instructions are for AI assistants working in this project.

Always open `@/openspec/AGENTS.md` when the request:
- Mentions planning or proposals (words like proposal, spec, change, plan)
- Introduces new capabilities, breaking changes, architecture shifts, or big performance/security work
- Sounds ambiguous and you need the authoritative spec before coding

Use `@/openspec/AGENTS.md` to learn:
- How to create and apply change proposals
- Spec format and conventions
- Project structure and guidelines

Keep this managed block so 'openspec update' can refresh the instructions.

<!-- OPENSPEC:END -->

# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 语言要求
全程使用中文对话

## Project Overview

A full-stack web application for managing business policies with:
- **Frontend**: Vue.js 3 with TypeScript, Vite, Vue Router, and Pinia, elementUI
- **Backend**: Node.js/Express with TypeScript
- **Architecture**: Client-server architecture with REST API communication

## Project Structure

```
.
├── client/              # Vue.js frontend
│   ├── src/
│   │   ├── App.vue     # Root component
│   │   ├── main.ts     # Application entry point
│   │   ├── assets/     # Static assets (images, styles)
│   │   ├── components/ # Reusable Vue components
│   │   ├── router/     # Vue Router configuration
│   │   ├── stores/     # Pinia state management stores
│   │   └── views/      # Page-level components
│   ├── package.json
│   └── vite.config.ts
│
├── server/              # Node.js/Express backend
│   ├── src/
│   │   └── index.ts    # Server entry point with Express setup
│   ├── package.json
│   └── tsconfig.json
│
└── package.json         # Root workspace scripts
```

## Development Commands

### Running the Application

From the **project root**:
- `npm run dev` - Run both client and server concurrently (recommended for development)
- `npm run dev:client` - Run only frontend on http://localhost:5173
- `npm run dev:server` - Run only backend on http://localhost:3000

From the **client directory**:
- `npm run dev` - Start Vite dev server with hot reload
- `npm run build` - Type-check and build for production
- `npm run preview` - Preview production build locally
- `npm run type-check` - Run TypeScript compiler type checking
- `npm run lint` - Lint and auto-fix code with ESLint

From the **server directory**:
- `npm run dev` - Start server with hot reload using nodemon and ts-node
- `npm run build` - Compile TypeScript to JavaScript in dist/
- `npm start` - Run compiled production server from dist/

### Testing

- `npm run test` - Run all tests (client and server)
- `npm run test:client` - Run client unit tests with Vitest
- From client directory: `npm run test:unit` - Run Vitest in watch mode

### Building for Production

- `npm run build` - Build both client and server
- `npm run build:client` - Build only client (outputs to client/dist)
- `npm run build:server` - Build only server (outputs to server/dist)

### 命令详细说明

#### `npm run dev` - 同时启动前后端 (推荐) 🎯

**功能**: 使用concurrently同时启动前端Vite服务器和后端Express服务器

**日志格式**:
- 前端日志显示为 `[前端]` (青色)
- 后端日志显示为 `[后端]` (黄色)

**使用场景**:
- 全栈功能开发
- 需要前后端通信的功能测试
- 完整的开发环境体验

**特性**:
- ✅ 热模块替换(HMR): 前端代码修改后自动更新(<3秒)
- ✅ 自动重启: 后端代码修改后nodemon自动重启(<5秒)
- ✅ 优雅停止: Ctrl+C同时停止两个服务

**示例**:
```bash
npm run dev
# 输出:
# [前端] VITE v7.1.11 ready in 234 ms
# [前端] ➜ Local:   http://localhost:5173/
# [后端] Server running on http://localhost:3000
```

#### `npm run dev:client` - 仅启动前端

**功能**: 仅启动Vite开发服务器

**使用场景**:
- UI组件开发
- 样式调整
- 使用模拟数据的前端开发
- 前端与已部署的后端API通信

**访问地址**: http://localhost:5173

**特性**:
- ✅ Vite快速热重载
- ✅ 不占用后端端口(3000)
- ✅ 可以配置代理到远程API

#### `npm run dev:server` - 仅启动后端

**功能**: 仅启动Express开发服务器

**使用场景**:
- API开发和测试
- 使用Postman/curl测试接口
- 后端逻辑调试
- 不需要前端界面的开发工作

**访问地址**: http://localhost:3000

**特性**:
- ✅ nodemon自动重启
- ✅ TypeScript支持(ts-node)
- ✅ 不占用前端端口(5173)

**测试健康检查**:
```bash
curl http://localhost:3000/api/health
```

#### `npm run build` - 构建生产版本

**功能**: 按顺序构建前端和后端的生产版本

**构建流程**:
1. 前端构建: TypeScript类型检查 → Vite生产构建
2. 后端构建: TypeScript编译为JavaScript

**输出目录**:
- `client/dist/` - 前端静态文件(HTML, JS, CSS)
- `server/dist/` - 后端编译后的JavaScript文件

**验证构建**:
```bash
npm run build
# 检查输出
ls -la client/dist
ls -la server/dist
```

**启动生产服务器**:
```bash
npm run start:server
```

### 常见问题排查

#### 端口已被占用

**错误信息**:
```
Error: listen EADDRINUSE: address already in use :::3000
```

**解决方案**:

**选项1**: 停止占用端口的进程
```bash
# macOS/Linux
lsof -ti:3000 | xargs kill -9
lsof -ti:5173 | xargs kill -9

# Windows (PowerShell)
Get-Process -Id (Get-NetTCPConnection -LocalPort 3000).OwningProcess | Stop-Process
Get-Process -Id (Get-NetTCPConnection -LocalPort 5173).OwningProcess | Stop-Process
```

**选项2**: 更改端口配置
- 后端: 在`server/.env`中设置`PORT=4000`
- 前端: Vite会自动尝试下一个可用端口(5174, 5175...)

#### 依赖缺失错误

**错误信息**:
```
Error: Cannot find module 'xxx'
```

**解决方案**:
```bash
# 重新安装所有依赖
npm install
cd client && npm install
cd ../server && npm install
```

#### Ctrl+C无法停止服务

**症状**: 按Ctrl+C后服务仍在运行

**解决方案**:

**方法1**: 再次按Ctrl+C(有时需要按两次)

**方法2**: 手动清理进程
```bash
# macOS/Linux
pkill -f "vite"
pkill -f "nodemon"

# Windows (PowerShell)
Get-Process | Where-Object {$_.ProcessName -like "*node*"} | Stop-Process
```

#### 前端无法访问后端API (CORS错误)

**症状**: 浏览器控制台显示CORS错误

**检查清单**:
1. ✅ 确认后端服务正在运行: `curl http://localhost:3000/api/health`
2. ✅ 检查CORS配置已启用(server/src/index.ts中已配置)
3. ✅ 确认API请求URL正确(应该是`http://localhost:3000/api/...`)

#### 构建失败 - TypeScript类型错误

**症状**: `npm run build`失败并显示类型错误

**解决方案**:
```bash
# 前端类型检查
cd client
npm run type-check

# 修复类型错误后重新构建
npm run build
```

#### 热重载不工作

**前端热重载失败**:
- 检查浏览器控制台是否有错误
- 尝试刷新浏览器
- 重启Vite服务器

**后端自动重启失败**:
- 检查文件是否在`server/src/`目录下
- 检查nodemon配置(server/package.json)
- 重启后端服务器

#### 构建产物未更新

**症状**: 运行`npm run build`后文件没有变化

**解决方案**:
```bash
# 清理旧的构建产物
rm -rf client/dist server/dist

# 重新构建
npm run build
```

#### 内存不足或性能问题

**症状**: 启动很慢或系统卡顿

**检查**:
- 关闭其他占用资源的应用
- 检查是否有多个node进程运行(`ps aux | grep node`)
- 清理node_modules并重新安装

**优化**:
```bash
# 清理缓存
npm cache clean --force

# 仅启动需要的服务
npm run dev:client  # 或 npm run dev:server
```

## Architecture Notes

### Frontend (Vue.js)

- **State Management**: Uses Pinia for global state. Stores are located in `client/src/stores/`
- **Routing**: Vue Router configured in `client/src/router/`
- **Components**:
  - Reusable components in `client/src/components/`
  - Page-level components (routes) in `client/src/views/`
- **API Communication**: Make API calls to backend at `http://localhost:3000/api/`
- **Build Tool**: Vite with HMR (Hot Module Replacement)
- **Testing**: Vitest for unit tests

### Backend (Express)

- **Entry Point**: `server/src/index.ts`
- **Middleware**: CORS enabled for cross-origin requests, JSON body parsing
- **Environment**: Configuration via .env file (copy from .env.example)
- **API Structure**: RESTful API with `/api/` prefix
- **Health Check**: `GET /api/health` endpoint for server status
- **TypeScript**: Compiles to CommonJS in `server/dist/`

### API Communication

- Frontend runs on port 5173 (Vite default)
- Backend runs on port 3000 (configurable via SERVER_PORT in .env)
- CORS is configured to allow frontend-to-backend communication
- API endpoints should be prefixed with `/api/`

## Environment Variables

Backend environment variables (create `server/.env` from `server/.env.example`):
- `PORT` - Server port (default: 3000)

## Code Patterns

### Adding a New API Endpoint

1. Add route handler in `server/src/index.ts` (or create separate route files)
2. Use TypeScript types for request/response
3. Follow RESTful conventions (GET, POST, PUT, DELETE)
4. Prefix all API routes with `/api/`

Example:
```typescript
app.get('/api/policies', (req: Request, res: Response) => {
  // Handler logic
});
```

### Adding a New Vue Component

1. Create component in `client/src/components/` for reusable components
2. Create component in `client/src/views/` for page-level components
3. Use `<script setup lang="ts">` for composition API
4. Define props and emits with TypeScript types
5. Add route in `client/src/router/` if it's a page component

### Adding a New Pinia Store

1. Create store file in `client/src/stores/`
2. Use composition API style with `defineStore`
3. Export state, getters, and actions
4. Import and use in components via `useStoreName()`

## TypeScript Configuration

- **Client**: Uses `@vue/tsconfig` base configuration with strict mode
- **Server**: Target ES2020, CommonJS modules, strict type checking enabled
- Both projects use separate tsconfig.json files for isolation

## Linting and Code Quality

- **ESLint**: Configured for Vue 3 and TypeScript in client
- **Conventions**:
  - Use TypeScript for all new code
  - Use composition API (`<script setup>`) for Vue components
  - Define explicit types for function parameters and return values
  - Use async/await for asynchronous operations

## Node Version

- Recommended: Node.js v20.19.0 or v22.12.0+
- Check with: `node --version`

## Active Technologies
- Node.js (^20.19.0 || >=22.12.0), npm scripts (001-startup-scripts)
- N/A (此功能不涉及数据存储) (001-startup-scripts)

## Recent Changes
- 001-startup-scripts: Added Node.js (^20.19.0 || >=22.12.0), npm scripts
