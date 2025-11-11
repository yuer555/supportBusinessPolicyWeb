import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import type {
  LuggagePricing,
  LuggagePricingQueryParams,
  ValidationRequest,
  LuggagePricingFormData,
} from '@/types/luggage'
import * as luggageApi from '@/api/luggage'

export const useLuggageStore = defineStore('luggage', () => {
  // 状态
  const luggagePricingList = ref<LuggagePricing[]>([])
  const total = ref(0)
  const loading = ref(false)
  const currentPricing = ref<LuggagePricing | null>(null)

  // 查询参数
  const queryParams = ref<LuggagePricingQueryParams>({
    page: 1,
    pageSize: 10,
  })

  // 选中的记录ID列表（用于批量操作）
  const selectedIds = ref<string[]>([])

  // 计算属性
  const hasSelected = computed(() => selectedIds.value.length > 0)
  const selectedCount = computed(() => selectedIds.value.length)

  // 获取行李报价列表
  const fetchLuggagePricingList = async (params?: LuggagePricingQueryParams) => {
    loading.value = true
    try {
      if (params) {
        queryParams.value = { ...queryParams.value, ...params }
      }
      const response = await luggageApi.getLuggagePricingList(queryParams.value)
      luggagePricingList.value = response.data
      total.value = response.total
    } catch (error) {
      ElMessage.error('获取行李报价列表失败')
      console.error('获取行李报价列表失败：', error)
    } finally {
      loading.value = false
    }
  }

  // 获取单个行李报价详情
  const fetchLuggagePricingById = async (id: string) => {
    loading.value = true
    try {
      const data = await luggageApi.getLuggagePricingById(id)
      currentPricing.value = data
      return data
    } catch (error) {
      ElMessage.error('获取行李报价详情失败')
      console.error('获取行李报价详情失败：', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 创建行李报价
  const createLuggagePricing = async (data: LuggagePricingFormData) => {
    loading.value = true
    try {
      const result = await luggageApi.createLuggagePricing(data)
      ElMessage.success('创建成功')
      await fetchLuggagePricingList()
      return result
    } catch (error) {
      ElMessage.error('创建失败')
      console.error('创建失败：', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 更新行李报价
  const updateLuggagePricing = async (id: string, data: LuggagePricingFormData) => {
    loading.value = true
    try {
      const result = await luggageApi.updateLuggagePricing(id, data)
      ElMessage.success('更新成功')
      await fetchLuggagePricingList()
      return result
    } catch (error) {
      ElMessage.error('更新失败')
      console.error('更新失败：', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 删除行李报价
  const deleteLuggagePricing = async (id: string) => {
    loading.value = true
    try {
      await luggageApi.deleteLuggagePricing(id)
      ElMessage.success('删除成功')
      await fetchLuggagePricingList()
    } catch (error) {
      ElMessage.error('删除失败')
      console.error('删除失败：', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 挂起行李报价
  const suspendLuggagePricing = async (id: string) => {
    loading.value = true
    try {
      await luggageApi.suspendLuggagePricing(id)
      ElMessage.success('挂起成功')
      await fetchLuggagePricingList()
    } catch (error) {
      ElMessage.error('挂起失败')
      console.error('挂起失败：', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 批量挂起
  const batchSuspend = async () => {
    if (!hasSelected.value) {
      ElMessage.warning('请先选择要挂起的记录')
      return
    }

    loading.value = true
    try {
      await luggageApi.batchSuspendLuggagePricing(selectedIds.value)
      ElMessage.success('批量挂起成功')
      selectedIds.value = []
      await fetchLuggagePricingList()
    } catch (error) {
      ElMessage.error('批量挂起失败')
      console.error('批量挂起失败：', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 批量删除
  const batchDelete = async () => {
    if (!hasSelected.value) {
      ElMessage.warning('请先选择要删除的记录')
      return
    }

    loading.value = true
    try {
      await luggageApi.batchDeleteLuggagePricing(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      await fetchLuggagePricingList()
    } catch (error) {
      ElMessage.error('批量删除失败')
      console.error('批量删除失败：', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 校验行李报价
  const validateLuggagePricing = async (data: ValidationRequest) => {
    try {
      const result = await luggageApi.validateLuggagePricing(data)
      return result
    } catch (error) {
      ElMessage.error('校验失败')
      console.error('校验失败：', error)
      throw error
    }
  }

  // 复制行李报价
  const copyLuggagePricing = async (id: string) => {
    loading.value = true
    try {
      const result = await luggageApi.copyLuggagePricing(id)
      ElMessage.success('复制成功')
      await fetchLuggagePricingList()
      return result
    } catch (error) {
      ElMessage.error('复制失败')
      console.error('复制失败：', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 重置查询参数
  const resetQueryParams = () => {
    queryParams.value = {
      page: 1,
      pageSize: 10,
    }
  }

  // 设置选中的记录
  const setSelectedIds = (ids: string[]) => {
    selectedIds.value = ids
  }

  // 清空选中
  const clearSelection = () => {
    selectedIds.value = []
  }

  return {
    // 状态
    luggagePricingList,
    total,
    loading,
    currentPricing,
    queryParams,
    selectedIds,

    // 计算属性
    hasSelected,
    selectedCount,

    // 方法
    fetchLuggagePricingList,
    fetchLuggagePricingById,
    createLuggagePricing,
    updateLuggagePricing,
    deleteLuggagePricing,
    suspendLuggagePricing,
    batchSuspend,
    batchDelete,
    validateLuggagePricing,
    copyLuggagePricing,
    resetQueryParams,
    setSelectedIds,
    clearSelection,
  }
})
