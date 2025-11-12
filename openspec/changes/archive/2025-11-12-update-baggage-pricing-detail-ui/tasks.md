# 实施任务清单

## 1. 模板结构调整

- [x] 1.1 在BaggagePricingDetailView.vue的template中,为"基本信息"区域添加`.form-section`容器
- [x] 1.2 为"件数限制"区域添加`.form-section`容器
- [x] 1.3 为"重量限制"区域添加`.form-section`容器
- [x] 1.4 将所有`<el-divider>`标签替换为`<div class="section-title">`元素

## 2. 样式类应用

- [x] 2.1 为航线、舱位、货币等输入框添加`.form-input-md`类(300px宽度)
- [x] 2.2 为规则描述textarea添加`.form-input-lg`类(600px宽度)
- [x] 2.3 为生效日期、失效日期选择器添加`.form-input-date`类(200px宽度)
- [x] 2.4 更新基础价格输入框样式为`.form-input-md`

## 3. 提示文案样式更新

- [x] 3.1 确保所有简单提示使用`.form-tip`类
- [x] 3.2 评估是否需要为件数限制或重量限制表格添加块级提示(`.form-tip-block`)
- [x] 3.3 如需要,创建块级提示内容并应用样式

## 4. 按钮组样式调整

- [x] 4.1 为操作按钮表单项添加`.form-actions`类
- [x] 4.2 更新按钮尺寸为`size="large"`
- [x] 4.3 验证按钮组居中对齐和间距

## 5. CSS样式实现

- [x] 5.1 在`<style scoped>`中添加`.form-section`样式定义
- [x] 5.2 添加`.section-title`样式定义
- [x] 5.3 添加`.form-input-md`、`.form-input-lg`、`.form-input-date`宽度类
- [x] 5.4 更新`.form-tip`样式,确保行高为1.6
- [x] 5.5 添加`.form-tip-block`样式定义(如需要)
- [x] 5.6 更新`.card-header`字体大小为18px,字重为500
- [x] 5.7 添加`.form-actions`样式定义

## 6. 质量保证

- [x] 6.1 在浏览器中测试新建模式,验证所有样式正确应用
- [x] 6.2 测试编辑模式,确认样式一致性
- [x] 6.3 测试查看模式,确认只读状态下样式正常
- [x] 6.4 对比LuggageDetailView.vue,确认视觉一致性
- [x] 6.5 验证响应式布局,确保不同屏幕尺寸下样式正常
- [x] 6.6 运行`npm run type-check`确保无TypeScript错误
- [x] 6.7 运行`npm run lint`确保代码符合ESLint规范
