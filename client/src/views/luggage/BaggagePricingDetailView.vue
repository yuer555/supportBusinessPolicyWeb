<template>
  <div class="baggage-pricing-detail-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ pageTitle }}</span>
          <el-button link @click="handleBack">返回列表</el-button>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        :disabled="mode === 'view'"
        class="detail-form"
      >
        <!-- 基本信息 -->
        <div class="form-section">
          <div class="section-title">基本信息</div>

          <el-form-item label="航线" prop="route">
            <el-input
              v-model="formData.route"
              placeholder="如: PEK-SHA (起始地-目的地)"
              @input="handleRouteInput"
              class="form-input-md"
            />
            <span class="form-tip">使用IATA三字代码,如: PEK-SHA, BJS-NYC</span>
          </el-form-item>

          <el-form-item label="舱位" prop="cabinClass">
            <el-select v-model="formData.cabinClass" placeholder="请选择舱位" class="form-input-md">
            <el-option label="经济舱" value="经济舱" />
              <el-option label="商务舱" value="商务舱" />
              <el-option label="头等舱" value="头等舱" />
            </el-select>
          </el-form-item>

          <el-form-item label="基础价格" prop="basePrice">
            <el-input-number
              v-model="formData.basePrice"
              :min="0"
              :precision="2"
              :step="10"
              class="form-input-md"
              />
          </el-form-item>

          <el-form-item label="货币" prop="currency">
            <el-select v-model="formData.currency" placeholder="请选择货币" class="form-input-date">
            <el-option label="人民币 (CNY)" value="CNY" />
              <el-option label="美元 (USD)" value="USD" />
              <el-option label="欧元 (EUR)" value="EUR" />
            </el-select>
          </el-form-item>

          <el-form-item label="生效日期" prop="effectiveDate">
            <el-date-picker
              v-model="formData.effectiveDate"
              type="date"
              placeholder="选择生效日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="form-input-date"
              />
          </el-form-item>

          <el-form-item label="失效日期">
            <el-date-picker
              v-model="formData.expiryDate"
              type="date"
              placeholder="留空表示永久有效"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="form-input-date"
            />
        </el-form-item>

          <el-form-item label="规则描述">
            <el-input
              v-model="formData.description"
              type="textarea"
              :rows="3"
              placeholder="可选,输入规则的详细说明"
              class="form-input-lg"
            />
          </el-form-item>
        </div>

        <!-- 件数限制 -->
        <div class="form-section">
          <div class="section-title">
            件数限制 (PIECE)
            <el-button
              v-if="mode !== 'view'"
              type="primary"
              size="small"
              @click="addPieceLimit"
              style="margin-left: 20px"
            >
              添加件数限制
            </el-button>
          </div>

        <el-table :data="pieceLimits" border style="margin-bottom: 20px">
          <el-table-column label="件数" width="150">
            <template #default="{ row }">
              <el-input-number
                v-model="row.limitValue"
                :min="1"
                :max="10"
                :disabled="mode === 'view'"
              />
            </template>
          </el-table-column>

          <el-table-column label="收费金额" width="180">
            <template #default="{ row }">
              <el-input-number
                v-model="row.chargeAmount"
                :min="0"
                :precision="2"
                :disabled="mode === 'view' || row.isFree"
              />
            </template>
          </el-table-column>

          <el-table-column label="是否免费" width="120">
            <template #default="{ row }">
              <el-switch
                v-model="row.isFree"
                :disabled="mode === 'view'"
                @change="handleFreeChange(row)"
              />
            </template>
          </el-table-column>

          <el-table-column label="操作" width="120" v-if="mode !== 'view'">
            <template #default="{ $index }">
              <el-button
                link
                type="danger"
                size="small"
                @click="removePieceLimit($index)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>

        <!-- 重量限制 -->
        <div class="form-section">
          <div class="section-title">
            重量限制 (WEIGHT)
            <el-button
              v-if="mode !== 'view'"
              type="primary"
              size="small"
              @click="addWeightLimit"
              style="margin-left: 20px"
            >
              添加重量限制
            </el-button>
          </div>

        <el-table :data="weightLimits" border style="margin-bottom: 20px">
          <el-table-column label="重量上限 (kg)" width="150">
            <template #default="{ row }">
              <el-input-number
                v-model="row.limitValue"
                :min="0"
                :max="999"
                :precision="2"
                :disabled="mode === 'view'"
              />
            </template>
          </el-table-column>

          <el-table-column label="收费金额" width="180">
            <template #default="{ row }">
              <el-input-number
                v-model="row.chargeAmount"
                :min="0"
                :precision="2"
                :disabled="mode === 'view' || row.isFree"
              />
            </template>
          </el-table-column>

          <el-table-column label="超重单价 (每kg)" width="180">
            <template #default="{ row }">
              <el-input-number
                v-model="row.excessChargePerKg"
                :min="0"
                :precision="2"
                :disabled="mode === 'view'"
                placeholder="可选"
              />
            </template>
          </el-table-column>

          <el-table-column label="是否免费" width="120">
            <template #default="{ row }">
              <el-switch
                v-model="row.isFree"
                :disabled="mode === 'view'"
                @change="handleFreeChange(row)"
              />
            </template>
          </el-table-column>

          <el-table-column label="操作" width="120" v-if="mode !== 'view'">
            <template #default="{ $index }">
              <el-button
                link
                type="danger"
                size="small"
                @click="removeWeightLimit($index)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>

        <!-- 操作按钮 -->
        <el-form-item v-if="mode !== 'view'" class="form-actions">
          <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">
            {{ mode === 'create' ? '创建' : '更新' }}
          </el-button>
          <el-button size="large" @click="handleBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useBaggagePricingStore } from '@/stores/baggagePricing'
