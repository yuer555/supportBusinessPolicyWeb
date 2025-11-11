<template>
  <div class="luggage-list-container">
    <el-card>
      <!-- 搜索表单 -->
      <el-form :model="searchForm" inline label-width="100px" class="search-form">
        <el-form-item label="行李价格ID">
          <el-input
            v-model="searchForm.pricingId"
            placeholder="请输入"
            clearable
            class="form-input"
          />
        </el-form-item>

        <el-form-item label="价格政策">
          <el-input
            v-model="searchForm.pricePolicy"
            placeholder="请输入"
            clearable
            class="form-input"
          />
        </el-form-item>

        <el-form-item label="价格状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部"
            clearable
            class="form-input"
          >
            <el-option label="全部" value="all" />
            <el-option label="有效" value="valid" />
            <el-option label="已挂起" value="suspended" />
            <el-option label="已删除" value="deleted" />
            <el-option label="已失效" value="expired" />
          </el-select>
        </el-form-item>

        <el-form-item label="出发">
          <el-input
            v-model="searchForm.departure"
            placeholder="请输入"
            clearable
            class="form-input"
            @input="handleDepartureInput"
          />
        </el-form-item>

        <el-form-item label="到达">
          <el-input
            v-model="searchForm.arrival"
            placeholder="请输入"
            clearable
            class="form-input"
            @input="handleArrivalInput"
          />
        </el-form-item>

        <el-form-item label="是否临期">
          <el-select
            v-model="searchForm.isExpiringSoon"
            placeholder="不限"
            clearable
            class="form-input"
          >
            <el-option label="不限" :value="undefined" />
            <el-option label="是" :value="true" />
            <el-option label="否" :value="false" />
          </el-select>
        </el-form-item>
      </el-form>

      <!-- 查询按钮 -->
      <div class="search-button-group">
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card style="margin-top: 20px">
      <!-- 列表操作按钮 -->
      <div class="table-actions">
        <el-button type="danger" :disabled="!hasSelected" @click="handleBatchSuspend">
          批量挂起
        </el-button>
        <el-button type="success" @click="handleCreate">新建</el-button>
      </div>
      <el-table
        v-loading="loading"
        :data="luggagePricingList"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />

        <el-table-column label="行李价格ID" prop="id" width="150" />

        <el-table-column label="航司" prop="airline" width="100" />

        <el-table-column label="出发" prop="departure" width="100" />

        <el-table-column label="到达" prop="arrival" width="100" />

        <el-table-column label="一次行李价格" width="200">
          <template #default="{ row }">
            <div v-for="(item, index) in row.measurementList" :key="index">
              {{ item.count }}PC-{{ item.weight }}{{ item.weightUnit.toUpperCase() }}-{{
                item.firstPrice
              }}JPY
            </div>
          </template>
        </el-table-column>

        <el-table-column label="二次行李价格" width="200">
          <template #default="{ row }">
            <div v-for="(item, index) in row.measurementList" :key="index">
              {{ item.count }}PC-{{ item.weight }}{{ item.weightUnit.toUpperCase() }}-{{
                item.secondPrice
              }}JPY
            </div>
          </template>
        </el-table-column>

        <el-table-column label="状态" prop="status" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ PriceStatusText[row.status] }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleCopy(row.id)">
              复制
            </el-button>
            <el-button link type="primary" size="small" @click="handleView(row.id)">
              查看
            </el-button>
            <el-button
              v-if="row.status !== 'deleted'"
              link
              type="primary"
              size="small"
              @click="handleEdit(row.id)"
            >
              修改
            </el-button>
            <el-button
              v-if="row.status === 'valid'"
              link
              type="warning"
              size="small"
              @click="handleSuspend(row.id)"
            >
              挂起
            </el-button>
            <el-button
              v-if="row.status !== 'deleted'"
              link
              type="danger"
              size="small"
              @click="handleDelete(row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleSearch"
        @current-change="handleSearch"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useLuggageStore } from '@/stores/luggage'
import { PriceStatusText, PriceStatus } from '@/types/luggage'
import type { LuggagePricing } from '@/types/luggage'

