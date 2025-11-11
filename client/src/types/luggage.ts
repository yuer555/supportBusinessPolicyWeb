// 价格状态枚举
export enum PriceStatus {
  VALID = 'valid', // 有效
  SUSPENDED = 'suspended', // 已挂起
  DELETED = 'deleted', // 已删除
  EXPIRED = 'expired', // 已失效
  ALL = 'all', // 全部（仅用于筛选）
}

// 价格状态显示文本
export const PriceStatusText: Record<PriceStatus, string> = {
  [PriceStatus.VALID]: '有效',
  [PriceStatus.SUSPENDED]: '已挂起',
  [PriceStatus.DELETED]: '已删除',
  [PriceStatus.EXPIRED]: '已失效',
  [PriceStatus.ALL]: '全部',
}

// 行程类型枚举
export enum TripType {
  ONE_WAY = 'oneway', // 单程
  ROUND_TRIP = 'roundtrip', // 往返
}

// 行程类型显示文本
export const TripTypeText: Record<TripType, string> = {
  [TripType.ONE_WAY]: '单程',
  [TripType.ROUND_TRIP]: '往返',
}

// 计量方式枚举
export enum MeasurementType {
  BY_PIECE = 'byPiece', // 记件
  BY_WEIGHT = 'byWeight', // 记重
}

// 计量方式显示文本
export const MeasurementTypeText: Record<MeasurementType, string> = {
  [MeasurementType.BY_PIECE]: '记件',
  [MeasurementType.BY_WEIGHT]: '记重',
}

// 重量单位枚举
export enum WeightUnit {
  KG = 'kg',
  MG = 'mg',
}

// 舱等选项
export const CabinOptions = [
  { label: 'Y', value: 'Y' },
  { label: 'S', value: 'S' },
  { label: 'C', value: 'C' },
  { label: 'F', value: 'F' },
]

// 行李尺寸
export interface LuggageSize {
  length: number // 长
  width: number // 宽
  height: number // 高
  totalSize?: number // 三边之和
  unit: string // 单位，默认 cm
}

// 计量信息
export interface MeasurementInfo {
  count: number // 件数，记重时为 -1
  weight: number // 重量
  weightUnit: WeightUnit // 重量单位
  firstPrice: number // 一次行李价格
  secondPrice: number // 二次行李价格
}

// 地址配置（支持复杂配置）
export interface LocationConfig {
  type: string // 类型：机场、城市、国家/次区/中国区/省份/全球等
  codes: string[] // 代码列表
  description: string // 描述，最多200字
}

// 操作记录
export interface OperationRecord {
  time: string // 操作时间
  operator: string // 操作人
  action: string // 操作类型：编辑、挂起等
  status: string // 修改后状态
}

// 行李报价主体
export interface LuggagePricing {
  id: string // 行李价格ID
  pricePolicy: string // 价格政策
  airline: string // 开票航司二字码/三字码
  departure: string // 出发三字码
  arrival: string // 到达三字码
  status: PriceStatus // 价格状态
  tripType: TripType // 行程类型
  autoPurchase: boolean // 是否支持自动购买
  supplier: string // 供应商
  cabin: string // 舱等：Y/S/C/F
  departureConfig: LocationConfig // 出发地址配置
  arrivalConfig: LocationConfig // 到达地址配置
  transit?: string // 中转（可选）
  validTime: string // 有效时间
  saleStartDate: string // 销售开始日期
  saleEndDate: string // 销售结束日期
  travelStartDate: string // 旅行开始日期
  travelEndDate: string // 旅行结束日期
  currency: string // 原始币种
  measurementType: MeasurementType // 计量方式
  measurementList: MeasurementInfo[] // 计量信息列表
  luggageSize?: LuggageSize // 行李规格（可选）
  refundChange?: string // 退改行李（可选）
  isExpiringSoon?: boolean // 是否临期
  operationRecords?: OperationRecord[] // 操作记录
  createdAt: string // 创建时间
  updatedAt: string // 更新时间
}

// 列表查询参数
export interface LuggagePricingQueryParams {
  pricingId?: string // 行李价格ID
  pricePolicy?: string // 价格政策
  airline?: string // 航司
  departure?: string // 出发
  arrival?: string // 到达
  status?: PriceStatus | string // 价格状态
  isExpiringSoon?: boolean // 是否临期
  page?: number // 页码
  pageSize?: number // 每页数量
}

// 分页响应
export interface PaginatedResponse<T> {
  data: T[]
  total: number
  page: number
  pageSize: number
}

// 校验请求参数
export interface ValidationRequest {
  tripType: TripType
  airline: string
  supplier: string
  cabin: string
  departure: string
  arrival: string
  transit?: string
  saleStartDate: string
  saleEndDate: string
  travelStartDate: string
  travelEndDate: string
  currentId?: string // 当前编辑的ID（编辑时传入，用于排除自己）
}

// 校验响应
export interface ValidationResponse {
  isValid: boolean
  conflicts?: string[] // 冲突的价格政策ID列表
  message?: string
}

// 表单数据（用于新增/编辑）
export interface LuggagePricingFormData extends Partial<LuggagePricing> {
  // 可以根据需要添加额外的表单字段
}