import type { BaggagePricingRule, BaggageLimit } from '@/types/baggagePricing'
import { LimitType } from '@/types/baggagePricing'

const router = useRouter()
const route = useRoute()
const pricingStore = useBaggagePricingStore()

// 页面模式: create | edit | view
const mode = computed(() => {
  const path = route.path
  if (path.includes('/create')) return 'create'
  if (path.includes('/edit')) return 'edit'
  return 'view'
})

const pageTitle = computed(() => {
  if (mode.value === 'create') return '新建行李计价规则'
  if (mode.value === 'edit') return '编辑行李计价规则'
  return '查看行李计价规则'
})

const loading = computed(() => pricingStore.loading)

// 表单引用
const formRef = ref<FormInstance>()

// 表单数据
const formData = ref<BaggagePricingRule>({
  route: '',
  cabinClass: '',
  basePrice: 0,
  currency: 'CNY',
  effectiveDate: '',
  expiryDate: null,
  description: '',
  limits: []
})

// 件数限制(从 limits 中筛选)
const pieceLimits = computed(() => {
  return formData.value.limits.filter(limit => limit.limitType === LimitType.PIECE)
})

// 重量限制(从 limits 中筛选)
const weightLimits = computed(() => {
  return formData.value.limits.filter(limit => limit.limitType === LimitType.WEIGHT)
})

// 表单验证规则
const formRules: FormRules = {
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
}

// 处理航线输入(自动转大写)
const handleRouteInput = (value: string) => {
  formData.value.route = value.toUpperCase()
}

// 添加件数限制
const addPieceLimit = () => {
  formData.value.limits.push({
    limitType: LimitType.PIECE,
    limitValue: 1,
    chargeAmount: 0,
    isFree: true
  })
}

// 删除件数限制
const removePieceLimit = (index: number) => {
  const pieceIndex = formData.value.limits.findIndex((limit, i) => {
    if (limit.limitType !== LimitType.PIECE) return false
    const pieceCount = formData.value.limits.slice(0, i).filter(l => l.limitType === LimitType.PIECE).length
    return pieceCount === index
  })
  if (pieceIndex !== -1) {
    formData.value.limits.splice(pieceIndex, 1)
  }
}

// 添加重量限制
const addWeightLimit = () => {
  formData.value.limits.push({
    limitType: LimitType.WEIGHT,
    limitValue: 23,
    chargeAmount: 0,
    isFree: false,
    excessChargePerKg: 0
  })
}

// 删除重量限制
const removeWeightLimit = (index: number) => {
  const weightIndex = formData.value.limits.findIndex((limit, i) => {
    if (limit.limitType !== LimitType.WEIGHT) return false
    const weightCount = formData.value.limits.slice(0, i).filter(l => l.limitType === LimitType.WEIGHT).length
    return weightCount === index
  })
  if (weightIndex !== -1) {
    formData.value.limits.splice(weightIndex, 1)
  }
}

// 处理免费状态变化
const handleFreeChange = (row: BaggageLimit) => {
  if (row.isFree) {
    row.chargeAmount = 0
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    if (mode.value === 'create') {
      await pricingStore.createRule(formData.value)
      ElMessage.success('创建成功')
    } else if (mode.value === 'edit') {
      const id = parseInt(route.params.id as string, 10)
      await pricingStore.updateRule(id, formData.value)
      ElMessage.success('更新成功')
    }

    router.push('/luggage/baggage-pricing')
  } catch (error: any) {
    if (error !== 'validation') {
      ElMessage.error(pricingStore.error || '操作失败')
    }
  }
}

// 返回列表
const handleBack = () => {
  router.push('/luggage/baggage-pricing')
}

// 加载数据
const loadData = async () => {
  if (mode.value === 'create') {
    // 创建模式,使用默认数据
    formData.value = {
      route: '',
      cabinClass: '',
      basePrice: 0,
      currency: 'CNY',
      effectiveDate: new Date().toISOString().split('T')[0],
      expiryDate: null,
      description: '',
      limits: []
    }
  } else {
    // 查看或编辑模式,加载数据
    const id = parseInt(route.params.id as string, 10)
    try {
      const rule = await pricingStore.fetchRuleById(id)
      formData.value = { ...rule }
    } catch (error) {
      ElMessage.error('加载数据失败')
      router.push('/luggage/baggage-pricing')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.baggage-pricing-detail-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: 500;
}

/* 表单样式 */
.detail-form {
  margin-top: 20px;
}

/* 分组样式 */
.form-section {
  margin-bottom: 32px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

/* 输入框统一宽度 */
.form-input-md {
  width: 300px;
}

.form-input-lg {
  width: 600px;
}

.form-input-date {
  width: 200px;
}

/* 提示文案 */
.form-tip {
  display: block;
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  line-height: 1.6;
}

.form-tip-block {
  margin-top: 12px;
  padding: 12px;
  background-color: #f0f9ff;
  border-left: 3px solid #409eff;
  border-radius: 4px;
}

.form-tip-block p {
  margin: 6px 0;
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.form-tip-block strong {
  color: #303133;
}

/* 按钮组 */
.form-actions {
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px solid #dcdfe6;
}

.form-actions :deep(.el-form-item__content) {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.form-actions .el-button {
  min-width: 120px;
}
</style>
