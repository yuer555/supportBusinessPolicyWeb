<template>
  <div class="luggage-detail-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑行李报价' : isView ? '查看行李报价' : '创建行李报价' }}</span>
          <el-button @click="handleBack">返回</el-button>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="140px"
        :disabled="isView"
        class="detail-form"
      >
        <!-- 基本信息 -->
        <div class="form-section">
          <div class="section-title">基本信息</div>

          <!-- 适用行程类型 -->
          <el-form-item label="适用行程类型" prop="tripType" required>
            <el-radio-group v-model="formData.tripType">
              <el-radio value="oneway">单程</el-radio>
              <el-radio value="roundtrip">往返</el-radio>
            </el-radio-group>
          </el-form-item>

          <!-- 开票航司 -->
          <el-form-item label="航司" prop="airline" required>
            <el-input
              v-model="formData.airline"
              placeholder="请输入开票航司二字码"
              maxlength="3"
              class="form-input-md"
              @input="handleAirlineInput"
            />
            <span class="form-tip">请输入开票航司二字码，最多支持三位英文字母</span>
          </el-form-item>

          <!-- 是否支持自动购买 -->
          <el-form-item label="是否支持自动购买" prop="autoPurchase" required>
            <el-radio-group v-model="formData.autoPurchase">
              <el-radio :value="true">是</el-radio>
              <el-radio :value="false">否</el-radio>
            </el-radio-group>
          </el-form-item>

          <!-- 供应商 -->
          <el-form-item label="供应商" prop="supplier" required>
            <el-select v-model="formData.supplier" placeholder="请选择供应商" class="form-input-md">
              <el-option label="供应商1" value="supplier1" />
              <el-option label="供应商2" value="supplier2" />
            </el-select>
          </el-form-item>

          <!-- 舱等 -->
          <el-form-item label="舱等" prop="cabin" required>
            <el-radio-group v-model="formData.cabin">
              <el-radio value="Y">Y</el-radio>
              <el-radio value="S">S</el-radio>
              <el-radio value="C">C</el-radio>
              <el-radio value="F">F</el-radio>
            </el-radio-group>
          </el-form-item>
        </div>

        <!-- 路线信息 -->
        <div class="form-section">
          <div class="section-title">路线信息</div>

          <!-- 出发地 -->
          <el-form-item label="出发地" prop="departureConfig" required>
            <div class="config-wrapper">
              <el-radio-group v-model="formData.departureConfig.type">
                <el-radio value="机场">机场</el-radio>
                <el-radio value="城市">城市</el-radio>
                <el-radio value="其他">其他</el-radio>
              </el-radio-group>
              <el-input
                v-model="formData.departureConfig.codes[0]"
                placeholder="请输入代码，多个代码用英文逗号分隔"
                type="textarea"
                :rows="3"
                maxlength="500"
                show-word-limit
                class="form-input-lg"
              />
              <span class="form-tip">
                支持多个出发地，可使用机场/城市/国家/次区/中国区/省份/全球等代码，多个出发地用英文逗号分隔，最多允许输入500个字符
              </span>
            </div>
          </el-form-item>

          <!-- 到达地 -->
          <el-form-item label="到达地" prop="arrivalConfig" required>
            <div class="config-wrapper">
              <el-radio-group v-model="formData.arrivalConfig.type">
                <el-radio value="机场">机场</el-radio>
                <el-radio value="城市">城市</el-radio>
                <el-radio value="其他">其他</el-radio>
              </el-radio-group>
              <el-input
                v-model="formData.arrivalConfig.codes[0]"
                placeholder="请输入代码，多个代码用英文逗号分隔"
                type="textarea"
                :rows="3"
                maxlength="500"
                show-word-limit
                class="form-input-lg"
              />
              <span class="form-tip">
                支持多个到达地，可使用机场/城市/国家/次区/中国区/省份/全球等代码，多个到达地用英文逗号分隔，最多允许输入500个字符
              </span>
            </div>
          </el-form-item>

          <!-- 中转 -->
          <el-form-item label="中转">
            <el-input
              v-model="formData.transit"
              placeholder="选填，请输入中转地代码"
              class="form-input-md"
              @input="handleTransitInput"
            />
            <span class="form-tip">
              中转地代码（选填），自动计算逻辑：全程出发到达地减去去程的出发和到达地，剩余的即为中转地
            </span>
          </el-form-item>
        </div>

        <!-- 日期和价格 -->
        <div class="form-section">
          <div class="section-title">日期和价格</div>

          <!-- 有效时间 -->
          <el-form-item label="有效时间" prop="validTime" required>
            <el-input
              v-model="formData.validTime"
              placeholder="例如：起飞前2小时"
              class="form-input-lg"
            />
            <span class="form-tip">
              表示从当前时间到起飞前的有效时间范围，例如"起飞前2小时"表示必须在起飞前2小时之前购买，否则价格无效
            </span>
          </el-form-item>

          <!-- 销售日期 -->
          <el-form-item label="销售日期" required>
            <div class="date-range-wrapper">
              <el-date-picker
                v-model="formData.saleStartDate"
                type="date"
                placeholder="开始日期"
                class="form-input-date"
                value-format="YYYY-MM-DD"
              />
              <span class="date-separator">至</span>
              <el-date-picker
                v-model="formData.saleEndDate"
                type="date"
                placeholder="结束日期"
                class="form-input-date"
                value-format="YYYY-MM-DD"
              />
            </div>
            <span class="form-tip">
              销售时间范围，只能选择当前时间之后的日期，过去的日期无法选择
            </span>
          </el-form-item>

          <!-- 旅行日期 -->
          <el-form-item label="旅行日期" required>
            <div class="date-range-wrapper">
              <el-date-picker
                v-model="formData.travelStartDate"
                type="date"
                placeholder="开始日期"
                class="form-input-date"
                value-format="YYYY-MM-DD"
              />
              <span class="date-separator">至</span>
              <el-date-picker
                v-model="formData.travelEndDate"
                type="date"
                placeholder="结束日期"
                class="form-input-date"
                value-format="YYYY-MM-DD"
              />
            </div>
            <span class="form-tip">
              航班起飞时间必须在此范围内，如果是往返行程，所有航段的起降时间都必须在此范围内
            </span>
          </el-form-item>

          <!-- 原始币种 -->
          <el-form-item label="原始币种" prop="currency" required>
            <el-select v-model="formData.currency" placeholder="请选择币种" class="form-input-md">
              <el-option label="CNY - 人民币" value="CNY" />
              <el-option label="USD - 美元" value="USD" />
              <el-option label="EUR - 欧元" value="EUR" />
              <el-option label="JPY - 日元" value="JPY" />
            </el-select>
            <span class="form-tip">选择价格原始币种，系统会根据网站的计价币种自动转换</span>
          </el-form-item>
        </div>

        <!-- 行李规格信息 -->
        <div class="form-section">
          <div class="section-title">行李规格信息</div>

          <!-- 计量方式 -->
          <el-form-item label="计量方式" prop="measurementType" required>
            <el-radio-group v-model="formData.measurementType">
              <el-radio value="byPiece">记件</el-radio>
              <el-radio value="byWeight">记重</el-radio>
            </el-radio-group>
            <span class="form-tip">
              选择记件或记重计量方式，记重模式下件数固定为-1（不限件数），记件模式下可设置具体件数
            </span>
          </el-form-item>

          <!-- 计量信息表格 -->
          <el-form-item label="价格规格" required>
            <el-table :data="formData.measurementList" border class="measurement-table">
              <el-table-column label="件数" width="120">
                <template #default="{ row, $index }">
                  <el-input-number
                    v-model="row.count"
                    :min="formData.measurementType === 'byWeight' ? -1 : 1"
                    :max="formData.measurementType === 'byWeight' ? -1 : 100"
                    :disabled="formData.measurementType === 'byWeight'"
                    style="width: 100%"
                  />
                </template>
              </el-table-column>

              <el-table-column label="重量" width="180">
                <template #default="{ row }">
                  <div class="weight-input-wrapper">
                    <el-input-number
                      v-model="row.weight"
                      :min="0"
                      :controls="false"
                      class="weight-input"
                    />
                    <el-select v-model="row.weightUnit" class="weight-unit-select">
                      <el-option label="KG" value="kg" />
                      <el-option label="MG" value="mg" />
                    </el-select>
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="一次行李价格" width="150">
                <template #default="{ row }">
                  <el-input-number v-model="row.firstPrice" :min="0" style="width: 100%" />
                </template>
              </el-table-column>

              <el-table-column label="二次行李价格" width="150">
                <template #default="{ row }">
                  <el-input-number v-model="row.secondPrice" :min="0" style="width: 100%" />
                </template>
              </el-table-column>

              <el-table-column label="操作" width="150" fixed="right">
                <template #default="{ $index }">
                  <div class="table-actions-btns">
                    <el-button
                      type="primary"
                      size="small"
                      @click="handleAddMeasurement"
                    >
                      增加
                    </el-button>
                    <el-button
                      type="danger"
                      size="small"
                      @click="handleDeleteMeasurement($index)"
                      :disabled="formData.measurementList.length <= 1"
                    >
                      删除
                    </el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <div class="form-tip-block">
              <p><strong>说明：</strong></p>
              <p>1. 记重模式：件数自动设为 -1（不限件数），不可修改</p>
              <p>2. 记件模式：件数默认为 1，可根据实际需要修改为其他正整数</p>
              <p>3. 价格精确到整数位即可</p>
            </div>
          </el-form-item>

          <!-- 行李规格（长宽高） -->
          <el-form-item label="行李尺寸">
            <div class="luggage-size-wrapper">
              <span class="size-label">长</span>
              <el-input-number
                v-model="formData.luggageSize.length"
                :min="0"
                class="size-input"
              />
              <span class="size-label">宽</span>
              <el-input-number v-model="formData.luggageSize.width" :min="0" class="size-input" />
              <span class="size-label">高</span>
              <el-input-number
                v-model="formData.luggageSize.height"
                :min="0"
                class="size-input"
              />
              <span class="size-label">三边之和</span>
              <el-input-number
                v-model="formData.luggageSize.totalSize"
                :min="0"
                class="size-input"
              />
              <span class="size-unit">单位：cm</span>
            </div>
            <span class="form-tip">长宽高和三边之和可以单独填写或同时填写，无限制要求</span>
          </el-form-item>

          <!-- 退改行李 -->
          <el-form-item label="退改规则">
            <el-input
              v-model="formData.refundChange"
              type="textarea"
              :rows="3"
              placeholder="选填，请输入行李退改规则说明"
              class="form-input-lg"
            />
            <span class="form-tip">选填项，可填写行李退改相关规则说明</span>
          </el-form-item>
        </div>

        <!-- 操作记录 -->
        <div class="form-section" v-if="isEdit && formData.operationRecords">
          <div class="section-title">操作记录</div>
          <el-form-item label="历史记录">
            <el-table :data="formData.operationRecords" border class="operation-table">
              <el-table-column label="操作时间" prop="time" width="180" />
              <el-table-column label="操作人" prop="operator" width="120" />
              <el-table-column label="操作" prop="action" width="120" />
              <el-table-column label="修改后状态" prop="status" />
            </el-table>
          </el-form-item>
        </div>

        <!-- 按钮组 -->
        <el-form-item v-if="!isView" class="form-actions">
          <el-button size="large" @click="handleReset">清空</el-button>
          <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">
            提交
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { useLuggageStore } from '@/stores/luggage'
import type { LuggagePricingFormData, MeasurementInfo } from '@/types/luggage'
import { MeasurementType, WeightUnit } from '@/types/luggage'

