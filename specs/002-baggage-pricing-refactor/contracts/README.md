# API Contracts: 行李计价系统

**Feature**: 002-baggage-pricing-refactor
**Date**: 2025-11-12

---

## 概述

本目录包含行李计价系统的 API 契约定义。

### 文件说明

- **openapi.yaml**: OpenAPI 3.0 规范文件,定义所有 REST API 端点
- **README.md**: 本文件,提供 API 使用指南

---

## API 架构

```
┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│  Vue 前端   │ ───▶ │  Node.js    │ ───▶ │ Spring Boot │
│  (Axios)    │      │  中间层     │      │  后端       │
└─────────────┘      └─────────────┘      └─────────────┘
   localhost:5173      localhost:3000       localhost:8080
```

**调用链路**:
1. 前端发起请求到 Node.js 中间层 (`http://localhost:3000`)
2. Node.js 转发请求到 Spring Boot 后端 (`http://localhost:8080`)
3. Spring Boot 处理业务逻辑,访问数据库
4. 响应数据沿原路返回

---

## API 端点

### 基础 URL

- **Node.js 中间层**: `http://localhost:3000`
- **Spring Boot 后端**: `http://localhost:8080`

### 端点列表

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/baggage-pricing/rules` | 查询所有规则 (支持分页和过滤) |
| GET | `/api/baggage-pricing/rules/:id` | 查询单条规则 |
| POST | `/api/baggage-pricing/rules` | 创建新规则 |
| PUT | `/api/baggage-pricing/rules/:id` | 更新规则 |
| DELETE | `/api/baggage-pricing/rules/:id` | 删除规则 |

---

## 使用示例

### 1. 查询所有规则

**请求**:
```bash
curl -X GET "http://localhost:3000/api/baggage-pricing/rules?page=0&size=20" \
  -H "Content-Type: application/json"
