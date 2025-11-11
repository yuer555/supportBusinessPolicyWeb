# 快速入门: 启动命令脚本

**功能**: 001-startup-scripts
**创建日期**: 2025-11-11
**目标用户**: 项目开发者

## 概述

本功能为项目添加了统一的启动命令脚本,使开发者能够通过简单的npm命令管理前后端开发环境和生产构建。

## 前置要求

- Node.js: v20.19.0+ 或 v22.12.0+
- npm: 随Node.js安装
- 已运行: `npm install` (在项目根目录)

## 核心命令

### 开发模式

#### 1. 启动完整开发环境

```bash
npm run dev
```

**作用**: 同时启动前端(Vite)和后端(Express)开发服务器

**输出示例**:
```
[前端] VITE v7.1.11 ready in 234 ms
[前端] ➜ Local:   http://localhost:5173/
[后端] Server running on http://localhost:3000
```

**特性**:
- 前端热模块替换(HMR): 代码修改后自动更新,无需刷新
- 后端自动重启: 代码修改后nodemon自动重启服务器
- 彩色日志输出: 前端(青色)和后端(黄色)日志易于区分
- 优雅停止: 按`Ctrl+C`可同时停止两个服务

#### 2. 仅启动前端

```bash
npm run dev:client
```

**使用场景**:
- 仅开发UI界面和样式
- 使用模拟数据进行前端开发
- 后端API由其他开发者维护

**访问地址**: http://localhost:5173

#### 3. 仅启动后端

```bash
npm run dev:server
```

**使用场景**:
- 开发和测试API端点
- 使用Postman或curl测试后端接口
- 调试服务器端逻辑

**访问地址**: http://localhost:3000

### 生产构建

#### 1. 构建完整项目

```bash
npm run build
```

**作用**: 按顺序构建前端和后端的生产版本

**输出位置**:
- 前端: `client/dist/` - 静态文件(HTML, JS, CSS)
- 后端: `server/dist/` - 编译后的JavaScript文件

**构建步骤**:
1. 前端: Vue类型检查 → Vite生产构建
2. 后端: TypeScript编译为JavaScript

#### 2. 仅构建前端

```bash
npm run build:client
```

**输出**: `client/dist/`

#### 3. 仅构建后端

```bash
npm run build:server
```

**输出**: `server/dist/`

### 其他命令

#### 启动生产服务器

```bash
npm run start:server
```

**前置条件**: 必须先运行`npm run build:server`

**作用**: 运行已编译的生产服务器(从`server/dist/index.js`)

#### 运行测试

```bash
npm test          # 运行前端和后端测试
npm run test:client  # 仅运行前端测试(Vitest)
```

#### 代码质量检查

```bash
npm run lint      # 运行ESLint检查前端代码
```

## 典型工作流

### 场景 1: 全栈功能开发

```bash
# 1. 启动开发环境
npm run dev

# 2. 开发代码(自动热重载)
# 修改 client/src/ 或 server/src/ 中的文件

# 3. 停止服务
# 按 Ctrl+C
```

### 场景 2: 前端UI开发

```bash
# 1. 仅启动前端
npm run dev:client

# 2. 开发UI组件
# 修改 client/src/components/ 或 client/src/views/

# 3. 使用模拟数据或已部署的API
```

### 场景 3: 后端API开发

```bash
# 1. 仅启动后端
npm run dev:server

# 2. 使用API测试工具
curl http://localhost:3000/api/health

# 3. 开发API端点
# 修改 server/src/index.ts
```

### 场景 4: 发布准备

```bash
# 1. 运行代码检查
npm run lint

# 2. 构建生产版本
npm run build

# 3. 测试生产构建
npm run start:server
# 手动打开 client/dist/index.html 或配置静态文件服务
```

## 环境配置

### 端口配置

默认端口:
- 前端: `5173` (Vite默认)
- 后端: `3000`

#### 修改后端端口

创建或编辑 `server/.env`:

```env
PORT=4000
```

然后重启服务器。

#### 修改前端端口

Vite会自动检测端口冲突并尝试下一个可用端口(5174, 5175...)。

手动指定端口,编辑 `client/vite.config.ts`:

```typescript
export default defineConfig({
  server: {
    port: 8080
  }
})
```

## 常见问题

### Q1: 端口已被占用

**错误信息**:
```
Error: listen EADDRINUSE: address already in use :::3000
```

**解决方案**:

**选项 1**: 找到并停止占用端口的进程

```bash
# macOS/Linux
lsof -ti:3000 | xargs kill -9

# Windows (PowerShell)
Get-Process -Id (Get-NetTCPConnection -LocalPort 3000).OwningProcess | Stop-Process
```

**选项 2**: 更改端口(见上文"端口配置")

### Q2: 前端访问后端API失败(CORS错误)

**检查清单**:
1. 确保后端服务正在运行: `http://localhost:3000/api/health`
2. 检查CORS配置是否启用(server/src/index.ts)
3. 确认前端API请求地址正确

后端已配置CORS,应自动允许前端访问。

### Q3: 缺少node_modules错误

**错误信息**:
```
Error: Cannot find module 'xxx'
```

**解决方案**:

```bash
# 根目录
npm install

# 或分别安装
cd client && npm install
cd ../server && npm install
```

### Q4: TypeScript类型错误

**场景**: 构建失败,显示类型错误

**解决方案**:

```bash
# 前端类型检查
cd client
npm run type-check

# 修复类型错误后重新构建
npm run build
```

### Q5: Ctrl+C无法停止服务

**解决方案**:

**选项 1**: 再次按Ctrl+C(有时需要两次)

**选项 2**: 手动清理进程

```bash
# macOS/Linux
pkill -f "vite"
pkill -f "nodemon"

# Windows (PowerShell)
Get-Process | Where-Object {$_.ProcessName -like "*node*"} | Stop-Process
```

### Q6: 构建成功但文件未更新

**解决方案**: 清理构建缓存

```bash
# 删除构建产物
rm -rf client/dist server/dist

# 重新构建
npm run build
```

## 性能预期

根据项目配置,正常情况下:

- **完整启动时间**: 5-10秒
- **前端热重载**: <1秒
- **后端重启**: 2-5秒
- **完整构建**: 2-4分钟

如果超出预期,检查:
1. 系统资源(CPU/内存是否充足)
2. 是否有大量未提交的修改
3. node_modules是否需要重新安装

## 进一步阅读

- **项目说明**: 查看 `CLAUDE.md` 了解完整的开发指南
- **功能规格**: 查看 `specs/001-startup-scripts/spec.md` 了解功能需求
- **技术研究**: 查看 `specs/001-startup-scripts/research.md` 了解技术决策

## 支持

遇到问题?

1. 检查本文档的"常见问题"部分
2. 查看终端错误输出获取线索
3. 参考CLAUDE.md中的详细开发指南
4. 联系团队获取帮助

---

**最后更新**: 2025-11-11
**版本**: 1.0.0
