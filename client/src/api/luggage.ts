import request from '@/utils/request'
import type {
  LuggagePricing,
  LuggagePricingQueryParams,
  PaginatedResponse,
  ValidationRequest,
  ValidationResponse,
  LuggagePricingFormData,
} from '@/types/luggage'

// 获取行李报价列表
export const getLuggagePricingList = (
  params: LuggagePricingQueryParams
): Promise<PaginatedResponse<LuggagePricing>> => {
  return request({
    url: '/luggage-pricing',
    method: 'get',
    params,
  })
}

// 获取单个行李报价详情
export const getLuggagePricingById = (id: string): Promise<LuggagePricing> => {
  return request({
    url: `/luggage-pricing/${id}`,
    method: 'get',
  })
}

// 创建行李报价
export const createLuggagePricing = (
  data: LuggagePricingFormData
): Promise<LuggagePricing> => {
  return request({
    url: '/luggage-pricing',
    method: 'post',
    data,
  })
}

// 更新行李报价
export const updateLuggagePricing = (
  id: string,
  data: LuggagePricingFormData
): Promise<LuggagePricing> => {
  return request({
    url: `/luggage-pricing/${id}`,
    method: 'put',
    data,
  })
}

// 删除行李报价
export const deleteLuggagePricing = (id: string): Promise<{ message: string }> => {
  return request({
    url: `/luggage-pricing/${id}`,
    method: 'delete',
  })
}

// 挂起行李报价
export const suspendLuggagePricing = (id: string): Promise<LuggagePricing> => {
  return request({
    url: `/luggage-pricing/${id}/suspend`,
    method: 'put',
  })
}

// 批量挂起
export const batchSuspendLuggagePricing = (ids: string[]): Promise<{ message: string }> => {
  return request({
    url: '/luggage-pricing/batch/suspend',
    method: 'post',
    data: { ids },
  })
}

// 批量删除
export const batchDeleteLuggagePricing = (ids: string[]): Promise<{ message: string }> => {
  return request({
    url: '/luggage-pricing/batch/delete',
    method: 'post',
    data: { ids },
  })
}

// 校验行李报价（检查是否有冲突）
export const validateLuggagePricing = (
  data: ValidationRequest
): Promise<ValidationResponse> => {
  return request({
    url: '/luggage-pricing/validate',
    method: 'post',
    data,
  })
}

// 复制行李报价
export const copyLuggagePricing = (id: string): Promise<LuggagePricing> => {
  return request({
    url: `/luggage-pricing/${id}/copy`,
    method: 'post',
  })
}
