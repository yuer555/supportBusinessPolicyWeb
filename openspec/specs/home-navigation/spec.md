# home-navigation Specification

## Purpose
TBD - created by archiving change add-home-baggage-navigation. Update Purpose after archive.
## Requirements
### Requirement: 首页导航菜单
首页 SHALL 提供清晰的导航菜单或卡片布局,展示系统的主要功能模块入口,包括行李报价管理(旧版)和行李计价规则(新版)。

#### Scenario: 用户访问首页看到导航选项
- **WHEN** 用户访问首页 (`/`)
- **THEN** 页面显示至少两个导航选项:
  - "行李报价管理" - 指向 `/luggage`
  - "行李计价规则" - 指向 `/luggage/baggage-pricing`

#### Scenario: 点击行李报价管理入口
- **WHEN** 用户点击"行李报价管理"选项
- **THEN** 应用导航到 `/luggage` 路由
- **AND** 用户看到行李报价列表页面 (LuggageListView)

#### Scenario: 点击行李计价规则入口
- **WHEN** 用户点击"行李计价规则"选项
- **THEN** 应用导航到 `/luggage/baggage-pricing` 路由
- **AND** 用户看到行李计价规则列表页面 (BaggagePricingListView)

### Requirement: 功能描述
每个导航选项 MUST 包含简短的功能描述,帮助用户理解模块的用途。

#### Scenario: 导航选项显示功能说明
- **WHEN** 用户查看首页导航选项
- **THEN** 每个选项应包含:
  - 标题(如"行李报价管理")
  - 简短描述(1-2句话说明该模块的主要功能)

#### Scenario: 区分新旧版本
- **WHEN** 用户查看行李计价相关的两个选项
- **THEN** 界面应清晰标识:
  - 旧版功能可标注"经典版"或不特别标注
  - 新版功能应标注"最新版"或"重构版"

### Requirement: UI一致性
首页导航的UI设计 MUST 与系统整体风格保持一致,使用Element UI组件。

#### Scenario: 使用Element UI组件
- **WHEN** 实现首页导航
- **THEN** 必须使用Element UI组件库的组件(如 el-card, el-button 等)
- **AND** 样式与系统其他页面保持一致

#### Scenario: 响应式布局
- **WHEN** 用户在不同屏幕尺寸下访问首页
- **THEN** 导航布局应适配屏幕大小
- **AND** 在移动设备上保持良好的可用性

### Requirement: 保持旧版功能入口
MUST 保留对旧版行李报价管理功能的访问入口,确保向后兼容。

#### Scenario: 旧版功能仍然可访问
- **WHEN** 用户从首页进入行李报价管理
- **THEN** 应能正常访问 `/luggage` 及其子路由
- **AND** 旧版功能的所有页面仍然正常工作

