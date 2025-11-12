<template>
  <div class="baggage-pricing-list-container">
    <el-card>
      <!-- 搜索表单 -->
      <el-form :model="searchForm" inline label-width="100px" class="search-form">
        <el-form-item label="航线">
          <el-input
            v-model="searchForm.route"
            placeholder="如: PEK-SHA"
            clearable
            class="form-input"
            @input="handleRouteInput"
          />
        </el-form-item>

        <el-form-item label="舱位">
          <el-select
            v-model="searchForm.cabinClass"
            placeholder="全部"
            clearable
            class="form-input"
          >
            <el-option label="全部" value="" />
            <el-option label="经济舱" value="经济舱" />
            <el-option label="商务舱" value="商务舱" />
            <el-option label="头等舱" value="头等舱" />
          </el-select>
        </el-form-item>

        <el-form-item label="货币">
          <el-select
            v-model="searchForm.currency"
            placeholder="全部"
            clearable
            class="form-input"
          >
            <el-option label="全部" value="" />
            <el-option label="人民币 (CNY)" value="CNY" />
            <el-option label="美元 (USD)" value="USD" />
            <el-option label="欧元 (EUR)" value="EUR" />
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
        <el-button type="success" @click="handleCreate">新建规则</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="pricingRules"
        border
        stripe
      >
        <el-table-column label="规则ID" prop="id" width="100" />

        <el-table-column label="航线" prop="route" width="120" />

        <el-table-column label="舱位" prop="cabinClass" width="100" />

        <el-table-column label="基础价格" width="150">
          <template #default="{ row }">
            {{ row.basePrice }} {{ row.currency }}
          </template>
        </el-table-column>

        <el-table-column label="件数限制" width="200">
          <template #default="{ row }">
            <div v-for="limit in getPieceLimits(row.limits)" :key="limit.id" class="limit-item">
              {{ limit.limitValue }}件:
              <span v-if="limit.isFree" class="free-tag">免费</span>
              <span v-else>{{ limit.chargeAmount }} {{ row.currency }}</span>
            </div>
            <span v-if="getPieceLimits(row.limits).length === 0" class="no-data">-</span>
          </template>
        </el-table-column>

        <el-table-column label="重量限制" width="250">
          <template #default="{ row }">
            <div v-for="limit in getWeightLimits(row.limits)" :key="limit.id" class="limit-item">
              {{ limit.limitValue }}kg:
              <span v-if="limit.isFree" class="free-tag">免费</span>
              <span v-else>
                {{ limit.chargeAmount }} {{ row.currency }}
                <span v-if="limit.excessChargePerKg" class="excess-charge">
                  (超重: {{ limit.excessChargePerKg }}/kg)
                </span>
              </span>
            </div>
            <span v-if="getWeightLimits(row.limits).length === 0" class="no-data">-</span>
          </template>
        </el-table-column>

        <el-table-column label="生效日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.effectiveDate) }}
          </template>
        </el-table-column>

        <el-table-column label="失效日期" width="120">
          <template #default="{ row }">
            {{ row.expiryDate ? formatDate(row.expiryDate) : '永久有效' }}
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row.id)">
              查看
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row.id)">
              修改
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="totalElements"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handlePageSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useBaggagePricingStore } from '@/stores/baggagePricing'
import type { BaggageLimit } from '@/types/baggagePricing'
import { LimitType } from '@/types/baggagePricing'

const router = useRouter()
const pricingStore = useBaggagePricingStore()

// 搜索表单
const searchForm = ref({
  route: '',
  cabinClass: '',
  currency: ''
})

// 从 store 中获取数据
const pricingRules = computed(() => pricingStore.rules)
const loading = computed(() => pricingStore.loading)
const totalElements = computed(() => pricingStore.totalElements)
const currentPage = ref(1)
const pageSize = ref(20)

// 处理航线输入(自动转大写)
const handleRouteInput = (value: string) => {
  searchForm.value.route = value.toUpperCase()
}

// 搜索
const handleSearch = async () => {
  try {
    await pricingStore.fetchRules(
      currentPage.value - 1, // 后端页码从 0 开始
      pageSize.value,
      searchForm.value
    )
  } catch (error: any) {
    ElMessage.error(pricingStore.error || '查询失败')
  }
}

// 重置
const handleReset = () => {
  searchForm.value = {
    route: '',
    cabinClass: '',
    currency: ''
  }
  currentPage.value = 1
  pageSize.value = 20
  handleSearch()
}

// 创建
const handleCreate = () => {
  router.push('/luggage/baggage-pricing/create')
}

// 查看
const handleView = (id: number) => {
  router.push(`/luggage/baggage-pricing/${id}`)
}

// 编辑
const handleEdit = (id: number) => {
  router.push(`/luggage/baggage-pricing/edit/${id}`)
}

// 删除
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这条规则吗？级联删除所有关联的限制数据。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await pricingStore.deleteRule(id)
    ElMessage.success('删除成功')
    handleSearch()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(pricingStore.error || '删除失败')
    }
  }
}

// 分页变化
const handlePageChange = (page: number) => {
  currentPage.value = page
  handleSearch()
}

const handlePageSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  handleSearch()
}

// 筛选件数限制
const getPieceLimits = (limits: BaggageLimit[]) => {
  if (!limits) return []
  return limits.filter(limit => limit.limitType === LimitType.PIECE)
}

// 筛选重量限制
const getWeightLimits = (limits: BaggageLimit[]) => {
  if (!limits) return []
  return limits.filter(limit => limit.limitType === LimitType.WEIGHT)
}

// 格式化日期
const formatDate = (dateString: string) => {
  if (!dateString) return '-'
  return dateString.split('T')[0] // 简单格式化为 YYYY-MM-DD
}

// 页面加载时获取数据
onMounted(() => {
  handleSearch()
})
</script>

<style scoped>
.baggage-pricing-list-container {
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
  width: 200px;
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
  justify-content: flex-end;
  align-items: center;
}

.table-actions .el-button {
  min-width: 100px;
  padding: 10px 20px;
}

/* 限制项样式 */
.limit-item {
  padding: 2px 0;
  font-size: 13px;
}

.free-tag {
  color: #67c23a;
  font-weight: bold;
}

.excess-charge {
  color: #909399;
  font-size: 12px;
}

.no-data {
  color: #c0c4cc;
  font-style: italic;
}

/* 表格自适应 */
.baggage-pricing-list-container :deep(.el-card) {
  width: 100%;
}

.baggage-pricing-list-container :deep(.el-table) {
  width: 100%;
}
</style>
