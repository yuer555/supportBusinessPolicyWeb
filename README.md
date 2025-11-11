# Support Business Policy Web

A full-stack web application for managing business policies, built with Vue.js, TypeScript, and Node.js/Express.

## Project Structure

```
.
├── client/          # Vue.js frontend application
├── server/          # Node.js/Express backend API
├── package.json     # Root package.json with workspace scripts
└── README.md        # This file
```

## Prerequisites

- Node.js (v16 or higher recommended)
- npm or yarn

## Getting Started

1. Install root dependencies:
   ```bash
   npm install
   ```

2. Install client and server dependencies:
   ```bash
   cd client && npm install
   cd ../server && npm install
   ```

3. Set up environment variables:
   ```bash
   cp server/.env.example server/.env
   ```

4. Run the development servers:
   ```bash
   npm run dev
   ```

   This will start both the frontend (default: http://localhost:5173) and backend (default: http://localhost:3000) servers.

## Available Scripts

### Root Level
- `npm run dev` - Run both client and server in development mode
- `npm run dev:client` - Run only the client in development mode
- `npm run dev:server` - Run only the server in development mode
- `npm run build` - Build both client and server for production
- `npm run test` - Run tests for both client and server

### Client (Vue.js)
- `npm run dev` - Start Vite dev server
- `npm run build` - Build for production
- `npm run preview` - Preview production build
- `npm run test:unit` - Run unit tests with Vitest
- `npm run lint` - Lint code with ESLint

### Server (Node.js/Express)
- `npm run dev` - Start server with hot reload (nodemon)
- `npm run build` - Compile TypeScript to JavaScript
- `npm start` - Run compiled production server

## Tech Stack

### Frontend
- Vue.js 3
- TypeScript
- Vite
- Vue Router
- Pinia (State Management)
- Vitest (Testing)
- ESLint

### Backend
- Node.js
- Express
- TypeScript
- CORS
- dotenv

### UI Framework
- Element Plus (中文优先的 UI 组件库)

## Features

### 行李报价管理 (Luggage Pricing Management)

完整的机票行李报价管理系统，包含以下功能：

**列表页面**:
- 多条件搜索筛选（行李价格ID、价格政策、航司、出发/到达、价格状态、是否临期）
- 数据列表展示（分页、排序）
- 批量操作（挂起、删除）
- 单项操作（复制、修改、挂起）

**详情页面**:
- 完整的表单录入和编辑
- 两种计量方式：记件/记重
- 支持复杂的出发/到达地址配置
- 行李规格尺寸配置
- 操作记录追踪

**校验功能**:
- 前端表单验证
- 后端保存前校验
- 重复价格策略检测
- 航司代码自动转大写
- 临期状态自动判断

## API Endpoints

### 行李报价 API

- `GET /api/luggage-pricing` - 获取行李报价列表（支持分页和筛选）
- `GET /api/luggage-pricing/:id` - 获取单个行李报价详情
- `POST /api/luggage-pricing` - 创建新的行李报价
- `PUT /api/luggage-pricing/:id` - 更新行李报价
- `DELETE /api/luggage-pricing/:id` - 删除行李报价（软删除）
- `PUT /api/luggage-pricing/:id/suspend` - 挂起行李报价
- `POST /api/luggage-pricing/batch/suspend` - 批量挂起
- `POST /api/luggage-pricing/batch/delete` - 批量删除
- `POST /api/luggage-pricing/validate` - 校验价格策略（检查冲突）
- `POST /api/luggage-pricing/:id/copy` - 复制行李报价

## Development

The application uses a client-server architecture:
- Frontend communicates with backend via REST API
- Backend serves on port 3000 (configurable via .env)
- Frontend dev server runs on port 5173 (Vite default)
- Data is currently stored in memory (can be easily migrated to database)