const route = useRoute()
const router = useRouter()
const luggageStore = useLuggageStore()

const formRef = ref<FormInstance>()
const loading = computed(() => luggageStore.loading)

// 判断是编辑、查看还是新建
const isEdit = computed(() => route.path.includes('/edit/'))
const isView = computed(() => route.path.includes('/luggage/') && !route.path.includes('/edit/') && !route.path.includes('/create'))
const recordId = computed(() => route.params.id as string)

// 表单数据
const formData = reactive<LuggagePricingFormData>({
  tripType: 'oneway',
  airline: '',
  autoPurchase: false,
  supplier: '',
  cabin: 'Y',
  departureConfig: {
    type: '机场',
    codes: [''],
    description: '',
  },
  arrivalConfig: {
    type: '机场',
    codes: [''],
    description: '',
  },
  transit: '',
  validTime: '',
  saleStartDate: '',
  saleEndDate: '',
  travelStartDate: '',
  travelEndDate: '',
  currency: 'CNY',
  measurementType: MeasurementType.BY_PIECE,
  measurementList: [
    {
      count: 1,
      weight: 5,
      weightUnit: WeightUnit.KG,
      firstPrice: 12,
      secondPrice: 12,
    },
  ],
  luggageSize: {
    length: 0,
    width: 0,
    height: 0,
    totalSize: 0,
    unit: 'cm',
  },
  refundChange: '',
  status: 'valid',
  departure: '',
  arrival: '',
  pricePolicy: '',
})