```

**响应**:
```json
{
  "content": [
    {
      "id": 1,
      "route": "PEK-SHA",
      "cabinClass": "经济舱",
      "basePrice": 100.00,
      "currency": "CNY",
      "effectiveDate": "2025-01-01",
      "expiryDate": null,
      "description": "北京-上海经济舱行李规则",
      "pieceLimits": [
        {
          "id": 1,
          "pieceCount": 1,
          "chargeAmount": 0.00,
          "isFree": true
        }
      ],
      "weightLimits": [
        {
          "id": 1,
          "weightLimitKg": 23.00,
          "chargeAmount": 0.00,
          "excessChargePerKg": 10.00
        }
      ],
      "createdAt": "2025-11-12T10:00:00Z",
      "updatedAt": "2025-11-12T10:00:00Z"
    }
  ],
  "page": {
    "size": 20,
    "number": 0,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

### 2. 创建新规则

**请求**:
```bash
curl -X POST "http://localhost:3000/api/baggage-pricing/rules" \
  -H "Content-Type: application/json" \
  -d '{
    "route": "PEK-SHA",
    "cabinClass": "经济舱",
    "basePrice": 100.00,
    "currency": "CNY",
    "effectiveDate": "2025-01-01",
    "description": "北京-上海经济舱行李规则",
    "pieceLimits": [
      {
        "pieceCount": 1,
        "chargeAmount": 0.00,
        "isFree": true
      },
      {
        "pieceCount": 2,
        "chargeAmount": 100.00,
        "isFree": false
      }
    ],
    "weightLimits": [
      {
        "weightLimitKg": 23.00,
        "chargeAmount": 0.00,
        "excessChargePerKg": 10.00
      }
    ]
  }'
```

**响应** (201 Created):
```json
{
  "id": 2,
  "route": "PEK-SHA",
  "cabinClass": "经济舱",
  "basePrice": 100.00,
  "currency": "CNY",
  "effectiveDate": "2025-01-01",
  "description": "北京-上海经济舱行李规则",
  "pieceLimits": [
    {
      "id": 3,
      "pieceCount": 1,
      "chargeAmount": 0.00,
      "isFree": true
    },
    {
      "id": 4,
      "pieceCount": 2,
      "chargeAmount": 100.00,
      "isFree": false
    }
  ],
  "weightLimits": [
    {
      "id": 2,
      "weightLimitKg": 23.00,
      "chargeAmount": 0.00,
      "excessChargePerKg": 10.00
    }
  ],
  "createdAt": "2025-11-12T11:00:00Z",
  "updatedAt": "2025-11-12T11:00:00Z"
}
```

### 3. 更新规则

**请求**:
```bash
curl -X PUT "http://localhost:3000/api/baggage-pricing/rules/2" \
  -H "Content-Type: application/json" \
  -d '{
    "route": "PEK-SHA",
    "cabinClass": "经济舱",
    "basePrice": 120.00,
    "currency": "CNY",
    "effectiveDate": "2025-01-01",
    "description": "北京-上海经济舱行李规则 (更新后)",
    "pieceLimits": [
      {
        "pieceCount": 1,
        "chargeAmount": 0.00,
        "isFree": true
      }
    ],
    "weightLimits": [
      {
        "weightLimitKg": 25.00,
        "chargeAmount": 0.00,
        "excessChargePerKg": 15.00
      }
    ]
  }'
```

**响应** (200 OK): 返回更新后的完整规则数据

### 4. 删除规则

**请求**:
```bash
curl -X DELETE "http://localhost:3000/api/baggage-pricing/rules/2" \
  -H "Content-Type: application/json"
```

**响应** (204 No Content): 无返回内容

---

## 错误处理

### 验证错误 (400 Bad Request)

```json
{
  "message": "验证失败",
  "errors": [
    {
      "field": "route",
      "message": "航线不能为空"
    },
    {
      "field": "basePrice",
      "message": "价格必须大于等于 0"
    }
  ],
  "timestamp": "2025-11-12T10:00:00Z"
}
```

### 资源不存在 (404 Not Found)

```json
{
  "message": "规则不存在: 123",
  "timestamp": "2025-11-12T10:00:00Z"
}
```

### 服务器错误 (500 Internal Server Error)

```json
{
  "message": "后端服务不可用",
  "timestamp": "2025-11-12T10:00:00Z"
}
```

---

## 前端集成 (Vue 3 + Axios)

### Axios 实例配置

```typescript
// client/src/services/api.ts
import axios from 'axios';

const apiClient = axios.create({
  baseURL: 'http://localhost:3000',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器
apiClient.interceptors.request.use(
  config => {
    // 可以在这里添加认证令牌
    return config;
  },
  error => Promise.reject(error)
);

// 响应拦截器
apiClient.interceptors.response.use(
  response => response,
  error => {
    // 统一错误处理
    if (error.response) {
      console.error('API 错误:', error.response.data);
    } else {
      console.error('网络错误:', error.message);
    }
    return Promise.reject(error);
  }
);

export default apiClient;
```

### Pinia Store

```typescript
// client/src/stores/baggagePricing.ts
import { defineStore } from 'pinia';
import apiClient from '@/services/api';
import type { BaggagePricingRule } from '@/types/baggagePricing';

export const useBaggagePricingStore = defineStore('baggagePricing', {
  state: () => ({
    rules: [] as BaggagePricingRule[],
    totalElements: 0,
    loading: false,
    error: null as string | null
  }),

  actions: {
    async fetchRules(page = 0, size = 20, filters = {}) {
      this.loading = true;
      this.error = null;

      try {
        const response = await apiClient.get('/api/baggage-pricing/rules', {
          params: { page, size, ...filters }
        });

        this.rules = response.data.content;
        this.totalElements = response.data.page.totalElements;
      } catch (error: any) {
        this.error = error.response?.data?.message || '加载规则失败';
        throw error;
      } finally {
        this.loading = false;
      }
    },

    async createRule(rule: BaggagePricingRule) {
      this.loading = true;
      this.error = null;

      try {
        const response = await apiClient.post('/api/baggage-pricing/rules', rule);
        return response.data;
      } catch (error: any) {
        this.error = error.response?.data?.message || '创建规则失败';
        throw error;
      } finally {
        this.loading = false;
      }
    },

    async updateRule(id: number, rule: BaggagePricingRule) {
      this.loading = true;
      this.error = null;

      try {
        const response = await apiClient.put(`/api/baggage-pricing/rules/${id}`, rule);
        return response.data;
      } catch (error: any) {
        this.error = error.response?.data?.message || '更新规则失败';
        throw error;
      } finally {
        this.loading = false;
      }
    },

    async deleteRule(id: number) {
      this.loading = true;
      this.error = null;

      try {
        await apiClient.delete(`/api/baggage-pricing/rules/${id}`);
      } catch (error: any) {
        this.error = error.response?.data?.message || '删除规则失败';
        throw error;
      } finally {
        this.loading = false;
      }
    }
  }
});
```

---

## 中间层实现 (Node.js + Express)

```typescript
// server/src/routes/baggagePricing.ts
import express from 'express';
import axios from 'axios';

const router = express.Router();
const SPRING_BOOT_BASE_URL = process.env.SPRING_BOOT_URL || 'http://localhost:8080';

// 查询所有规则
router.get('/rules', async (req, res) => {
  try {
    const response = await axios.get(
      `${SPRING_BOOT_BASE_URL}/api/baggage-pricing/rules`,
      { params: req.query, timeout: 5000 }
    );
    res.json(response.data);
  } catch (error: any) {
    handleProxyError(error, res);
  }
});

// 创建规则
router.post('/rules', async (req, res) => {
  try {
    const response = await axios.post(
      `${SPRING_BOOT_BASE_URL}/api/baggage-pricing/rules`,
      req.body,
      { timeout: 5000 }
    );
    res.status(201).json(response.data);
  } catch (error: any) {
    handleProxyError(error, res);
  }
});

// 更新规则
router.put('/rules/:id', async (req, res) => {
  try {
    const response = await axios.put(
      `${SPRING_BOOT_BASE_URL}/api/baggage-pricing/rules/${req.params.id}`,
      req.body,
      { timeout: 5000 }
    );
    res.json(response.data);
  } catch (error: any) {
    handleProxyError(error, res);
  }
});

// 删除规则
router.delete('/rules/:id', async (req, res) => {
  try {
    await axios.delete(
      `${SPRING_BOOT_BASE_URL}/api/baggage-pricing/rules/${req.params.id}`,
      { timeout: 5000 }
    );
    res.status(204).send();
  } catch (error: any) {
    handleProxyError(error, res);
  }
});

// 错误处理
function handleProxyError(error: any, res: express.Response) {
  if (error.response) {
    // Spring Boot 返回了错误响应
    res.status(error.response.status).json(error.response.data);
  } else if (error.request) {
    // 请求已发出,但没有收到响应 (Spring Boot 不可用)
    res.status(500).json({
      message: '后端服务不可用',
      timestamp: new Date().toISOString()
    });
  } else {
    // 其他错误
    res.status(500).json({
      message: error.message,
      timestamp: new Date().toISOString()
    });
  }
}

export default router;
```

---

## 测试 API

### 使用 Postman

1. 导入 `openapi.yaml` 到 Postman (File → Import → OpenAPI 3.0)
2. 创建环境变量:
   - `BASE_URL`: `http://localhost:3000`
3. 测试各个端点

### 使用 curl (见上文使用示例)

### 使用 Swagger UI (可选)

在 Spring Boot 项目中添加 Swagger UI:

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-ui</artifactId>
    <version>1.7.0</version>
</dependency>
```

访问: `http://localhost:8080/swagger-ui.html`

---

## 下一步

- 实施 Spring Boot Controller 和 Service
- 实施 Node.js 代理路由
- 实施 Vue 前端组件和 Store
- 编写集成测试