const router = useRouter()
const luggageStore = useLuggageStore()

// 搜索表单
const searchForm = ref({
  pricingId: '',
  pricePolicy: '',
  airline: '',
  departure: '',
  arrival: '',
  status: 'all',
  isExpiringSoon: undefined as boolean | undefined,
})

// 从 store 中获取数据
const luggagePricingList = computed(() => luggageStore.luggagePricingList)
const loading = computed(() => luggageStore.loading)
const total = computed(() => luggageStore.total)
const queryParams = computed(() => luggageStore.queryParams)
const hasSelected = computed(() => luggageStore.hasSelected)

// 处理出发地输入（自动转大写）
const handleDepartureInput = (value: string) => {
  searchForm.value.departure = value.toUpperCase()
}

// 处理到达地输入（自动转大写）
const handleArrivalInput = (value: string) => {
  searchForm.value.arrival = value.toUpperCase()
}

// 搜索
const handleSearch = () => {
  luggageStore.fetchLuggagePricingList({
    ...searchForm.value,
    page: queryParams.value.page,
    pageSize: queryParams.value.pageSize,
  })
}

// 重置
const handleReset = () => {
  searchForm.value = {
    pricingId: '',
    pricePolicy: '',
    airline: '',
    departure: '',
    arrival: '',
    status: 'all',
    isExpiringSoon: undefined,
  }
  luggageStore.resetQueryParams()
  handleSearch()
}

// 创建
const handleCreate = () => {
  router.push('/luggage/create')
}

// 查看
const handleView = (id: string) => {
  router.push(`/luggage/${id}`)
}

// 编辑
const handleEdit = (id: string) => {
  router.push(`/luggage/edit/${id}`)
}

// 复制
const handleCopy = async (id: string) => {
  try {
    const result = await luggageStore.copyLuggagePricing(id)
    // 复制成功后跳转到编辑页面
    if (result?.id) {
      router.push(`/luggage/edit/${result.id}`)
    }
  } catch (error) {
    console.error('复制失败：', error)
  }
}

// 挂起单个
const handleSuspend = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定要挂起这条记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await luggageStore.suspendLuggagePricing(id)
  } catch (error) {
    console.log('取消挂起')
  }
}

// 删除
const handleDelete = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await luggageStore.deleteLuggagePricing(id)
  } catch (error) {
    console.log('取消删除')
  }
}

// 批量挂起
const handleBatchSuspend = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要挂起选中的 ${luggageStore.selectedCount} 条记录吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    await luggageStore.batchSuspend()
  } catch (error) {
    console.log('取消批量挂起')
  }
}

// 选择变化
const handleSelectionChange = (selection: LuggagePricing[]) => {
  luggageStore.setSelectedIds(selection.map((item) => item.id))
}

// 获取状态标签类型
const getStatusType = (status: PriceStatus) => {
  const typeMap: Record<PriceStatus, string> = {
    [PriceStatus.VALID]: 'success',
    [PriceStatus.SUSPENDED]: 'warning',
    [PriceStatus.DELETED]: 'danger',
    [PriceStatus.EXPIRED]: 'info',
    [PriceStatus.ALL]: '',
  }
  return typeMap[status] || ''
}

// 页面加载时获取数据
onMounted(() => {
  handleSearch()
})
</script>

<style scoped>
.luggage-list-container {
  padding: 20px;
  max-width: 100%;
  width: 100%;
  box-sizing: border-box;
}

/* 搜索表单 */
.search-form {
  margin-bottom: 8px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 16px;
  margin-right: 16px;
}

.form-input {
  width: 180px;
}

/* 查询按钮居中 */
.search-button-group {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  justify-content: center;
  gap: 12px;
}

.search-button-group .el-button {
  min-width: 100px;
  padding: 10px 20px;
}

/* 列表操作按钮 */
.table-actions {
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-actions .el-button {
  min-width: 100px;
  padding: 10px 20px;
}

/* 表格自适应 */
.luggage-list-container :deep(.el-card) {
  width: 100%;
}

.luggage-list-container :deep(.el-table) {
  width: 100%;
}
</style>