// 表单校验规则
const formRules: FormRules = {
  tripType: [{ required: true, message: '请选择行程类型', trigger: 'change' }],
  airline: [
    { required: true, message: '请输入航司代码', trigger: 'blur' },
    { max: 3, message: '最多3个字符', trigger: 'blur' },
  ],
  autoPurchase: [{ required: true, message: '请选择是否支持自动购买', trigger: 'change' }],
  supplier: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  cabin: [{ required: true, message: '请选择舱等', trigger: 'change' }],
  validTime: [{ required: true, message: '请输入有效时间', trigger: 'blur' }],
  currency: [{ required: true, message: '请选择币种', trigger: 'change' }],
  measurementType: [{ required: true, message: '请选择计量方式', trigger: 'change' }],
}

// 处理航司输入（自动转大写）
const handleAirlineInput = (value: string) => {
  formData.airline = value.toUpperCase()
}

// 处理中转输入（自动转大写）
const handleTransitInput = (value: string) => {
  if (formData.transit) {
    formData.transit = formData.transit.toUpperCase()
  }
}

// 添加计量信息
const handleAddMeasurement = () => {
  formData.measurementList.push({
    count: formData.measurementType === MeasurementType.BY_WEIGHT ? -1 : 1,
    weight: 0,
    weightUnit: WeightUnit.KG,
    firstPrice: 0,
    secondPrice: 0,
  })
}

