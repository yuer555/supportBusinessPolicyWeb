# Change: 更新行李计价规则详情页UI样式

## Why

当前行李计价规则详情页(BaggagePricingDetailView)的UI样式较为简单,缺少视觉层次和分组组织。为了提升用户体验和界面一致性,需要参照行李报加管理详情页(LuggageDetailView)的成熟UI样式进行改进。

改进后的界面将具有更好的视觉分组、更清晰的信息层次和更统一的样式规范,提升整体的专业性和易用性。

## What Changes

- 引入分组容器样式(`.form-section`),为不同信息区域添加浅灰色背景和间距
- 更新分节标题样式(`.section-title`),使用粗体字和蓝色下划线强化视觉层次
- 统一表单输入组件的宽度管理,定义标准尺寸类(`.form-input-md`, `.form-input-lg`, `.form-input-date`)
- 优化提示文案样式,添加块级提示样式(`.form-tip-block`)用于复杂说明
- 调整按钮组样式,使用居中对齐和统一的最小宽度
- 增大卡片标题字体至18px,提升标题可读性

## Impact

- 影响规格: `baggage-pricing-ui` (新增)
- 影响代码:
  - `client/src/views/luggage/BaggagePricingDetailView.vue` - 更新模板和样式
- 用户体验: 提升页面可读性和专业性,与行李报加管理页面保持一致的视觉风格
- 技术债务: 无
- 向后兼容性: 完全兼容,仅为样式调整
