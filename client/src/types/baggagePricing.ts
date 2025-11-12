/**
 * 行李计价系统类型定义
 * Feature: 002-baggage-pricing-refactor
 *
 * 对应后端实体:
 * - NewBaggagePricingRule
 * - BaggageLimit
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
 * 行李限制接口 (统一件数和重量)
 */
export interface BaggageLimit {
  /** 限制ID (可选,创建时不需要) */
  id?: number;

  /** 规则ID (关联主表) */
  ruleId?: number;

  /** 限制类型: PIECE(件数) 或 WEIGHT(重量) */
  limitType: LimitType | string;

  /**
   * 限制值
   * - PIECE 类型: 表示件数 (如: 1, 2, 3)
   * - WEIGHT 类型: 表示重量上限(kg) (如: 23.00, 32.00)
   */
  limitValue: number;

  /** 收费金额 */
  chargeAmount: number;

  /** 是否免费 */
  isFree: boolean;

  /**
   * 超重单价 (每kg)
   * 仅 WEIGHT 类型使用
   */
  excessChargePerKg?: number | null;

  /** 创建时间 (只读) */
  createdAt?: string;

  /** 更新时间 (只读) */
  updatedAt?: string;
}

/**
 * 行李计价规则接口 (主表)
 */
export interface BaggagePricingRule {
  /** 规则ID (可选,创建时不需要) */
  id?: number;

  /** 航线 (如: "PEK-SHA", "BJS-NYC") */
  route: string;

  /** 舱位 (如: "经济舱", "商务舱", "头等舱") */
  cabinClass: string;

  /** 基础价格 */
  basePrice: number;

  /** 货币代码 (如: "CNY", "USD") */
  currency: string;

  /** 生效日期 (ISO 8601 格式: "2025-01-01") */
  effectiveDate: string;

  /** 失效日期 (NULL 表示永久有效) */
  expiryDate?: string | null;

  /** 规则描述 */
  description?: string | null;

  /** 行李限制列表 (包含 PIECE 和 WEIGHT 类型) */
  limits: BaggageLimit[];

  /** 创建时间 (只读) */
  createdAt?: string;

  /** 更新时间 (只读) */
  updatedAt?: string;
}

/**
 * 分页查询请求参数
 */
export interface BaggagePricingQueryParams {
  /** 页码 (从 0 开始) */
  page?: number;

  /** 每页大小 */
  size?: number;

  /** 航线筛选 (可选) */
  route?: string;

  /** 舱位筛选 (可选) */
  cabinClass?: string;

  /** 货币筛选 (可选) */
  currency?: string;

  /** 生效日期筛选 (可选) */
  effectiveDate?: string;
}

/**
 * 分页查询响应
 */
export interface BaggagePricingPageResponse {
  /** 数据列表 */
  content: BaggagePricingRule[];

  /** 分页信息 */
  page: {
    /** 每页大小 */
    size: number;
    /** 当前页码 (从 0 开始) */
    number: number;
    /** 总记录数 */
    totalElements: number;
    /** 总页数 */
    totalPages: number;
  };
}

/**
 * API 错误响应
 */
export interface ApiErrorResponse {
  /** 错误消息 */
  message: string;

  /** 验证错误详情 (可选) */
  errors?: Array<{
    field: string;
    message: string;
  }>;

  /** 时间戳 */
  timestamp: string;
}

/**
 * 表单验证规则 (Element Plus)
 */
export const baggagePricingRules = {
  route: [
    { required: true, message: '请输入航线', trigger: 'blur' },
    { min: 3, max: 50, message: '航线长度应在 3 到 50 个字符', trigger: 'blur' }
  ],
  cabinClass: [
    { required: true, message: '请选择舱位', trigger: 'change' }
  ],
  basePrice: [
    { required: true, message: '请输入基础价格', trigger: 'blur' },
    { type: 'number', min: 0, message: '价格必须大于等于 0', trigger: 'blur' }
  ],
  currency: [
    { required: true, message: '请选择货币', trigger: 'change' }
  ],
  effectiveDate: [
    { required: true, message: '请选择生效日期', trigger: 'change' }
  ]
};

/**
 * 行李限制表单验证规则
 */
export const baggageLimitRules = {
  limitType: [
    { required: true, message: '请选择限制类型', trigger: 'change' }
  ],
  limitValue: [
    { required: true, message: '请输入限制值', trigger: 'blur' },
    { type: 'number', min: 0, message: '限制值必须大于等于 0', trigger: 'blur' }
  ],
  chargeAmount: [
    { required: true, message: '请输入收费金额', trigger: 'blur' },
    { type: 'number', min: 0, message: '金额必须大于等于 0', trigger: 'blur' }
  ]
};

/**
 * 舱位选项
 */
export const CABIN_CLASS_OPTIONS = [
  { label: '经济舱', value: '经济舱' },
  { label: '商务舱', value: '商务舱' },
  { label: '头等舱', value: '头等舱' }
];

/**
 * 货币选项
 */
export const CURRENCY_OPTIONS = [
  { label: '人民币 (CNY)', value: 'CNY' },
  { label: '美元 (USD)', value: 'USD' },
  { label: '欧元 (EUR)', value: 'EUR' }
];

/**
 * 限制类型选项
 */
export const LIMIT_TYPE_OPTIONS = [
  { label: '件数限制', value: LimitType.PIECE },
  { label: '重量限制', value: LimitType.WEIGHT }
];