// 删除计量信息
const handleDeleteMeasurement = (index: number) => {
  if (formData.measurementList.length > 1) {
    formData.measurementList.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一条计量信息')
  }
}

// 提交前校验
const validateBeforeSubmit = async () => {
  // 校验参数
  const validationData = {
    tripType: formData.tripType!,
    airline: formData.airline!,
    supplier: formData.supplier!,
    cabin: formData.cabin!,
    departure: formData.departureConfig!.codes[0] || '',
    arrival: formData.arrivalConfig!.codes[0] || '',
    transit: formData.transit,
    saleStartDate: formData.saleStartDate!,
    saleEndDate: formData.saleEndDate!,
    travelStartDate: formData.travelStartDate!,
    travelEndDate: formData.travelEndDate!,
    currentId: isEdit.value ? recordId.value : undefined,
  }

  const result = await luggageStore.validateLuggagePricing(validationData)

  if (!result.isValid && result.conflicts && result.conflicts.length > 0) {
    // 显示冲突提示
    await ElMessageBox.alert(
      `价格库中存在相同的价格，请人工核实\n\n价格政策id:\n${result.conflicts.join('\n')}`,
      '提示',
      {
        confirmButtonText: '确认',
        type: 'warning',
      }
    )
    return false
  }

  return true
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    // 执行校验
    const isValid = await validateBeforeSubmit()
    if (!isValid) {
      return
    }

    // 组装数据
    const submitData = {
      ...formData,
      departure: formData.departureConfig!.codes[0] || '',
      arrival: formData.arrivalConfig!.codes[0] || '',
    }

    if (isEdit.value) {
      await luggageStore.updateLuggagePricing(recordId.value, submitData)
    } else {
      await luggageStore.createLuggagePricing(submitData)
    }

    router.push('/luggage')
  } catch (error) {
    console.error('表单校验失败或提交失败：', error)
  }
}

// 重置表单
const handleReset = () => {
  formRef.value?.resetFields()
}

// 返回
const handleBack = () => {
  router.back()
}

// 加载数据（编辑或查看模式）
const loadData = async () => {
  if ((isEdit.value || isView.value) && recordId.value) {
    try {
      const data = await luggageStore.fetchLuggagePricingById(recordId.value)
      Object.assign(formData, data)
    } catch (error) {
      ElMessage.error('加载数据失败')
      router.push('/luggage')
    }
  }
}

// 监听计量方式变化，记重时自动设置件数为-1
watch(() => formData.measurementType, (newType) => {
  if (newType === MeasurementType.BY_WEIGHT) {
    // 记重模式：件数设为 -1
    formData.measurementList.forEach((item) => {
      item.count = -1
    })
  } else {
    // 记件模式：件数设为 1
    formData.measurementList.forEach((item) => {
      if (item.count === -1) {
        item.count = 1
      }
    })
  }
})

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.luggage-detail-container {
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

/* 配置区域 */
.config-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 日期范围 */
.date-range-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
}

.date-separator {
  color: #606266;
  font-weight: 500;
}

/* 行李尺寸 */
.luggage-size-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.size-label {
  color: #606266;
  font-weight: 500;
}

.size-input {
  width: 100px;
}

.size-unit {
  color: #909399;
  margin-left: 8px;
}

/* 表格样式 */
.measurement-table {
  width: 100%;
  max-width: 900px;
}

.weight-input-wrapper {
  display: flex;
  gap: 8px;
  align-items: center;
}

.weight-input {
  flex: 1;
  width: 100px;
}

.weight-unit-select {
  width: 70px;
  flex-shrink: 0;
}

.operation-table {
  width: 100%;
  max-width: 700px;
}

.add-measurement-btn {
  margin-top: 12px;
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
