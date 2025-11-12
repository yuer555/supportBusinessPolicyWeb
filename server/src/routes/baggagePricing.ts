/**
 * 行李计价 API 代理路由
 * Feature: 002-baggage-pricing-refactor
 *
 * 功能:
 * 1. 接收前端 Vue 应用的请求
 * 2. 转发请求到 Spring Boot 后端
 * 3. 处理响应并返回给前端
 * 4. 统一错误处理
 */

import express, { Request, Response } from 'express';
import axios, { AxiosError } from 'axios';
import type {
  BaggagePricingRule,
  BaggagePricingQueryParams,
  ApiErrorResponse,
  SpringBootErrorResponse
} from '../types/baggagePricing';

const router = express.Router();

// Spring Boot 后端地址 (从环境变量读取)
const SPRING_BOOT_BASE_URL = process.env.SPRING_BOOT_URL || 'http://localhost:8080';
const API_TIMEOUT = parseInt(process.env.API_TIMEOUT || '10000', 10); // 默认 10 秒

/**
 * 通用错误处理函数
 * 处理 Spring Boot 后端的错误响应,转换为前端友好的格式
 */
function handleProxyError(error: any, res: Response): void {
  console.error('Proxy Error:', error.message);

  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<SpringBootErrorResponse>;

    if (axiosError.response) {
      // Spring Boot 返回了错误响应 (4xx, 5xx)
      const { status, data } = axiosError.response;

      const errorResponse: ApiErrorResponse = {
        message: data.message || '后端服务返回错误',
        timestamp: data.timestamp || new Date().toISOString()
      };

      // 处理验证错误 (400 Bad Request)
      if (status === 400 && data.errors && Array.isArray(data.errors)) {
        errorResponse.errors = data.errors.map(err => ({
          field: err.field,
          message: err.defaultMessage || err.field
        }));
      }

      res.status(status).json(errorResponse);
    } else if (axiosError.request) {
      // 请求已发出,但没有收到响应 (Spring Boot 不可用)
      res.status(503).json({
        message: '后端服务不可用,请稍后重试',
        timestamp: new Date().toISOString()
      });
    } else {
      // 请求配置错误
      res.status(500).json({
        message: '请求配置错误: ' + axiosError.message,
        timestamp: new Date().toISOString()
      });
    }
  } else {
    // 其他未知错误
    res.status(500).json({
      message: '服务器内部错误: ' + (error.message || '未知错误'),
      timestamp: new Date().toISOString()
    });
  }
}

/**
 * 创建 Axios 实例,配置默认超时和请求头
 */
const apiClient = axios.create({
  baseURL: SPRING_BOOT_BASE_URL,
  timeout: API_TIMEOUT,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  }
});

// ========================================
// API 路由定义
// ========================================

/**
 * GET /api/baggage-pricing/rules
 * 查询所有规则 (支持分页和过滤)
 */
router.get('/baggage-pricing/rules', async (req: Request, res: Response) => {
  try {
    const queryParams: BaggagePricingQueryParams = {
      page: req.query.page ? parseInt(req.query.page as string, 10) : 0,
      size: req.query.size ? parseInt(req.query.size as string, 10) : 20,
      route: req.query.route as string,
      cabinClass: req.query.cabinClass as string,
      currency: req.query.currency as string,
      effectiveDate: req.query.effectiveDate as string
    };

    console.log(`[Proxy] GET /api/baggage-pricing/rules`, queryParams);

    const response = await apiClient.get('/api/baggage-pricing/rules', {
      params: queryParams
    });

    res.json(response.data);
  } catch (error) {
    handleProxyError(error, res);
  }
});

/**
 * GET /api/baggage-pricing/rules/:id
 * 查询单条规则 (包含关联的限制信息)
 */
router.get('/baggage-pricing/rules/:id', async (req: Request, res: Response) => {
  try {
    const { id } = req.params;
    console.log(`[Proxy] GET /api/baggage-pricing/rules/${id}`);

    const response = await apiClient.get(`/api/baggage-pricing/rules/${id}`);

    res.json(response.data);
  } catch (error) {
    handleProxyError(error, res);
  }
});

/**
 * POST /api/baggage-pricing/rules
 * 创建新规则
 */
router.post('/baggage-pricing/rules', async (req: Request, res: Response) => {
  try {
    const rule: BaggagePricingRule = req.body;
    console.log(`[Proxy] POST /api/baggage-pricing/rules`, rule);

    const response = await apiClient.post('/api/baggage-pricing/rules', rule);

    res.status(201).json(response.data);
  } catch (error) {
    handleProxyError(error, res);
  }
});

/**
 * PUT /api/baggage-pricing/rules/:id
 * 更新规则
 */
router.put('/baggage-pricing/rules/:id', async (req: Request, res: Response) => {
  try {
    const { id } = req.params;
    const rule: BaggagePricingRule = req.body;
    console.log(`[Proxy] PUT /api/baggage-pricing/rules/${id}`, rule);

    const response = await apiClient.put(`/api/baggage-pricing/rules/${id}`, rule);

    res.json(response.data);
  } catch (error) {
    handleProxyError(error, res);
  }
});

/**
 * DELETE /api/baggage-pricing/rules/:id
 * 删除规则
 */
router.delete('/baggage-pricing/rules/:id', async (req: Request, res: Response) => {
  try {
    const { id } = req.params;
    console.log(`[Proxy] DELETE /api/baggage-pricing/rules/${id}`);

    await apiClient.delete(`/api/baggage-pricing/rules/${id}`);

    res.status(204).send();
  } catch (error) {
    handleProxyError(error, res);
  }
});

// ========================================
// 健康检查和配置信息
// ========================================

/**
 * GET /api/baggage-pricing/health
 * 检查代理服务和后端服务的健康状态
 */
router.get('/baggage-pricing/health', async (req: Request, res: Response) => {
  try {
    const response = await apiClient.get('/actuator/health', { timeout: 3000 });
    res.json({
      proxy: 'ok',
      backend: response.data.status || 'ok',
      backendUrl: SPRING_BOOT_BASE_URL
    });
  } catch (error) {
    res.status(503).json({
      proxy: 'ok',
      backend: 'unavailable',
      backendUrl: SPRING_BOOT_BASE_URL,
      error: axios.isAxiosError(error) ? error.message : '未知错误'
    });
  }
});

export default router;
