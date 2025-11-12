/**
 * 行李计价 Pinia Store
 * Feature: 002-baggage-pricing-refactor
 *
 * 功能:
 * 1. 管理行李计价规则的全局状态
 * 2. 提供 CRUD 操作的 API 调用
 * 3. 处理加载状态和错误处理
 */

import { defineStore } from 'pinia';
import axios from 'axios';
import type {
  BaggagePricingRule,
  BaggagePricingQueryParams,
  BaggagePricingPageResponse,
  ApiErrorResponse
} from '@/types/baggagePricing';

// API 基础 URL (从环境变量读取,默认为 Node.js 中间层)
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:3000';

// 创建 Axios 实例
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 响应拦截器 (统一错误处理)
apiClient.interceptors.response.use(
  response => response,
  error => {
    console.error('API Error:', error);
    return Promise.reject(error);
  }
);

export const useBaggagePricingStore = defineStore('baggagePricing', {
  state: () => ({
    /** 规则列表 */
    rules: [] as BaggagePricingRule[],

    /** 当前选中的规则 (用于详情页或编辑) */
    currentRule: null as BaggagePricingRule | null,

    /** 总记录数 */
    totalElements: 0,

    /** 总页数 */
    totalPages: 0,

    /** 当前页码 (从 0 开始) */
    currentPage: 0,

    /** 每页大小 */
    pageSize: 20,

    /** 加载状态 */
    loading: false,

    /** 错误消息 */
    error: null as string | null,

    /** 查询参数 (用于筛选) */
    queryParams: {
      route: '',
      cabinClass: '',
      currency: ''
    } as BaggagePricingQueryParams
  }),

  getters: {
    /**
     * 是否有数据
     */
    hasData: (state) => state.rules.length > 0,

    /**
     * 是否有错误
     */
    hasError: (state) => state.error !== null,

    /**
     * 是否正在加载
     */
    isLoading: (state) => state.loading
  },

  actions: {
    /**
     * 查询所有规则 (支持分页和筛选)
     *
     * @param page 页码 (默认: 0)
     * @param size 每页大小 (默认: 20)
     * @param filters 筛选条件 (可选)
     */
    async fetchRules(
      page: number = 0,
      size: number = 20,
      filters?: BaggagePricingQueryParams
    ): Promise<void> {
      this.loading = true;
      this.error = null;

      try {
        const params: BaggagePricingQueryParams = {
          page,
          size,
          ...filters
        };

        const response = await apiClient.get<BaggagePricingPageResponse>(
          '/api/baggage-pricing/rules',
          { params }
        );

        this.rules = response.data.content;
        this.totalElements = response.data.page.totalElements;
        this.totalPages = response.data.page.totalPages;
        this.currentPage = response.data.page.number;
        this.pageSize = response.data.page.size;
        this.queryParams = { ...this.queryParams, ...filters };
      } catch (error: any) {
        this.error = this.extractErrorMessage(error);
        throw error;
      } finally {
        this.loading = false;
      }
    },

    /**
     * 根据 ID 查询单条规则
     *
     * @param id 规则 ID
     */
    async fetchRuleById(id: number): Promise<BaggagePricingRule> {
      this.loading = true;
      this.error = null;

      try {
        const response = await apiClient.get<BaggagePricingRule>(
          `/api/baggage-pricing/rules/${id}`
        );

        this.currentRule = response.data;
        return response.data;
      } catch (error: any) {
        this.error = this.extractErrorMessage(error);
        throw error;
      } finally {
        this.loading = false;
      }
    },

    /**
     * 创建新规则
     *
     * @param rule 规则对象
     * @returns 创建后的规则对象
     */
    async createRule(rule: BaggagePricingRule): Promise<BaggagePricingRule> {
      this.loading = true;
      this.error = null;

      try {
        const response = await apiClient.post<BaggagePricingRule>(
          '/api/baggage-pricing/rules',
          rule
        );

        // 创建成功后,重新加载列表
        await this.fetchRules(this.currentPage, this.pageSize, this.queryParams);

        return response.data;
      } catch (error: any) {
        this.error = this.extractErrorMessage(error);
        throw error;
      } finally {
        this.loading = false;
      }
    },

    /**
     * 更新规则
     *
     * @param id 规则 ID
     * @param rule 更新后的规则对象
     * @returns 更新后的规则对象
     */
    async updateRule(id: number, rule: BaggagePricingRule): Promise<BaggagePricingRule> {
      this.loading = true;
      this.error = null;

      try {
        const response = await apiClient.put<BaggagePricingRule>(
          `/api/baggage-pricing/rules/${id}`,
          rule
        );

        // 更新成功后,重新加载列表
        await this.fetchRules(this.currentPage, this.pageSize, this.queryParams);

        return response.data;
      } catch (error: any) {
        this.error = this.extractErrorMessage(error);
        throw error;
      } finally {
        this.loading = false;
      }
    },

    /**
     * 删除规则
     *
     * @param id 规则 ID
     */
    async deleteRule(id: number): Promise<void> {
      this.loading = true;
      this.error = null;

      try {
        await apiClient.delete(`/api/baggage-pricing/rules/${id}`);

        // 删除成功后,重新加载列表
        await this.fetchRules(this.currentPage, this.pageSize, this.queryParams);
      } catch (error: any) {
        this.error = this.extractErrorMessage(error);
        throw error;
      } finally {
        this.loading = false;
      }
    },

    /**
     * 清空当前规则
     */
    clearCurrentRule(): void {
      this.currentRule = null;
    },

    /**
     * 清空错误消息
     */
    clearError(): void {
      this.error = null;
    },

    /**
     * 设置查询参数
     */
    setQueryParams(params: BaggagePricingQueryParams): void {
      this.queryParams = { ...this.queryParams, ...params };
    },

    /**
     * 提取错误消息 (从 Axios 错误对象)
     */
    extractErrorMessage(error: any): string {
      if (error.response && error.response.data) {
        const data = error.response.data as ApiErrorResponse;

        if (data.errors && Array.isArray(data.errors)) {
          // 验证错误
          return data.errors.map(err => `${err.field}: ${err.message}`).join(', ');
        }

        return data.message || '操作失败';
      }

      if (error.message) {
        return error.message;
      }

      return '未知错误';
    }
  }
});
