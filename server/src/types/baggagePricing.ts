/**
 * 行李计价系统类型定义 (Node.js 中间层)
 * Feature: 002-baggage-pricing-refactor
 *
 * 这些类型定义用于:
 * 1. 验证从前端接收的请求数据
 * 2. 转发到 Spring Boot 后端
 * 3. 处理后端响应并返回给前端
 */

/**
 * 行李限制类型枚举
 */
export enum LimitType {
  /** 件数限制 */
  PIECE = 'PIECE',
  /** 重量限制 */
  WEIGHT = 'WEIGHT'
}

/**
 * 行李限制接口
 */
export interface BaggageLimit {
  id?: number;
  ruleId?: number;
  limitType: LimitType | string;
  limitValue: number;
  chargeAmount: number;
  isFree: boolean;
  excessChargePerKg?: number | null;
  createdAt?: string;
  updatedAt?: string;
}

/**
 * 行李计价规则接口
 */
export interface BaggagePricingRule {
  id?: number;
  route: string;
  cabinClass: string;
  basePrice: number;
  currency: string;
  effectiveDate: string;
  expiryDate?: string | null;
  description?: string | null;
  limits: BaggageLimit[];
  createdAt?: string;
  updatedAt?: string;
}

/**
 * 分页查询参数
 */
export interface BaggagePricingQueryParams {
  page?: number;
  size?: number;
  route?: string;
  cabinClass?: string;
  currency?: string;
  effectiveDate?: string;
}

/**
 * 分页响应
 */
export interface BaggagePricingPageResponse {
  content: BaggagePricingRule[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
}

/**
 * API 错误响应
 */
export interface ApiErrorResponse {
  message: string;
  errors?: Array<{
    field: string;
    message: string;
  }>;
  timestamp: string;
}

/**
 * Spring Boot 错误响应 (从后端接收)
 */
export interface SpringBootErrorResponse {
  message: string;
  status?: number;
  error?: string;
  path?: string;
  timestamp?: string;
  errors?: Array<{
    field: string;
    defaultMessage: string;
    rejectedValue?: any;
  }>;
}

/**
 * 代理请求配置
 */
export interface ProxyConfig {
  baseURL: string;
  timeout: number;
  headers?: Record<string, string>;
}
